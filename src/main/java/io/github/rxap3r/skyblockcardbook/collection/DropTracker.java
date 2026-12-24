package io.github.rxap3r.skyblockcardbook.collection;

import io.github.rxap3r.skyblockcardbook.SkyBlockCardBook;
import io.github.rxap3r.skyblockcardbook.cards.Card;
import io.github.rxap3r.skyblockcardbook.cards.AllCards;
import io.github.rxap3r.skyblockcardbook.cards.FoundCard;
import io.github.rxap3r.skyblockcardbook.chat.ChatParser;
import io.github.rxap3r.skyblockcardbook.chat.DropMessage;
import io.github.rxap3r.skyblockcardbook.chat.LootList;
import io.github.rxap3r.skyblockcardbook.pickup.Pickup;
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

	private static final Duration SAME_JOIN = Duration.ofSeconds(3);
	private static final Duration SAME_DROP = Duration.ofSeconds(3);
	/** An announced drop can lie on the ground for a while before the player picks it up. */
	private static final Duration PICKED_UP_LATER = Duration.ofMinutes(5);
	/** Stable for ever: written into the saved history, like the words from chat. */
	private static final String PICKED_UP = "PICKED UP";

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
	private final List<SeenDrop> notPickedUp = new ArrayList<>();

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

	/** An item is new in the inventory. Only items with a card count, and nothing before the profile is known. */
	public void onPickup(Pickup pickup) {
		Optional<Card> card = cards.findByItemName(pickup.item());
		if (card.isEmpty() || profileId == null || wasAnnounced(pickup.item())) {
			return;
		}
		// A stack could also be one the player has had for long, so it only counts for a missing card.
		if (pickup.isSure() || store.get(profileId).dropsOf(card.get().id()).isEmpty()) {
			onDrop(new DropMessage(PICKED_UP, pickup.item(), 1, null, true));
		}
	}

	private boolean wasAnnounced(String item) {
		notPickedUp.removeIf(seen -> seen.time().isBefore(clock.instant().minus(PICKED_UP_LATER)));
		Optional<SeenDrop> announced = notPickedUp.stream()
				.filter(seen -> AllCards.isSameItem(seen.drop().item(), item)).findFirst();
		announced.ifPresent(notPickedUp::remove);
		return announced.isPresent();
	}

	private void onDrop(DropMessage drop) {
		Optional<Card> card = cards.findByItemName(drop.item());
		// Loot lists are full of everyday items, which would only fill up the file.
		if (drop.isLoot() && card.isEmpty() || isRepeated(drop)) {
			return;
		}
		if (!drop.label().equals(PICKED_UP)) {
			notPickedUp.add(new SeenDrop(drop, clock.instant()));
		}
		if (profileId == null) {
			SkyBlockCardBook.LOGGER.warn("{} dropped before the profile was known", drop.item());
		}
		String profile = profileId == null ? ProfileCollection.UNKNOWN_PROFILE : profileId;
		store.add(profile, new Drop(clock.instant().truncatedTo(ChronoUnit.SECONDS).toString(), drop.item(),
				drop.amount(), card.map(Card::id).orElse(null), drop.label(), drop.magicFind()));
		card.ifPresent(found -> onCard.accept(
				new FoundCard(found, store.get(profile).timesFound(found.id()))));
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
		notPickedUp.clear();
		profileId = null;
		profileName = null;
	}

	/** The profile being played, or else the one played last. */
	public ProfileCollection currentCollection() {
		return store.get(Optional.ofNullable(profileId).or(store::latestProfile).orElse(ProfileCollection.UNKNOWN_PROFILE));
	}
}
