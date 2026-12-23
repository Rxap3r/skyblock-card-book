package io.github.rxap3r.skyblockcardbook.collection;

import io.github.rxap3r.skyblockcardbook.SkyBlockCardBook;
import io.github.rxap3r.skyblockcardbook.cards.Card;
import io.github.rxap3r.skyblockcardbook.cards.CardLibrary;
import io.github.rxap3r.skyblockcardbook.cards.FoundCard;
import io.github.rxap3r.skyblockcardbook.chat.ChatParser;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.function.Consumer;

/** Follows the game's messages: which profile is being played, and what drops on it. */
public final class DropTracker {
	/** Collects drops from before the game said which profile is played, so none is lost. */
	static final String UNKNOWN_PROFILE = "unassigned";

	private static final Duration SAME_JOIN = Duration.ofSeconds(3);

	private final CardLibrary cards;
	private final CollectionStore store;
	private final Clock clock;
	private final Consumer<FoundCard> onCard;
	private String profileId;
	private String profileName;
	private Instant idSeen = Instant.MIN;

	/** @param onCard told about every drop that has a card, once it is saved */
	public DropTracker(CardLibrary cards, CollectionStore store, Clock clock, Consumer<FoundCard> onCard) {
		this.cards = cards;
		this.store = store;
		this.clock = clock;
		this.onCard = onCard;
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
			String profile = profileId == null ? UNKNOWN_PROFILE : profileId;
			Optional<Card> card = cards.findByItemName(drop.item());
			store.add(profile,
					new Drop(clock.instant().truncatedTo(ChronoUnit.SECONDS).toString(), drop.item(), drop.amount(),
							card.map(Card::id).orElse(null), drop.label(), drop.magicFind()));
			card.ifPresent(found -> onCard.accept(
					new FoundCard(found, store.get(profile).dropsOf(found.id()).size())));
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
