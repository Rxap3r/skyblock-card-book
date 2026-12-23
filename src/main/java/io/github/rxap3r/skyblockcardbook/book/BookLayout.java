package io.github.rxap3r.skyblockcardbook.book;

/** Where everything is in the book, in pixels of the menu from the upper left corner of its area. */
final class BookLayout {
	/** The area that holds the book, its tabs and the buttons above it. */
	static final int WIDTH = 480;
	static final int HEIGHT = 270;

	static final int COVER_Y = 20;
	static final int COVER_HEIGHT = 250;

	static final int TABS_X = 24;

	static final int TOOLS_Y = 9;
	static final int TOOLS_HEIGHT = 15;
	static final int SEARCH_X = 250;
	static final int SEARCH_WIDTH = 84;
	static final int MISSING_X = 338;
	static final int MISSING_WIDTH = 50;
	static final int SETTINGS_X = 392;
	static final int SETTINGS_WIDTH = 54;

	static final int LEFT_PAGE_X = 30;
	static final int LEFT_PAGE_WIDTH = 194;
	static final int HEADING_Y = 41;
	static final int BAR_Y = 52;

	static final int COLUMNS = 4;
	private static final int GRID_X = 31;
	private static final int GRID_Y = 62;
	private static final int COLUMN = 50;
	private static final int ROW = 62;

	static final int PAGE_CORNER = 20;
	static final int PREVIOUS_X = 19;
	static final int NEXT_X = 441;
	static final int PAGE_CORNER_Y = 234;

	static final int RIGHT_PAGE_MIDDLE = 350;
	static final int LARGE_CARD_X = RIGHT_PAGE_MIDDLE - CardStyle.LARGE_WIDTH / 2;
	static final int LARGE_CARD_Y = 40;

	private BookLayout() {
	}

	/**
	 * How large the book is drawn, compared to other menus. It is smaller only if it doesn't fit, and
	 * then keeps whole screen pixels where possible, so that the pixel art stays sharp.
	 *
	 * @param windowWidth  in real pixels, like the height
	 * @param guiScale     real pixels for each pixel of a menu
	 */
	static float scale(int windowWidth, int windowHeight, int guiScale) {
		float fits = Math.min(windowWidth / (float) WIDTH, windowHeight / (float) HEIGHT);
		if (fits >= guiScale) {
			return 1;
		}
		return (fits >= 2 ? (int) fits : fits) / guiScale;
	}

	static int cardX(int index) {
		return GRID_X + index % COLUMNS * COLUMN;
	}

	static int cardY(int index) {
		return GRID_Y + index / COLUMNS * ROW;
	}

	static boolean isInside(double x, double y, int left, int top, int width, int height) {
		return x >= left && x < left + width && y >= top && y < top + height;
	}
}
