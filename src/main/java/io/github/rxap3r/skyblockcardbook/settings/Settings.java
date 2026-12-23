package io.github.rxap3r.skyblockcardbook.settings;

import com.google.gson.annotations.SerializedName;

/**
 * Everything the player can choose. The names in quotes are stable for ever: they are in the settings file.
 *
 * @param revealSize          how a new card is shown
 * @param offDuringBossFights cards wait until the slayer boss is dead
 * @param revealSounds        reveals have sound
 */
public record Settings(@SerializedName("reveal_size") RevealSize revealSize,
		@SerializedName("off_during_boss_fights") Boolean offDuringBossFights,
		@SerializedName("reveal_sounds") Boolean revealSounds) {
	public static final Settings DEFAULTS = new Settings(RevealSize.BY_TIER, true, true);

	public Settings withRevealSize(RevealSize size) {
		return new Settings(size, offDuringBossFights, revealSounds);
	}

	public Settings withOffDuringBossFights(boolean off) {
		return new Settings(revealSize, off, revealSounds);
	}

	public Settings withRevealSounds(boolean on) {
		return new Settings(revealSize, offDuringBossFights, on);
	}

	/** A value that is missing or unknown in the file gets its default. */
	Settings withoutGaps() {
		return new Settings(revealSize == null ? DEFAULTS.revealSize : revealSize,
				offDuringBossFights == null ? DEFAULTS.offDuringBossFights : offDuringBossFights,
				revealSounds == null ? DEFAULTS.revealSounds : revealSounds);
	}
}
