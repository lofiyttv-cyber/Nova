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
            new Module("Player Finder", () -> Nova.playerFinder, () -> Nova.playerFinder = !Nova.playerFinder))),
        new Panel("Visuals", 280, List.of(
            skin("Ninja", "ninja"), skin("Neon", "neon"), skin("Frost", "frost"),
            new Module("Himmel wechseln", () -> Visuals.sky >= 0,
                () -> Visuals.sky = Visuals.sky + 1 >= Visuals.SKIES.length ? -1 : Visuals.sky + 1),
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
        for (Panel p : panels) {
            g.fill(p.x, TOP, p.x + W, TOP + H, 0xFF8A2BE2);
            g.text(font, p.title, p.x + 6, TOP + 5, 0xFFFFFFFF);
            int y = TOP + H;
            for (Module m : p.modules) {
                boolean hover = mouseX >= p.x && mouseX < p.x + W && mouseY >= y && mouseY < y + H;
                g.fill(p.x, y, p.x + W, y + H, hover ? 0xE0404050 : 0xD0202028);
                if (m.on.getAsBoolean()) g.fill(p.x, y, p.x + 2, y + H, 0xFF8A2BE2);
                g.text(font, m.name, p.x + 6, y + 5, m.on.getAsBoolean() ? 0xFFFFFFFF : 0xFF909090);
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
