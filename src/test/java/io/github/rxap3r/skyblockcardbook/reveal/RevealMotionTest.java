package io.github.rxap3r.skyblockcardbook.reveal;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.rxap3r.skyblockcardbook.reveal.RevealMotion.Moment;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class RevealMotionTest {
	@Test
	void everyMotionStartsAwayAndEndsGone() {
		for (RevealMotion motion : List.of(RevealMotion.SIDE_POPUP, RevealMotion.FULL_SCREEN, RevealMotion.SUMMARY)) {
			assertEquals(0, motion.arrived(0));
			assertEquals(0, motion.left(motion.revealedAt()));
			assertEquals(1, motion.arrived(motion.revealedAt()));
			assertEquals(1, motion.flipped(motion.revealedAt()));
			assertEquals(1, motion.left(motion.total()));
		}
	}

	@Test
	void cardStaysFaceDownForAMoment() {
		RevealMotion motion = new RevealMotion(100, 100, 100, 100, 100);
		assertEquals(0, motion.flipped(200));
		assertEquals(0.5F, motion.flipped(250));
	}

	@Test
	void everyMomentIsHeardOnce() {
		for (int frame : List.of(1, 16, 250, 10_000)) {
			assertEquals(List.of(Moment.values()), heard(RevealMotion.FULL_SCREEN, frame));
			assertEquals(List.of(Moment.ARRIVES, Moment.IS_REVEALED, Moment.LEAVES),
					heard(RevealMotion.SUMMARY, frame));
		}
	}

	private static List<Moment> heard(RevealMotion motion, int frame) {
		List<Moment> heard = new ArrayList<>();
		long before = -1;
		for (long now = 0; before < motion.total(); now += frame) {
			heard.addAll(motion.momentsBetween(before, now));
			before = now;
		}
		return heard;
	}
}
