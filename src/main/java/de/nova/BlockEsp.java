package de.nova;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public final class BlockEsp {
    public static final String[] CHOICES = {"diamond_ore", "ancient_debris", "emerald_ore", "gold_ore",
            "iron_ore", "chest", "ender_chest", "barrel", "shulker_box", "spawner", "hopper", "beacon"};
    public static final Set<String> SELECTED = new HashSet<>();
    public static final Map<Long, List<BlockPos>> FOUND = new HashMap<>();
    private static int cursor;

    public static void toggle(String id) {
        if (!SELECTED.remove(id)) SELECTED.add(id);
        FOUND.clear();
    }

    private static boolean matches(BlockState state) {
        String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if (id.startsWith("deepslate_")) id = id.substring(10);
        if (id.endsWith("shulker_box")) id = "shulker_box";
        return SELECTED.contains(id);
    }

    public static void tick(Minecraft mc) {
        if (SELECTED.isEmpty()) return;
        int r = mc.options.getEffectiveRenderDistance(), size = r * 2 + 1;
        for (int i = 0; i < 4; i++, cursor++) {
            int n = Math.floorMod(cursor, size * size);
            int cx = (mc.player.getBlockX() >> 4) + n % size - r;
            int cz = (mc.player.getBlockZ() >> 4) + n / size - r;
            if (!(mc.level.getChunkSource().getChunk(cx, cz, ChunkStatus.FULL, false) instanceof LevelChunk chunk)) continue;
            List<BlockPos> hits = new ArrayList<>();
            var sections = chunk.getSections();
            for (int s = 0; s < sections.length; s++) {
                if (sections[s].hasOnlyAir() || !sections[s].maybeHas(BlockEsp::matches)) continue;
                int baseY = chunk.getSectionYFromSectionIndex(s) * 16;
                for (int x = 0; x < 16; x++)
                    for (int y = 0; y < 16; y++)
                        for (int z = 0; z < 16; z++)
                            if (hits.size() < 64 && matches(sections[s].getBlockState(x, y, z)))
                                hits.add(new BlockPos(cx * 16 + x, baseY + y, cz * 16 + z));
            }
            FOUND.put(((long) cx << 32) | (cz & 0xFFFFFFFFL), hits);
        }
    }
}
