package io.github.rxap3r.skyblockcardbook.cards;

import com.google.gson.annotations.SerializedName;

/** How special a card is. Based on the drop chance without Magic Find, so it never changes. */
public enum CardTier {
	@SerializedName("rare")
	RARE("Rare", 0x5555FF),
	@SerializedName("very_rare")
	VERY_RARE("Very Rare", 0xAA00AA),
	@SerializedName("insane")
	INSANE("Insane", 0xFF55FF),
	@SerializedName("holo")
	HOLO("Holo", 0xFFAA00);

	private final String label;
	private final int rgb;

	CardTier(String label, int rgb) {
		this.label = label;
		this.rgb = rgb;
	}

	public String label() {
		return label;
	}

	/** Colour without transparency, as 0xRRGGBB. */
	public int rgb() {
		return rgb;
	}
}
