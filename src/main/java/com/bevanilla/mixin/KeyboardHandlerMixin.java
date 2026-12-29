package com.bevanilla.mixin;

import com.bevanilla.BeVanillaConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.InputType;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {
	@WrapOperation(
		method = "keyPress",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;isInputCaptured()Z")
	)
	private boolean bevanilla$bypassInputCapturedCheck(Screen screen, Operation<Boolean> original) {
		return BeVanillaConfig.get().uiNavigation && original.call(screen);
	}

	@WrapOperation(
		method = "keyPress",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/input/KeyEvent;repeat()Z")
	)
	private boolean bevanilla$bypassRepeatCheck(KeyEvent event, Operation<Boolean> original) {
		return BeVanillaConfig.get().uiNavigation && original.call(event);
	}

	@WrapOperation(
		method = "keyPress",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setLastInputType(Lnet/minecraft/client/InputType;)V")
	)
	private void bevanilla$filterKeyboardInputTypeSwitch(Minecraft instance, InputType inputType, Operation<Void> original) {
		if (!BeVanillaConfig.get().uiNavigation
			&& (inputType == InputType.KEYBOARD_SELECTION || instance.gui.screen() instanceof AbstractContainerScreen<?>)) {
			return;
		}
		original.call(instance, inputType);
	}
}
