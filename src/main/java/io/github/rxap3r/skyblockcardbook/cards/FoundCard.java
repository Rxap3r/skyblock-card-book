package io.github.rxap3r.skyblockcardbook.cards;

/** @param timesFound how often the player has this card now, 1 for a new one */
public record FoundCard(Card card, int timesFound) {
	public boolean isNew() {
		return timesFound == 1;
	}

	/** Common and uncommon cards drop often, so only the first one gets a reveal. */
	public boolean isWorthShowing() {
		return isNew() || card.tier().compareTo(CardTier.UNCOMMON) > 0;
	}
}
