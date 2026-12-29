package com.bevanilla.mixin;

import com.bevanilla.BeVanillaConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectRendererMixin {
	@Inject(method = "submitBlockSprite", at = @At("HEAD"), cancellable = true)
	private static void bevanilla$hideSuffocationOverlay(
		Identifier atlasLocation,
		float u0,
		float v0,
		float u1,
		float v1,
		PoseStack poseStack,
		SubmitNodeCollector submitNodeCollector,
		int color,
		CallbackInfo info
	) {
		if (!BeVanillaConfig.get().fog) {
			info.cancel();
		}
	}

	@Inject(method = "submitWater", at = @At("HEAD"), cancellable = true)
	private static void bevanilla$hideUnderwaterOverlay(
		PlayerRenderState.WaterOverlay waterOverlay, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CallbackInfo info
	) {
		if (!BeVanillaConfig.get().fog) {
			info.cancel();
		}
	}

	@Inject(method = "buildFireQuad", at = @At("HEAD"))
	private static void bevanilla$fireHeight(TextureAtlasSprite sprite, VertexConsumer builder, Matrix4f pose, CallbackInfo info) {
		BeVanillaConfig config = BeVanillaConfig.get();
		if (config.fireHeight != 100) {
			pose.translate(0.0F, config.fireHeightOffset(), 0.0F);
		}
	}

	@Inject(method = "renderItemActivationAnimation", at = @At("HEAD"), cancellable = true)
	private void bevanilla$hideTotemPopWhenZero(
		PlayerRenderState playerRenderState,
		PoseStack poseStack,
		float partialTicks,
		SubmitNodeCollector submitNodeCollector,
		CallbackInfo info
	) {
		if (BeVanillaConfig.get().totemPopScale == 0) {
			info.cancel();
		}
	}

	@WrapOperation(
		method = "renderItemActivationAnimation",
		at = @At(
			value = "INVOKE",
			target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"
		)
	)
	private void bevanilla$applyTotemPopScale(
		PoseStack poseStack, float x, float y, float z, Operation<Void> original
	) {
		BeVanillaConfig config = BeVanillaConfig.get();
		if (config.totemPopScale != 100) {
			float scale = config.totemPopScaleFactor();
			x *= scale;
			y *= scale;
			z *= scale;
		}
		original.call(poseStack, x, y, z);
	}
}
