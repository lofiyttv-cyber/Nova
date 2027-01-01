package de.nova;

import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.Vec3;

/** Eigene 3D-Figuren aus gefüllten Quadern. Teil: x, y, z, breit, hoch, tief (Pixel), Farbe, Bein */
public final class Figures {
    private static int[] b(int x, int y, int z, int w, int h, int d, int color) { return new int[]{x, y, z, w, h, d, color, 0}; }
    private static int[] leg(int x, int w, int h, int color, int side) { return new int[]{x, h / 2, 0, w, h, w, color, side}; }

    private static int[][] parts(String id) {
        return switch (id) {
            case "robot" -> new int[][]{leg(-3, 3, 10, 0x6E7682, 1), leg(3, 3, 10, 0x6E7682, -1),
                b(0,16,0,10,12,6,0xB8C0CC), b(0,17,3,5,5,1,0x20E0FF), b(-7,16,0,3,11,3,0x6E7682), b(7,16,0,3,11,3,0x6E7682),
                b(0,26,0,8,7,7,0xD5DCE6), b(0,27,4,6,2,1,0xFF3030), b(0,31,0,1,3,1,0x6E7682), b(0,33,0,2,2,2,0xFF3030)};
            case "golem" -> new int[][]{leg(-4, 5, 8, 0x5C5A55, 1), leg(4, 5, 8, 0x5C5A55, -1),
                b(0,16,0,14,14,9,0x807D76), b(-10,14,0,5,16,6,0x6C6962), b(10,14,0,5,16,6,0x6C6962),
                b(0,27,1,8,7,7,0x8E8B83), b(-2,28,5,2,1,1,0xFFB020), b(2,28,5,2,1,1,0xFFB020),
                b(-5,23,2,5,2,6,0x4C8A3C), b(0,16,5,4,4,1,0xFFB020)};
            case "alien" -> new int[][]{leg(-2, 2, 11, 0x4FAF55, 1), leg(2, 2, 11, 0x4FAF55, -1),
                b(0,16,0,6,10,4,0x7C4DD8), b(-5,15,0,2,11,2,0x6BD66F), b(5,15,0,2,11,2,0x6BD66F),
                b(0,22,0,3,2,3,0x6BD66F), b(0,28,0,11,10,9,0x7EE884), b(-3,28,5,3,4,1,0x101018), b(3,28,5,3,4,1,0x101018)};
            case "pumpkin" -> new int[][]{leg(-3, 4, 10, 0x2E2E38, 1), leg(3, 4, 10, 0x2E2E38, -1),
                b(0,16,0,10,12,6,0x4A4A58), b(0,16,3,2,12,1,0xC9A227), b(-7,16,0,4,12,4,0x3A3A46), b(7,16,0,4,12,4,0x3A3A46),
                b(0,27,0,11,9,10,0xF08018), b(-3,28,5,2,2,1,0xFFF060), b(3,28,5,2,2,1,0xFFF060), b(0,25,5,6,1,1,0xFFF060),
                b(0,33,0,2,3,2,0x3C7A28), b(0,15,-4,10,15,1,0x8C1420)};
            case "dragon" -> new int[][]{leg(-3, 3, 8, 0x1E8FA8, 1), leg(3, 3, 8, 0x1E8FA8, -1),
                b(0,14,0,8,12,7,0x35C4DC), b(0,14,4,5,9,1,0xC8F6FF), b(0,23,2,6,7,7,0x4FD8EE), b(0,22,8,4,3,5,0x35C4DC),
                b(-2,25,6,1,2,1,0xFF40C0), b(2,25,6,1,2,1,0xFF40C0), b(-2,28,0,1,5,2,0xE8FBFF), b(2,28,0,1,5,2,0xE8FBFF),
                b(-10,19,-4,10,9,1,0xA070F0), b(10,19,-4,10,9,1,0xA070F0), b(-16,23,-4,4,6,1,0xC8A8FF), b(16,23,-4,4,6,1,0xC8A8FF),
                b(0,9,-6,4,3,6,0x35C4DC), b(0,8,-11,2,2,5,0x4FD8EE)};
            default -> new int[0][];
        };
    }

    public static void draw(Minecraft mc) {
        var p = mc.player;
        if (Visuals.skin.isEmpty() || p == null || p.isInvisible() || !mc.gameRenderer.mainCamera().isDetached()) return;
        float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        Vec3 feet = p.getPosition(pt);
        double yaw = Math.toRadians(p.yBodyRot), sin = Math.sin(yaw), cos = Math.cos(yaw);
        double swing = Math.sin(System.currentTimeMillis() / 110.0) * Math.min(1, p.getDeltaMovement().horizontalDistance() * 6) * 3;
        for (int[] q : parts(Visuals.skin)) {
            double z = q[2] + q[7] * swing;
            Vec3[] v = new Vec3[8];
            for (int i = 0; i < 8; i++) {
                double x = (q[0] + ((i & 1) == 0 ? -q[3] : q[3]) / 2.0) / 16;
                double y = (q[1] + ((i & 2) == 0 ? -q[4] : q[4]) / 2.0) / 16;
                double d = (z + ((i & 4) == 0 ? -q[5] : q[5]) / 2.0) / 16;
                v[i] = feet.add(-cos * x - sin * d, y, -sin * x + cos * d);
            }
            face(v[2], v[3], v[7], v[6], q[6], 1.0f);
            face(v[0], v[1], v[5], v[4], q[6], 0.5f);
            face(v[4], v[5], v[7], v[6], q[6], 0.9f);
            face(v[0], v[1], v[3], v[2], q[6], 0.8f);
            face(v[0], v[4], v[6], v[2], q[6], 0.68f);
            face(v[1], v[5], v[7], v[3], q[6], 0.68f);
        }
    }

    private static void face(Vec3 a, Vec3 b, Vec3 c, Vec3 d, int rgb, float light) {
        int color = 0xFF000000 | (int) (((rgb >> 16) & 255) * light) << 16
                | (int) (((rgb >> 8) & 255) * light) << 8 | (int) ((rgb & 255) * light);
        Gizmos.rect(a, b, c, d, GizmoStyle.fill(color));
        Gizmos.rect(d, c, b, a, GizmoStyle.fill(color));
    }
}
