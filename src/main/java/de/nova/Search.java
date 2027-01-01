package de.nova;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;

/** Suchfeld mit Vorschlägen für Block-, Mob- und Item-ESP */
public class Search extends Screen {
    public static final Set<String> MOBS = new HashSet<>(), ITEMS = new HashSet<>();

    private final Registry<?> registry;
    private final Set<String> selected;
    private final List<Button> results = new ArrayList<>();

    private Search(String title, Registry<?> registry, Set<String> selected) {
        super(Component.literal(title));
        this.registry = registry;
        this.selected = selected;
    }

    public static Search blocks() { return new Search("Block-ESP", BuiltInRegistries.BLOCK, BlockEsp.SELECTED); }
    public static Search mobs() { return new Search("Mob-ESP", BuiltInRegistries.ENTITY_TYPE, MOBS); }
    public static Search items() { return new Search("Item-ESP", BuiltInRegistries.ITEM, ITEMS); }

    @Override
    protected void init() {
        results.clear();
        EditBox box = new EditBox(font, width / 2 - 100, 20, 200, 20, title);
        box.setResponder(this::update);
        addRenderableWidget(box);
        setInitialFocus(box);
        addRenderableWidget(Button.builder(Component.literal("Auswahl leeren"), b -> {
            selected.clear();
            BlockEsp.FOUND.clear();
            update(box.getValue());
        }).bounds(width / 2 - 100, height - 28, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose())
                .bounds(width / 2 + 2, height - 28, 98, 20).build());
        update("");
    }

    private void update(String text) {
        results.forEach(this::removeWidget);
        results.clear();
        String q = text.toLowerCase(java.util.Locale.ROOT).trim().replace(' ', '_');
        int max = Math.max(1, (height - 80) / 22);
        // Ohne Eingabe: nur die Auswahl zeigen
        registry.keySet().stream().map(id -> id.getPath())
                .filter(id -> q.isEmpty() ? selected.contains(id) : id.contains(q))
                .sorted((a, b) -> a.startsWith(q) == b.startsWith(q) ? a.compareTo(b) : a.startsWith(q) ? -1 : 1)
                .limit(max)
                .forEach(id -> {
                    Button button = Button.builder(label(id), b -> {
                        if (!selected.remove(id)) selected.add(id);
                        BlockEsp.FOUND.clear();
                        b.setMessage(label(id));
                    }).bounds(width / 2 - 100, 46 + results.size() * 22, 200, 20).build();
                    results.add(button);
                    addRenderableWidget(button);
                });
    }

    private Component label(String id) {
        return Component.literal((selected.contains(id) ? "[AN] " : "") + id);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
