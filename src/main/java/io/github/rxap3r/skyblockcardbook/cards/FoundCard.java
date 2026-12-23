package io.github.rxap3r.skyblockcardbook.cards;

/** @param timesFound how often the player has this card now, 1 for a new one */
public record FoundCard(Card card, int timesFound) {
	public boolean isNew() {
		return timesFound == 1;
	}
}
