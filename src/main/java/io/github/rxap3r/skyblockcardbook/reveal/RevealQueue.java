package io.github.rxap3r.skyblockcardbook.reveal;

import io.github.rxap3r.skyblockcardbook.cards.FoundCard;
import io.github.rxap3r.skyblockcardbook.settings.RevealSize;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Shows found cards one after the other. All times are in milliseconds. */
public final class RevealQueue {
	/** From this many waiting cards on, they are shown together. */
	static final int SUMMARY_FROM = 3;
	/** Cards that drop together arrive within this time of each other. */
	static final int GATHERING = 700;

	/** Without any call for this long, the game showed nothing, for example with F1. */
	static final int NOT_SHOWN = 1000;

	private final List<FoundCard> waiting = new ArrayList<>();
	private long lastFound;
	private long lastUpdate;
	private Reveal current;
	private long shownFor;

	public void add(FoundCard card, long now) {
		if (card.isWorthShowing()) {
			waiting.add(card);
			lastFound = now;
		}
	}

	public void clear() {
		waiting.clear();
		current = null;
	}

	/**
	 * Moves on to this moment. Called for every picture the game draws.
	 *
	 * @param allowed false while nothing may be shown, for example during a boss fight. The cards wait
	 */
	public void update(long now, RevealSize size, boolean allowed) {
		long passed = now - lastUpdate;
		lastUpdate = now;
		if (size == RevealSize.OFF) {
			clear();
		} else if (!allowed || passed > NOT_SHOWN) {
			interrupt();
		} else {
			if (current != null) {
				shownFor += passed;
				if (shownFor >= current.motion().total()) {
					current = null;
				}
			}
			if (current == null && !waiting.isEmpty() && now - lastFound >= GATHERING) {
				current = next(size);
				shownFor = 0;
			}
		}
	}

	/** A card the player has already seen is done. One that was still face down starts again later. */
	private void interrupt() {
		if (current != null && shownFor < current.motion().revealedAt()) {
			waiting.addAll(0, current.cards());
		}
		current = null;
	}

	/** Cards that get the full screen "by tier" are never hidden in a summary, and come first. */
	private Reveal next(RevealSize size) {
		if (size == RevealSize.BY_TIER) {
			for (FoundCard found : waiting) {
				if (size.isFullScreen(found.card().tier())) {
					waiting.remove(found);
					return new Reveal(List.of(found), true);
				}
			}
		}
		boolean fullScreen = size == RevealSize.FULL_SCREEN;
		if (waiting.size() >= SUMMARY_FROM) {
			Reveal summary = new Reveal(waiting, fullScreen);
			waiting.clear();
			return summary;
		}
		return new Reveal(List.of(waiting.removeFirst()), fullScreen);
	}

	/** What to draw now. Empty while nothing may be shown, see {@link #update}. */
	public Optional<Reveal> current() {
		return Optional.ofNullable(current);
	}

	/** How long the current reveal has been on screen. */
	public long shownFor() {
		return shownFor;
	}
}
