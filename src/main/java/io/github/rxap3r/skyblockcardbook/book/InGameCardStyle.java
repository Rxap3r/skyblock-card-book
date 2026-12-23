package io.github.rxap3r.skyblockcardbook.book;

import io.github.rxap3r.skyblockcardbook.cards.Card;
import io.github.rxap3r.skyblockcardbook.cards.CardLevel;
import io.github.rxap3r.skyblockcardbook.cards.CardTier;
import io.github.rxap3r.skyblockcardbook.effect.Foil;
import io.github.rxap3r.skyblockcardbook.effect.Tilt;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

/** The default look: a collectible card with a frame and a scene for each tier, and the real item on it. */
public final class InGameCardStyle implements CardStyle {
	private static final int HIGHLIGHT = 0x28FFFFFF;
	private static final int SELECTED = 0xFF86352A;
	private static final int SHADOW = 0x50301C10;
	private static final int GLOW = 0xFFC83C;
	private static final int COUNT = 0xFFFFFFFF;
	private static final int ITEM = 16;
	/** Width of the frame around the picture, and height of the plate below it, with its line. */
	private static final int SMALL_BORDER = 3;
	private static final int SMALL_PLATE = 8;
	private static final int LARGE_BORDER = 5;
	private static final int LARGE_PLATE = 16;

	@Override
	public void drawSmall(GuiGraphicsExtractor graphics, Card card, ItemStack item, int x, int y, CardLook look,
			boolean hovered, boolean selected) {
		if (look.unseen()) {
			drawGlow(graphics, x, y);
		} else if (selected) {
			graphics.outline(x - 2, y - 2, SMALL_WIDTH + 4, SMALL_HEIGHT + 4, SELECTED);
		}
		if (look.owned()) {
			graphics.fill(x + 1, y + SMALL_HEIGHT, x + SMALL_WIDTH - 1, y + SMALL_HEIGHT + 1, SHADOW);
		}
		drawCard(graphics, "small", card, look, x, y, SMALL_WIDTH, SMALL_HEIGHT, SMALL_BORDER, SMALL_PLATE,
				Tilt.NONE);
		drawItem(graphics, item, x + (SMALL_WIDTH - 2 * ITEM) / 2, y + 3, 2, look.owned());
		if (look.timesFound() > 1) {
			Font font = Minecraft.getInstance().font;
			String count = String.valueOf(look.timesFound());
			graphics.text(font, count, x + SMALL_WIDTH - SMALL_BORDER - font.width(count),
					y + SMALL_HEIGHT - SMALL_BORDER - SMALL_PLATE - 9, COUNT);
		}
		if (hovered) {
			graphics.fill(x + 1, y + 1, x + SMALL_WIDTH - 1, y + SMALL_HEIGHT - 1, HIGHLIGHT);
		}
	}

	@Override
	public void drawLarge(GuiGraphicsExtractor graphics, Card card, ItemStack item, int x, int y, CardLook look,
			Tilt tilt) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x + LARGE_WIDTH / 2F, y + LARGE_HEIGHT / 2F);
		graphics.pose().mul(tilt.matrix());
		graphics.pose().translate(-LARGE_WIDTH / 2F, -LARGE_HEIGHT / 2F);
		graphics.fill(3, 4, LARGE_WIDTH + 2, LARGE_HEIGHT + 2, SHADOW);
		drawCard(graphics, "large", card, look, 0, 0, LARGE_WIDTH, LARGE_HEIGHT, LARGE_BORDER, LARGE_PLATE, tilt);
		drawItem(graphics, item, (LARGE_WIDTH - ITEM * 3) / 2, 15, 3, look.owned());
		if (look.owned()) {
			Font font = Minecraft.getInstance().font;
			String tier = card.tier().label();
			graphics.text(font, tier, (LARGE_WIDTH - font.width(tier)) / 2, LARGE_HEIGHT - LARGE_BORDER - 11,
					0xFF000000 | ARGB.srgbLerp(0.4F, card.tier().rgb(), 0xFFFFFF));
		}
		Foil.drawShine(graphics, 0, 0, LARGE_WIDTH, LARGE_HEIGHT, tilt);
		graphics.pose().popMatrix();
	}

	/** Everything below the item, which keeps its own colours. */
	private static void drawCard(GuiGraphicsExtractor graphics, String size, Card card, CardLook look, int x, int y,
			int width, int height, int border, int plate, Tilt tilt) {
		String face = look.owned() ? card.tier().name().toLowerCase(Locale.ROOT) + (look.byHand() ? "_marked" : "")
				: "missing";
		Sprites.draw(graphics, "card/" + size + "_" + face, x, y, width, height);
		if (look.owned() && !look.byHand() && card.tier() == CardTier.HOLO) {
			Foil.drawRainbow(graphics, x + border, y + border, width - 2 * border, height - 2 * border - plate, tilt);
		}
		if (look.level() != CardLevel.PLAIN) {
			Sprites.draw(graphics, "card/" + size + "_" + look.level().key(), x, y, width, height);
		}
	}

	@Override
	public void drawBack(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
		Sprites.draw(graphics, width > SMALL_WIDTH ? "card/large_back" : "card/small_back", x, y, width, height);
	}

	/** A light around the card that slowly gets brighter and darker. */
	private static void drawGlow(GuiGraphicsExtractor graphics, int x, int y) {
		float bright = 0.7F + 0.3F * Mth.sin(Util.getMillis() / 1000F * Mth.PI);
		for (int ring = 1; ring <= 3; ring++) {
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
			// Its shadow on the picture behind it.
			graphics.pose().translate(0.5F, 1);
			Silhouette.draw(() -> graphics.item(item, 0, 0));
			graphics.pose().translate(-0.5F, -1);
			graphics.item(item, 0, 0);
		} else {
			Silhouette.draw(() -> graphics.item(item, 0, 0));
		}
		graphics.pose().popMatrix();
	}
}
