package io.github.armenpolymath.armortoggle;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static io.github.armenpolymath.armortoggle.Visibility.Piece;

public class ClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        context.waitForScreen(TitleScreen.class);
        int port = Integer.getInteger("armor_toggle.vanillaServerPort", 0);
        if (port != 0) {
            VanillaServerTest.run(context, port);
            return;
        }
        context.runOnClient(client -> {
            if (Boolean.getBoolean("armor_toggle.verifyRestart")) SettingsTest.checkSaved();
            long keys = Arrays.stream(client.options.keyMappings)
                    .filter(key -> key.getName().startsWith("key.armor_toggle.")).count();
            check(keys == 4, "Missing native controls");
            for (var key : client.options.keyMappings) {
                if (!key.getName().startsWith("key.armor_toggle.")) continue;
                for (var other : client.options.keyMappings) {
                    check(key == other || !key.same(other), key.getName() + " overlaps " + other.getName());
                }
            }
            if (FabricLoader.getInstance().isModLoaded("modmenu")) {
                var parent = client.gui.screen();
                client.gui.setScreen(com.terraformersmc.modmenu.ModMenu.getConfigScreen("armor_toggle", parent));
                check(client.gui.screen() instanceof SettingsScreen, "Mod Menu integration failed");
                client.gui.screen().onClose();
                check(client.gui.screen() == parent, "Wrong parent screen");
            }
        });

        try (var world = context.worldBuilder().create()) {
            var connection = world.getConnection();
            connection.waitForChunksRender();
            world.getServer().runOnServer(server -> Outfit.equip(connection.getServerPlayer()));
            context.waitFor(client -> client.player.getItemBySlot(EquipmentSlot.HEAD).hasFoil()
                    && client.player.getArmorValue() > 0 && client.player.hasEffect(net.minecraft.world.effect.MobEffects.LUCK));
            context.waitTicks(6);
            var baseline = world.getServer().computeOnServer(server -> Outfit.snapshot(connection.getServerPlayer()));
            var local = context.computeOnClient(client -> Outfit.snapshot(client.player));

            context.runOnClient(this::checkLayers);
            context.runOnClient(client -> {
                ArmorToggle.apply(Visibility.DEFAULT);
                client.gui.toastManager().clear();
                client.gui.hud.getChat().clearMessages(false);
            });
            context.getInput().pressKey(InputConstants.KEY_Y);
            context.waitForScreen(SettingsScreen.class);
            shot(context, "settings");
            context.clickScreenButton("gui.done");

            camera(context, CameraType.THIRD_PERSON_FRONT, "front_shown");
            inventory(context, "inventory_shown");
            press(context, InputConstants.KEY_LBRACKET, Mode.HIDE_SELF);
            shot(context, "front_hidden");
            inventory(context, "inventory_hidden");
            camera(context, CameraType.THIRD_PERSON_BACK, "back_hidden");
            press(context, InputConstants.KEY_LBRACKET, Mode.SHOW_ALL);
            shot(context, "back_shown");
            camera(context, CameraType.FIRST_PERSON, "first_shown");
            for (var mode : new Mode[]{Mode.HIDE_SELF, Mode.HIDE_OTHERS, Mode.HIDE_ALL, Mode.SHOW_ALL}) {
                press(context, InputConstants.KEY_U, mode);
                if (mode == Mode.HIDE_SELF) shot(context, "first_hidden");
            }
            press(context, InputConstants.KEY_RBRACKET, Mode.HIDE_OTHERS);
            press(context, InputConstants.KEY_LBRACKET, Mode.HIDE_ALL);
            press(context, InputConstants.KEY_RBRACKET, Mode.HIDE_SELF);
            press(context, InputConstants.KEY_LBRACKET, Mode.SHOW_ALL);
            world.getServer().runOnServer(server -> baseline.verify(connection.getServerPlayer()));
            context.runOnClient(client -> local.verify(client.player));

            SettingsTest.exercise(context);
            camera(context, CameraType.THIRD_PERSON_FRONT, "helmet_only_hidden");
            context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));

            // Only the disposable singleplayer test world is used for transitions.
            world.getServer().runCommand("execute in minecraft:the_nether run tp @a 0 130 0");
            context.waitFor(client -> client.level != null && client.level.dimension() == Level.NETHER
                    && client.gui.screen() == null);
            context.runOnClient(client -> {
                SettingsTest.checkSaved();
                RenderProbe.submit(client, client.player).checkPlayer(4, false, true, false, false);
            });
            world.getServer().runCommand("kill @a");
            context.waitForScreen(DeathScreen.class);
            context.waitTicks(22);
            context.clickScreenButton("deathScreen.respawn");
            context.waitFor(client -> client.player != null && client.player.isAlive()
                    && client.level.dimension() == Level.OVERWORLD && client.gui.screen() == null);
            context.runOnClient(client -> SettingsTest.checkSaved());
        }
        try (var next = context.worldBuilder().create()) {
            next.getConnection().waitForChunksDownload();
            context.runOnClient(client -> SettingsTest.checkSaved());
        }
    }

    private void checkLayers(Minecraft client) {
        var remote = new RemotePlayer(client.level, new GameProfile(UUID.randomUUID(), "OtherPlayer"));
        remote.setId(10001);
        Outfit.equip(remote);
        for (Mode mode : Mode.values()) {
            ArmorToggle.apply(Visibility.DEFAULT.withMode(mode));
            var own = RenderProbe.submit(client, client.player);
            var other = RenderProbe.submit(client, remote);
            boolean self = !mode.hides(true);
            boolean others = !mode.hides(false);
            own.checkPlayer(self ? 7 : 0, self, self, false, false);
            other.checkPlayer(others ? 7 : 0, others, others, false, false);
            check(own.items > 0, "Held item missing");
        }
        for (var piece : Piece.values()) {
            ArmorToggle.apply(new Visibility(Mode.HIDE_ALL, Set.of(piece), false));
            int removed = piece == Piece.HELMET ? 3 : piece == Piece.CHESTPLATE ? 2 : 1;
            RenderProbe.submit(client, client.player).checkPlayer(7 - removed,
                    piece != Piece.HELMET, piece != Piece.CHESTPLATE, false, false);
        }
        remote.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.ELYTRA));
        ArmorToggle.apply(Visibility.DEFAULT.withMode(Mode.HIDE_ALL));
        RenderProbe.submit(client, remote).checkPlayer(0, false, false, true, true);
        ArmorToggle.apply(Visibility.DEFAULT.withElytraHidden(true));
        RenderProbe.submit(client, remote).checkPlayer(5, true, false, true, false);

        for (var type : List.of(EntityTypes.ZOMBIE, EntityTypes.SKELETON, EntityTypes.ARMOR_STAND, EntityTypes.MANNEQUIN)) {
            var entity = type.create(client.level, EntitySpawnReason.COMMAND);
            entity.setId(10002);
            Outfit.equip(entity);
            ArmorToggle.apply(Visibility.DEFAULT);
            var visible = RenderProbe.submit(client, entity);
            ArmorToggle.apply(Visibility.DEFAULT.withMode(Mode.HIDE_ALL).withElytraHidden(true));
            var filtered = RenderProbe.submit(client, entity);
            check(visible.models.size() >= 8 && visible.models.equals(filtered.models), "Changed layers for " + type);
        }
    }

    private void press(ClientGameTestContext context, int key, Mode expected) {
        context.getInput().pressKey(key);
        context.waitFor(client -> ArmorToggle.settings().mode() == expected, 5);
        context.runOnClient(client -> {
            boolean shown = !expected.hides(true);
            RenderProbe.submit(client, client.player).checkPlayer(shown ? 7 : 0, shown, shown, false, false);
        });
    }

    private void camera(ClientGameTestContext context, CameraType type, String name) {
        context.runOnClient(client -> client.options.setCameraType(type));
        shot(context, name);
    }

    private void inventory(ClientGameTestContext context, String name) {
        context.runOnClient(client -> client.gui.setScreen(new InventoryScreen(client.player)));
        shot(context, name);
        context.runOnClient(client -> client.gui.screen().onClose());
    }

    private void shot(ClientGameTestContext context, String name) {
        context.waitTicks(5);
        context.takeScreenshot(name);
    }

    static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
