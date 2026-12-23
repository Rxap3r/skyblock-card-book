package io.github.rxap3r.skyblockcardbook.book;

/**
 * Draws items as a dark shape. Minecraft has no way to tint an item in a menu, so the two classes in
 * the mixin package mark the items drawn in here and darken them. If a Minecraft update breaks that,
 * missing cards show the normal item.
 */
public final class Silhouette {
	/** Black keeps only the shape of the item. It is half transparent, so it looks printed on the paper. */
	public static final int COLOR = 0x8C000000;

	private static boolean drawing;

	private Silhouette() {
	}

	/** Every item the action draws becomes a silhouette. Only called while a menu is drawn. */
	static void draw(Runnable action) {
		drawing = true;
		try {
			action.run();
		} finally {
			drawing = false;
		}
	}

	public static boolean isDrawing() {
		return drawing;
	}

	/** Implemented by the game's own class for an item in a menu, see GuiItemRenderStateMixin. */
	public interface Marked {
		boolean skyblockCardBook$isSilhouette();
	}
}
