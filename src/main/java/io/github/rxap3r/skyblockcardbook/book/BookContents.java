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
	/** Four rows of six cards. */
	static final int CARDS_ON_A_PAGE = 24;

	/** The tab and page, kept while the game runs, so the book opens where the player left it. */
	static final class Place {
		private int tab;
		private int page;
		private boolean missingOnly;
	}

	private final AllCards allCards;
	private final ProfileCollection collection;
	private final Place place;
	private String search = "";
	private int searchPage;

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
		searchPage = 0;
	}

	boolean isMissingOnly() {
		return place.missingOnly;
	}

	void setMissingOnly(boolean missingOnly) {
		place.missingOnly = missingOnly;
		searchPage = 0;
	}

	/** The selected tab, or {@link #NO_TAB} during a search, which goes through all of them. */
	int tab() {
		return isSearching() ? NO_TAB : place.tab;
	}

	void openTab(int tab) {
		search = "";
		place.tab = tab;
		place.page = 0;
	}

	void turnPage(int step) {
		if (isSearching()) {
			searchPage = Math.floorMod(searchPage + step, searchPages());
		} else {
			place.page = Math.floorMod(place.page + step, pages().size());
		}
	}

	private List<CardPage> pages() {
		return allCards.activities().get(place.tab).pages();
	}

	/** The open page. During a search, the page that was open before. */
	CardPage page() {
		return pages().get(place.page);
	}

	private List<Card> results() {
		return filtered(allCards.search(search));
	}

	private List<Card> filtered(List<Card> cards) {
		return place.missingOnly ? cards.stream().filter(card -> !collection.has(card.id())).toList() : cards;
	}

	int resultCount() {
		return results().size();
	}

	/** At least 1, also without any result. */
	private int searchPages() {
		return Math.max(1, Math.ceilDiv(resultCount(), CARDS_ON_A_PAGE));
	}

	List<Card> cards() {
		if (!isSearching()) {
			return filtered(page().cards());
		}
		// Marking a card can shorten the results while their last page is open.
		searchPage = Math.min(searchPage, searchPages() - 1);
		return results().stream().skip((long) searchPage * CARDS_ON_A_PAGE).limit(CARDS_ON_A_PAGE).toList();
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
