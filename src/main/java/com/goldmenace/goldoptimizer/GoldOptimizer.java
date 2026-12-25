package com.goldmenace.goldoptimizer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

public class GoldOptimizer implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(KitLoader::tick);
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof InventoryScreen)) return;
            int y = height / 2 - 76;
            Screens.getButtons(screen).add(Button.builder(Component.literal("Save Kit"),
                    b -> client.setScreen(new SaveKitScreen(screen))).bounds(4, y, 64, 20).build());
            for (int i = 0; i < Config.KITS; i++) {
                Config.Kit kit = Config.INSTANCE.kits[i];
                Button load = Button.builder(Component.literal(kit == null ? "-" : kit.name),
                        b -> KitLoader.start(kit)).bounds(4, y + 22 * (i + 1), 64, 20).build();
                load.active = kit != null;
                Screens.getButtons(screen).add(load);
            }
        });
    }
}
