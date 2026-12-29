package com.bevanilla.mixin;

import com.bevanilla.BeVanillaConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "com.mojang.realmsclient.RealmsMainScreen$NotificationMessageEntry")
public class RealmsNotificationMessageEntryMixin {
	@WrapOperation(
		method = "<init>",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/components/Button;setOverrideRenderHighlightedSprite(Ljava/util/function/Supplier;)V"
		)
	)
	private void bevanilla$restoreLegacyHighlightOverride(Button button, Supplier<Boolean> supplier, Operation<Void> original) {
		GuiEventListener self = (GuiEventListener) (Object) this;
		original.call(button, (Supplier<Boolean>) () -> !BeVanillaConfig.get().uiNavigation ? self.isFocused() : supplier.get());
	}
}
