package io.github.rxap3r.skyblockcardbook.book;

import io.github.rxap3r.skyblockcardbook.cards.AllCards;
import io.github.rxap3r.skyblockcardbook.cards.Card;
import io.github.rxap3r.skyblockcardbook.cards.CardPage;
import io.github.rxap3r.skyblockcardbook.collection.ProfileCollection;
import java.util.List;
import java.util.stream.Stream;

/** Which cards the book shows at the moment: a page of a tab, or the results of a search. */
public final class BookContents {
	static final int NO_TAB = -1;
	/** Three rows of four cards. A page with more cards goes on over the leaf. */
	public static final int CARDS_ON_A_SHEET = 12;

	/** The tab and page, kept while the game runs, so the book opens where the player left it. */
	static final class Place {
		private int tab;
		private int page;
		private int sheet;
		private boolean missingOnly;
	}

	private final AllCards allCards;
	private final ProfileCollection collection;
	private final Place place;
	private String search = "";
	private int searchSheet;

	BookContents(AllCards allCards, ProfileCollection collection, Place place) {
		this.allCards = allCards;
		this.collection = collection;
		this.place = place;
	}

	boolean isSearching() {
		return !search.isBlank();
	}

	String search() {
		return search;
	}

	void setSearch(String text) {
		search = text;
		searchSheet = 0;
	}

	boolean isMissingOnly() {
		return place.missingOnly;
	}

	void setMissingOnly(boolean missingOnly) {
		place.missingOnly = missingOnly;
		place.sheet = 0;
		searchSheet = 0;
	}

	/** The selected tab, or {@link #NO_TAB} during a search, which goes through all of them. */
	int tab() {
		return isSearching() ? NO_TAB : place.tab;
	}

	void openTab(int tab) {
		search = "";
		place.tab = tab;
		place.page = 0;
		place.sheet = 0;
	}

	/** @param step 1 for the next sheet or page, -1 for the one before */
	void turnPage(int step) {
		int next = sheet() + step;
		if (isSearching()) {
			searchSheet = Math.floorMod(next, sheets());
		} else if (next >= 0 && next < sheets()) {
			place.sheet = next;
		} else {
			place.page = Math.floorMod(place.page + step, pages().size());
			place.sheet = step > 0 ? 0 : sheets() - 1;
		}
	}

	/** Counted from 0. Marking a card can shorten the list while its last sheet is open. */
	int sheet() {
		return Math.min(isSearching() ? searchSheet : place.sheet, sheets() - 1);
	}

	/** At least 1, also without any card. */
	int sheets() {
		return Math.max(1, Math.ceilDiv(allCardsToShow().size(), CARDS_ON_A_SHEET));
	}

	private List<CardPage> pages() {
		return allCards.activities().get(place.tab).pages();
	}

	/** The open page. During a search, the page that was open before. */
	CardPage page() {
		return pages().get(place.page);
	}

	private List<Card> allCardsToShow() {
		return filtered(isSearching() ? allCards.search(search) : page().cards());
	}

	private List<Card> filtered(List<Card> cards) {
		return place.missingOnly ? cards.stream().filter(card -> !collection.has(card.id())).toList() : cards;
	}

	int resultCount() {
		return allCardsToShow().size();
	}

	/** The cards on the open sheet. */
	List<Card> cards() {
		return allCardsToShow().stream().skip((long) sheet() * CARDS_ON_A_SHEET).limit(CARDS_ON_A_SHEET).toList();
	}

	boolean isPageComplete() {
		return !isSearching() && found(page()) == page().cards().size();
	}

	long found(CardPage page) {
		return countFound(page.cards().stream());
	}

	long foundInTotal() {
		return countFound(allCards.cards());
	}

	long total() {
		return allCards.cards().count();
	}

	private long countFound(Stream<Card> cards) {
		return cards.filter(card -> collection.has(card.id())).count();
	}
}
