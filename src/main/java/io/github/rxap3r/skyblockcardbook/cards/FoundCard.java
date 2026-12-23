package io.github.rxap3r.skyblockcardbook.cards;

/** @param timesDropped how often the player has this card now, 1 for a new one */
public record FoundCard(Card card, int timesDropped) {
	public boolean isNew() {
		return timesDropped == 1;
	}
}
