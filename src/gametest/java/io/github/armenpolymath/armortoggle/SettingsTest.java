package io.github.armenpolymath.armortoggle;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.input.KeyEvent;

import java.util.Set;

import static io.github.armenpolymath.armortoggle.ClientTest.check;

final class SettingsTest {
    private static final Visibility EXPECTED = new Visibility(Mode.HIDE_SELF, Set.of(Visibility.Piece.HELMET), true);

    static void checkSaved() {
        check(EXPECTED.equals(ArmorToggle.settings()), "Expected saved helmet and elytra settings");
    }

    static void exercise(ClientGameTestContext context) {
        rebind(context, InputConstants.KEY_F8);
        context.getInput().pressKey(InputConstants.KEY_F8);
        context.waitFor(client -> ArmorToggle.settings().mode() == Mode.HIDE_SELF, 5);
        rebind(context, InputConstants.KEY_LBRACKET);
        context.getInput().pressKey(InputConstants.KEY_LBRACKET);
        context.waitFor(client -> ArmorToggle.settings().mode() == Mode.SHOW_ALL, 5);

        edit(context);
        context.clickScreenButton("gui.cancel");
        context.runOnClient(client -> check(ArmorToggle.settings().equals(Visibility.DEFAULT), "Cancel saved edits"));
        edit(context);
        context.clickScreenButton("gui.done");
        context.runOnClient(client -> {
            checkSaved();
            RenderProbe.submit(client, client.player).checkPlayer(4, false, true, false, false);
        });
    }

    private static void edit(ClientGameTestContext context) {
        context.getInput().pressKey(InputConstants.KEY_Y);
        context.waitForScreen(SettingsScreen.class);
        context.runOnClient(client -> {
            var buttons = client.gui.screen().children().stream().filter(CycleButton.class::isInstance).toList();
            check(buttons.size() == 6, "Missing settings buttons");
            // Advance mode and keep all pieces except helmets, then independently hide wings.
            for (int index : new int[]{0, 2, 3, 4, 5}) {
                ((CycleButton<?>) buttons.get(index)).onPress(new KeyEvent(InputConstants.KEY_RETURN, 0, 0));
            }
        });
    }

    private static void rebind(ClientGameTestContext context, int key) {
        context.runOnClient(client -> {
            var screen = new KeyBindsScreen(null, client.options);
            client.gui.setScreen(screen);
            screen.selectedKey = KeyMapping.get("key.armor_toggle.self");
        });
        context.getInput().pressKey(key);
        context.runOnClient(client -> client.gui.screen().onClose());
    }
}
