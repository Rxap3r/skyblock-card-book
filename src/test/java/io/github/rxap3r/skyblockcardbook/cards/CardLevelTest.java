package io.github.rxap3r.skyblockcardbook.cards;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class CardLevelTest {
	@Test
	void frameGetsBetterWithDuplicates() {
		assertEquals(List.of(CardLevel.PLAIN, CardLevel.PLAIN, CardLevel.PLAIN, CardLevel.IRON, CardLevel.IRON,
				CardLevel.GOLD, CardLevel.GOLD, CardLevel.DIAMOND, CardLevel.DIAMOND),
				Stream.of(0, 1, 2, 3, 9, 10, 24, 25, 999).map(CardLevel::of).toList());
	}
}
