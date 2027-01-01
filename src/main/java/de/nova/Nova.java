package de.nova;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class Nova implements ClientModInitializer {
    public static volatile boolean xray, freecam;
    public static KeyMapping freecamKey;
    public static boolean activity, tunnels;
    public static boolean esp, espMobs = true, espItems, susFinder, playerFinder;

    private static ClientLevel lastLevel;
    private static boolean gaveNightVision;

    @Override
    public void onInitializeClient() {
        net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.BEFORE_GIZMOS.register(
                context -> Figures.draw(net.minecraft.client.Minecraft.getInstance()));

        KeyMapping menu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.novaclient.menu", InputConstants.Type.KEYSYM,
                InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC));

        KeyMapping knife = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.novaclient.knife", InputConstants.Type.KEYSYM,
                InputConstants.KEY_V, KeyMapping.Category.MISC));

        freecamKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.novaclient.freecam", InputConstants.Type.KEYSYM,
                InputConstants.KEY_G, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (freecamKey.consumeClick()) toggleFreecam();
            while (knife.consumeClick()) Visuals.flip();
            Visuals.tick();
            while (menu.consumeClick()) {
                if (mc.gui.screen() == null) mc.gui.setScreen(new ClickGui());
            }
            if (mc.level != lastLevel) {
                lastLevel = mc.level;
                freecam = false;
                gaveNightVision = false;
                SusFinder.clear();
                PlayerFinder.clear();
                BlockEsp.FOUND.clear();
                Activity.VISITS.clear();
                Tunnels.FOUND.clear();
            }
            if (mc.level == null || mc.player == null) return;

            nightVision(mc);
            if (freecam) Freecam.tick(mc);
            if (susFinder) SusFinder.tick(mc);
            BlockEsp.tick(mc);
            if (activity) Activity.tick(mc);
            if (tunnels) Tunnels.tick(mc);
            if (playerFinder) PlayerFinder.tick(mc);
        });

        LevelRenderEvents.BEFORE_GIZMOS.register(context -> Render.draw(Minecraft.getInstance()));
    }

    private static void nightVision(Minecraft mc) {
        if (xray) {
            mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, false));
            gaveNightVision = true;
        } else if (gaveNightVision) {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
            gaveNightVision = false;
        }
    }

    public static void toggleXray() {
        xray = !xray;
        reloadChunks();
    }

    public static void toggleFreecam() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (!freecam) Freecam.start(mc);
        freecam = !freecam;
        reloadChunks();
    }

    /** Markiert alle Chunks in Sichtweite zum Neuaufbau. */
    private static void reloadChunks() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        int r = mc.options.getEffectiveRenderDistance() + 1;
        int x = mc.player.getBlockX() >> 4;
        int z = mc.player.getBlockZ() >> 4;
        int minY = mc.level.getMinY() >> 4;
        int maxY = mc.level.getMaxY() >> 4;
        mc.levelExtractor.setSectionRangeDirty(x - r, minY, z - r, x + r, maxY, z + r);
    }

    public static void message(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.sendSystemMessage(Component.literal("[Nova] " + text));
    }
}
