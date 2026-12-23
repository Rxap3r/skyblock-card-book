package io.github.rxap3r.skyblockcardbook.settings;

import com.google.gson.annotations.SerializedName;
import io.github.rxap3r.skyblockcardbook.cards.CardTier;

/** The "Reveal size" setting. The names in quotes are stable for ever: they are in the settings file. */
public enum RevealSize {
	@SerializedName("by_tier")
	BY_TIER("by_tier"),
	@SerializedName("side_popup")
	SIDE_POPUP("side_popup"),
	@SerializedName("full_screen")
	FULL_SCREEN("full_screen"),
	@SerializedName("off")
	OFF("off");

	private final String key;

	RevealSize(String key) {
		this.key = key;
	}

	/** The part of the translation key that belongs to this value. */
	public String key() {
		return key;
	}

	public boolean isFullScreen(CardTier tier) {
		return this == FULL_SCREEN || this == BY_TIER && tier == CardTier.HOLO;
	}
}
