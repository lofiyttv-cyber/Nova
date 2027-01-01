package de.nova;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** Chunks, in denen dein Client in der letzten Stunde Spieler gesehen hat */
public final class Activity {
    public record Visit(int x, int z, String name, long time) {}
    public static final Map<Long, Visit> VISITS = new HashMap<>();

    public static void tick(Minecraft mc) {
        long now = System.currentTimeMillis();
        for (Player p : mc.level.players()) {
            if (p == mc.player) continue;
            int x = p.getBlockX() >> 4, z = p.getBlockZ() >> 4;
            VISITS.put(((long) x << 32) | (z & 0xFFFFFFFFL), new Visit(x, z, p.getName().getString(), now));
        }
        VISITS.values().removeIf(v -> now - v.time() > 3_600_000);
    }
}
