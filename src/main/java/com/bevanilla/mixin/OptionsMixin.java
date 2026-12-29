package com.bevanilla.mixin;

import com.bevanilla.GammaValueSet;
import com.bevanilla.SprintOptionsAccess;
import com.llamalad7.mixinextras.sugar.Local;
import java.io.PrintWriter;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Widens the vanilla brightness option to 500% and persists the Permanent sprint mode in options.txt.
 */
@Mixin(Options.class)
public abstract class OptionsMixin implements SprintOptionsAccess {
	@Shadow
	@Final
	private OptionInstance<Boolean> toggleSprint;

	@Unique
	private boolean bevanilla$permanentSprint = true;

	@Override
	public boolean bevanilla$isPermanentSprint() {
		return this.bevanilla$permanentSprint;
	}

	@Override
	public void bevanilla$setPermanentSprint(boolean permanent) {
		this.bevanilla$permanentSprint = permanent;
	}

	@ModifyArg(
		method = "<init>",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/OptionInstance;<init>(Ljava/lang/String;Lnet/minecraft/client/OptionInstance$TooltipSupplier;Lnet/minecraft/client/OptionInstance$CaptionBasedToString;Lnet/minecraft/client/OptionInstance$ValueSet;Ljava/lang/Object;Lnet/minecraft/client/OptionInstance$ValueUpdateListener;)V",
			ordinal = 0
		),
		slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=options.gamma")),
		index = 3
	)
	private OptionInstance.ValueSet<?> bevanilla$widenGamma(OptionInstance.ValueSet<?> original) {
		return GammaValueSet.INSTANCE;
	}

	@Inject(
		method = "load",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/KeyMapping;resetMapping()V"
		)
	)
	private void bevanilla$loadPermanentSprint(CallbackInfo info, @Local(ordinal = 1) CompoundTag options) {
		this.bevanilla$permanentSprint = options.getString("permanentSprint").map("true"::equals).orElse(true);
		if (this.bevanilla$permanentSprint) {
			this.toggleSprint.set(false);
		}
	}

	@Inject(
		method = "save",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/Options;getFullscreenVideoModeString()Ljava/lang/String;"
		)
	)
	private void bevanilla$savePermanentSprint(CallbackInfo info, @Local PrintWriter writer) {
		writer.println("permanentSprint:" + this.bevanilla$permanentSprint);
	}
}
