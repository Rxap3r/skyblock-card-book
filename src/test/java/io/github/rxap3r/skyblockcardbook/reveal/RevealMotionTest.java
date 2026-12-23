package io.github.rxap3r.skyblockcardbook.reveal;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
