package com.goldmenace.goldoptimizer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class SaveKitScreen extends Screen {
    private final Screen parent;
    private EditBox name;

    public SaveKitScreen(Screen parent) {
        super(Component.literal("Save Kit"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        name = new EditBox(font, width / 2 - 100, 40, 200, 20, Component.literal("Kit name"));
        name.setMaxLength(24);
        addRenderableWidget(name);
        setInitialFocus(name);
        for (int i = 0; i < Config.KITS; i++) {
            int slot = i;
            Config.Kit old = Config.INSTANCE.kits[i];
            String label = "Slot " + (i + 1) + ": " + (old == null ? "empty" : old.name);
            addRenderableWidget(Button.builder(Component.literal(label), b -> store(slot))
                    .bounds(width / 2 - 100, 68 + i * 22, 200, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> onClose())
                .bounds(width / 2 - 50, 206, 100, 20).build());
    }

    private void store(int index) {
        Config.Kit kit = new Config.Kit();
        String text = name.getValue().trim();
        kit.name = text.isEmpty() ? "Kit " + (index + 1) : text;
        for (int s = KitLoader.FIRST; s <= KitLoader.LAST; s++) {
            ItemStack stack = minecraft.player.inventoryMenu.getSlot(s).getItem();
            if (!stack.isEmpty()) kit.slots.put(s, KitLoader.key(stack));
        }
        Config.INSTANCE.kits[index] = kit;
        Config.INSTANCE.save();
        onClose();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "Type a name, then pick a slot", width / 2, 22, 0xFFFFD700);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
