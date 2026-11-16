package com.lum.extractionlooter.client;

import com.lum.extractionlooter.ModMenuTypes;
import com.lum.extractionlooter.rendering.screens.inventory.LootableScreen;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;

public class ExtractionLooterClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.
		MenuScreens.register(ModMenuTypes.LOOTABLE_MENU, LootableScreen::new);
	}
}