package io.github.rxap3r.skyblockcardbook.book;

import io.github.rxap3r.skyblockcardbook.cards.Card;
import java.util.Map;

/** Which landscape is behind the items of a page. The pictures come from tools/textures. */
final class CardScenes {
	private static final String NEW_PAGES = "hills";
	private static final Map<String, String> BY_PAGE = Map.ofEntries(
			Map.entry("revenant_horror", "graveyard"),
			Map.entry("tarantula_broodfather", "spider_den"),
			Map.entry("sven_packmaster", "wolf_forest"),
			Map.entry("voidgloom_seraph", "the_end"),
			Map.entry("inferno_demonlord", "nether"),
			Map.entry("riftstalker_bloodfiend", "rift_castle"),
			Map.entry("catacombs", "dungeon"),
			Map.entry("sadan", "dungeon"),
			Map.entry("necron", "wither_arena"),
			Map.entry("dungeon_mobs", "dungeon"),
			Map.entry("kuudra", "kuudra_hollow"),
			Map.entry("water", "ocean"),
			Map.entry("lava", "volcano"),
			Map.entry("special_waters", "swamp"),
			Map.entry("crystal_nucleus", "crystal_cave"),
			Map.entry("mines", "mineshaft"),
			Map.entry("glacite_mineshafts", "ice_cave"),
			Map.entry("the_end", "the_end"),
			Map.entry("crimson_isle", "volcano"),
			Map.entry("mythological", "temple"),
			Map.entry("hub_and_park", "forest"),
			Map.entry("galatea", "forest"),
			Map.entry("garden", "garden"),
			Map.entry("gifts", "winter_village"),
			Map.entry("dyes", "rainbow"));

	private CardScenes() {
	}

	static boolean isKnown(String pageId) {
		return BY_PAGE.containsKey(pageId);
	}

	/** Card ids start with the id of their page. */
	static String of(Card card) {
		return BY_PAGE.getOrDefault(card.id().split("/")[0], NEW_PAGES);
	}
}
