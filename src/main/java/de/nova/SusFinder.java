package de.nova;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public final class SusFinder {
    public record Hit(int x, int z, int score, String reason) {}
    public static final Map<Long, Hit> HITS = new HashMap<>();

    /** Höher = weniger Fehlalarme (Dörfer, Dungeons usw.) */
    private static final int THRESHOLD = 14;
    private static int cursor;

    public static void clear() {
        HITS.clear();
        cursor = 0;
    }

    public static void tick(Minecraft mc) {
        var order = Scan.offsets(mc.options.getEffectiveRenderDistance());
        int px = mc.player.getBlockX() >> 4, pz = mc.player.getBlockZ() >> 4;
        long end = System.nanoTime() + 2_000_000; // höchstens 2 ms pro Tick
        for (int i = 0; i < order.size() && System.nanoTime() < end; i++, cursor++) {
            int[] o = order.get(Math.floorMod(cursor, order.size()));
            scan(mc, px + o[0], pz + o[1]);
        }
    }

    private static int weight(BlockState state) {
        String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if (id.equals("deepslate")) {
            // Gedrehter Tiefenschiefer wurde fast immer von Spielern platziert
            return state.getValue(BlockStateProperties.AXIS) != Direction.Axis.Y ? 5 : 0;
        }
        if (id.endsWith("shulker_box") || id.equals("beacon")) return 12;
        return switch (id) {
            case "ender_chest", "enchanting_table" -> 8;
            case "respawn_anchor" -> 6;
            case "anvil", "chipped_anvil", "damaged_anvil" -> 5;
            case "hopper", "observer" -> 3;
            case "crafting_table", "furnace", "blast_furnace", "piston", "sticky_piston",
                 "repeater", "comparator", "dispenser", "dropper" -> 2;
            case "chest", "barrel" -> 1;
            default -> 0;
        };
    }

    private static boolean structure(BlockState state) {
        String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return switch (id) {
            case "bell", "trial_spawner", "vault", "reinforced_deepslate", "sculk_shrieker",
                 "end_portal_frame", "purpur_block", "spawner", "cobweb" -> true;
            default -> false;
        };
    }

    private static void scan(Minecraft mc, int cx, int cz) {
        if (!(mc.level.getChunkSource().getChunk(cx, cz, ChunkStatus.FULL, false) instanceof LevelChunk chunk)) return;
        // Chunks mit natürlichen Bauwerken (Dorf, Trial Chamber, Ancient City usw.) überspringen
        for (LevelChunkSection section : chunk.getSections()) {
            if (!section.hasOnlyAir() && section.maybeHas(SusFinder::structure)) {
                HITS.remove(((long) cx << 32) | (cz & 0xFFFFFFFFL));
                return;
            }
        }
        Map<String, Integer> counts = new HashMap<>();
        int score = 0;
        for (LevelChunkSection section : chunk.getSections()) {
            // Schneller Vorab-Check über die Palette
            if (section.hasOnlyAir() || !section.maybeHas(s -> weight(s) > 0)) continue;
            for (int x = 0; x < 16; x++)
                for (int y = 0; y < 16; y++)
                    for (int z = 0; z < 16; z++) {
                        BlockState state = section.getBlockState(x, y, z);
                        int w = weight(state);
                        if (w == 0) continue;
                        String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
                        // pro Blocktyp höchstens 6 zählen
                        if (counts.merge(id, 1, Integer::sum) <= 6) score += w;
                    }
        }
        long key = ((long) cx << 32) | (cz & 0xFFFFFFFFL);
        if (score < THRESHOLD) {
            HITS.remove(key);
            return;
        }
        String reason = counts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(3)
                .map(e -> e.getValue() + "x " + e.getKey())
                .reduce((a, b) -> a + ", " + b).orElse("");
        if (HITS.put(key, new Hit(cx, cz, score, reason)) == null) {
            Nova.message("Sus Chunk bei X " + (cx * 16 + 8) + " Z " + (cz * 16 + 8) + " (" + reason + ")");
        }
    }
}
