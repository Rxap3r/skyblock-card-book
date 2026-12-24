package io.github.rxap3r.skyblockcardbook.book;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rxap3r.skyblockcardbook.cards.AllCards;
import io.github.rxap3r.skyblockcardbook.cards.Card;
import io.github.rxap3r.skyblockcardbook.collection.MarkedCard;
import io.github.rxap3r.skyblockcardbook.collection.ProfileCollection;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class BookContentsTest {
	private final AllCards cards = AllCards.load();
	private final BookContents.Place place = new BookContents.Place();

	private BookContents bookWith(Stream<String> owned) {
		return new BookContents(cards, new ProfileCollection("a", "Apple", List.of(),
				owned.map(card -> new MarkedCard(card, "2026-01-31T18:00:00Z")).toList(), List.of()), place);
	}

	private static List<String> names(BookContents book) {
		return book.cards().stream().map(Card::name).toList();
	}

	@Test
	void searchGoesThroughAllTabs() {
		BookContents book = bookWith(Stream.empty());
		book.setSearch("warden HEART");
		assertEquals(List.of("Warden Heart"), names(book));
		book.setSearch("necron's h");
		assertEquals(List.of("Necron's Handle"), names(book));
		assertEquals(BookContents.NO_TAB, book.tab());
		book.setSearch("no such card");
		assertEquals(List.of(), book.cards());
	}

	private static List<String> namesOnAllSheets(BookContents book) {
		return IntStream.range(0, book.sheets()).boxed().flatMap(sheet -> {
			List<String> names = names(book);
			book.turnPage(1);
			return names.stream();
		}).toList();
	}

	@Test
	void searchFindsWhatABossDrops() {
		BookContents book = bookWith(Stream.empty());
		book.setSearch("voidgloom");
		assertTrue(namesOnAllSheets(book).contains("Judgement Core"));
		book.setSearch("sadan");
		assertTrue(namesOnAllSheets(book).contains("Giant's Sword"));
	}

	@Test
	void manyResultsGetSeveralPages() {
		BookContents book = bookWith(Stream.empty());
		book.setSearch("e");
		List<Card> first = book.cards();
		assertEquals(BookContents.CARDS_ON_A_SHEET, first.size());
		book.turnPage(1);
		assertFalse(book.cards().contains(first.getFirst()));
		book.turnPage(-1);
		assertEquals(first, book.cards());
		book.turnPage(-1);
		assertFalse(book.cards().isEmpty());
	}

	@Test
	void openingATabEndsTheSearch() {
		BookContents book = bookWith(Stream.empty());
		book.setSearch("heart");
		book.openTab(1);
		assertFalse(book.isSearching());
		assertEquals(cards.activities().get(1).pages().getFirst().cards(), book.cards());
	}

	@Test
	void missingOnlyHidesCollectedCards() {
		BookContents book = bookWith(Stream.of("revenant_horror/warden_heart"));
		book.setMissingOnly(true);
		assertFalse(names(book).contains("Warden Heart"));
		assertEquals(book.page().cards().size() - 1, book.cards().size());
		book.setSearch("warden heart");
		assertEquals(List.of(), book.cards());
	}

	@Test
	void countsTheWholeBook() {
		BookContents book = bookWith(Stream.of("revenant_horror/warden_heart", "a_card/that_is_gone"));
		assertEquals(1, book.foundInTotal());
		assertEquals(635, book.total());
	}

	@Test
	void pageIsCompleteWithTheLastCard() {
		List<String> page = cards.activities().getFirst().pages().getFirst().cards().stream().map(Card::id).toList();
		assertFalse(bookWith(page.stream().skip(1)).isPageComplete());
		assertTrue(bookWith(page.stream()).isPageComplete());
	}

	/** Forwards and backwards through a whole tab, and every card is shown once. */
	@Test
	void longPagesGoOnOverTheLeaf() {
		BookContents book = bookWith(Stream.empty());
		book.openTab(1);
		List<Card> all = cards.activities().get(1).pages().stream().flatMap(page -> page.cards().stream()).toList();
		List<Card> shown = new ArrayList<>();
		int turned = 0;
		do {
			shown.addAll(book.cards());
			book.turnPage(1);
			turned++;
		} while (shown.size() < all.size());
		assertEquals(all, shown);
		assertEquals(all.getFirst(), book.cards().getFirst());
		book.turnPage(-1);
		assertEquals(all.getLast(), book.cards().getLast());
		assertTrue(turned > cards.activities().get(1).pages().size());
	}
}
