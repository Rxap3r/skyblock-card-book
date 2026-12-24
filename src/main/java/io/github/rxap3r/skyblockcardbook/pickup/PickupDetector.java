package io.github.rxap3r.skyblockcardbook.pickup;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Finds out what the player picked up, by comparing the inventory with what was in it before. Many drops, such
 * as dragon armor, are never announced in chat.
 */
final class PickupDetector {
	enum Source {
		/** Nothing is open: a new item was picked up. */
		WORLD,
		/** The reward chest of a dungeon or of Kuudra: a new item was bought from it, which counts as a drop. */
		REWARD_CHEST,
		/** Any other menu, or just joined: a new item was bought, traded, crafted or taken out of storage. */
		OTHER
	}

	private final Set<String> seenItems = new HashSet<>();
	/** The most the player had of each item, so using some and getting them back is nothing new. */
	private final Map<String, Integer> most = new HashMap<>();

	List<Pickup> update(List<HeldItem> inventory, Source source) {
		List<Pickup> found = new ArrayList<>();
		Map<String, Integer> counts = new HashMap<>();
		for (HeldItem item : inventory) {
			if (item.uuid() == null) {
				counts.merge(item.name(), item.count(), Integer::sum);
			} else if (seenItems.add(item.uuid())) {
				found.add(new Pickup(item.name(), true));
			}
		}
		counts.forEach((name, count) -> {
			if (count > most.getOrDefault(name, 0)) {
				most.put(name, count);
				found.add(new Pickup(name, source == Source.REWARD_CHEST));
			}
		});
		return source == Source.OTHER ? List.of() : found;
	}
}
