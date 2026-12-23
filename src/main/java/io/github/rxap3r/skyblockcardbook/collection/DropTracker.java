package io.github.rxap3r.skyblockcardbook.collection;

import io.github.rxap3r.skyblockcardbook.SkyBlockCardBook;
import io.github.rxap3r.skyblockcardbook.cards.Card;
import io.github.rxap3r.skyblockcardbook.cards.AllCards;
import io.github.rxap3r.skyblockcardbook.cards.FoundCard;
import io.github.rxap3r.skyblockcardbook.chat.ChatParser;
import io.github.rxap3r.skyblockcardbook.chat.DropMessage;
import io.github.rxap3r.skyblockcardbook.chat.LootList;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/** Follows the game's messages: which profile is being played, and what drops on it. */
public final class DropTracker {
	/** Collects drops from before the game said which profile is played, so none is lost. */
	static final String UNKNOWN_PROFILE = "unassigned";

	private static final Duration SAME_JOIN = Duration.ofSeconds(3);
	private static final Duration SAME_DROP = Duration.ofSeconds(3);

	private record SeenDrop(DropMessage drop, Instant time) {
	}

	private final AllCards cards;
	private final CollectionStore store;
	private final Clock clock;
	private final Consumer<FoundCard> onCard;
	private String profileId;
	private String profileName;
	private Instant idSeen = Instant.MIN;
	private final LootList loot = new LootList();
	private final List<SeenDrop> recent = new ArrayList<>();

	/** @param onCard told about every drop that has a card, once it is saved */
	public DropTracker(AllCards cards, CollectionStore store, Clock clock, Consumer<FoundCard> onCard) {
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
		loot.read(ChatParser.withoutColors(rawMessage)).or(() -> ChatParser.drop(message, playerName))
				.ifPresent(this::onDrop);
	}

	private void onDrop(DropMessage drop) {
		Optional<Card> card = cards.findByItemName(drop.item());
		// Loot lists are full of everyday items, which would only fill up the file.
		if (drop.isLoot() && card.isEmpty() || isRepeated(drop)) {
			return;
		}
		if (profileId == null) {
			SkyBlockCardBook.LOGGER.warn("{} dropped before the profile was known", drop.item());
		}
		String profile = profileId == null ? UNKNOWN_PROFILE : profileId;
		store.add(profile, new Drop(clock.instant().truncatedTo(ChronoUnit.SECONDS).toString(), drop.item(),
				drop.amount(), card.map(Card::id).orElse(null), drop.label(), drop.magicFind()));
		card.ifPresent(found -> onCard.accept(
				new FoundCard(found, store.get(profile).dropsOf(found.id()).size())));
	}

	/**
	 * The game can announce one drop in two ways, for example in the loot list and as a rare reward. The
	 * same words twice are two drops.
	 */
	private boolean isRepeated(DropMessage drop) {
		Instant now = clock.instant();
		recent.removeIf(seen -> seen.time().isBefore(now.minus(SAME_DROP)));
		for (SeenDrop seen : recent) {
			if (!seen.drop().label().equals(drop.label()) && AllCards.isSameItem(seen.drop().item(), drop.item())) {
				// A third announcement belongs to the next drop.
				recent.remove(seen);
				return true;
			}
		}
		recent.add(new SeenDrop(drop, now));
		return false;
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
		loot.stop();
		profileId = null;
		profileName = null;
	}

	/** The profile being played, or else the one played last. */
	public ProfileCollection currentCollection() {
		return store.get(Optional.ofNullable(profileId).or(store::latestProfile).orElse(UNKNOWN_PROFILE));
	}
}
