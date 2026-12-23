package io.github.rxap3r.skyblockcardbook.reveal;

import io.github.rxap3r.skyblockcardbook.cards.CardTier;
import io.github.rxap3r.skyblockcardbook.cards.FoundCard;
import java.util.Comparator;
import java.util.List;

/** One thing shown on screen: a single card, or a summary of several. */
public record Reveal(List<FoundCard> cards, boolean fullScreen) {
	public Reveal {
		cards = List.copyOf(cards);
	}

	public boolean isSummary() {
		return cards.size() > 1;
	}

	CardTier bestTier() {
		return cards.stream().map(found -> found.card().tier()).max(Comparator.naturalOrder()).orElseThrow();
	}

	RevealMotion motion() {
		if (isSummary()) {
			return RevealMotion.SUMMARY;
		}
		return fullScreen ? RevealMotion.FULL_SCREEN : RevealMotion.SIDE_POPUP;
	}
}
