package io.github.armenpolymath.armortoggle;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class ArmorToggle implements ClientModInitializer {
    private static final ConfigFile CONFIG = new ConfigFile(
            FabricLoader.getInstance().getConfigDir().resolve("armor_toggle.json"));
    private static Visibility settings = Visibility.DEFAULT;

    @Override
    public void onInitializeClient() {
        settings = CONFIG.load();
        RenderFilter.update(settings);
    }

    static Visibility settings() {
        return settings;
    }

    static void apply(Visibility value) {
        if (value.equals(settings)) return;
        settings = value;
        RenderFilter.update(value);
        CONFIG.save(value);
    }
}
