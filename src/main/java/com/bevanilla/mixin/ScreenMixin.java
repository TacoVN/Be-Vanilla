package com.bevanilla.mixin;

import com.bevanilla.gui.StoragePreview;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
	@Shadow
	@Final
	protected Font font;

	@Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("HEAD"))
	private void bevanilla$beginStoragePreview(GuiGraphicsExtractor graphics, CallbackInfo info) {
		if ((Object) this instanceof AbstractContainerScreen<?>) {
			StoragePreview.clear();
		}
	}

	@Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("TAIL"))
	private void bevanilla$renderStoragePreview(GuiGraphicsExtractor graphics, CallbackInfo info) {
		if ((Object) this instanceof AbstractContainerScreen<?>) {
			StoragePreview.render(graphics, this.font);
		}
	}
}
