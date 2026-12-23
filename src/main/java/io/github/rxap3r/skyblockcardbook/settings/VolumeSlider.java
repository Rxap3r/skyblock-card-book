package io.github.rxap3r.skyblockcardbook.settings;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** The "Reveal volume" setting, from 0 to 100 percent. */
final class VolumeSlider extends AbstractSliderButton {
	private static final String KEY = "skyblock-card-book.settings.reveal_volume";

	private final SettingsStore store;

	VolumeSlider(SettingsStore store) {
		super(0, 0, Button.DEFAULT_WIDTH, Button.DEFAULT_HEIGHT, CommonComponents.EMPTY,
				store.get().revealVolume() / 100.0);
		this.store = store;
		setTooltip(Tooltip.create(Component.translatable(KEY + ".description")));
		updateMessage();
	}

	private int percent() {
		return (int) Math.round(value * 100);
	}

	@Override
	protected void updateMessage() {
		setMessage(CommonComponents.optionNameValue(Component.translatable(KEY), Component.literal(percent() + "%")));
	}

	/** Called for every step while dragging, so the file is only written when the screen closes. */
	@Override
	protected void applyValue() {
		store.change(store.get().withRevealVolume(percent()));
	}
}
