package io.github.rxap3r.skyblockcardbook.settings;

import com.google.gson.annotations.SerializedName;

/**
 * Everything the player can choose. The names in quotes are stable for ever: they are in the settings file.
 *
 * @param revealSize          how a new card is shown
 * @param offDuringBossFights cards wait until the slayer boss is dead
 * @param revealSounds        reveals have sound
 * @param revealPosition      where the side popup appears
 * @param revealVolume        how loud the reveal sounds are, from 0 to 100
 */
public record Settings(@SerializedName("reveal_size") RevealSize revealSize,
		@SerializedName("off_during_boss_fights") Boolean offDuringBossFights,
		@SerializedName("reveal_sounds") Boolean revealSounds,
		@SerializedName("reveal_position") RevealPosition revealPosition,
		@SerializedName("reveal_volume") Integer revealVolume) {
	public static final Settings DEFAULTS = new Settings(RevealSize.BY_TIER, true, true, RevealPosition.LEFT, 100);

	public Settings withRevealSize(RevealSize size) {
		return new Settings(size, offDuringBossFights, revealSounds, revealPosition, revealVolume);
	}

	public Settings withOffDuringBossFights(boolean off) {
		return new Settings(revealSize, off, revealSounds, revealPosition, revealVolume);
	}

	public Settings withRevealSounds(boolean on) {
		return new Settings(revealSize, offDuringBossFights, on, revealPosition, revealVolume);
	}

	public Settings withRevealPosition(RevealPosition position) {
		return new Settings(revealSize, offDuringBossFights, revealSounds, position, revealVolume);
	}

	public Settings withRevealVolume(int volume) {
		return new Settings(revealSize, offDuringBossFights, revealSounds, revealPosition, volume);
	}

	/** A value that is missing or unknown in the file gets its default. */
	Settings withoutGaps() {
		return new Settings(revealSize == null ? DEFAULTS.revealSize : revealSize,
				offDuringBossFights == null ? DEFAULTS.offDuringBossFights : offDuringBossFights,
				revealSounds == null ? DEFAULTS.revealSounds : revealSounds,
				revealPosition == null ? DEFAULTS.revealPosition : revealPosition,
				revealVolume == null ? DEFAULTS.revealVolume : Integer.valueOf(Math.clamp(revealVolume, 0, 100)));
	}
}
