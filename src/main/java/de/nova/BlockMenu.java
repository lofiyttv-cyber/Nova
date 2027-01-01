package de.nova;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class BlockMenu extends Screen {
    public BlockMenu() {
        super(Component.literal("ESP-Blöcke"));
    }

    @Override
    protected void init() {
        for (int i = 0; i < BlockEsp.CHOICES.length; i++) {
            String id = BlockEsp.CHOICES[i];
            addRenderableWidget(Button.builder(text(id), b -> {
                BlockEsp.toggle(id);
                b.setMessage(text(id));
            }).bounds(width / 2 - 154 + (i % 2) * 158, 30 + (i / 2) * 22, 150, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose())
                .bounds(width / 2 - 75, 170, 150, 20).build());
    }

    private static Component text(String id) {
        return Component.literal((BlockEsp.SELECTED.contains(id) ? "[AN] " : "[AUS] ") + id);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
