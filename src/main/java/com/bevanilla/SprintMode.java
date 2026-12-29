package com.bevanilla;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;

public enum SprintMode {
	HOLD(Component.translatable("options.key.hold")),
	TOGGLE(Component.translatable("options.key.toggle")),
	PERMANENT(Component.literal("Permanent"));

	private static final OptionInstance.Enum<SprintMode> VALUE_SET = new OptionInstance.Enum<>(
		List.of(values()),
		MapCodec.unitCodec(PERMANENT)
	);

	private final Component label;

	SprintMode(Component label) {
		this.label = label;
	}

	public static OptionInstance<SprintMode> createOption(Options options) {
		SprintOptionsAccess access = (SprintOptionsAccess) options;
		SprintMode initial = access.bevanilla$isPermanentSprint()
			? PERMANENT
			: (options.toggleSprint().get() ? TOGGLE : HOLD);
		return new OptionInstance<>(
			"key.sprint",
			OptionInstance.noTooltip(),
			(caption, value) -> value.label,
			VALUE_SET,
			initial,
			value -> {
				access.bevanilla$setPermanentSprint(value == PERMANENT);
				options.toggleSprint().set(value == TOGGLE);
				if (value != TOGGLE) {
					options.keySprint.setDown(false);
				}
			}
		);
	}
}
