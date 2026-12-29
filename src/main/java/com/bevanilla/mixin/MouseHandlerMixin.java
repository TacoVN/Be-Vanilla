package com.bevanilla.mixin;

import com.bevanilla.BeVanillaConfig;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.InputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
	@WrapOperation(
		method = "onInputTypeChanged",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/InputType;isKeyboard()Z")
	)
	private boolean bevanilla$keepCursorVisible(InputType type, Operation<Boolean> original) {
		return BeVanillaConfig.get().uiNavigation && original.call(type);
	}

	@WrapWithCondition(
		method = {"onMove", "onScroll"},
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/Minecraft;setLastInputType(Lnet/minecraft/client/InputType;)V"
		)
	)
	private boolean bevanilla$ignoreMouseSwitch(Minecraft instance, InputType inputType) {
		return BeVanillaConfig.get().uiNavigation;
	}
}
