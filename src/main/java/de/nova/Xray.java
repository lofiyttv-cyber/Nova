package de.nova;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

public final class Xray {
    // Hier kannst du eigene Blöcke ergänzen
    private static final Set<String> EXTRA = Set.of("ancient_debris", "chest", "trapped_chest",
            "ender_chest", "barrel", "spawner", "trial_spawner", "vault", "lava", "end_portal_frame");
    private static final Map<Block, Boolean> CACHE = new ConcurrentHashMap<>();

    public static boolean visible(Block block) {
        return CACHE.computeIfAbsent(block, b -> {
            String id = BuiltInRegistries.BLOCK.getKey(b).getPath();
            return id.endsWith("_ore") || id.endsWith("shulker_box") || EXTRA.contains(id);
        });
    }
}
