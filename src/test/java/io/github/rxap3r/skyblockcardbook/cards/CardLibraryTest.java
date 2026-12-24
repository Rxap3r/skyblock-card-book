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
			assertTrue(card.chance() == null || card.chance() > 0 && card.chance() <= 100, card.id());
			assertEquals(card.item().equals("minecraft:player_head"), card.skin() != null, card.id());
		}
	}

	@Test
	void rarerCardsNeverHaveALowerTier() {
		List<Card> byChance = withKnownChance().stream().sorted((a, b) -> Double.compare(b.chance(), a.chance())).toList();
		for (int i = 1; i < byChance.size(); i++) {
			assertTrue(byChance.get(i).tier().compareTo(byChance.get(i - 1).tier()) >= 0, byChance.get(i).id());
		}
	}

	/** The only card without a chance. A new one has to be left out on purpose. */
	@Test
	void unknownChancesAreAnException() {
		assertEquals(List.of("fish_family/rabbit_the_fish"),
				cards.stream().filter(card -> card.chance() == null).map(Card::id).toList());
	}

	private List<Card> withKnownChance() {
		return cards.stream().filter(card -> card.chance() != null).toList();
	}

	/** The rule for tiers, see the project plan. */
	@Test
	void tiersFollowTheDropChance() {
		for (Card card : withKnownChance()) {
			CardTier expected = card.chance() > 10 ? CardTier.COMMON : card.chance() > 1 ? CardTier.UNCOMMON : card.chance() > 0.25 ? CardTier.RARE
					: card.chance() > 0.1 ? CardTier.VERY_RARE : card.chance() > 0.05 ? CardTier.INSANE : CardTier.HOLO;
			assertEquals(expected, card.tier(), card.id());
		}
	}

	@Test
	void masterModeDropsHaveTheirOwnPage() {
		CardPage master = page("master_mode");
		assertTrue(master.cards().stream().allMatch(card -> card.source().contains("Master Mode")));
		for (String floor : List.of("bonzo", "scarf", "professor", "thorn", "livid", "sadan", "necron")) {
			assertTrue(page(floor).cards().stream().noneMatch(card -> card.source().contains("Master")), floor);
		}
	}

	@Test
	void armorSetsAreComplete() {
		for (String set : List.of("Shadow Assassin", "Necromancer Lord", "Wither", "Adaptive", "Crimson", "Skeleton Master", "Superior Dragon", "Arachne's")) {
			for (String piece : List.of("Helmet", "Chestplate", "Leggings", "Boots")) {
				assertTrue(library.findByItemName(set + " " + piece).isPresent(), set + " " + piece);
			}
		}
	}

	/** Drops that aren't in the usual lists of drops, because they come from chests, fishing or events. */
	@Test
	void museumItemsThatDropHaveCards() {
		for (String item : List.of("Cake Soul", "Vampire Mask", "Clown Disc", "Ender Gauntlet", "Helix Fossil", "Myth the Fish")) {
			assertTrue(library.findByItemName(item).isPresent(), item);
		}
	}

	/** What players collect in stacks is no card, see the project plan. */
	@Test
	void materialsAreNoCards() {
		for (String material : List.of("Potato", "Corleonite", "Superior Dragon Fragment", "Enchanted Diamond")) {
			assertTrue(library.findByItemName(material).isEmpty(), material);
		}
	}

	private CardPage page(String id) {
		return library.activities().stream().flatMap(activity -> activity.pages().stream())
				.filter(page -> page.id().equals(id)).findFirst().orElseThrow();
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
}
