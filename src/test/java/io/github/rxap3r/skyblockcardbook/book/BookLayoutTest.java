package io.github.rxap3r.skyblockcardbook.book;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BookLayoutTest {
	/** The last column says how many real pixels one pixel of the book gets. */
	@ParameterizedTest
	@CsvSource({
			"1920, 1080, 4, 4", // Full HD, automatic scale
			"1920, 1080, 2, 2", // a chosen smaller scale stays
			"1920, 1017, 4, 3", // a window with a title bar
			"1280, 720, 3, 2",
			"2560, 1440, 5, 5",
			"854, 480, 2, 1.7777778" // the window Minecraft starts with
	})
	void fitsIntoTheWindow(int width, int height, int guiScale, float pixels) {
		float scale = BookLayout.scale(width, height, guiScale);
		assertEquals(pixels, scale * guiScale, 0.001F);
		assertTrue(BookLayout.WIDTH * pixels <= width + 0.01F && BookLayout.HEIGHT * pixels <= height + 0.01F);
	}
}
