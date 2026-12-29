package com.bevanilla.mixin;

import com.bevanilla.BeVanillaConfig;
import com.bevanilla.gui.FoodHudOverlay;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.platform.Window;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public class HudMixin {
	private static final Identifier PUMPKIN_OVERLAY = Identifier.withDefaultNamespace("textures/misc/pumpkinblur.png");
	private static final String WITHERED_HEART_PREFIX = "hud/heart/withered_";
	private static final int[] FOOD_ICON_Y = new int[10];

	@Shadow
	@Final
	private Minecraft minecraft;

	@Unique
	private int bevanilla$foodIconIndex;
	@Unique
	private boolean bevanilla$trackingFood;

	private static final byte EDGE = 1;
	private static final byte BODY = 2;
	private static final byte SHINE = 3;
	private static final byte EYE_DIM = 4;
	private static final byte EYE_BRIGHT = 5;

	private static final byte[][] WITHER_HEART = {
		{0, 0, 0, 0, 0, 0, 0, 0, 0},
		{0, 0, BODY, BODY, 0, BODY, BODY, 0, 0},
		{0, BODY, SHINE, BODY, BODY, BODY, BODY, BODY, 0},
		{0, BODY, BODY, BODY, BODY, BODY, BODY, BODY, 0},
		{0, EDGE, BODY, BODY, BODY, BODY, BODY, EDGE, 0},
		{0, 0, EDGE, BODY, BODY, BODY, EDGE, 0, 0},
		{0, 0, 0, EDGE, BODY, EDGE, 0, 0, 0},
		{0, 0, 0, 0, EDGE, 0, 0, 0, 0},
		{0, 0, 0, 0, 0, 0, 0, 0, 0}
	};

	private static final byte[][] WITHER_HARDCORE_HEART = {
		{0, 0, 0, 0, 0, 0, 0, 0, 0},
		{0, 0, BODY, BODY, 0, BODY, BODY, 0, 0},
		{0, BODY, SHINE, BODY, BODY, BODY, EYE_DIM, BODY, 0},
		{0, BODY, EYE_DIM, EYE_BRIGHT, BODY, EYE_BRIGHT, EYE_DIM, BODY, 0},
		{0, EDGE, BODY, EYE_DIM, BODY, EYE_DIM, BODY, EDGE, 0},
		{0, 0, EDGE, BODY, BODY, BODY, EDGE, 0, 0},
		{0, 0, 0, EDGE, BODY, EDGE, 0, 0, 0},
		{0, 0, 0, 0, EDGE, 0, 0, 0, 0},
		{0, 0, 0, 0, 0, 0, 0, 0, 0}
	};

	@WrapOperation(
		method = "extractHeart",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
		)
	)
	private void bevanilla$witherHearts(
		GuiGraphicsExtractor graphics,
		GuiPipeline pipeline,
		Identifier sprite,
		int x,
		int y,
		int width,
		int height,
		Operation<Void> original,
		@Local(argsOnly = true, ordinal = 0) boolean hardcore,
		@Local(argsOnly = true, ordinal = 1) boolean blinking,
		@Local(argsOnly = true, ordinal = 2) boolean half
	) {
		if (BeVanillaConfig.get().witherHeartsFix && sprite.getPath().startsWith(WITHERED_HEART_PREFIX)) {
			byte[][] mask = hardcore ? WITHER_HARDCORE_HEART : WITHER_HEART;
			int maxColumn = half ? 5 : 9;
			// Body is #736156; the edge, highlight and hardcore eyes are derived from it so the pixel art keeps its shading.
			int edge = blinking ? 0xFF68584E : 0xFF554840;
			int body = blinking ? 0xFF8C7669 : 0xFF736156;
			int shine = blinking ? 0xFFBB9D8B : 0xFF998172;
			int eyeDim = blinking ? 0xFFB9AAA0 : 0xFFCCC1BA;
			int eyeBright = blinking ? 0xFFD9CFC8 : 0xFFE8E0DA;

			for (int row = 0; row < mask.length; row++) {
				byte[] line = mask[row];
				int column = 0;

				while (column < maxColumn) {
					byte value = line[column];

					if (value == 0) {
						column++;
						continue;
					}

					int start = column;

					while (column < maxColumn && line[column] == value) {
						column++;
					}

					int color = switch (value) {
						case EDGE -> edge;
						case BODY -> body;
						case SHINE -> shine;
						case EYE_DIM -> eyeDim;
						default -> eyeBright;
					};
					graphics.fill(x + start, y + row, x + column, y + row + 1, color);
				}
			}
			return;
		}

		original.call(graphics, pipeline, sprite, x, y, width, height);
	}

	@WrapOperation(
		method = "extractCrosshair",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
			ordinal = 0
		)
	)
	private void bevanilla$centerCrosshair(
		GuiGraphicsExtractor graphics,
		GuiPipeline pipeline,
		Identifier sprite,
		int x,
		int y,
		int width,
		int height,
		Operation<Void> original
	) {
		if (!BeVanillaConfig.get().crosshairFix) {
			original.call(graphics, pipeline, sprite, x, y, width, height);
			return;
		}

		Window window = this.minecraft.getWindow();
		float scale = window.getGuiScale();
		float centeredX = Math.round((window.getWidth() - width * scale) / 2.0F) / scale;
		float centeredY = Math.round((window.getHeight() - height * scale) / 2.0F) / scale;

		if (Math.abs(centeredX - x) < 1.0e-4F && Math.abs(centeredY - y) < 1.0e-4F) {
			original.call(graphics, pipeline, sprite, x, y, width, height);
			return;
		}

		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(centeredX - x, centeredY - y);
		original.call(graphics, pipeline, sprite, x, y, width, height);
		pose.popMatrix();
	}

	@WrapMethod(method = "extractTextureOverlay")
	private void bevanilla$pumpkinOpacity(
		GuiGraphicsExtractor graphics, Identifier texture, float alpha, Operation<Void> original
	) {
		if (PUMPKIN_OVERLAY.equals(texture)) {
			BeVanillaConfig config = BeVanillaConfig.get();
			if (config.pumpkinOpacity == 0) {
				return;
			}
			if (config.pumpkinOpacity != 100) {
				alpha *= config.pumpkinAlpha();
			}
		}

		original.call(graphics, texture, alpha);
	}

	@Inject(method = "extractFood", at = @At("HEAD"))
	private void bevanilla$beginExtractFood(GuiGraphicsExtractor graphics, Player player, int yLineBase, int xRight, CallbackInfo info) {
		if (!BeVanillaConfig.get().foodInfo) {
			this.bevanilla$trackingFood = false;
			return;
		}

		this.bevanilla$foodIconIndex = 0;
		Arrays.fill(FOOD_ICON_Y, yLineBase);
		this.bevanilla$trackingFood = true;
	}

	@WrapOperation(
		method = "extractFood",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
			ordinal = 0
		)
	)
	private void bevanilla$recordFoodIconY(
		GuiGraphicsExtractor graphics,
		GuiPipeline pipeline,
		Identifier sprite,
		int x,
		int y,
		int width,
		int height,
		Operation<Void> original
	) {
		if (this.bevanilla$trackingFood && this.bevanilla$foodIconIndex < FOOD_ICON_Y.length) {
			FOOD_ICON_Y[this.bevanilla$foodIconIndex++] = y;
		}
		original.call(graphics, pipeline, sprite, x, y, width, height);
	}

	@Inject(method = "extractFood", at = @At("TAIL"))
	private void bevanilla$extractFoodInfo(GuiGraphicsExtractor graphics, Player player, int yLineBase, int xRight, CallbackInfo info) {
		if (!this.bevanilla$trackingFood) {
			return;
		}

		this.bevanilla$trackingFood = false;
		FoodHudOverlay.renderFoodOverlays(graphics, player, xRight, FOOD_ICON_Y);
	}
}
