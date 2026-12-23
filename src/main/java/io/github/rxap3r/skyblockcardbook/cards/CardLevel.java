package io.github.rxap3r.skyblockcardbook.cards;

import java.util.Optional;

/** The frame of a card gets better the more often it was found. */
public enum CardLevel {
	PLAIN(1, "plain"),
	IRON(3, "iron"),
	GOLD(10, "gold"),
	DIAMOND(25, "diamond");

	private final int timesFound;
	private final String key;

	CardLevel(int timesFound, String key) {
		this.timesFound = timesFound;
		this.key = key;
	}

	/** How often a card has to be found for this level. */
	public int timesFound() {
		return timesFound;
	}

	/** The part of the translation key that belongs to this level. */
	public String key() {
		return key;
	}

	public static CardLevel of(int timesFound) {
		CardLevel best = PLAIN;
		for (CardLevel level : values()) {
			if (timesFound >= level.timesFound) {
				best = level;
			}
		}
		return best;
	}

	public Optional<CardLevel> next() {
		return this == DIAMOND ? Optional.empty() : Optional.of(values()[ordinal() + 1]);
	}
}
