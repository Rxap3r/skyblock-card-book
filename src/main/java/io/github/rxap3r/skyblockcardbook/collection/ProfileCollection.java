package io.github.rxap3r.skyblockcardbook.collection;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;

/** Everything collected on one SkyBlock profile, oldest drop first. */
public final class ProfileCollection {
	private final String profileId;
	private String profileName;
	private final List<Drop> drops;

	public ProfileCollection(String profileId, String profileName, List<Drop> drops) {
		this.profileId = profileId;
		this.profileName = profileName;
		this.drops = new ArrayList<>(drops);
	}

	public String profileId() {
		return profileId;
	}

	/** For example "Apple", or null if the game hasn't told us yet. */
	public String profileName() {
		return profileName;
	}

	void setProfileName(String name) {
		this.profileName = name;
	}

	void add(Drop drop) {
		drops.add(drop);
	}

	public List<Drop> drops() {
		return List.copyOf(drops);
	}

	public List<Drop> dropsOf(String cardId) {
		return drops.stream().filter(drop -> cardId.equals(drop.card())).toList();
	}

	public boolean has(String cardId) {
		return drops.stream().anyMatch(drop -> cardId.equals(drop.card()));
	}

	public OptionalDouble bestMagicFind(String cardId) {
		return dropsOf(cardId).stream().map(Drop::magicFind).filter(Objects::nonNull)
				.mapToDouble(Double::doubleValue).max();
	}
}
