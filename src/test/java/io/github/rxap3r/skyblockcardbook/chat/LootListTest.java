package io.github.rxap3r.skyblockcardbook.chat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class LootListTest {
	private static final String LINE = "▬".repeat(64);

	private final LootList list = new LootList();

	private List<String> read(String... messages) {
		return Stream.of(messages).flatMap(message -> list.read(message).stream())
				.map(drop -> drop.label() + ": " + drop.amount() + " " + drop.item()).toList();
	}

	@Test
	void corpse() {
		assertEquals(List.of("LAPIS CORPSE LOOT: 2 ☠ Fine Onyx Gemstone", "LAPIS CORPSE LOOT: 1 Ice Cold I"),
				read(LINE, "  LAPIS CORPSE LOOT! ", "    ☠ Fine Onyx Gemstone x2",
						"    Enchanted Book (Ice Cold I)", LINE, "    Not loot"));
	}

	@Test
	void treeGiftWithChances() {
		assertEquals(List.of("BONUS GIFT: 1 Tree the Fish", "BONUS GIFT: 1 First Impression I"),
				read("                 TREE GIFT", "                 BONUS GIFT",
						"               Tree the Fish (0.05%)",
						"          Enchanted Book (First Impression I) (0.4%)", LINE));
	}

	@Test
	void chatInBetweenIsNoLoot() {
		assertEquals(List.of("CRYSTAL NUCLEUS LOOT BUNDLE: 1 Divan's Alloy"),
				read("  CRYSTAL NUCLEUS LOOT BUNDLE", "[VIP] Alex: Quick Claw", "    Divan's Alloy", LINE));
	}

	@Test
	void nothingCountsWithoutAHeadingOrAfterStopping() {
		assertTrue(read("    Divan's Alloy").isEmpty());
		read("  CRYSTAL NUCLEUS LOOT BUNDLE");
		list.stop();
		assertTrue(read("    Divan's Alloy").isEmpty());
	}

	@Test
	void aMissedEndDoesNotLastForEver() {
		read("  CRYSTAL NUCLEUS LOOT BUNDLE");
		for (int i = 0; i < 60; i++) {
			read("Welcome");
		}
		assertTrue(read("    Divan's Alloy").isEmpty());
	}
}
