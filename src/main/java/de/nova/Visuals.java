package de.nova;

import net.minecraft.util.Util;

public final class Visuals {
    /** "" = eigener Original-Skin */
    public static String skin = "";
    private static long spinStart;
    private static final long DURATION = 900;

    public static void flip() {
        spinStart = Util.getMillis();
    }

    /** 0..1 während der Animation, sonst -1 */
    public static float progress() {
        long t = Util.getMillis() - spinStart;
        return t < DURATION ? (float) t / DURATION : -1f;
    }

    public static void toggleSkin(String name) {
        skin = skin.equals(name) ? "" : name;
    }
}
