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
			// "catacombs" was the page of the lower floors. Some card ids still start with it.
			Map.entry("catacombs", "dungeon"),
			Map.entry("bonzo", "dungeon"),
			Map.entry("scarf", "dungeon"),
			Map.entry("professor", "dungeon"),
			Map.entry("thorn", "dungeon"),
			Map.entry("livid", "dungeon"),
			Map.entry("sadan", "dungeon"),
			Map.entry("necron", "wither_arena"),
			Map.entry("master_mode", "wither_arena"),
			Map.entry("every_floor", "dungeon"),
			Map.entry("dungeon_mobs", "dungeon"),
			Map.entry("dungeon_books", "dungeon"),
			Map.entry("dungeon_armor", "dungeon"),
			Map.entry("kuudra", "kuudra_hollow"),
			Map.entry("kuudra_armor", "kuudra_hollow"),
			Map.entry("water", "ocean"),
			Map.entry("lava", "volcano"),
			Map.entry("special_waters", "swamp"),
			Map.entry("crystal_nucleus", "crystal_cave"),
			Map.entry("mines", "mineshaft"),
			Map.entry("glacite_mineshafts", "ice_cave"),
			Map.entry("spider_den", "spider_den"),
			Map.entry("the_end", "the_end"),
			Map.entry("dragons", "the_end"),
			Map.entry("crimson_isle", "volcano"),
			Map.entry("mythological", "temple"),
			Map.entry("hub_and_park", "forest"),
			Map.entry("galatea", "forest"),
			Map.entry("garden", "garden"),
			Map.entry("gifts", "winter_village"),
			Map.entry("dyes", "rainbow"),
			Map.entry("fish_family", "ocean"),
			Map.entry("odds_and_ends", "hills"));

	private CardScenes() {
	}

	static boolean isKnown(String pageId) {
		return BY_PAGE.containsKey(pageId);
	}

	/** Card ids start with the id of the page they were first on. A card may have moved since then. */
	static String of(Card card) {
		return BY_PAGE.getOrDefault(card.id().split("/")[0], NEW_PAGES);
	}
}
