package de.nova;

import net.minecraft.util.Util;

public final class Visuals {
    /** "" = eigener Original-Skin */
    public static String skin = "";
    /** -1 = normaler Himmel; sonst {Himmel, Horizont, Sterne in %} */
    public static int sky = -1;
    public static final String[] SKY_NAMES = {"Galaxie", "Sonnenuntergang", "Aurora", "Blutmond", "Bonbon",
            "Ozean", "Toxisch", "Mitternacht", "Gold", "Lavendel",
            "Kirschblüte", "Gewitter", "Smaragd", "Weltraum", "Pfirsich", "Eisnacht"};
    public static final int[][] SKIES = {
            {0x12062E, 0x3B1B6B, 100}, {0x5A4FA0, 0xFF8A4C, 10}, {0x04212B, 0x1FD69A, 80},
            {0x1A0205, 0x8C1016, 60}, {0x8FD3FF, 0xFFB3DE, 0}, {0x0A4C8C, 0x4FD6E8, 0},
            {0x18300A, 0x9BFF2E, 20}, {0x02030A, 0x0B1230, 100}, {0xC98A1E, 0xFFE39A, 0},
            {0x6A55C2, 0xD9C2FF, 30},
            {0xF7A8C8, 0xFFE3EE, 0}, {0x2B3038, 0x5A6270, 0}, {0x04402C, 0x3CE08C, 20},
            {0x000000, 0x0A0418, 100}, {0xFF9E7A, 0xFFD9B0, 0}, {0x0A1E3C, 0x9AD8F0, 90}};
    public static boolean slowMining;
    private static long spinStart;
    private static final long DURATION = 1600;

    public static boolean holdingSword() {
        var p = net.minecraft.client.Minecraft.getInstance().player;
        return p != null && net.minecraft.core.registries.BuiltInRegistries.ITEM
                .getKey(p.getMainHandItem().getItem()).getPath().endsWith("_sword");
    }

    private static boolean hadSword;

    /** Beim Ziehen eines Schwerts automatisch flippen */
    public static void tick() {
        boolean sword = holdingSword();
        if (sword && !hadSword) flip();
        hadSword = sword;
    }

    public static void flip() {
        if (!holdingSword()) return;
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
