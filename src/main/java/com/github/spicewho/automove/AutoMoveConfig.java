package com.github.spicewho.automove;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.Slider;
import cc.polyfrost.oneconfig.config.annotations.Switch;
import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.config.data.ModType;

public final class AutoMoveConfig extends Config {
    @Switch(name = "Enable auto movement", category = "Movement")
    public static boolean enabled = false;

    @Slider(name = "Auto move radius (blocks)", min = 2f, max = 16f, category = "Movement")
    public static float radius = 8f;

    @Switch(name = "Return to center above Y", category = "Movement")
    public static boolean returnAboveY = false;

    @Slider(name = "Return Y threshold", min = 0f, max = 256f, category = "Movement")
    public static float returnY = 64f;

    @Switch(name = "Jumping enabled", category = "Jumping")
    public static boolean jumping = false;

    @Slider(name = "Jump interval (seconds)", min = 1f, max = 30f, category = "Jumping")
    public static float jumpInterval = 6f;

    @Slider(name = "Jump interval randomness (seconds)", min = 0f, max = 10f, category = "Jumping")
    public static float jumpRandomness = 1.5f;

    public AutoMoveConfig() {
        super(new Mod("AutoMove", ModType.UTIL_QOL), "automove.json");
        initialize();
    }
}
