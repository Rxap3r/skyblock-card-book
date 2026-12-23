package io.github.rxap3r.skyblockcardbook.cards;

import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** All cards of one activity, read from its card list file. */
public final class CardLibrary {
	private final String name;
	private final String icon;
	private final List<CardPage> pages;
	private final Map<String, Card> byName = new HashMap<>();

	private CardLibrary(CardFile file) {
		this.name = file.name();
		this.icon = file.icon();
		this.pages = List.copyOf(file.pages());
		for (CardPage page : pages) {
			for (Card card : page.cards()) {
				addName(card.name(), card);
				card.aliases().forEach(alias -> addName(alias, card));
			}
		}
	}

	private record CardFile(String activity, String name, String icon, List<CardPage> pages) {
	}

	/** Reads a card list that is part of the mod, for example "slayer". */
	public static CardLibrary load(String activity) {
		String path = "/assets/skyblock-card-book/cards/" + activity + ".json";
		try (var in = CardLibrary.class.getResourceAsStream(path)) {
			if (in == null) {
				throw new IllegalStateException("The card list " + path + " is missing from the mod file");
			}
			try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
				return new CardLibrary(new Gson().fromJson(reader, CardFile.class));
			}
		} catch (IOException e) {
			throw new IllegalStateException("The card list " + path + " can't be read", e);
		}
	}

	private void addName(String itemName, Card card) {
		Card other = byName.put(simplify(itemName), card);
		if (other != null) {
			throw new IllegalStateException("Two cards share the name " + itemName);
		}
	}

	/** Only letters and digits count, so symbols and spacing around a name don't matter. */
	static String simplify(String itemName) {
		return itemName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
	}

	public Optional<Card> findByItemName(String itemName) {
		return Optional.ofNullable(byName.get(simplify(itemName)));
	}

	public String name() {
		return name;
	}

	/** The vanilla item on the tab. */
	public String icon() {
		return icon;
	}

	public List<CardPage> pages() {
		return pages;
	}
}
