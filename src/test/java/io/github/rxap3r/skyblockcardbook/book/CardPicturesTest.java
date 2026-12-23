package io.github.rxap3r.skyblockcardbook.book;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rxap3r.skyblockcardbook.cards.AllCards;
import io.github.rxap3r.skyblockcardbook.cards.Card;
import io.github.rxap3r.skyblockcardbook.cards.CardLevel;
import io.github.rxap3r.skyblockcardbook.cards.CardTier;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

/** The pictures come from a script, so a wrong name or size would only show up in the game. */
class CardPicturesTest {
	private static final String FOLDER = "/assets/skyblock-card-book/textures/gui/sprites/";

	private static BufferedImage picture(String name) throws IOException {
		URL file = CardPicturesTest.class.getResource(FOLDER + name + ".png");
		assertNotNull(file, name);
		return ImageIO.read(file);
	}

	@Test
	void everyCardHasAScene() throws IOException {
		for (Card card : (Iterable<Card>) AllCards.load().activities().stream()
				.flatMap(activity -> activity.pages().stream()).flatMap(page -> page.cards().stream())::iterator) {
			for (String size : List.of("small", "large")) {
				picture("scene/" + size + "_" + CardScenes.of(card) + "_" + card.tier().name().toLowerCase(Locale.ROOT));
			}
		}
	}

	@Test
	void everyPageHasItsOwnScene() {
		AllCards.load().activities().stream().flatMap(activity -> activity.pages().stream())
				.forEach(page -> assertTrue(CardScenes.isKnown(page.id()), page.id()));
	}

	@Test
	void framesHaveTheSizeOfTheirCard() throws IOException {
		for (CardTier tier : CardTier.values()) {
			String name = tier.name().toLowerCase(Locale.ROOT);
			assertSizes(name);
			assertSizes(name + "_marked");
		}
		for (CardLevel level : CardLevel.values()) {
			if (level != CardLevel.PLAIN) {
				assertSizes(level.key());
			}
		}
		assertSizes("missing");
		assertSizes("back");
	}

	private static void assertSizes(String name) throws IOException {
		BufferedImage small = picture("card/small_" + name);
		assertEquals(CardStyle.SMALL_WIDTH + "x" + CardStyle.SMALL_HEIGHT, small.getWidth() + "x" + small.getHeight());
		BufferedImage large = picture("card/large_" + name);
		assertEquals(CardStyle.LARGE_WIDTH + "x" + CardStyle.LARGE_HEIGHT, large.getWidth() + "x" + large.getHeight());
	}
}
