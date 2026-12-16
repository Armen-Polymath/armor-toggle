package io.github.armenpolymath.armortoggle;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

public final class ArmorToggle implements ClientModInitializer {
    private static final ConfigFile CONFIG = new ConfigFile(
            FabricLoader.getInstance().getConfigDir().resolve("armor_toggle.json"));
    private static Visibility settings = Visibility.DEFAULT;

    @Override
    public void onInitializeClient() {
        settings = CONFIG.load();
        RenderFilter.update(settings);
        Controls.register();
    }

    static Visibility settings() {
        return settings;
    }

    static void apply(Visibility value) {
        if (value.equals(settings)) return;
        boolean modeChanged = value.mode() != settings.mode();
        settings = value;
        RenderFilter.update(value);
        CONFIG.save(value);
        var client = Minecraft.getInstance();
        if (modeChanged && client.player != null) {
            client.gui.hud.setOverlayMessage(SettingsScreen.modeName(value.mode()), false);
        }
    }
}
