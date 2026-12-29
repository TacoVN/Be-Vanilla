package com.bevanilla.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import org.jspecify.annotations.Nullable;

public final class FoodHudOverlay {
	private static final int SATURATION_HIGHLIGHT = 0xFFFFDE21;
	private static final int SATURATION_SHADE = 0xFFC9A600;
	private static final long FLASH_PERIOD_MS = 1200L;

	private static final Identifier FOOD_HALF_HUNGER_SPRITE = Identifier.withDefaultNamespace("hud/food_half_hunger");
	private static final Identifier FOOD_FULL_HUNGER_SPRITE = Identifier.withDefaultNamespace("hud/food_full_hunger");
	private static final Identifier FOOD_HALF_SPRITE = Identifier.withDefaultNamespace("hud/food_half");
	private static final Identifier FOOD_FULL_SPRITE = Identifier.withDefaultNamespace("hud/food_full");

	private static final byte[][] SATURATION_OUTLINE = {
		{0, 0, 4, 3, 0, 0, 0, 0, 0},
		{0, 4, 0, 0, 3, 0, 0, 0, 0},
		{4, 0, 0, 0, 0, 3, 0, 0, 0},
		{4, 0, 0, 0, 0, 0, 2, 0, 0},
		{0, 3, 0, 0, 0, 0, 2, 0, 0},
		{0, 0, 3, 0, 0, 0, 2, 0, 0},
		{0, 0, 0, 2, 2, 2, 0, 1, 1},
		{0, 0, 0, 0, 0, 0, 1, 0, 1},
		{0, 0, 0, 0, 0, 0, 1, 1, 0}
	};

	private static ItemStack lastFoodStack = ItemStack.EMPTY;
	private static long pulseStartMs;

	private FoodHudOverlay() {
	}

	public static void renderFoodOverlays(GuiGraphicsExtractor graphics, Player player, int xRight, int[] iconY) {
		FoodData foodData = player.getFoodData();
		int currentFood = foodData.getFoodLevel();
		float currentSaturation = Math.min(foodData.getSaturationLevel(), currentFood);

		if (currentSaturation > 0.0F) {
			drawSaturationOutline(graphics, 0.0F, currentSaturation, xRight, iconY, 1.0F);
		}

		ItemStack heldFood = findHeldFood(player);
		if (heldFood == null) {
			updatePulseTracking(ItemStack.EMPTY);
			return;
		}

		updatePulseTracking(heldFood);
		float flashAlpha = computeFlashAlpha();
		if (flashAlpha <= 0.01F) {
			return;
		}

		FoodProperties properties = heldFood.get(DataComponents.FOOD);

		int restoredFood = Math.min(20, currentFood + properties.nutrition());
		if (restoredFood > currentFood) {
			boolean hungerEffect = player.hasEffect(MobEffects.HUNGER) || appliesHungerEffect(heldFood);
			Identifier halfSprite = hungerEffect ? FOOD_HALF_HUNGER_SPRITE : FOOD_HALF_SPRITE;
			Identifier fullSprite = hungerEffect ? FOOD_FULL_HUNGER_SPRITE : FOOD_FULL_SPRITE;

			int startSlot = Math.max(0, currentFood / 2);
			int endSlot = Math.min(9, (restoredFood - 1) / 2);
			for (int i = startSlot; i <= endSlot; i++) {
				int xo = xRight - i * 8 - 9;
				int yo = iconY[i];
				Identifier sprite = (i * 2 + 1 == restoredFood) ? halfSprite : fullSprite;
				graphics.blitSprite(GuiPipeline.TEXTURED, sprite, xo, yo, 9, 9, flashAlpha);
			}
		}

		float restoredSaturation = Math.min(currentSaturation + properties.saturation(), restoredFood);
		if (restoredSaturation > currentSaturation) {
			drawSaturationOutline(graphics, currentSaturation, restoredSaturation, xRight, iconY, flashAlpha);
		}
	}

	private static void drawSaturationOutline(
		GuiGraphicsExtractor graphics,
		float existingSaturation,
		float targetSaturation,
		int xRight,
		int[] iconY,
		float alpha
	) {
		int highlight = ARGB.multiplyAlpha(SATURATION_HIGHLIGHT, alpha);
		int shade = ARGB.multiplyAlpha(SATURATION_SHADE, alpha);

		for (int i = 0; i < 10; i++) {
			float targetRemaining = targetSaturation - i * 2.0F;
			if (targetRemaining <= 0.0F) {
				break;
			}

			int targetStage = saturationStage(targetRemaining);
			float existingRemaining = existingSaturation - i * 2.0F;
			int existingStage = existingRemaining > 0.0F ? saturationStage(existingRemaining) : 0;
			if (targetStage <= existingStage) {
				continue;
			}

			int xo = xRight - i * 8 - 9;
			int yo = iconY[i];
			for (int row = 0; row < SATURATION_OUTLINE.length; row++) {
				byte[] line = SATURATION_OUTLINE[row];
				int col = 0;
				while (col < line.length) {
					byte req = line[col];
					if (req <= existingStage || req > targetStage) {
						col++;
						continue;
					}

					int color = (row + col <= 5) ? highlight : shade;
					int start = col++;
					while (col < line.length) {
						byte nextReq = line[col];
						if (nextReq <= existingStage || nextReq > targetStage) {
							break;
						}
						int nextColor = (row + col <= 5) ? highlight : shade;
						if (nextColor != color) {
							break;
						}
						col++;
					}
					graphics.fill(xo + start, yo + row, xo + col, yo + row + 1, color);
				}
			}
		}
	}

	private static int saturationStage(float remaining) {
		if (remaining <= 0.5F) {
			return 1;
		}
		if (remaining <= 1.0F) {
			return 2;
		}
		if (remaining <= 1.5F) {
			return 3;
		}
		return 4;
	}

	private static boolean appliesHungerEffect(ItemStack stack) {
		Consumable consumable = stack.get(DataComponents.CONSUMABLE);
		if (consumable == null) {
			return false;
		}
		for (ConsumeEffect consumeEffect : consumable.onConsumeEffects()) {
			if (consumeEffect instanceof ApplyStatusEffectsConsumeEffect statusEffects && statusEffects.probability() > 0.0F) {
				for (MobEffectInstance effect : statusEffects.effects()) {
					if (effect.is(MobEffects.HUNGER)) {
						return true;
					}
				}
			}
		}
		return false;
	}

	private static @Nullable ItemStack findHeldFood(Player player) {
		ItemStack main = checkFoodStack(player, player.getMainHandItem());
		return main != null ? main : checkFoodStack(player, player.getOffhandItem());
	}

	private static @Nullable ItemStack checkFoodStack(Player player, ItemStack stack) {
		if (stack.isEmpty()) {
			return null;
		}
		FoodProperties food = stack.get(DataComponents.FOOD);
		if (food == null) {
			return null;
		}
		if (!food.canAlwaysEat() && !player.getFoodData().needsFood()) {
			return null;
		}
		if (food.nutrition() <= 0 && food.saturation() <= 0.0F) {
			return null;
		}
		return stack;
	}

	private static void updatePulseTracking(ItemStack stack) {
		if (stack.isEmpty()) {
			if (!lastFoodStack.isEmpty()) {
				lastFoodStack = ItemStack.EMPTY;
				pulseStartMs = 0L;
			}
			return;
		}

		if (!ItemStack.isSameItemSameComponents(lastFoodStack, stack)) {
			lastFoodStack = stack.copy();
			pulseStartMs = Util.getMillis();
		}
	}

	private static float computeFlashAlpha() {
		long elapsed = Math.max(0L, Util.getMillis() - pulseStartMs);
		float phase = (float) (elapsed % FLASH_PERIOD_MS) / (float) FLASH_PERIOD_MS;
		return 0.5F - 0.5F * Mth.cos(phase * Mth.TWO_PI);
	}
}
