package io.github.armenpolymath.armortoggle;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;

import static io.github.armenpolymath.armortoggle.ClientTest.check;

/** Connect to a disposable, unmodified 26.3 server on loopback. */
final class VanillaServerTest {
    static void run(ClientGameTestContext context, int port) {
        context.runOnClient(client -> ArmorToggle.apply(Visibility.DEFAULT));
        connect(context, port);
        context.runOnClient(client -> client.player.connection.sendCommand(
                "item replace entity @s armor.head with minecraft:netherite_helmet"));
        context.waitFor(client -> client.player.getItemBySlot(EquipmentSlot.HEAD).is(Items.NETHERITE_HELMET)
                && client.player.getArmorValue() > 0);
        context.runOnClient(client -> RenderProbe.submit(client, client.player).checkPlayer(1, false, false, false, false));
        int protection = context.computeOnClient(client -> client.player.getArmorValue());
        context.getInput().pressKey(InputConstants.KEY_LBRACKET);
        context.waitFor(client -> ArmorToggle.settings().mode() == Mode.HIDE_SELF);
        context.runOnClient(client -> verifyHidden(client, protection));

        disconnect(context);
        connect(context, port);
        context.waitFor(client -> client.player.getArmorValue() == protection);
        context.runOnClient(client -> {
            check(ArmorToggle.settings().mode() == Mode.HIDE_SELF, "Visibility mode changed on reconnect");
            verifyHidden(client, protection);
        });
        disconnect(context);
    }

    private static void disconnect(ClientGameTestContext context) {
        context.runOnClient(client -> {
            client.level.disconnect(ClientLevel.DEFAULT_QUIT_MESSAGE);
            client.disconnect(new TitleScreen(), false);
        });
        context.waitForScreen(TitleScreen.class);
        context.waitTicks(10);
    }

    private static void connect(ClientGameTestContext context, int port) {
        String address = "127.0.0.1:" + port;
        context.runOnClient(client -> ConnectScreen.startConnecting(client.gui.screen(), client,
                ServerAddress.parseString(address), new ServerData("Vanilla test server", address, ServerData.Type.OTHER),
                false, null));
        context.waitFor(client -> client.player != null && client.level != null && client.gui.screen() == null, 600);
        context.runOnClient(client -> {
            check(client.getSingleplayerServer() == null, "Expected a dedicated server");
            check("vanilla".equals(client.player.connection.serverBrand()), "Expected an unmodified server");
        });
    }

    private static void verifyHidden(Minecraft client, int protection) {
        check(client.player.getItemBySlot(EquipmentSlot.HEAD).is(Items.NETHERITE_HELMET), "Helmet lost");
        check(protection > 0 && client.player.getArmorValue() == protection, "Armor protection changed");
        RenderProbe.submit(client, client.player).checkPlayer(0, false, false, false, false);
    }
}
