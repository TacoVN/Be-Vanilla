package com.bevanilla.mixin;

import com.bevanilla.BeVanillaConfig;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractRecipeBookScreen.class)
public class AbstractRecipeBookScreenMixin {
	@WrapOperation(
		method = "keyPressed",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookComponent;closeOverlay()Z"
		)
	)
	private boolean bevanilla$allowEscapeToCloseScreen(RecipeBookComponent<?> component, Operation<Boolean> original) {
		return BeVanillaConfig.get().uiNavigation && original.call(component);
	}

	@WrapOperation(
		method = "keyPressed",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/KeyMapping;matches(Lnet/minecraft/client/input/KeyEvent;)Z"
		)
	)
	private boolean bevanilla$repeatRecipeOnSelection(KeyMapping mapping, KeyEvent event, Operation<Boolean> original) {
		if (!BeVanillaConfig.get().uiNavigation && mapping == Minecraft.getInstance().options.keyRepeatRecipeOrTrade) {
			return event.isSelection();
		}
		return original.call(mapping, event);
	}

	@WrapOperation(
		method = "mouseClicked",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/KeyMapping;matchesMouse(Lnet/minecraft/client/input/MouseButtonEvent;)Z"
		)
	)
	private boolean bevanilla$disableRepeatRecipeMouseKey(KeyMapping mapping, MouseButtonEvent event, Operation<Boolean> original) {
		return BeVanillaConfig.get().uiNavigation && original.call(mapping, event);
	}

	@WrapWithCondition(
		method = "mouseClicked",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screens/inventory/AbstractRecipeBookScreen;setFocused(Lnet/minecraft/client/gui/components/events/GuiEventListener;)V"
		)
	)
	private boolean bevanilla$focusRecipeBookOnlyWhenCapturingInput(AbstractRecipeBookScreen<?> instance, GuiEventListener listener) {
		return BeVanillaConfig.get().uiNavigation || listener.capturesInput();
	}
}
