package com.bevanilla.mixin;

import com.bevanilla.BeVanillaConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RecipeButton.class)
public class RecipeButtonMixin {
	@Inject(method = "extractHighlight", at = @At("HEAD"), cancellable = true)
	private void bevanilla$hideRecipeButtonSlotHighlight(GuiGraphicsExtractor graphics, Identifier sprite, CallbackInfo info) {
		if (!BeVanillaConfig.get().uiNavigation) {
			info.cancel();
		}
	}
}
