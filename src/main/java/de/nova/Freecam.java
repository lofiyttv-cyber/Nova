package de.nova;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public final class Freecam {
    public static Vec3 pos = Vec3.ZERO, lastPos = Vec3.ZERO;
    public static float yaw, pitch;

    public static void start(Minecraft mc) {
        pos = lastPos = mc.player.getEyePosition();
        yaw = mc.player.getYRot();
        pitch = mc.player.getXRot();
    }

    public static void tick(Minecraft mc) {
        lastPos = pos;
        if (mc.gui.screen() != null) return;
        var o = mc.options;
        double f = axis(o.keyUp.isDown(), o.keyDown.isDown());
        double s = axis(o.keyLeft.isDown(), o.keyRight.isDown());
        double u = axis(o.keyJump.isDown(), o.keyShift.isDown());
        double speed = o.keySprint.isDown() ? 2.0 : 0.8;
        double rad = Math.toRadians(yaw);
        double sin = Math.sin(rad), cos = Math.cos(rad);
        pos = pos.add((-sin * f + cos * s) * speed, u * speed, (cos * f + sin * s) * speed);
    }

    private static double axis(boolean plus, boolean minus) {
        return (plus ? 1 : 0) - (minus ? 1 : 0);
    }

    public static void turn(double x, double y) {
        yaw += (float) x * 0.15f;
        pitch = Math.clamp(pitch + (float) y * 0.15f, -90f, 90f);
    }
}
