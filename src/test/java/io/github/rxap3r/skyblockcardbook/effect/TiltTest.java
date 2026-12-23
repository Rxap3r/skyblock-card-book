package io.github.rxap3r.skyblockcardbook.effect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.joml.Matrix3x2f;
import org.junit.jupiter.api.Test;

class TiltTest {
	@Test
	void flatCardIsNotChanged() {
		assertTrue(new Matrix3x2f().equals(Tilt.NONE.matrix(), 1e-6F));
		assertEquals(Tilt.NONE, Tilt.swaying(0));
	}

	@Test
	void tiltPointsAtTheMouseAndHasALimit() {
		assertEquals(new Tilt(-1, 0.5F), Tilt.towards(-500, 25, 80, 100));
	}

	@Test
	void tiltFollowsSmoothlyAndArrives() {
		Tilt target = new Tilt(1, -1);
		Tilt first = Tilt.NONE.follow(target, 16);
		assertTrue(first.x() > 0 && first.x() < 0.5F);
		assertEquals(target, first.follow(target, 2000));
	}
}
