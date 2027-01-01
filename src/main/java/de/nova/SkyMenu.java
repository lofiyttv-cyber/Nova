package de.nova;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class SkyMenu extends Screen {
    public SkyMenu() {
        super(Component.literal("Custom Sky"));
    }

    // 17 Kacheln: -1 = normal
    private int tileX(int i) { return width / 2 - 196 + (i % 6) * 66; }
    private int tileY(int i) { return 32 + (i / 6) * 56; }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0xD0100C1C);
        g.text(font, "CUSTOM SKY (Klick = auswählen, Esc = zurück)", tileX(0), 16, 0xFFFFFFFF);
        for (int i = 0; i <= Visuals.SKIES.length; i++) {
            int s = i - 1, x = tileX(i), y = tileY(i);
            if (Visuals.sky == s) g.fill(x - 2, y - 2, x + 62, y + 42, 0xFFB070FF);
            int[] c = s < 0 ? new int[]{0x78A7FF, 0xC0D8FF, 0} : Visuals.SKIES[s];
            g.fillGradient(x, y, x + 60, y + 40, 0xFF000000 | c[0], 0xFF000000 | c[1]);
            for (int n = 0; n < c[2] / 7; n++)
                g.fill(x + (n * 23) % 59, y + (n * 13) % 26, x + (n * 23) % 59 + 1, y + (n * 13) % 26 + 1, 0xFFFFFFFF);
            g.text(font, s < 0 ? "Normal" : Visuals.SKY_NAMES[s], x, y + 44, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int i = 0; i <= Visuals.SKIES.length; i++) {
            if (event.x() >= tileX(i) && event.x() < tileX(i) + 60 && event.y() >= tileY(i) && event.y() < tileY(i) + 40) {
                Visuals.sky = i - 1;
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
