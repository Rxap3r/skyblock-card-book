package io.github.rxap3r.skyblockcardbook.book;

import io.github.rxap3r.skyblockcardbook.cards.CardLevel;
import io.github.rxap3r.skyblockcardbook.collection.ProfileCollection;

/**
 * What the player's collection changes about the look of a card.
 *
 * @param owned  false for a card that is still missing
 * @param byHand marked by the player, but never dropped while the mod was installed
 * @param unseen new, and the player hasn't looked at it in the book
 */
public record CardLook(boolean owned, boolean byHand, boolean unseen, int timesFound) {
	static CardLook of(ProfileCollection collection, String cardId) {
		boolean owned = collection.has(cardId);
		return new CardLook(owned, owned && collection.dropsOf(cardId).isEmpty(), collection.isUnseen(cardId),
				collection.timesFound(cardId));
	}

	CardLevel level() {
		return CardLevel.of(timesFound);
	}

	/** For a card that has just dropped. */
	public static CardLook dropped(int timesFound) {
		return new CardLook(true, false, false, timesFound);
	}
}
