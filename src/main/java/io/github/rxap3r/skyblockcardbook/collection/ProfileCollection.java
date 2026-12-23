package io.github.rxap3r.skyblockcardbook.collection;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;

/** Everything collected on one SkyBlock profile, oldest drop first. Changed only through {@link CollectionStore}. */
public final class ProfileCollection {
	/** The profile id for drops from before the game has told us the profile. */
	static final String UNKNOWN_PROFILE = "unassigned";

	private final String profileId;
	private String profileName;
	private final List<Drop> drops = new ArrayList<>();
	private final List<MarkedCard> marked;
	private final Set<String> unseen;
	/** The book asks for every card many times a second, so it can't go through all drops each time. */
	private final Map<String, List<Drop>> byCard = new HashMap<>();

	public ProfileCollection(String profileId, String profileName, List<Drop> drops, List<MarkedCard> marked,
			List<String> unseen) {
		this.profileId = profileId;
		this.profileName = profileName;
		this.marked = new ArrayList<>(marked);
		this.unseen = new LinkedHashSet<>(unseen);
		drops.forEach(this::addToHistory);
	}

	static ProfileCollection empty(String profileId) {
		return new ProfileCollection(profileId, null, List.of(), List.of(), List.of());
	}

	public String profileId() {
		return profileId;
	}

	/** False until the player has joined SkyBlock once. */
	public boolean isOfAProfile() {
		return !profileId.equals(UNKNOWN_PROFILE);
	}

	/** For example "Apple", or null if the game hasn't told us yet. */
	public String profileName() {
		return profileName;
	}

	void setProfileName(String name) {
		this.profileName = name;
	}

	void add(Drop drop) {
		if (drop.card() != null && !has(drop.card())) {
			unseen.add(drop.card());
		}
		addToHistory(drop);
	}

	private void addToHistory(Drop drop) {
		drops.add(drop);
		if (drop.card() != null) {
			byCard.computeIfAbsent(drop.card(), card -> new ArrayList<>()).add(drop);
		}
	}

	void mark(MarkedCard card) {
		marked.add(card);
	}

	void unmark(String cardId) {
		marked.removeIf(card -> card.card().equals(cardId));
	}

	/** @return false if the player has looked at the card before */
	boolean see(String cardId) {
		return unseen.remove(cardId);
	}

	public List<Drop> drops() {
		return List.copyOf(drops);
	}

	public List<MarkedCard> marked() {
		return List.copyOf(marked);
	}

	public List<String> unseen() {
		return List.copyOf(unseen);
	}

	public List<Drop> dropsOf(String cardId) {
		return List.copyOf(byCard.getOrDefault(cardId, List.of()));
	}

	public Optional<MarkedCard> markOf(String cardId) {
		return marked.stream().filter(card -> card.card().equals(cardId)).findFirst();
	}

	/** Dropped, or marked by hand. */
	public boolean has(String cardId) {
		return timesFound(cardId) > 0;
	}

	/** All drops, and one more if the card is marked by hand. */
	public int timesFound(String cardId) {
		return byCard.getOrDefault(cardId, List.of()).size() + (markOf(cardId).isPresent() ? 1 : 0);
	}

	/** The card is in the book, and the player hasn't looked at it there. */
	public boolean isUnseen(String cardId) {
		return unseen.contains(cardId);
	}

	public OptionalDouble bestMagicFind(String cardId) {
		return dropsOf(cardId).stream().map(Drop::magicFind).filter(Objects::nonNull)
				.mapToDouble(Double::doubleValue).max();
	}
}
