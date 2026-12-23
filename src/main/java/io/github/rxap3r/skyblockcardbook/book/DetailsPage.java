package io.github.rxap3r.skyblockcardbook.book;

import static io.github.rxap3r.skyblockcardbook.book.BookLayout.RIGHT_PAGE_MIDDLE;

import io.github.rxap3r.skyblockcardbook.cards.Card;
import io.github.rxap3r.skyblockcardbook.collection.ProfileCollection;
import io.github.rxap3r.skyblockcardbook.effect.Tilt;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

/** The right page: the selected card in large, and what the player's collection knows about it. */
final class DetailsPage {
	static final int BUTTON_WIDTH = 100;
	/** The button takes the place of whatever this card has no use for. */
	private static final int SECOND_ROW_BUTTON_Y = 211;
	private static final int SOURCE_BUTTON_Y = 224;

	private static final int TABLE_Y = 201;
	private static final int ROW = 14;
	private static final int LEFT_COLUMN_X = 251;
	private static final int LEFT_COLUMN_WIDTH = 94;
	private static final int RIGHT_COLUMN_X = 352;
	private static final int RIGHT_COLUMN_WIDTH = 98;
	private static final int SIGN = 7;
	private static final int LABEL_X = 11;
	private static final int SOURCE_Y = 229;
	private static final int WIDTH = 196;

	private final CardDetails details;
	private final ProfileCollection collection;
	private final CardStyle style;
	private Tilt tilt = Tilt.NONE;
	private long tiltedAt;

	DetailsPage(CardDetails details, ProfileCollection collection, CardStyle style) {
		this.details = details;
		this.collection = collection;
		this.style = style;
	}

	/** A card with real drops fills the second row, so its button hides the line about the source. */
	int buttonY(Card card) {
		return hasDrops(card) ? SOURCE_BUTTON_Y : SECOND_ROW_BUTTON_Y;
	}

	private boolean hasDrops(Card card) {
		return !collection.dropsOf(card.id()).isEmpty();
	}

	void draw(GuiGraphicsExtractor graphics, Card card, ItemStack item, int left, int top, double mouseX,
			double mouseY, boolean buttonVisible) {
		tilt(card, mouseX - left, mouseY - top);
		style.drawLarge(graphics, card, item, left + BookLayout.LARGE_CARD_X, top + BookLayout.LARGE_CARD_Y,
				CardLook.of(collection, card.id()), tilt);
		List<CardDetails.Line> lines = details.of(card);
		for (int i = 0; i < lines.size(); i++) {
			boolean first = i % 2 == 0;
			drawLine(graphics, lines.get(i), left + (first ? LEFT_COLUMN_X : RIGHT_COLUMN_X), top + TABLE_Y + i / 2 * ROW,
					first ? LEFT_COLUMN_WIDTH : RIGHT_COLUMN_WIDTH);
		}
		if (!buttonVisible || !hasDrops(card)) {
			BookText.line(graphics, details.source(card), left + RIGHT_PAGE_MIDDLE, top + SOURCE_Y, 0.5F, WIDTH,
					BookText.INK_LIGHT);
		}
	}

	private static void drawLine(GuiGraphicsExtractor graphics, CardDetails.Line line, int x, int y, int width) {
		if (line.sign() == CardDetails.Sign.MAGIC_FIND) {
			BookText.magicFindStar(graphics, x, y);
		} else {
			Sprites.draw(graphics, "book/" + line.sign().name().toLowerCase(Locale.ROOT), x, y, SIGN, SIGN);
		}
		Font font = Minecraft.getInstance().font;
		graphics.text(font, line.label(), x + LABEL_X, y, BookText.INK_LIGHT, false);
		int space = width - LABEL_X - font.width(line.label()) - 3;
		BookText.line(graphics, line.value(), x + width, y, 1, space, BookText.INK);
	}

	/** The large card leans towards the mouse while the mouse is on it. */
	private void tilt(Card card, double mouseX, double mouseY) {
		int x = (int) mouseX - RIGHT_PAGE_MIDDLE;
		int y = (int) mouseY - (BookLayout.LARGE_CARD_Y + CardStyle.LARGE_HEIGHT / 2);
		boolean touched = collection.has(card.id()) && Math.abs(x) <= CardStyle.LARGE_WIDTH / 2
				&& Math.abs(y) <= CardStyle.LARGE_HEIGHT / 2;
		long now = Util.getMillis();
		tilt = tilt.follow(touched ? Tilt.towards(x, y, CardStyle.LARGE_WIDTH, CardStyle.LARGE_HEIGHT) : Tilt.NONE,
				now - tiltedAt);
		tiltedAt = now;
	}
}
