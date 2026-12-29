package com.bevanilla.mixin;

import com.bevanilla.BeVanillaConfig;
import com.bevanilla.gui.StoragePreview;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.InputType;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.inventory.EnchantmentOptionButton;
import net.minecraft.client.gui.components.inventory.IconRadioButton;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.LoomScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.gui.screens.inventory.StonecutterScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin extends Screen {
	protected AbstractContainerScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("HEAD"))
	private void bevanilla$ensureMouseInputType(CallbackInfo info) {
		if (!BeVanillaConfig.get().uiNavigation && !this.minecraft.getLastInputType().isMouse()) {
			this.minecraft.setLastInputType(InputType.MOUSE);
		}
	}

	@Inject(method = "removed", at = @At("HEAD"))
	private void bevanilla$syncOnClose(CallbackInfo info) {
		StoragePreview.onClose(this.minecraft, (AbstractContainerScreen<?>) (Object) this);
	}

	@Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
	private void bevanilla$consumeKeysWhileInputCaptured(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		if (!BeVanillaConfig.get().uiNavigation && this.isInputCaptured() && !event.isEscape()) {
			GuiEventListener focused = this.getFocused();
			if (focused != null) {
				focused.keyPressed(event);
			}
			cir.setReturnValue(true);
		}
	}

	@Inject(
		method = "keyPressed",
		at = @At(value = "FIELD", target = "Lnet/minecraft/client/Options;keyInventory:Lnet/minecraft/client/KeyMapping;"),
		cancellable = true
	)
	private void bevanilla$stopAfterHandledSuperKey(KeyEvent event, CallbackInfoReturnable<Boolean> cir, @Local boolean handled) {
		if (!BeVanillaConfig.get().uiNavigation && handled) {
			cir.setReturnValue(true);
		}
	}

	@WrapOperation(
		method = {"keyPressed", "keyReleased"},
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/input/KeyEvent;isSelection()Z")
	)
	private boolean bevanilla$allowContainerSelectionKey(KeyEvent event, Operation<Boolean> original) {
		return BeVanillaConfig.get().uiNavigation && original.call(event);
	}

	@WrapOperation(
		method = "mouseDragged",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;shouldAddSlotToQuickCraft(Lnet/minecraft/client/gui/components/inventory/SlotWidget;Lnet/minecraft/world/item/ItemStack;Z)Z"
		)
	)
	private boolean bevanilla$allowQuickCraftDuringDoubleClick(
		AbstractContainerScreen<?> instance,
		SlotWidget slotWidget,
		ItemStack carried,
		boolean doubleClick,
		Operation<Boolean> original
	) {
		return original.call(instance, slotWidget, carried, BeVanillaConfig.get().uiNavigation && doubleClick);
	}

	@Inject(
		method = "mouseDragged",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screens/Screen;mouseDragged(Lnet/minecraft/client/input/MouseButtonEvent;DD)Z"
		),
		cancellable = true
	)
	private void bevanilla$blockWidgetDragWhileCarryingOrOverSlot(
		MouseButtonEvent event,
		double dx,
		double dy,
		CallbackInfoReturnable<Boolean> cir,
		@Local SlotWidget slotWidget,
		@Local ItemStack carried
	) {
		if (!BeVanillaConfig.get().uiNavigation && (slotWidget != null || !carried.isEmpty())) {
			cir.setReturnValue(true);
		}
	}

	@Inject(
		method = "mouseClicked",
		at = @At(value = "FIELD", target = "Lnet/minecraft/client/Options;keyPickItem:Lnet/minecraft/client/KeyMapping;"),
		cancellable = true
	)
	private void bevanilla$stopAfterHandledSuperClick(
		MouseButtonEvent event,
		boolean doubleClick,
		CallbackInfoReturnable<Boolean> cir,
		@Local(ordinal = 1) boolean handled
	) {
		if (!BeVanillaConfig.get().uiNavigation && handled) {
			this.bevanilla$clearLegacyNonFocusableWidgets();
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "mouseClicked", at = @At("RETURN"), cancellable = true)
	private void bevanilla$clearLegacyFocusAfterClick(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
		if (!BeVanillaConfig.get().uiNavigation) {
			this.bevanilla$clearLegacyNonFocusableWidgets();
			if (!cir.getReturnValueZ()) {
				cir.setReturnValue(true);
			}
		}
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		if (super.mouseScrolled(x, y, scrollX, scrollY)) {
			return true;
		}
		if (!BeVanillaConfig.get().uiNavigation
			&& ((Object) this instanceof LoomScreen
				|| (Object) this instanceof StonecutterScreen
				|| (Object) this instanceof MerchantScreen)) {
			for (GuiEventListener child : this.children()) {
				if (child instanceof AbstractScrollArea scrollArea && scrollArea.mouseScrolled(x, y, scrollX, scrollY)) {
					return true;
				}
			}
		}
		return false;
	}

	@Unique
	private void bevanilla$clearLegacyNonFocusableWidgets() {
		GuiEventListener current = this.getFocused();
		if (current instanceof TabNavigationBar || current instanceof RecipeBookComponent<?>) {
			this.clearFocus();
			return;
		}

		ComponentPath path = this.getCurrentFocusPath();
		if (path != null && (path.leafComponent() instanceof EnchantmentOptionButton || path.leafComponent() instanceof IconRadioButton)) {
			this.clearFocus();
		}
	}
}
