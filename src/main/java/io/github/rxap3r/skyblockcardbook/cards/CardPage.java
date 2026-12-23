package io.github.rxap3r.skyblockcardbook.cards;

import java.util.List;

/** One page of the book: all cards of a boss or area. */
public record CardPage(String id, String name, List<Card> cards) {
}
