package de.txtprofiles;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;

public class TxtProfilesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof PauseScreen pause && pause.showsPauseMenu()) {
                Screens.getButtons(screen).add(Button.builder(Component.literal("TXT Profiles"),
                        b -> client.setScreen(new ProfilesScreen(screen)))
                    .bounds(width / 2 - 60, 8, 120, 20).build());
            }
        });
    }
}
