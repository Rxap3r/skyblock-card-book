package io.github.rxap3r.skyblockcardbook.book;

import io.github.rxap3r.skyblockcardbook.cards.Card;
import io.github.rxap3r.skyblockcardbook.cards.CardTier;
import io.github.rxap3r.skyblockcardbook.effect.Foil;
import io.github.rxap3r.skyblockcardbook.effect.Tilt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

/** The default look: an inventory slot in the shape of a card, with the real item and the tier's colour. */
public final class InGameCardStyle implements CardStyle {
	private static final int SLOT = 0xFF8B8B8B;
	private static final int SLOT_DARK = 0xFF373737;
	private static final int SLOT_LIGHT = 0xFFFFFFFF;
	private static final int MISSING_BAND = 0xFF6B6B6B;
	private static final int HIGHLIGHT = 0x80FFFFFF;
	private static final int SELECTED = 0xFF000000;
	private static final int BACK = 0xFF5A3A22;
	private static final int BACK_DARK = 0xFF3B2415;
	private static final int BACK_GOLD = 0xFFD9A441;
	private static final int ITEM = 16;

	@Override
	public void drawSmall(GuiGraphicsExtractor graphics, Card card, ItemStack item, int x, int y, boolean owned,
			boolean hovered, boolean selected) {
		drawFrame(graphics, card, x, y, SMALL_WIDTH, SMALL_HEIGHT, 4, owned);
		drawFoil(graphics, card, x, y, SMALL_WIDTH, SMALL_HEIGHT, owned, Tilt.NONE);
		if (hovered) {
			graphics.fill(x + 1, y + 1, x + SMALL_WIDTH - 1, y + SMALL_HEIGHT - 1, HIGHLIGHT);
		}
		if (selected) {
			graphics.outline(x - 1, y - 1, SMALL_WIDTH + 2, SMALL_HEIGHT + 2, SELECTED);
		}
		drawItem(graphics, item, x + (SMALL_WIDTH - ITEM) / 2, y + 5, 1, owned);
	}

	@Override
	public void drawLarge(GuiGraphicsExtractor graphics, Card card, ItemStack item, int x, int y, boolean owned,
			Tilt tilt) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x + LARGE_WIDTH / 2F, y + LARGE_HEIGHT / 2F);
		graphics.pose().mul(tilt.matrix());
		graphics.pose().translate(-LARGE_WIDTH / 2F, -LARGE_HEIGHT / 2F);
		drawFrame(graphics, card, 0, 0, LARGE_WIDTH, LARGE_HEIGHT, 10, owned);
		drawFoil(graphics, card, 0, 0, LARGE_WIDTH, LARGE_HEIGHT, owned, tilt);
		drawItem(graphics, item, (LARGE_WIDTH - ITEM * 3) / 2, 13, 3, owned);
		Foil.drawShine(graphics, 0, 0, LARGE_WIDTH, LARGE_HEIGHT, tilt);
		graphics.pose().popMatrix();
	}

	/** Drawn below the item, which keeps its own colours. */
	private static void drawFoil(GuiGraphicsExtractor graphics, Card card, int x, int y, int width, int height,
			boolean owned, Tilt tilt) {
		if (owned && card.tier() == CardTier.HOLO) {
			Foil.drawRainbow(graphics, x + 1, y + 1, width - 2, height - 2, tilt);
		}
	}

	/** Like the leather cover of a book, with a golden frame and a diamond in the middle. */
	@Override
	public void drawBack(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
		graphics.fill(x, y, x + width, y + height, SLOT_DARK);
		graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, BACK);
		int inset = width / 8;
		graphics.outline(x + inset, y + inset, width - 2 * inset, height - 2 * inset, BACK_GOLD);
		int size = width / 5;
		for (int row = -size; row <= size; row++) {
			int half = size - Math.abs(row);
			int middleX = x + width / 2;
			int middleY = y + height / 2;
			graphics.fill(middleX - half - 1, middleY + row, middleX + half + 1, middleY + row + 1, BACK_GOLD);
			if (half > 1) {
				graphics.fill(middleX - half + 1, middleY + row, middleX + half - 1, middleY + row + 1, BACK_DARK);
			}
		}
	}

	private static void drawFrame(GuiGraphicsExtractor graphics, Card card, int x, int y, int width, int height,
			int band, boolean owned) {
		int right = x + width;
		int bottom = y + height;
		graphics.fill(x, y, right, bottom, SLOT_LIGHT);
		graphics.fill(x, y, right - 1, bottom - 1, SLOT_DARK);
		graphics.fill(x + 1, y + 1, right - 1, bottom - 1, SLOT);
		int tier = 0xFF000000 | card.tier().rgb();
		graphics.fill(x + 1, bottom - 1 - band, right - 1, bottom - 1, owned ? tier : MISSING_BAND);
		if (owned) {
			graphics.outline(x + 1, y + 1, width - 2, height - 2, tier);
		}
	}

	private static void drawItem(GuiGraphicsExtractor graphics, ItemStack item, int x, int y, int scale,
			boolean owned) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(scale, scale);
		if (owned) {
			graphics.item(item, 0, 0);
		} else {
			Silhouette.draw(() -> graphics.item(item, 0, 0));
		}
		graphics.pose().popMatrix();
	}
}
