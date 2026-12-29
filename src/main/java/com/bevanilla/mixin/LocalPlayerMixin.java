package com.bevanilla.mixin;

import com.bevanilla.SprintOptionsAccess;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
	@Shadow
	@Final
	protected Minecraft minecraft;

	/**
	 * Only the start-sprint key check is replaced, so vanilla still stops sprinting while
	 * sneaking, using items or colliding with a wall.
	 */
	@WrapOperation(
		method = "aiStep",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Input;sprint()Z")
	)
	private boolean bevanilla$permanentSprint(Input input, Operation<Boolean> original) {
		return original.call(input) || ((SprintOptionsAccess) this.minecraft.options).bevanilla$isPermanentSprint();
	}
}
