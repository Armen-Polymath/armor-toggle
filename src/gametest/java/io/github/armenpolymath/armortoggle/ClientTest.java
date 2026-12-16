package io.github.armenpolymath.armortoggle;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.screens.TitleScreen;

public class ClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        context.waitForScreen(TitleScreen.class);
        try (var world = context.worldBuilder().create()) {
            world.getConnection().waitForChunksRender();
            context.runOnClient(client -> ArmorToggle.apply(Visibility.DEFAULT));
            context.getInput().pressKey(InputConstants.KEY_Y);
            context.waitForScreen(SettingsScreen.class);
            context.waitTicks(5);
            context.takeScreenshot("settings");
            context.clickScreenButton("gui.done");
            context.getInput().pressKey(InputConstants.KEY_J);
            context.waitFor(client -> ArmorToggle.settings().mode() == Mode.HIDE_SELF);
            context.takeScreenshot("feedback");
            context.runOnClient(client -> ArmorToggle.apply(Visibility.DEFAULT));
        }
    }
}
