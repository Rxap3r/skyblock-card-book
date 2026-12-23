package io.github.rxap3r.skyblockcardbook.cards;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/** The card lists of all activities, in the order of the tabs in the book. */
public record AllCards(List<CardLibrary> activities) {
	public AllCards {
		activities = List.copyOf(activities);
	}

	public static AllCards load() {
		return new AllCards(Stream.of("slayer", "dungeons", "kuudra", "fishing", "mining", "misc")
				.map(CardLibrary::load).toList());
	}

	/** A test makes sure that no two activities have a card with the same name. */
	public Optional<Card> findByItemName(String itemName) {
		return activities.stream().flatMap(activity -> activity.findByItemName(itemName).stream()).findFirst();
	}

	/** The page a card is on. */
	public CardPage pageOf(Card card) {
		return pages().filter(page -> page.cards().contains(card)).findFirst().orElseThrow();
	}

	private Stream<CardPage> pages() {
		return activities.stream().flatMap(activity -> activity.pages().stream());
	}

	public Stream<Card> cards() {
		return pages().flatMap(page -> page.cards().stream());
	}

	/** Cards with this text in their name, their source or the name of their page. */
	public List<Card> search(String text) {
		String wanted = CardLibrary.simplify(text);
		return pages().flatMap(page -> page.cards().stream().filter(card -> Stream
				.of(card.name(), page.name(), card.source() == null ? "" : card.source())
				.anyMatch(words -> CardLibrary.simplify(words).contains(wanted)))).toList();
	}

	/** Item names are compared like this, see {@link CardLibrary}. */
	public static boolean isSameItem(String one, String other) {
		return CardLibrary.simplify(one).equals(CardLibrary.simplify(other));
	}
}
