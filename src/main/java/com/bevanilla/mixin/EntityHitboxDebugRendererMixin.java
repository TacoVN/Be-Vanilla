package com.bevanilla.mixin;

import com.bevanilla.BeVanillaConfig;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityHitboxDebugRenderer.class)
public class EntityHitboxDebugRendererMixin {
	@WrapWithCondition(
		method = "showHitboxes",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/gizmos/Gizmos;point(Lnet/minecraft/world/phys/Vec3;IF)Lnet/minecraft/gizmos/GizmoProperties;"
		)
	)
	private boolean bevanilla$hideCenterPoint(Vec3 pos, int color, float size) {
		return !BeVanillaConfig.get().cleanHitboxes;
	}

	@WrapWithCondition(
		method = "showHitboxes",
		at = {
			@At(
				value = "INVOKE",
				target = "Lnet/minecraft/gizmos/Gizmos;cuboid(Lnet/minecraft/world/phys/AABB;Lnet/minecraft/gizmos/GizmoStyle;)Lnet/minecraft/gizmos/GizmoProperties;",
				ordinal = 1
			),
			@At(
				value = "INVOKE",
				target = "Lnet/minecraft/gizmos/Gizmos;cuboid(Lnet/minecraft/world/phys/AABB;Lnet/minecraft/gizmos/GizmoStyle;)Lnet/minecraft/gizmos/GizmoProperties;",
				ordinal = 2
			)
		}
	)
	private boolean bevanilla$hideExtraBoxes(AABB aabb, GizmoStyle style) {
		return !BeVanillaConfig.get().cleanHitboxes;
	}

	@WrapWithCondition(
		method = "showHitboxes",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/gizmos/Gizmos;arrow(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;I)Lnet/minecraft/gizmos/GizmoProperties;"
		)
	)
	private boolean bevanilla$hideArrows(Vec3 start, Vec3 end, int color) {
		return !BeVanillaConfig.get().cleanHitboxes;
	}
}
