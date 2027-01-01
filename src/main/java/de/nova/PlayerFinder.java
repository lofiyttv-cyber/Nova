package de.nova;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

public final class PlayerFinder {
    public record Seen(String name, AABB box, boolean online) {}
    public static final Map<UUID, Seen> SEEN = new HashMap<>();

    public static void clear() {
        SEEN.clear();
    }

    public static void tick(Minecraft mc) {
        Set<UUID> now = new HashSet<>();
        for (Player p : mc.level.players()) {
            if (p == mc.player) continue;
            UUID id = p.getUUID();
            String name = p.getName().getString();
            Seen old = SEEN.put(id, new Seen(name, p.getBoundingBox(), true));
            if (old == null || !old.online()) {
                Nova.message("Spieler gesehen: " + name + " bei " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ());
            }
            now.add(id);
        }
        // Wer verschwindet, bleibt als "zuletzt gesehen" markiert
        SEEN.replaceAll((id, s) -> now.contains(id) ? s : new Seen(s.name(), s.box(), false));
    }
}
