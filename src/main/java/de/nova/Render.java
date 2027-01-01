package de.nova;

import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Render {
    public static void draw(Minecraft mc) {
        if (mc.level == null || mc.player == null) return;

        if (Nova.esp) {
            for (Entity e : mc.level.entitiesForRendering()) {
                if (e == mc.player) continue;
                if (e instanceof Player) box(e.getBoundingBox(), 0xFFFF3030);
                else if (Nova.espMobs && e instanceof Mob) box(e.getBoundingBox(), 0xFF30FF60);
                else if (Nova.espItems && e instanceof ItemEntity) box(e.getBoundingBox(), 0xFFFFE030);
            }
        }

        if (!BlockEsp.SELECTED.isEmpty()) {
            int count = 0;
            for (var list : BlockEsp.FOUND.values())
                for (var pos : list)
                    if (count++ < 600) box(new AABB(pos), 0xFF00E0FF);
        }

        if (Nova.playerFinder) {
            // Startpunkt der Tracer: knapp vor der Kamera
            Vec3 start = Nova.freecam
                    ? Freecam.pos.add(Vec3.directionFromRotation(Freecam.pitch, Freecam.yaw))
                    : mc.player.getEyePosition(1f).add(mc.player.getViewVector(1f));
            for (PlayerFinder.Seen s : PlayerFinder.SEEN.values()) {
                int color = s.online() ? 0xFFFF00FF : 0xFF909090;
                Vec3 center = s.box().getCenter();
                box(s.box(), color);
                Gizmos.line(start, center, color, 1.5f).setAlwaysOnTop();
                int dist = (int) mc.player.position().distanceTo(center);
                label(s.name() + (s.online() ? " " : " (zuletzt) ") + dist + "m", center.add(0, 1.4, 0), color);
            }
        }

        if (Nova.susFinder) {
            for (SusFinder.Hit h : SusFinder.HITS.values()) {
                double x = h.x() * 16, z = h.z() * 16;
                box(new AABB(x, 64, z, x + 16, 64.2, z + 16), 0xFFFF8800);
                label("SUS " + h.score() + ": " + h.reason(), new Vec3(x + 8, 66, z + 8), 0xFFFF8800);
            }
        }
    }

    private static void box(AABB box, int color) {
        Gizmos.cuboid(box, GizmoStyle.stroke(color, 2f)).setAlwaysOnTop();
    }

    private static void label(String text, Vec3 pos, int color) {
        Gizmos.billboardText(text, pos, TextGizmo.Style.forColorAndCentered(color)).setAlwaysOnTop();
    }
}
