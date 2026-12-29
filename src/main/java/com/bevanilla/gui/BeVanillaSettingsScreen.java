package com.bevanilla.gui;

import com.bevanilla.BeVanillaConfig;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.InputType;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;

public class BeVanillaSettingsScreen extends OptionsSubScreen {
	private static final Component TITLE = Component.literal("Be Vanilla! Settings");
	private static final OptionInstance.IntRange PERCENT_RANGE = new OptionInstance.IntRange(0, 100);
	private boolean dirty;

	public BeVanillaSettingsScreen(Screen lastScreen, Options options) {
		super(lastScreen, options, TITLE);
	}

	@Override
	protected void addOptions() {
		BeVanillaConfig config = BeVanillaConfig.get();
		this.addSection(
			"General",
			createToggle("Fog", config.fog, value -> config.fog = value),
			createToggle("Food Info", config.foodInfo, value -> config.foodInfo = value),
			createToggle("Eating Particles", config.eatingParticles, value -> config.eatingParticles = value),
			createToggle("Explosion Particles", config.explosionParticles, value -> config.explosionParticles = value),
			createToggle("Clean Hitboxes", config.cleanHitboxes, value -> config.cleanHitboxes = value),
			createToggle("Storage Preview", config.storagePreview, value -> config.storagePreview = value),
			createToggle("UI Navigation", config.uiNavigation, value -> {
				config.uiNavigation = value;
				if (!value) {
					this.minecraft.mouseHandler.onInputTypeChanged(InputType.NONE);
				}
			}),
			this.createSlider("Pumpkin Opacity", config.pumpkinOpacity, value -> config.pumpkinOpacity = value)
		);
		this.addSection(
			"PvP Tweaks",
			this.createSlider("Shield Height", config.shieldHeight, value -> config.shieldHeight = value),
			this.createSlider("Fire Height", config.fireHeight, value -> config.fireHeight = value),
			this.createSlider("Totem Scale", config.totemScale, value -> config.totemScale = value),
			this.createSlider("Totem Pop Scale", config.totemPopScale, value -> config.totemPopScale = value)
		);
		this.addSection(
			"Bug Fixes",
			createToggle("Crosshair Fix", config.crosshairFix, value -> config.crosshairFix = value),
			createToggle("Wither Hearts Fix", config.witherHeartsFix, value -> config.witherHeartsFix = value),
			createToggle("Jab Animation Fix", config.jabAnimationFix, value -> config.jabAnimationFix = value),
			createToggle("Riptide Fix", config.riptideFix, value -> config.riptideFix = value)
		);
	}

	@Override
	protected void addContents() {
		this.list = this.layout.addToContents(new OptionsList(this.minecraft, this.width, this) {
			@Override
			public void addHeader(Component text) {
				int offset = this.children().isEmpty() ? -3 : -4;
				this.addEntry(new OptionsList.HeaderEntry(BeVanillaSettingsScreen.this, text, offset) {}, 14);
			}
		});
		this.addOptions();
	}

	private void addSection(String title, AbstractWidget... widgets) {
		this.list.addHeader(Component.literal(title).withStyle(ChatFormatting.UNDERLINE, ChatFormatting.BOLD));
		this.list.addSmall(List.of(widgets));
	}

	private CycleButton<Boolean> createToggle(String label, boolean initialValue, Consumer<Boolean> setter) {
		return CycleButton.onOffBuilder(initialValue).create(Component.literal(label), (button, value) -> {
			setter.accept(value);
			BeVanillaConfig.get().save();
			this.dirty = false;
		});
	}

	private AbstractWidget createSlider(String label, int initialValue, IntConsumer setter) {
		OptionInstance<Integer> option = new OptionInstance<>(
			label,
			OptionInstance.noTooltip(),
			(caption, value) -> Component.literal(caption.getString() + ": " + value),
			PERCENT_RANGE,
			initialValue,
			value -> {
				setter.accept(value);
				this.dirty = true;
			}
		);
		return option.createButton(this.options);
	}

	@Override
	public void removed() {
		if (this.dirty) {
			BeVanillaConfig.get().save();
			this.dirty = false;
		}
	}
}
