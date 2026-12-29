package com.bevanilla.mixin;

import com.bevanilla.BeVanillaConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RecipeBookComponent.class)
public abstract class RecipeBookComponentMixin extends AbstractContainerWidget {
	@Shadow
	private EditBox searchBox;

	protected RecipeBookComponentMixin(int x, int y, int width, int height, Component message) {
		super(x, y, width, height, message);
	}

	@Inject(method = "nextFocusPath", at = @At("HEAD"), cancellable = true)
	private void bevanilla$disableRecipeBookFocus(FocusNavigationEvent event, CallbackInfoReturnable<ComponentPath> cir) {
		if (!BeVanillaConfig.get().uiNavigation) {
			cir.setReturnValue(null);
		}
	}

	@Inject(method = "mouseClicked", at = @At("RETURN"))
	private void bevanilla$clearRecipeBookButtonFocus(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
		if (!BeVanillaConfig.get().uiNavigation && this.getFocused() != this.searchBox) {
			this.setFocused(null);
		}
	}

	@Inject(method = "focusOverlay", at = @At("HEAD"), cancellable = true)
	private void bevanilla$disableOverlayAutoFocus(CallbackInfo info) {
		if (!BeVanillaConfig.get().uiNavigation) {
			info.cancel();
		}
	}

	@WrapOperation(
		method = "closeOverlay",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screens/recipebook/OverlayRecipeComponent;getOpener()Lnet/minecraft/client/gui/screens/recipebook/RecipeButton;"
		)
	)
	private RecipeButton bevanilla$skipOverlayCloseRefocus(OverlayRecipeComponent overlay, Operation<RecipeButton> original) {
		return BeVanillaConfig.get().uiNavigation ? original.call(overlay) : null;
	}
}
