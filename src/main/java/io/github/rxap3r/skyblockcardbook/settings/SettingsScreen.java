package io.github.rxap3r.skyblockcardbook.settings;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;

/** The settings, in the look of Minecraft's own options. Every change is saved at once. */
public final class SettingsScreen extends OptionsSubScreen {
	private static final String KEY = "skyblock-card-book.settings.";

	private final SettingsStore store;

	public SettingsScreen(Screen previous, SettingsStore store) {
		super(previous, Minecraft.getInstance().options, Component.translatable(KEY + "title"));
		this.store = store;
	}

	@Override
	protected void addOptions() {
		CycleButton<RevealSize> revealSize = CycleButton
				.<RevealSize>builder(size -> Component.translatable(KEY + "reveal_size." + size.key()),
						store.get().revealSize())
				.withValues(List.of(RevealSize.values()))
				.withTooltip(size -> Tooltip.create(Component.translatable(KEY + "reveal_size.description")))
				.create(Component.translatable(KEY + "reveal_size"),
						(button, size) -> store.set(store.get().withRevealSize(size)));
		CycleButton<Boolean> offDuringBossFights = CycleButton.onOffBuilder(store.get().offDuringBossFights())
				.withTooltip(off -> Tooltip.create(Component.translatable(KEY + "off_during_boss_fights.description")))
				.create(Component.translatable(KEY + "off_during_boss_fights"),
						(button, off) -> store.set(store.get().withOffDuringBossFights(off)));
		CycleButton<Boolean> revealSounds = CycleButton.onOffBuilder(store.get().revealSounds())
				.withTooltip(on -> Tooltip.create(Component.translatable(KEY + "reveal_sounds.description")))
				.create(Component.translatable(KEY + "reveal_sounds"),
						(button, on) -> store.set(store.get().withRevealSounds(on)));
		CycleButton<RevealPosition> revealPosition = CycleButton
				.<RevealPosition>builder(position -> Component.translatable(KEY + "reveal_position." + position.key()),
						store.get().revealPosition())
				.withValues(List.of(RevealPosition.values()))
				.withTooltip(position -> Tooltip.create(Component.translatable(KEY + "reveal_position.description")))
				.create(Component.translatable(KEY + "reveal_position"),
						(button, position) -> store.set(store.get().withRevealPosition(position)));
		list.addBig(revealSize);
		list.addBig(revealPosition);
		list.addBig(revealSounds);
		list.addBig(new VolumeSlider(store));
		list.addBig(offDuringBossFights);
	}

	/** The volume is not saved while the slider moves. */
	@Override
	public void removed() {
		store.save();
		super.removed();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
