package io.github.rxap3r.skyblockcardbook.collection;

import io.github.rxap3r.skyblockcardbook.SkyBlockCardBook;
import io.github.rxap3r.skyblockcardbook.cards.Card;
import io.github.rxap3r.skyblockcardbook.cards.CardLibrary;
import io.github.rxap3r.skyblockcardbook.chat.ChatParser;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/** Follows the game's messages: which profile is being played, and what drops on it. */
public final class DropTracker {
	/** Collects drops from before the game said which profile is played, so none is lost. */
	static final String UNKNOWN_PROFILE = "unassigned";

	private static final Duration SAME_JOIN = Duration.ofSeconds(3);

	private final CardLibrary cards;
	private final CollectionStore store;
	private final Clock clock;
	private String profileId;
	private String profileName;
	private Instant idSeen = Instant.MIN;

	public DropTracker(CardLibrary cards, CollectionStore store, Clock clock) {
		this.cards = cards;
		this.store = store;
		this.clock = clock;
	}

	/** @param rawMessage a message from the server itself, never one from a player */
	public void onServerMessage(String rawMessage, String playerName) {
		String message = ChatParser.withoutFormatting(rawMessage);
		ChatParser.profileName(message).ifPresent(this::onProfileName);
		ChatParser.profileId(message).ifPresent(this::onProfileId);
		ChatParser.drop(message, playerName).ifPresent(drop -> {
			if (profileId == null) {
				SkyBlockCardBook.LOGGER.warn("{} dropped before the profile was known", drop.item());
			}
			store.add(profileId == null ? UNKNOWN_PROFILE : profileId,
					new Drop(clock.instant().truncatedTo(ChronoUnit.SECONDS).toString(), drop.item(), drop.amount(),
							cards.findByItemName(drop.item()).map(Card::id).orElse(null), drop.label(),
							drop.magicFind()));
		});
	}

	/** Another name means another profile. Its id comes in a message of its own, just before or after. */
	private void onProfileName(String name) {
		if (!name.equals(profileName)) {
			profileName = name;
			if (profileId != null && idSeen.isAfter(clock.instant().minus(SAME_JOIN))) {
				store.rename(profileId, name);
			} else {
				profileId = null;
			}
		}
	}

	private void onProfileId(String id) {
		profileId = id;
		idSeen = clock.instant();
		if (profileName != null) {
			store.rename(id, profileName);
		}
	}

	public void onDisconnect() {
		profileId = null;
		profileName = null;
	}

	/** The profile being played, or else the one played last. */
	public ProfileCollection currentCollection() {
		return store.get(Optional.ofNullable(profileId).or(store::latestProfile).orElse(UNKNOWN_PROFILE));
	}
}
