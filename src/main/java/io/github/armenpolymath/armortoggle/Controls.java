package io.github.armenpolymath.armortoggle;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

final class Controls {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("armor_toggle", "controls"));

    private static KeyMapping key(String action, int code) {
        return KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.armor_toggle." + action, code, CATEGORY), KeyMappingContext.IN_GAME);
    }

    static void register() {
        var self = key("self", InputConstants.KEY_LBRACKET);
        var others = key("others", InputConstants.KEY_RBRACKET);
        var cycle = key("cycle", InputConstants.KEY_U);
        var settings = key("settings", InputConstants.KEY_Y);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.gui.screen() != null) return;

            var current = ArmorToggle.settings();
            Mode mode = current.mode();
            while (self.consumeClick()) mode = mode.toggleSelf();
            while (others.consumeClick()) mode = mode.toggleOthers();
            while (cycle.consumeClick()) mode = mode.next();
            if (mode != current.mode()) ArmorToggle.apply(current.withMode(mode));
            if (settings.consumeClick()) client.gui.setScreen(new SettingsScreen(null));
        });
    }
}
