package de.nova;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;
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
                else if (e instanceof ItemEntity item) {
                    String id = BuiltInRegistries.ITEM.getKey(item.getItem().getItem()).getPath();
                    if (Search.ITEMS.isEmpty() ? Nova.espItems : Search.ITEMS.contains(id))
                        box(e.getBoundingBox(), 0xFFFFE030);
                } else {
                    String id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();
                    if (Search.MOBS.isEmpty() ? Nova.espMobs && e instanceof Mob : Search.MOBS.contains(id))
                        box(e.getBoundingBox(), 0xFF30FF60);
                }
            }
        }

        if (Nova.xray) outlines(mc);

        if (Nova.activity) {
            for (Activity.Visit v : Activity.VISITS.values()) {
                double x = v.x() * 16, z = v.z() * 16;
                box(new AABB(x, 63, z, x + 16, 63.2, z + 16), 0xFF3080FF);
                long minutes = (System.currentTimeMillis() - v.time()) / 60000;
                label(v.name() + ", vor " + minutes + " min", new Vec3(x + 8, 65, z + 8), 0xFF3080FF);
            }
        }

        if (Nova.tunnels)
            Tunnels.FOUND.values().forEach(list -> list.forEach(b -> box(b, 0xFFFF60C0)));

        // Erze nach Abstand sortiert, damit bei vielen Treffern die nahen sichtbar bleiben
        Vec3 here = mc.player.position();
        BlockEsp.FOUND.values().stream().flatMap(java.util.List::stream)
                .sorted(java.util.Comparator.comparingDouble(p -> here.distanceToSqr(p.getX(), p.getY(), p.getZ())))
                .filter(p -> BlockEsp.matches(mc.level.getBlockState(p)))
                .limit(600)
                .forEach(p -> box(new AABB(p), color(mc.level.getBlockState(p))));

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

    /** Dünne Umrandung für normale Blöcke in der Nähe */
    private static void outlines(Minecraft mc) {
        BlockPos center = mc.player.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-4, -3, -4), center.offset(4, 4, 4))) {
            BlockState state = mc.level.getBlockState(p);
            if (state.isAir() || Xray.visible(state.getBlock())) continue;
            Gizmos.cuboid(new AABB(p), GizmoStyle.stroke(0x50FFFFFF, 1f)).setAlwaysOnTop();
        }
    }

    private static int color(BlockState state) {
        String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if (id.contains("diamond")) return 0xFF30F0FF;
        if (id.contains("emerald")) return 0xFF20FF60;
        if (id.contains("gold")) return 0xFFFFD000;
        if (id.contains("redstone")) return 0xFFFF2020;
        if (id.contains("lapis")) return 0xFF3060FF;
        if (id.contains("iron")) return 0xFFE0B090;
        if (id.equals("ancient_debris")) return 0xFFB0603A;
        return 0xFFFFFFFF;
    }

    private static void box(AABB box, int color) {
        Gizmos.cuboid(box, GizmoStyle.stroke(color, 2f)).setAlwaysOnTop();
    }

    private static void label(String text, Vec3 pos, int color) {
        Gizmos.billboardText(text, pos, TextGizmo.Style.forColorAndCentered(color)).setAlwaysOnTop();
    }
}
