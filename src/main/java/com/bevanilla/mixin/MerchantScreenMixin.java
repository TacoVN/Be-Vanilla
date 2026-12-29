package com.bevanilla.mixin;

import com.bevanilla.BeVanillaConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MerchantScreen.class)
public class MerchantScreenMixin {
	@Inject(method = "tryRepeatTrade", at = @At("HEAD"), cancellable = true)
	private void bevanilla$disableRepeatTrade(CallbackInfoReturnable<Boolean> cir) {
		if (!BeVanillaConfig.get().uiNavigation) {
			cir.setReturnValue(false);
		}
	}

	@WrapOperation(
		method = "createScrollableLayout",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/components/ScrollableLayout;allowTabNavigationInside(Z)V"
		)
	)
	private void bevanilla$allowTabThroughTrades(ScrollableLayout layout, boolean allow, Operation<Void> original) {
		original.call(layout, !BeVanillaConfig.get().uiNavigation || allow);
	}
}
