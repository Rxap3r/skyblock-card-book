package io.github.rxap3r.skyblockcardbook.book;

import io.github.rxap3r.skyblockcardbook.cards.Card;
import io.github.rxap3r.skyblockcardbook.cards.CardTier;
import io.github.rxap3r.skyblockcardbook.effect.Foil;
import io.github.rxap3r.skyblockcardbook.effect.Tilt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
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
	private static final int GLOW = 0xFFF6A0;
	private static final int ITEM = 16;

	@Override
	public void drawSmall(GuiGraphicsExtractor graphics, Card card, ItemStack item, int x, int y, CardLook look,
			boolean hovered, boolean selected) {
		drawFrame(graphics, card, x, y, SMALL_WIDTH, SMALL_HEIGHT, 4, look);
		drawFoil(graphics, card, x, y, SMALL_WIDTH, SMALL_HEIGHT, look, Tilt.NONE);
		drawCorners(graphics, look, x, y, SMALL_WIDTH, SMALL_HEIGHT, 7, 2);
		if (hovered) {
			graphics.fill(x + 1, y + 1, x + SMALL_WIDTH - 1, y + SMALL_HEIGHT - 1, HIGHLIGHT);
		}
		if (look.unseen()) {
			drawGlow(graphics, x, y);
		} else if (selected) {
			graphics.outline(x - 1, y - 1, SMALL_WIDTH + 2, SMALL_HEIGHT + 2, SELECTED);
		}
		drawItem(graphics, item, x + (SMALL_WIDTH - ITEM) / 2, y + 5, 1, look.owned());
	}

	@Override
	public void drawLarge(GuiGraphicsExtractor graphics, Card card, ItemStack item, int x, int y, CardLook look,
			Tilt tilt) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x + LARGE_WIDTH / 2F, y + LARGE_HEIGHT / 2F);
		graphics.pose().mul(tilt.matrix());
		graphics.pose().translate(-LARGE_WIDTH / 2F, -LARGE_HEIGHT / 2F);
		drawFrame(graphics, card, 0, 0, LARGE_WIDTH, LARGE_HEIGHT, 10, look);
		drawFoil(graphics, card, 0, 0, LARGE_WIDTH, LARGE_HEIGHT, look, tilt);
		drawCorners(graphics, look, 0, 0, LARGE_WIDTH, LARGE_HEIGHT, 18, 4);
		drawItem(graphics, item, (LARGE_WIDTH - ITEM * 3) / 2, 13, 3, look.owned());
		Foil.drawShine(graphics, 0, 0, LARGE_WIDTH, LARGE_HEIGHT, tilt);
		graphics.pose().popMatrix();
	}

	/** Only for real drops. Drawn below the item, which keeps its own colours. */
	private static void drawFoil(GuiGraphicsExtractor graphics, Card card, int x, int y, int width, int height,
			CardLook look, Tilt tilt) {
		if (look.owned() && !look.byHand() && card.tier() == CardTier.HOLO) {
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
			int band, CardLook look) {
		int right = x + width;
		int bottom = y + height;
		graphics.fill(x, y, right, bottom, SLOT_LIGHT);
		graphics.fill(x, y, right - 1, bottom - 1, SLOT_DARK);
		graphics.fill(x + 1, y + 1, right - 1, bottom - 1, SLOT);
		int tier = 0xFF000000 | card.tier().rgb();
		graphics.fill(x + 1, bottom - 1 - band, right - 1, bottom - 1,
				look.owned() && !look.byHand() ? tier : MISSING_BAND);
		if (look.byHand()) {
			// A dashed band: the card is there, but nobody saw it drop.
			for (int dash = x + 1 + band / 2; dash + band / 2 < right; dash += band) {
				graphics.fill(dash, bottom - 1 - band, dash + band / 2, bottom - 1, tier);
			}
		} else if (look.owned()) {
			graphics.outline(x + 1, y + 1, width - 2, height - 2, tier);
		}
	}

	/** Metal corners, like on the cover of an old book. */
	private static void drawCorners(GuiGraphicsExtractor graphics, CardLook look, int x, int y, int width,
			int height, int length, int thickness) {
		int metal = switch (look.level()) {
			case PLAIN -> 0;
			case IRON -> 0xFFECECEC;
			case GOLD -> 0xFFFFD83D;
			case DIAMOND -> 0xFF5DECF5;
		};
		if (metal == 0) {
			return;
		}
		for (int corner = 0; corner < 4; corner++) {
			boolean atRight = corner % 2 == 1;
			boolean atBottom = corner > 1;
			drawCorner(graphics, x, y, width, height, length + 1, thickness + 1, atRight, atBottom, SLOT_DARK);
			drawCorner(graphics, x, y, width, height, length, thickness, atRight, atBottom, metal);
		}
	}

	private static void drawCorner(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int length,
			int thickness, boolean atRight, boolean atBottom, int color) {
		int left = atRight ? x + width - length : x;
		int top = atBottom ? y + height - thickness : y;
		graphics.fill(left, top, left + length, top + thickness, color);
		left = atRight ? x + width - thickness : x;
		top = atBottom ? y + height - length : y;
		graphics.fill(left, top, left + thickness, top + length, color);
	}

	/** A light around the card that slowly gets brighter and darker. */
	private static void drawGlow(GuiGraphicsExtractor graphics, int x, int y) {
		float bright = 0.65F + 0.35F * Mth.sin(Util.getMillis() / 1000F * Mth.PI);
		for (int ring = 1; ring <= 2; ring++) {
			int color = ARGB.color(Math.round(255 * bright / ring), GLOW);
			graphics.outline(x - ring, y - ring, SMALL_WIDTH + 2 * ring, SMALL_HEIGHT + 2 * ring, color);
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
