package com.bevanilla.mixin;

import com.bevanilla.BeVanillaConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.InputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Gui.class)
public class GuiMixin {
	@WrapOperation(
		method = "setScreen",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;isInputCaptured()Z")
	)
	private boolean bevanilla$alwaysClearFocusOnScreenChange(Screen screen, Operation<Boolean> original) {
		return !BeVanillaConfig.get().uiNavigation || original.call(screen);
	}

	@WrapOperation(
		method = "setScreen",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setLastInputType(Lnet/minecraft/client/InputType;)V")
	)
	private void bevanilla$resetInputTypeToNone(Minecraft instance, InputType inputType, Operation<Void> original) {
		original.call(instance, !BeVanillaConfig.get().uiNavigation ? InputType.NONE : inputType);
	}
}
