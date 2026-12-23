package io.github.rxap3r.skyblockcardbook.book;

import io.github.rxap3r.skyblockcardbook.cards.AllCards;
import io.github.rxap3r.skyblockcardbook.cards.Card;
import io.github.rxap3r.skyblockcardbook.cards.CardLevel;
import io.github.rxap3r.skyblockcardbook.collection.Drop;
import io.github.rxap3r.skyblockcardbook.collection.ProfileCollection;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** The texts about a card: below the large card, and when the mouse is on a small one. */
final class CardDetails {
	private static final String KEY = "skyblock-card-book.card.";

	private final AllCards allCards;
	private final ProfileCollection collection;

	CardDetails(AllCards allCards, ProfileCollection collection) {
		this.allCards = allCards;
		this.collection = collection;
	}

	List<Component> of(Card card) {
		List<Component> lines = new ArrayList<>();
		List<Drop> drops = collection.dropsOf(card.id());
		if (!drops.isEmpty()) {
			lines.add(Component.translatable(KEY + "first_found", date(drops.getFirst().time())));
			lines.add(Component.translatable(KEY + "times_dropped", collection.timesFound(card.id())));
		} else {
			lines.add(collection.markOf(card.id())
					.map(mark -> Component.translatable(KEY + "marked", date(mark.time())))
					.orElseGet(() -> Component.translatable(KEY + "missing")));
		}
		collection.bestMagicFind(card.id()).ifPresent(magicFind -> lines
				.add(Component.translatable(KEY + "best_magic_find", Math.round(magicFind))));
		lines.add(Component.translatable(KEY + "chance", card.oddsText()));
		return lines;
	}

	List<Component> tooltip(Card card) {
		List<Component> lines = new ArrayList<>(List.of(
				CardText.name(card),
				source(card).withStyle(ChatFormatting.GRAY),
				Component.translatable(KEY + "chance", card.chanceText()).withStyle(ChatFormatting.GRAY)));
		if (collection.has(card.id())) {
			lines.add(level(CardLevel.of(collection.timesFound(card.id()))).withStyle(ChatFormatting.GRAY));
		}
		lines.add(CardText.tier(card));
		return lines;
	}

	private MutableComponent source(Card card) {
		return card.source() == null
				? Component.translatable(KEY + "source", allCards.pageOf(card).name(), card.bossTiers())
				: Component.translatable(KEY + "other_source", card.source());
	}

	/** For example "Frame: Iron (Gold after 10 drops)". */
	private static MutableComponent level(CardLevel level) {
		Component name = Component.translatable(KEY + "frame." + level.key());
		return level.next()
				.map(next -> Component.translatable(KEY + "frame.next", name,
						Component.translatable(KEY + "frame." + next.key()), next.timesFound()))
				.orElseGet(() -> Component.translatable(KEY + "frame", name));
	}

	private static String date(String time) {
		try {
			return DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT).withZone(ZoneId.systemDefault())
					.format(Instant.parse(time));
		} catch (DateTimeParseException e) {
			return time;
		}
	}
}
