package com.bevanilla.mixin;

import com.bevanilla.gui.BeVanillaSettingsScreen;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.CreditsAndAttributionScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreditsAndAttributionScreen.class)
public abstract class CreditsAndAttributionScreenMixin extends Screen {
	protected CreditsAndAttributionScreenMixin(Component title) {
		super(title);
	}

	@Inject(
		method = "init",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/layouts/HeaderAndFooterLayout;arrangeElements()V"
		)
	)
	private void bevanilla$addSettingsButton(CallbackInfo info, @Local LinearLayout content) {
		content.addChild(Button.builder(Component.literal("Be Vanilla!"), pressed -> {
			this.minecraft.gui.setScreen(new BeVanillaSettingsScreen(this, this.minecraft.options));
		}).width(210).build());
	}
}
