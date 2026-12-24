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
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

/** The default look: a collectible card with a frame and a scene for each tier, and the real item on it. */
public final class InGameCardStyle implements CardStyle {
	private static final int HIGHLIGHT = 0x20FFFFFF;
	private static final int SHADOW = 0x283A1E0A;
	private static final int GLOW = 0xFFB42E;
	private static final int GLOW_EDGE = 0xFFFFF3B0;
	/** Brown and half transparent, so that a missing item looks printed on the paper. */
	private static final int PRINTED = 0x8C6E4E2A;
	private static final int BADGE = 0xFFF0B83C;
	private static final int BADGE_LIGHT = 0xFFFFF0B0;
	private static final int BADGE_TEXT = 0xFF3A1D06;
	/** How far a card rises while the mouse is on it. */
	private static final int LIFT = 2;
	private static final int ITEM = 16;

	/** Width of the frame around the picture, and height of the plate below it. */
	private static final int SMALL_BORDER = 3;
	private static final int SMALL_PLATE = 7;
	private static final int LARGE_BORDER = 7;
	private static final int LARGE_PLATE = 28;

	/** The bright colour of each tier, for the outline of the item and the name. */
	private static int light(CardTier tier) {
		return switch (tier) {
			case COMMON -> 0xFFF3E0;
			case UNCOMMON -> 0xEFFFE4;
			case RARE -> 0xF0FCFF;
			case VERY_RARE -> 0xF8E8FF;
			case INSANE -> 0xFFE9A8;
			case HOLO -> 0xFFFBE0;
		};
	}

	@Override
	public void drawSmall(GuiGraphicsExtractor graphics, Card card, ItemStack item, int x, int y, CardLook look,
			boolean hovered, boolean selected) {
		int top = hovered && look.owned() ? y - LIFT : y;
		if (look.owned()) {
			for (int i = 0; i < 3; i++) {
				graphics.fill(x + 1 + i, y + 3, x + SMALL_WIDTH + 1 + i, y + SMALL_HEIGHT + 2, SHADOW);
			}
		}
		if (selected || look.unseen()) {
			drawGlow(graphics, x, top, selected ? 1 : 0.7F + 0.3F * Mth.sin(Util.getMillis() / 1000F * Mth.PI));
		}
		drawCard(graphics, "small", card, look, x, top, SMALL_WIDTH, SMALL_HEIGHT, SMALL_BORDER, SMALL_PLATE,
				Tilt.NONE);
		drawItem(graphics, card, item, x + (SMALL_WIDTH - 2 * ITEM) / 2, top + 6, 2, look.owned());
		if (look.timesFound() > 1) {
			drawCount(graphics, x + SMALL_WIDTH + 1, top - 3, look.timesFound());
		}
		if (look.unseen()) {
			Sprites.draw(graphics, "book/new", x - 3, top - 3, 7, 7);
		}
		if (hovered) {
			graphics.fill(x + 1, top + 1, x + SMALL_WIDTH - 1, top + SMALL_HEIGHT - 1, HIGHLIGHT);
		}
	}

	/** A small golden sign on the upper right corner, for example "x4". */
	private static void drawCount(GuiGraphicsExtractor graphics, int right, int y, int count) {
		Font font = Minecraft.getInstance().font;
		String text = "x" + count;
		int x = right - font.width(text) - 3;
		graphics.fill(x, y, right, y + 11, BookText.INK);
		graphics.fill(x + 1, y + 1, right - 1, y + 10, BADGE);
		graphics.fill(x + 1, y + 1, right - 1, y + 2, BADGE_LIGHT);
		graphics.text(font, text, x + 2, y + 2, BADGE_TEXT, false);
	}

	@Override
	public void drawLarge(GuiGraphicsExtractor graphics, Card card, ItemStack item, int x, int y, CardLook look,
			Tilt tilt) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x + LARGE_WIDTH / 2F, y + LARGE_HEIGHT / 2F);
		graphics.pose().mul(tilt.matrix());
		graphics.pose().translate(-LARGE_WIDTH / 2F, -LARGE_HEIGHT / 2F);
		if (look.owned()) {
			for (int i = 0; i < 4; i++) {
				graphics.fill(3 + i, 5 + i, LARGE_WIDTH + 1 + i, LARGE_HEIGHT + 1 + i, SHADOW);
			}
		}
		drawCard(graphics, "large", card, look, 0, 0, LARGE_WIDTH, LARGE_HEIGHT, LARGE_BORDER, LARGE_PLATE, tilt);
		drawItem(graphics, card, item, (LARGE_WIDTH - ITEM * 4) / 2, 18, 4, look.owned());
		int middle = LARGE_WIDTH / 2;
		int plate = LARGE_HEIGHT - LARGE_BORDER - LARGE_PLATE;
		if (look.owned()) {
			BookText.title(graphics, Component.literal(card.name()), middle, plate + 11, LARGE_WIDTH - 18,
					ARGB.opaque(light(card.tier())));
		} else {
			BookText.title(graphics, Component.literal(card.name()).withoutShadow(), middle, plate + 14,
					LARGE_WIDTH - 18, BookText.INK_LIGHT);
		}
		Foil.drawShine(graphics, 0, 0, LARGE_WIDTH, LARGE_HEIGHT, tilt);
		graphics.pose().popMatrix();
	}

	/** Everything below the item, which keeps its own colours. */
	private static void drawCard(GuiGraphicsExtractor graphics, String size, Card card, CardLook look, int x, int y,
			int width, int height, int border, int plate, Tilt tilt) {
		if (!look.owned()) {
			Sprites.draw(graphics, "card/" + size + "_missing", x, y, width, height);
			return;
		}
		String tier = card.tier().name().toLowerCase(Locale.ROOT);
		int pictureWidth = width - 2 * border;
		int pictureHeight = height - 2 * border - plate;
		String scene = look.byHand() ? "paper" : CardScenes.of(card) + "_" + tier;
		Sprites.draw(graphics, "scene/" + size + "_" + scene, x + border, y + border, pictureWidth, pictureHeight);
		if (!look.byHand() && card.tier() == CardTier.HOLO) {
			Foil.drawRainbow(graphics, x + border, y + border, pictureWidth, pictureHeight, tilt);
		}
		Sprites.draw(graphics, "card/" + size + "_" + tier + (look.byHand() ? "_marked" : ""), x, y, width, height);
		if (look.level() != CardLevel.PLAIN) {
			Sprites.draw(graphics, "card/" + size + "_" + look.level().key(), x, y, width, height);
		}
	}

	@Override
	public void drawBack(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
		Sprites.draw(graphics, width > SMALL_WIDTH ? "card/large_back" : "card/small_back", x, y, width, height);
	}

	/** A golden light around the card. */
	private static void drawGlow(GuiGraphicsExtractor graphics, int x, int y, float bright) {
		for (int ring = 5; ring >= 1; ring--) {
			int color = ring == 1 ? ARGB.multiplyAlpha(GLOW_EDGE, bright)
					: ARGB.color(Math.round(160 * bright * (1 - ring / 6F)), GLOW);
			graphics.outline(x - ring, y - ring, SMALL_WIDTH + 2 * ring, SMALL_HEIGHT + 2 * ring, color);
		}
	}

	private static void drawItem(GuiGraphicsExtractor graphics, Card card, ItemStack item, int x, int y, int scale,
			boolean owned) {
		if (!owned) {
			Silhouette.draw(PRINTED, () -> drawItem(graphics, item, x, y, scale));
			return;
		}
		int light = light(card.tier());
		// A soft light around the item, then a sharp line.
		for (int dx = -1; dx <= 1; dx++) {
			for (int dy = -1; dy <= 1; dy++) {
				if (dx != 0 || dy != 0) {
					drawOutline(graphics, ARGB.color(40, light), item, x + dx * 2, y + dy * 2, scale);
				}
			}
		}
		for (int side = -1; side <= 1; side += 2) {
			drawOutline(graphics, ARGB.opaque(light), item, x + side, y, scale);
			drawOutline(graphics, ARGB.opaque(light), item, x, y + side, scale);
		}
		drawItem(graphics, item, x, y, scale);
	}

	private static void drawOutline(GuiGraphicsExtractor graphics, int color, ItemStack item, int x, int y,
			int scale) {
		Silhouette.drawOutline(color, () -> drawItem(graphics, item, x, y, scale));
	}

	private static void drawItem(GuiGraphicsExtractor graphics, ItemStack item, int x, int y, int scale) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(scale, scale);
		graphics.item(item, 0, 0);
		graphics.pose().popMatrix();
	}
}
