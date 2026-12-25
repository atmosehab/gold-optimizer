package com.goldmenace.goldoptimizer;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ScaleScreen extends Screen {
    private final Screen parent;
    private final List<Item> shown = new ArrayList<>();
    private final List<Button> minus = new ArrayList<>();
    private final List<Button> plus = new ArrayList<>();
    private int page, rows;
    private String query = "";

    public ScaleScreen(Screen parent) {
        super(Component.literal("Gold Optimizer"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        minus.clear();
        plus.clear();
        rows = Math.max(1, (height - 90) / 22);
        EditBox search = new EditBox(font, width / 2 - 100, 24, 200, 20, Component.literal("Search"));
        search.setValue(query);
        search.setResponder(text -> { query = text; page = 0; filter(); });
        addRenderableWidget(search);
        for (int i = 0; i < rows; i++) {
            int row = i, y = 52 + i * 22;
            minus.add(addRenderableWidget(Button.builder(Component.literal("-"), b -> change(row, -1))
                    .bounds(width / 2 + 70, y, 20, 20).build()));
            plus.add(addRenderableWidget(Button.builder(Component.literal("+"), b -> change(row, 1))
                    .bounds(width / 2 + 120, y, 20, 20).build()));
        }
        int bottom = height - 28;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> { page--; refresh(); })
                .bounds(width / 2 - 100, bottom, 40, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(width / 2 - 50, bottom, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> { page++; refresh(); })
                .bounds(width / 2 + 60, bottom, 40, 20).build());
        filter();
    }

    private void filter() {
        shown.clear();
        String q = query.toLowerCase();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) continue;
            String id = BuiltInRegistries.ITEM.getKey(item).toString();
            String label = new ItemStack(item).getHoverName().getString().toLowerCase();
            if (id.contains(q) || label.contains(q)) shown.add(item);
        }
        refresh();
    }

    private void refresh() {
        page = Math.max(0, Math.min(page, (shown.size() - 1) / rows));
        for (int i = 0; i < minus.size(); i++) {
            boolean visible = page * rows + i < shown.size();
            minus.get(i).visible = visible;
            plus.get(i).visible = visible;
        }
    }

    private void change(int row, int delta) {
        int index = page * rows + row;
        if (index >= shown.size()) return;
        Item item = shown.get(index);
        int value = Math.max(1, Math.min(5, Config.scale(item) + delta));
        String id = BuiltInRegistries.ITEM.getKey(item).toString();
        if (value == 1) Config.INSTANCE.scales.remove(id);
        else Config.INSTANCE.scales.put(id, value);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "Gold Optimizer - dropped item size (1-5)", width / 2, 8, 0xFFFFD700);
        for (int i = 0; i < rows && page * rows + i < shown.size(); i++) {
            Item item = shown.get(page * rows + i);
            ItemStack stack = new ItemStack(item);
            int y = 52 + i * 22;
            g.renderItem(stack, width / 2 - 140, y + 2);
            g.drawString(font, stack.getHoverName(), width / 2 - 118, y + 6, 0xFFFFFFFF);
            g.drawCenteredString(font, String.valueOf(Config.scale(item)), width / 2 + 105, y + 6, 0xFFFFD700);
        }
    }

    @Override
    public void onClose() {
        Config.INSTANCE.save();
        minecraft.setScreen(parent);
    }
}
