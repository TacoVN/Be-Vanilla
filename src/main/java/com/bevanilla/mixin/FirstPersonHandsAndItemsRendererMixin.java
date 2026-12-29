package com.bevanilla.mixin;

import com.bevanilla.BeVanillaConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwingAnimationType;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class FirstPersonHandsAndItemsRendererMixin {
	/**
	 * Vanilla throws the held item far in front of the camera during a Riptide spin attack, which hides
	 * the whole view behind the item model. Treating the spin flag as false in the first-person item pass
	 * keeps every item in its normal position while third-person keeps the vanilla spin.
	 */
	@WrapOperation(
		method = "submitArmWithItem",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;isAutoSpinAttack:Z",
			opcode = Opcodes.GETFIELD
		)
	)
	private boolean bevanilla$hideSpinAttack(AvatarRenderState avatar, Operation<Boolean> original) {
		return !BeVanillaConfig.get().riptideFix && original.call(avatar);
	}

	@WrapOperation(
		method = "submitArmWithItem",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V",
			ordinal = 1
		)
	)
	private void bevanilla$applyHeldItemSettings(
		ItemStackRenderState state,
		PoseStack poseStack,
		SubmitNodeCollector collector,
		int lightCoords,
		int overlayCoords,
		int outlineColor,
		Operation<Void> original,
		@Local(argsOnly = true) ItemStack itemStack
	) {
		BeVanillaConfig config = BeVanillaConfig.get();

		if (itemStack.is(Items.SHIELD)) {
			if (config.shieldHeight != 100) {
				poseStack.translate(0.0F, config.shieldHeightOffset(), 0.0F);
			}
		} else if (itemStack.is(Items.TOTEM_OF_UNDYING)) {
			if (config.totemScale == 0) {
				return;
			}
			if (config.totemScale != 100) {
				float scale = config.totemScaleFactor();
				poseStack.scale(scale, scale, scale);
			}
		}

		original.call(state, poseStack, collector, lightCoords, overlayCoords, outlineColor);
	}

	@ModifyVariable(method = "submitArmWithItem", at = @At("HEAD"), argsOnly = true, ordinal = 2)
	private float bevanilla$clearStabSwingOnNonSpear(
		float attack,
		@Local(argsOnly = true) PlayerRenderState playerState,
		@Local(argsOnly = true) ItemStack itemStack
	) {
		AvatarRenderState avatar = playerState.avatarRenderState;
		if (BeVanillaConfig.get().jabAnimationFix
			&& avatar != null
			&& avatar.currentSwing != null
			&& avatar.currentSwing.animation().type() == SwingAnimationType.STAB
			&& itemStack.getAttackAnimation().type() != SwingAnimationType.STAB) {
			return 0.0F;
		}
		return attack;
	}
}
