package io.github.rxap3r.skyblockcardbook.settings;

import com.google.gson.annotations.SerializedName;

/** The "Popup position" setting. The names in quotes are stable for ever: they are in the settings file. */
public enum RevealPosition {
	@SerializedName("top_left")
	TOP_LEFT("top_left"),
	@SerializedName("left")
	LEFT("left"),
	@SerializedName("bottom_left")
	BOTTOM_LEFT("bottom_left"),
	@SerializedName("top_right")
	TOP_RIGHT("top_right"),
	@SerializedName("right")
	RIGHT("right"),
	@SerializedName("bottom_right")
	BOTTOM_RIGHT("bottom_right");

	private static final int EDGE = 30;

	private final String key;

	RevealPosition(String key) {
		this.key = key;
	}

	/** The part of the translation key that belongs to this value. */
	public String key() {
		return key;
	}

	public boolean isRight() {
		return this == TOP_RIGHT || this == RIGHT || this == BOTTOM_RIGHT;
	}

	/** The height of the middle of the popup. */
	public int middle(int screenHeight) {
		return switch (this) {
			case TOP_LEFT, TOP_RIGHT -> EDGE;
			case LEFT, RIGHT -> screenHeight / 3;
			case BOTTOM_LEFT, BOTTOM_RIGHT -> screenHeight - EDGE;
		};
	}
}
