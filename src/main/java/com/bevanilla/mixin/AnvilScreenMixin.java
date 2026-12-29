package com.bevanilla.mixin;

import com.bevanilla.BeVanillaConfig;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilScreen.class)
public abstract class AnvilScreenMixin extends Screen {
	@Shadow
	private EditBox name;

	protected AnvilScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "subInit", at = @At("TAIL"))
	private void bevanilla$lockAndFocusAnvilNameBox(CallbackInfo info) {
		if (!BeVanillaConfig.get().uiNavigation) {
			this.name.setCanLoseFocus(false);
			this.setFocused(this.name);
		}
	}
}
