package com.bevanilla.mixin;

import com.bevanilla.BeVanillaClient;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetTooltipHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WidgetTooltipHolder.class)
public class WidgetTooltipHolderMixin {
	@WrapOperation(
		method = "refreshTooltipForNextRenderPass",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/Tooltip;besideCursor()Z")
	)
	private boolean bevanilla$positionContainerTooltipBesideCursor(Tooltip tooltip, Operation<Boolean> original) {
		return BeVanillaClient.isLegacyContainerNavigation() || original.call(tooltip);
	}
}
