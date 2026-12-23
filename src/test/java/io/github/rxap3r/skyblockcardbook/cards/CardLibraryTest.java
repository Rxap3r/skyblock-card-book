package io.github.rxap3r.skyblockcardbook.cards;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class CardLibraryTest {
	private final AllCards library = AllCards.load();
	private final List<Card> cards = library.activities().stream().flatMap(activity -> activity.pages().stream())
			.flatMap(page -> page.cards().stream()).toList();

	/** New ids are added to stable-card-ids.txt. An id in there is never changed or removed. */
	@Test
	void cardIdsStayTheSame() throws IOException {
		try (var in = getClass().getResourceAsStream("/stable-card-ids.txt")) {
			assertNotNull(in);
			List<String> stable = new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
			List<String> actual = cards.stream().map(Card::id).toList();
			assertEquals(new HashSet<>(stable), new HashSet<>(actual));
			assertEquals(stable.size(), actual.size(), "an id is used twice");
		}
	}

	@Test
	void everyCardIsComplete() {
		for (Card card : cards) {
			assertNotNull(card.tier(), card.id());
			assertNotNull(card.color(), card.id());
			assertTrue(card.bossTiers() != null ^ card.source() != null, card.id());
			assertTrue(card.item().startsWith("minecraft:"), card.id());
			assertTrue(card.chance() > 0 && card.chance() < 5, card.id());
			assertEquals(card.item().equals("minecraft:player_head"), card.skin() != null, card.id());
		}
	}

	@Test
	void rarerCardsNeverHaveALowerTier() {
		List<Card> byChance = cards.stream().sorted((a, b) -> Double.compare(b.chance(), a.chance())).toList();
		for (int i = 1; i < byChance.size(); i++) {
			assertTrue(byChance.get(i).tier().compareTo(byChance.get(i - 1).tier()) >= 0, byChance.get(i).id());
		}
	}

	@Test
	void findsCardsByTheNameInChat() {
		assertEquals("revenant_horror/warden_heart", library.findByItemName("Warden Heart").orElseThrow().id());
		assertEquals("revenant_horror/snake_rune_1", library.findByItemName("◆ Snake Rune I").orElseThrow().id());
		assertEquals("revenant_horror/shard_of_the_shredded",
				library.findByItemName("Shard of the Shredded").orElseThrow().id());
		assertTrue(library.findByItemName("Foul Flesh").isEmpty());
	}

	@Test
	void chanceIsWrittenWithoutExponent() {
		assertEquals("0.02% (1 in 5,000)", library.findByItemName("Warden Heart").orElseThrow().chanceText());
		assertEquals("0.0004% (1 in 250,000)", library.findByItemName("Flame Dye").orElseThrow().chanceText());
	}

	/** Otherwise a message could belong to two cards. */
	@Test
	void noTwoCardsShareAName() {
		List<String> names = cards.stream()
				.flatMap(card -> Stream.concat(Stream.of(card.name()), card.aliases().stream()))
				.map(CardLibrary::simplify).toList();
		assertEquals(new HashSet<>(names).size(), names.size());
	}

	/** The book has space for four rows of six cards. */
	@Test
	void everyPageFitsIntoTheBook() {
		library.activities().forEach(activity -> activity.pages()
				.forEach(page -> assertTrue(page.cards().size() <= 24, page.name())));
	}
}
