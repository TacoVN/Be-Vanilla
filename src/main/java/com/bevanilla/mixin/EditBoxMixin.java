package com.bevanilla.mixin;

import com.bevanilla.BeVanillaConfig;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EditBox.class)
public class EditBoxMixin {
	@Inject(method = "isInEditMode", at = @At("HEAD"), cancellable = true)
	private void bevanilla$alwaysAllowEditingWhenFocused(CallbackInfoReturnable<Boolean> cir) {
		if (!BeVanillaConfig.get().uiNavigation) {
			cir.setReturnValue(((EditBox) (Object) this).isFocused());
		}
	}
}
