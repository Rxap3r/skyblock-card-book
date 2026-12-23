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

	/** Item names are compared like this, see {@link CardLibrary}. */
	public static boolean isSameItem(String one, String other) {
		return CardLibrary.simplify(one).equals(CardLibrary.simplify(other));
	}
}
