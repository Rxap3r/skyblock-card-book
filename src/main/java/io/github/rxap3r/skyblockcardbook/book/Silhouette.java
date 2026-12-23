package io.github.rxap3r.skyblockcardbook.book;

/**
 * Draws items as a shape in one colour: for missing cards, and for the bright outline of found ones.
 * Minecraft has no way to do that in a menu, so the classes in the mixin package mark the items drawn
 * in here and give them another shader.
 */
public final class Silhouette {
	/** Means that an item is drawn normally. */
	public static final int NONE = 0;

	private static int drawing = NONE;
	private static boolean outline;

	private Silhouette() {
	}

	/** Every item the action draws becomes a shape of this colour. Only called while a menu is drawn. */
	static void draw(int color, Runnable action) {
		drawing = color;
		try {
			action.run();
		} finally {
			drawing = NONE;
		}
	}

	/** Like draw, for a shape that lies behind the item itself. */
	static void drawOutline(int color, Runnable action) {
		outline = true;
		try {
			draw(color, action);
		} finally {
			outline = false;
		}
	}

	public static boolean isOutline() {
		return outline;
	}

	/** The colour for items that are drawn right now, or NONE. */
	public static int color() {
		return drawing;
	}

	/** Implemented by the game's own class for an item in a menu, see GuiItemRenderStateMixin. */
	public interface Marked {
		int skyblockCardBook$shapeColor();
	}
}
