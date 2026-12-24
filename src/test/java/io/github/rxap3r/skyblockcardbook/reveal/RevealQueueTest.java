package io.github.rxap3r.skyblockcardbook.reveal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rxap3r.skyblockcardbook.cards.AllCards;
import io.github.rxap3r.skyblockcardbook.cards.FoundCard;
import io.github.rxap3r.skyblockcardbook.settings.RevealSize;
import java.util.List;
import org.junit.jupiter.api.Test;

class RevealQueueTest {
	private static final int FRAME = 50;

	private final AllCards cards = AllCards.load();
	private final RevealQueue queue = new RevealQueue();
	private RevealSize size = RevealSize.BY_TIER;
	private boolean allowed = true;
	private long now = 1_000_000;

	private void drop(String... names) {
		for (String name : names) {
			queue.add(new FoundCard(cards.findByItemName(name).orElseThrow(), 1), now);
		}
	}

	private void play(int milliseconds) {
		for (long end = now + milliseconds; now < end;) {
			now += FRAME;
			queue.update(now, size, allowed);
		}
	}

	private List<String> shown() {
		return queue.current().stream().flatMap(reveal -> reveal.cards().stream())
				.map(found -> found.card().name()).toList();
	}

	@Test
	void oneOrTwoCardsAreShownOneAfterTheOther() {
		play(FRAME);
		drop("Scythe Blade", "Beheaded Horror");
		play(RevealQueue.GATHERING);
		assertEquals(List.of("Scythe Blade"), shown());
		play(RevealMotion.SIDE_POPUP.total());
		assertEquals(List.of("Beheaded Horror"), shown());
		play(RevealMotion.SIDE_POPUP.total());
		assertEquals(List.of(), shown());
	}

	@Test
	void commonAndUncommonCardsAreShownOnlyTheFirstTime() {
		play(FRAME);
		var boots = cards.findByItemName("Shadow Assassin Boots").orElseThrow();
		queue.add(new FoundCard(boots, 2), now);
		play(RevealQueue.GATHERING);
		assertEquals(List.of(), shown());
		queue.add(new FoundCard(boots, 1), now);
		play(RevealQueue.GATHERING);
		assertEquals(List.of("Shadow Assassin Boots"), shown());
	}

	@Test
	void manyCardsBecomeASummary() {
		play(FRAME);
		drop("Scythe Blade");
		play(200);
		drop("Beheaded Horror");
		play(200);
		drop("Snake Rune I");
		play(RevealQueue.GATHERING);
		assertEquals(List.of("Scythe Blade", "Beheaded Horror", "◆ Snake Rune I"), shown());
		play(RevealMotion.SUMMARY.total());
		assertEquals(List.of(), shown());
	}

	@Test
	void holoCardGetsItsOwnRevealFirst() {
		play(FRAME);
		drop("Scythe Blade", "Beheaded Horror", "Snake Rune I", "Warden Heart");
		play(RevealQueue.GATHERING);
		assertEquals(List.of("Warden Heart"), shown());
		assertTrue(queue.current().orElseThrow().fullScreen());
		play(RevealMotion.FULL_SCREEN.total());
		assertEquals(3, shown().size());
	}

	@Test
	void sizeFollowsTheSetting() {
		for (RevealSize chosen : List.of(RevealSize.SIDE_POPUP, RevealSize.FULL_SCREEN)) {
			size = chosen;
			for (String name : List.of("Scythe Blade", "Warden Heart")) {
				queue.clear();
				drop(name);
				play(RevealQueue.GATHERING + FRAME);
				assertEquals(chosen == RevealSize.FULL_SCREEN, queue.current().orElseThrow().fullScreen());
			}
		}
	}

	@Test
	void offShowsNothingAndForgetsTheCards() {
		size = RevealSize.OFF;
		drop("Scythe Blade");
		play(2000);
		size = RevealSize.BY_TIER;
		play(2000);
		assertEquals(List.of(), shown());
	}

	@Test
	void cardsWaitUntilTheyMayBeShown() {
		allowed = false;
		drop("Scythe Blade");
		play(60_000);
		assertEquals(List.of(), shown());
		allowed = true;
		play(FRAME);
		assertEquals(List.of("Scythe Blade"), shown());
	}

	@Test
	void interruptedCardStartsAgainOnlyIfItWasNotSeen() {
		drop("Scythe Blade");
		play(RevealQueue.GATHERING + 200);
		allowed = false;
		play(FRAME);
		assertEquals(List.of(), shown());
		allowed = true;
		play(FRAME);
		assertEquals(List.of("Scythe Blade"), shown());
		assertEquals(0, queue.shownFor());

		play(RevealMotion.SIDE_POPUP.revealedAt());
		allowed = false;
		play(FRAME);
		allowed = true;
		play(2000);
		assertEquals(List.of(), shown());
	}

	@Test
	void hiddenInterfaceDoesNotUseUpTheReveal() {
		drop("Scythe Blade");
		play(RevealQueue.GATHERING + FRAME);
		now += 60_000;
		play(2 * FRAME);
		assertEquals(List.of("Scythe Blade"), shown());
	}
}
