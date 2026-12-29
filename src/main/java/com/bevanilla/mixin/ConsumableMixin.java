package com.bevanilla.mixin;

import com.bevanilla.BeVanillaConfig;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Consumable.class)
public class ConsumableMixin {
	@WrapWithCondition(
		method = "emitParticlesAndSounds",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/entity/LivingEntity;spawnItemParticles(Lnet/minecraft/world/item/ItemStack;I)V"
		)
	)
	private boolean bevanilla$eatingParticles(LivingEntity user, ItemStack itemStack, int count) {
		return BeVanillaConfig.get().eatingParticles;
	}
}
