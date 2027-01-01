package de.nova;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public final class BlockEsp {
    public static final Set<String> SELECTED = new HashSet<>();
    public static final Map<Long, List<BlockPos>> FOUND = new HashMap<>();
    private static int cursor;

    public static boolean matches(BlockState state) {
        String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if (Nova.xray && (id.endsWith("_ore") || id.equals("ancient_debris"))) return true;
        return SELECTED.contains(id) || SELECTED.contains(id.replaceFirst("^deepslate_", ""));
    }

    public static void tick(Minecraft mc) {
        if (SELECTED.isEmpty() && !Nova.xray) {
            FOUND.clear();
            return;
        }
        var order = Scan.offsets(mc.options.getEffectiveRenderDistance());
        long end = System.nanoTime() + 3_000_000;
        for (int i = 0; i < order.size() && System.nanoTime() < end; i++, cursor++) {
            int[] o = order.get(Math.floorMod(cursor, order.size()));
            int cx = (mc.player.getBlockX() >> 4) + o[0];
            int cz = (mc.player.getBlockZ() >> 4) + o[1];
            if (!(mc.level.getChunkSource().getChunk(cx, cz, ChunkStatus.FULL, false) instanceof LevelChunk chunk)) continue;
            List<BlockPos> hits = new ArrayList<>();
            var sections = chunk.getSections();
            for (int s = 0; s < sections.length; s++) {
                if (sections[s].hasOnlyAir() || !sections[s].maybeHas(BlockEsp::matches)) continue;
                int baseY = chunk.getSectionYFromSectionIndex(s) * 16;
                for (int x = 0; x < 16; x++)
                    for (int y = 0; y < 16; y++)
                        for (int z = 0; z < 16; z++)
                            if (hits.size() < 128 && matches(sections[s].getBlockState(x, y, z)))
                                hits.add(new BlockPos(cx * 16 + x, baseY + y, cz * 16 + z));
            }
            FOUND.put(((long) cx << 32) | (cz & 0xFFFFFFFFL), hits);
        }
    }
}
