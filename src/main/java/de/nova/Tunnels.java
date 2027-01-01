package de.nova;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;

/** Sucht gerade 1x2-Gänge: natürliche Höhlen sind fast nie so gleichmäßig */
public final class Tunnels {
    public static final Map<Long, List<AABB>> FOUND = new HashMap<>();
    private static final int MIN_LENGTH = 8;
    private static int cursor;

    public static void tick(Minecraft mc) {
        var order = Scan.offsets(mc.options.getEffectiveRenderDistance());
        long end = System.nanoTime() + 3_000_000;
        for (int i = 0; i < order.size() && System.nanoTime() < end; i++, cursor++) {
            int[] o = order.get(Math.floorMod(cursor, order.size()));
            scan(mc, (mc.player.getBlockX() >> 4) + o[0], (mc.player.getBlockZ() >> 4) + o[1]);
        }
    }

    private static void scan(Minecraft mc, int cx, int cz) {
        if (!(mc.level.getChunkSource().getChunk(cx, cz, ChunkStatus.FULL, false) instanceof LevelChunk chunk)) return;
        List<AABB> runs = new ArrayList<>();
        var sections = chunk.getSections();
        for (int s = 0; s < sections.length; s++) {
            int baseY = chunk.getSectionYFromSectionIndex(s) * 16;
            if (baseY >= 48 || !sections[s].maybeHas(BlockState::isAir)) continue;
            for (int x = 0; x < 16; x++)
                for (int y = 0; y < 16; y++)
                    for (int z = 0; z < 16; z++) {
                        if (!sections[s].getBlockState(x, y, z).isAir()) continue;
                        BlockPos pos = new BlockPos(cx * 16 + x, baseY + y, cz * 16 + z);
                        // Räume: unter Y=-10, jede zweite Position reicht
                        if (pos.getY() < -10 && x % 2 == 0 && z % 2 == 0 && runs.size() < 40 && room(mc, pos)) {
                            AABB found = new AABB(pos).expandTowards(4, 2, 4);
                            if (runs.stream().noneMatch(found::intersects)) runs.add(found);
                        }
                        for (Direction dir : new Direction[]{Direction.EAST, Direction.SOUTH}) {
                            // nur am Anfang eines Gangs loszählen
                            if (!cell(mc, pos, dir) || cell(mc, pos.relative(dir.getOpposite()), dir)) continue;
                            int length = 1;
                            while (length < 64 && cell(mc, pos.relative(dir, length), dir)) length++;
                            if (length >= MIN_LENGTH && runs.size() < 20)
                                runs.add(new AABB(pos).expandTowards(
                                        dir.getStepX() * (length - 1), 1, dir.getStepZ() * (length - 1)));
                        }
                    }
        }
        FOUND.put(((long) cx << 32) | (cz & 0xFFFFFFFFL), runs);
    }

    /** 5x5 ebener Boden und darüber 3 Blöcke Luft: sieht gegraben aus */
    private static boolean room(Minecraft mc, BlockPos start) {
        for (int x = 0; x < 5; x++)
            for (int z = 0; z < 5; z++) {
                BlockPos p = start.offset(x, 0, z);
                BlockState floor = mc.level.getBlockState(p.below());
                if (floor.isAir() || !floor.getFluidState().isEmpty()) return false;
                for (int y = 0; y < 3; y++)
                    if (!air(mc, p.above(y))) return false;
            }
        return true;
    }

    private static boolean air(Minecraft mc, BlockPos p) {
        return mc.level.getBlockState(p).isAir();
    }

    private static boolean cell(Minecraft mc, BlockPos p, Direction dir) {
        Direction side = dir.getClockWise();
        return air(mc, p) && air(mc, p.above()) && !air(mc, p.below()) && !air(mc, p.above(2))
                && !air(mc, p.relative(side)) && !air(mc, p.relative(side.getOpposite()))
                && !air(mc, p.above().relative(side)) && !air(mc, p.above().relative(side.getOpposite()));
    }
}
