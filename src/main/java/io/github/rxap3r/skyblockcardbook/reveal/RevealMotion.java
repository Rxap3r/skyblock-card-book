package io.github.rxap3r.skyblockcardbook.reveal;

/** How long each part of a reveal takes, in milliseconds. */
record RevealMotion(int arrive, int faceDown, int flip, int hold, int leave) {
	static final RevealMotion SIDE_POPUP = new RevealMotion(300, 250, 350, 2800, 300);
	static final RevealMotion FULL_SCREEN = new RevealMotion(350, 500, 450, 2500, 600);
	static final RevealMotion SUMMARY = new RevealMotion(300, 0, 0, 4000, 300);

	int total() {
		return revealedAt() + hold + leave;
	}

	/** From this moment on the player sees which card it is. */
	int revealedAt() {
		return arrive + faceDown + flip;
	}

	/** 0 while the card is away, 1 once it has arrived. */
	float arrived(long time) {
		return progress(time, 0, arrive);
	}

	/** 0 for face down, 1 for face up. */
	float flipped(long time) {
		return progress(time, arrive + faceDown, flip);
	}

	/** 0 until the card starts to leave, 1 when it is gone. */
	float left(long time) {
		return progress(time, revealedAt() + hold, leave);
	}

	private static float progress(long time, int start, int length) {
		if (length == 0) {
			return time >= start ? 1 : 0;
		}
		return Math.clamp((time - start) / (float) length, 0, 1);
	}
}
