package com.bevanilla.mixin;

import com.bevanilla.BeVanillaConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.InputType;
import net.minecraft.client.gui.components.AbstractSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractSelectionList.class)
public class AbstractSelectionListMixin {
	@WrapOperation(
		method = "extractItem",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/InputType;isMouse()Z")
	)
	private boolean bevanilla$suppressUnselectedHoverOutline(InputType inputType, Operation<Boolean> original) {
		return BeVanillaConfig.get().uiNavigation && original.call(inputType);
	}
}
