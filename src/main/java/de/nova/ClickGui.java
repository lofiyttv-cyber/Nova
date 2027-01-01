package de.nova;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class ClickGui extends Screen {
    private record Module(String name, BooleanSupplier on, Runnable toggle) {}
    private record Panel(String title, int x, List<Module> modules) {}

    private boolean binding;

    private static final int W = 120, H = 18, TOP = 30;

    private final List<Panel> panels = List.of(
        new Panel("Render", 20, List.of(
            new Module("X-Ray", () -> Nova.xray, Nova::toggleXray),
            new Module("Freecam", () -> Nova.freecam, Nova::toggleFreecam),
            new Module("  Freecam-Taste", () -> binding, () -> binding = true),
            new Module("ESP", () -> Nova.esp, () -> Nova.esp = !Nova.esp),
            new Module("  ESP: Mobs", () -> Nova.espMobs, () -> Nova.espMobs = !Nova.espMobs),
            new Module("  Blöcke suchen", () -> !BlockEsp.SELECTED.isEmpty(), () -> open(Search.blocks())),
            new Module("  Mobs suchen", () -> !Search.MOBS.isEmpty(), () -> open(Search.mobs())),
            new Module("  Items suchen", () -> !Search.ITEMS.isEmpty(), () -> open(Search.items())),
            new Module("  ESP: Items", () -> Nova.espItems, () -> Nova.espItems = !Nova.espItems))),
        new Panel("World", 150, List.of(
            new Module("Sus Chunk Finder", () -> Nova.susFinder, () -> Nova.susFinder = !Nova.susFinder),
            new Module("Player Activity", () -> Nova.activity, () -> Nova.activity = !Nova.activity),
            new Module("Tunnel-Finder", () -> Nova.tunnels, () -> Nova.tunnels = !Nova.tunnels),
            new Module("Player Finder", () -> Nova.playerFinder, () -> Nova.playerFinder = !Nova.playerFinder))),
        new Panel("Visuals", 280, List.of(
            skin("Roboter", "robot"), skin("Steingolem", "golem"), skin("Alien", "alien"),
            skin("Kürbisritter", "pumpkin"), skin("Kristalldrache", "dragon"),
            new Module("Custom Sky...", () -> Visuals.sky >= 0,
                () -> net.minecraft.client.Minecraft.getInstance().gui.setScreen(new SkyMenu())),
            new Module("Slow Mining", () -> Visuals.slowMining, () -> Visuals.slowMining = !Visuals.slowMining),
            new Module("Messer-Flip (V)", () -> Visuals.progress() >= 0, Visuals::flip))));

    private static Module skin(String label, String id) {
        return new Module("Skin: " + label, () -> Visuals.skin.equals(id), () -> Visuals.toggleSkin(id));
    }

    private static void open(Screen screen) {
        net.minecraft.client.Minecraft.getInstance().gui.setScreen(screen);
    }

    public ClickGui() {
        super(Component.literal("Nova Client"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.text(font, "Himmel: " + (Visuals.sky < 0 ? "Normal" : Visuals.SKY_NAMES[Visuals.sky]), 280, 12, 0xFFFFFFFF);
        String key = Nova.freecamKey.getTranslatedKeyMessage().getString();
        g.text(font, binding ? "Taste für Freecam drücken (Esc = Abbrechen)" : "Freecam-Taste: " + key,
                20, 12, 0xFFFFFFFF);
        g.fillGradient(0, 0, width, height, 0x90100820, 0xC0000000);
        g.text(font, "NOVA CLIENT", width - 80, height - 14, 0xFFB98CFF);
        for (Panel p : panels) {
            int bottom = TOP + H + p.modules.size() * H;
            g.fill(p.x - 2, TOP - 2, p.x + W + 2, bottom + 2, 0x60B070FF);
            g.fill(p.x, TOP, p.x + W, bottom, 0xF0141220);
            g.fillGradient(p.x, TOP, p.x + W, TOP + H, 0xFF9B4DFF, 0xFF4A1E9E);
            g.text(font, p.title.toUpperCase(), p.x + 6, TOP + 5, 0xFFFFFFFF);
            int y = TOP + H;
            for (Module m : p.modules) {
                boolean on = m.on.getAsBoolean();
                if (mouseX >= p.x && mouseX < p.x + W && mouseY >= y && mouseY < y + H)
                    g.fill(p.x, y, p.x + W, y + H, 0x30FFFFFF);
                if (on) g.fillGradient(p.x, y, p.x + 3, y + H, 0xFFD0A0FF, 0xFF7A30E0);
                g.text(font, m.name, p.x + 8, y + 5, on ? 0xFFFFFFFF : 0xFF8C88A0);
                g.fill(p.x + W - 9, y + 7, p.x + W - 5, y + 11, on ? 0xFF50FFA0 : 0xFF454055);
                y += H;
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            for (Panel p : panels) {
                int y = TOP + H;
                for (Module m : p.modules) {
                    if (event.x() >= p.x && event.x() < p.x + W && event.y() >= y && event.y() < y + H) {
                        m.toggle.run();
                        return true;
                    }
                    y += H;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (binding) {
            binding = false;
            if (event.key() != InputConstants.KEY_ESCAPE) {
                Nova.freecamKey.setKey(InputConstants.getKey(event));
                net.minecraft.client.KeyMapping.resetMapping();
                minecraft.options.save();
            }
            return true;
        }
        if (event.key() == InputConstants.KEY_RSHIFT) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
