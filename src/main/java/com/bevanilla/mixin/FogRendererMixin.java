package com.bevanilla.mixin;

import com.bevanilla.BeVanillaConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.fog.environment.AtmosphericFogEnvironment;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.client.renderer.fog.environment.LavaFogEnvironment;
import net.minecraft.client.renderer.fog.environment.WaterFogEnvironment;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FogRenderer.class)
public class FogRendererMixin {
	private static final float NO_FOG_DISTANCE = 1.0E7F;

	// The distances are cleared before setupFog returns so that every RETURN callback sees the
	// final values; Sodium captures FogData at RETURN for its own shaders.
	@WrapOperation(
		method = "setupFog",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/fog/environment/FogEnvironment;setupFog(Lnet/minecraft/client/renderer/fog/FogData;Lnet/minecraft/client/Camera;Lnet/minecraft/client/multiplayer/ClientLevel;FLnet/minecraft/client/DeltaTracker;)V"
		)
	)
	private void bevanilla$removeFog(
		FogEnvironment environment,
		FogData fogData,
		Camera camera,
		ClientLevel level,
		float renderDistance,
		DeltaTracker deltaTracker,
		Operation<Void> original
	) {
		original.call(environment, fogData, camera, level, renderDistance, deltaTracker);

		// OFF removes the fog, ON restores the vanilla one.
		if (BeVanillaConfig.get().fog) {
			return;
		}

		boolean lava = environment instanceof LavaFogEnvironment;
		boolean clear = lava
			|| environment instanceof WaterFogEnvironment
			|| (environment instanceof AtmosphericFogEnvironment
				&& (level.dimension() == Level.NETHER || level.dimension() == Level.END));
		if (!clear) {
			return;
		}

		// Only the environmental fog is cleared: the render-distance (terrain) fog stays vanilla in
		// every dimension.
		fogData.environmentalStart = NO_FOG_DISTANCE;
		fogData.environmentalEnd = NO_FOG_DISTANCE;
		if (!lava) {
			fogData.skyEnd = NO_FOG_DISTANCE;
			fogData.cloudEnd = NO_FOG_DISTANCE;
		}
	}
}
