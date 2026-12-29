package com.bevanilla.mixin;

import com.bevanilla.BeVanillaConfig;
import com.bevanilla.gui.StoragePreview;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin {
	@Shadow
	@Final
	private Slot slot;

	@Shadow
	@Final
	protected Minecraft minecraft;

	@Inject(
		method = "extractTooltipForNextRenderPass",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/components/inventory/SlotWidget;updateTooltip()V"
		),
		cancellable = true
	)
	private void bevanilla$captureStoragePreview(GuiGraphicsExtractor graphics, CallbackInfo info) {
		if (!BeVanillaConfig.get().storagePreview || !this.slot.hasItem()) {
			return;
		}

		AbstractWidget self = (AbstractWidget) (Object) this;
		int mx = self.isHovered() ? graphics.mouseX() : self.getX() + self.getWidth();
		int my = self.isHovered() ? graphics.mouseY() : self.getY();
		if (StoragePreview.tryCapture(this.minecraft, this.slot.getItem(), mx, my)) {
			info.cancel();
		}
	}
}
