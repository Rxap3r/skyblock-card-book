package io.github.rxap3r.skyblockcardbook.book;

import io.github.rxap3r.skyblockcardbook.cards.Card;
import java.util.Map;

/** Which landscape is behind the items of a page. The pictures come from tools/textures/scenes.py. */
final class CardScenes {
	private static final String OTHER_PAGES = "hills";
	private static final Map<String, String> BY_PAGE = Map.of(
			"revenant_horror", "graveyard",
			"tarantula_broodfather", "spider_den",
			"sven_packmaster", "wolf_forest",
			"voidgloom_seraph", "the_end",
			"inferno_demonlord", "nether",
			"riftstalker_bloodfiend", "rift_castle");

	private CardScenes() {
	}

	/** Card ids start with the id of their page. */
	static String of(Card card) {
		return BY_PAGE.getOrDefault(card.id().split("/")[0], OTHER_PAGES);
	}
}
