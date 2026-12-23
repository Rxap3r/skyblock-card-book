package io.github.rxap3r.skyblockcardbook.settings;

import com.google.gson.annotations.SerializedName;

/**
 * Everything the player can choose. The names in quotes are stable for ever: they are in the settings file.
 *
 * @param revealSize          how a new card is shown
 * @param offDuringBossFights cards wait until the slayer boss is dead
 */
public record Settings(@SerializedName("reveal_size") RevealSize revealSize,
		@SerializedName("off_during_boss_fights") Boolean offDuringBossFights) {
	public static final Settings DEFAULTS = new Settings(RevealSize.BY_TIER, true);

	public Settings withRevealSize(RevealSize size) {
		return new Settings(size, offDuringBossFights);
	}

	public Settings withOffDuringBossFights(boolean off) {
		return new Settings(revealSize, off);
	}

	/** A value that is missing or unknown in the file gets its default. */
	Settings withoutGaps() {
		return new Settings(revealSize == null ? DEFAULTS.revealSize : revealSize,
				offDuringBossFights == null ? DEFAULTS.offDuringBossFights : offDuringBossFights);
	}
}
