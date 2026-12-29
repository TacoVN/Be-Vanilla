package com.bevanilla;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public class BeVanillaClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BeVanillaConfig.load();
	}

	public static boolean isLegacyContainerNavigation() {
		return !BeVanillaConfig.get().uiNavigation
			&& Minecraft.getInstance().gui.screen() instanceof AbstractContainerScreen<?>;
	}
}
