package io.github.rxap3r.skyblockcardbook.reveal;

import io.github.rxap3r.skyblockcardbook.book.CardItems;
import io.github.rxap3r.skyblockcardbook.book.CardLook;
import io.github.rxap3r.skyblockcardbook.book.CardStyle;
import io.github.rxap3r.skyblockcardbook.book.CardText;
import io.github.rxap3r.skyblockcardbook.book.InGameCardStyle;
import io.github.rxap3r.skyblockcardbook.cards.FoundCard;
import io.github.rxap3r.skyblockcardbook.effect.Rays;
import io.github.rxap3r.skyblockcardbook.effect.Tilt;
import io.github.rxap3r.skyblockcardbook.settings.RevealPosition;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/** Draws one reveal at any moment of its animation. */
final class RevealPainter {
	private static final int WIDTH = CardStyle.SMALL_WIDTH;
	private static final int HEIGHT = CardStyle.SMALL_HEIGHT;
	private static final int LINE = 10;
	private static final int WHITE = 0xFFFFFFFF;

	private static final int POPUP_MARGIN = 6;
	/** Space between the card and the text box, which draws its frame outside of its own size. */
	private static final int POPUP_GAP = 8;
	/** How far the cards of a summary lie apart in the side popup. */
	private static final int POPUP_FAN = 15;
	private static final int POPUP_CARDS = 4;

	private static final int DIMMED = 0xA0;
	private static final int FULL_SCREEN_CARDS = 6;
	/** From this height on there is space for a card of double size. */
	private static final int LARGE_SCREEN = 400;
	private static final int BOOK = 32;

	private final Reveal reveal;
	private final RevealMotion motion;
	private final CardStyle style = new InGameCardStyle();
	/** Made for each reveal, because Hypixel's item looks may arrive later than the mod starts. */
	private final CardItems items = new CardItems();
	private final ItemStack book = CardItems.vanilla("minecraft:enchanted_book");
	private final Font font = Minecraft.getInstance().font;
	private final List<Component> text;

	RevealPainter(Reveal reveal) {
		this.reveal = reveal;
		this.motion = reveal.motion();
		this.text = reveal.isSummary() ? summaryText(reveal.cards()) : cardText(reveal.cards().getFirst());
	}

	private static List<Component> cardText(FoundCard found) {
		Component count = found.isNew()
				? Component.translatable("skyblock-card-book.reveal.new").withStyle(ChatFormatting.GREEN)
				: Component.translatable("skyblock-card-book.card.times_dropped", found.timesFound())
						.withStyle(ChatFormatting.GRAY);
		return List.of(CardText.name(found.card()), CardText.tier(found.card()), count);
	}

	private static List<Component> summaryText(List<FoundCard> cards) {
		boolean allNew = cards.stream().allMatch(FoundCard::isNew);
		List<Component> lines = new ArrayList<>();
		lines.add(Component.translatable(allNew ? "skyblock-card-book.reveal.new_cards"
				: "skyblock-card-book.reveal.cards", cards.size()));
		int shown = cards.size() <= POPUP_CARDS ? cards.size() : POPUP_CARDS - 1;
		cards.subList(0, shown).forEach(found -> lines.add(CardText.name(found.card())));
		if (shown < cards.size()) {
			lines.add(Component.translatable("skyblock-card-book.reveal.more", cards.size() - shown)
					.withStyle(ChatFormatting.GRAY));
		}
		return lines;
	}

	void draw(GuiGraphicsExtractor graphics, long time, RevealPosition position) {
		// Above everything the game has drawn so far.
		graphics.nextStratum();
		if (reveal.fullScreen()) {
			drawFullScreen(graphics, time);
		} else {
			drawSidePopup(graphics, time, position);
		}
	}

	private void drawSidePopup(GuiGraphicsExtractor graphics, long time, RevealPosition position) {
		int cards = Math.min(reveal.cards().size(), POPUP_CARDS);
		int cardsWidth = WIDTH + (cards - 1) * POPUP_FAN;
		int textWidth = textWidth();
		int width = POPUP_MARGIN + cardsWidth + POPUP_GAP + textWidth + POPUP_MARGIN;
		float visible = easeOut(motion.arrived(time)) * (1 - easeIn(motion.left(time)));
		int middle = position.middle(graphics.guiHeight());
		// On the right everything is mirrored: the card stays at the edge of the screen.
		int side = position.isRight() ? -1 : 1;
		int edge = position.isRight() ? graphics.guiWidth() : 0;

		graphics.pose().pushMatrix();
		graphics.pose().translate(edge + side * (visible - 1) * width, 0);
		for (int i = cards - 1; i >= 0; i--) {
			drawCard(graphics, reveal.cards().get(i), side * (POPUP_MARGIN + WIDTH / 2F + i * POPUP_FAN), middle, 1, time,
					false);
		}
		if (motion.flipped(time) == 1) {
			int x = side * (POPUP_MARGIN + cardsWidth + POPUP_GAP) - (position.isRight() ? textWidth : 0);
			int y = middle - textHeight() / 2;
			drawTextBox(graphics, x, y, false);
		}
		graphics.pose().popMatrix();
	}

	private int textWidth() {
		return text.stream().mapToInt(font::width).max().orElse(0);
	}

	private int textHeight() {
		return text.size() * LINE - 2;
	}

	/** The text in the look of a tooltip. */
	private void drawTextBox(GuiGraphicsExtractor graphics, int x, int y, boolean centered) {
		int width = textWidth();
		TooltipRenderUtil.extractTooltipBackground(graphics, x, y, width, textHeight(), null);
		for (int i = 0; i < text.size(); i++) {
			int indent = centered ? (width - font.width(text.get(i))) / 2 : 0;
			graphics.text(font, text.get(i), x + indent, y + i * LINE, WHITE);
		}
	}

	private void drawFullScreen(GuiGraphicsExtractor graphics, long time) {
		float arrived = easeOut(motion.arrived(time));
		float left = easeIn(motion.left(time));
		int middle = graphics.guiWidth() / 2;
		int height = graphics.guiHeight();
		int dimmed = Math.round(DIMMED * motion.arrived(time) * (1 - motion.left(time)));
		graphics.fill(0, 0, graphics.guiWidth(), height, dimmed << 24);

		boolean summary = reveal.isSummary();
		int cards = Math.min(reveal.cards().size(), FULL_SCREEN_CARDS);
		boolean fits = !summary || cards * (WIDTH + 6) * 2 <= graphics.guiWidth();
		int size = height >= LARGE_SCREEN && fits ? 2 : 1;
		int cardHeight = (summary ? HEIGHT : CardStyle.LARGE_HEIGHT) * size;
		int spacing = (WIDTH + 6) * size;
		float bookY = height - BOOK * 0.6F * arrived;
		float cardY = Mth.lerp(arrived, height + cardHeight, height * 0.4F);

		float lit = motion.flipped(time) * 2 - 1;
		Rays.draw(graphics, middle, cardY, reveal.bestTier(), Math.max(0, lit) * (1 - motion.left(time)), time);
		drawItem(graphics, book, middle, bookY, BOOK / 16F);
		for (int i = 0; i < cards; i++) {
			float x = middle + (i - (cards - 1) / 2F) * spacing;
			drawCard(graphics, reveal.cards().get(i), Mth.lerp(left, x, middle), Mth.lerp(left, cardY, bookY),
					size * Mth.lerp(left, 1, 0.1F), time, !summary);
		}
		if (motion.flipped(time) == 1 && motion.arrived(time) == 1 && left == 0) {
			drawTextBox(graphics, middle - textWidth() / 2, Math.round(cardY) + cardHeight / 2 + 10, true);
		}
	}

	/** Draws a card around its middle, turned as far as it is at this moment. */
	private void drawCard(GuiGraphicsExtractor graphics, FoundCard found, float x, float y, float size, long time,
			boolean large) {
		float flipped = summaryIsFaceUp() ? 1 : motion.flipped(time);
		float turned = Math.max(Math.abs(Mth.cos(flipped * Mth.PI)), 0.02F);
		int width = large ? CardStyle.LARGE_WIDTH : WIDTH;
		int height = large ? CardStyle.LARGE_HEIGHT : HEIGHT;
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(size * turned, size);
		graphics.pose().translate(-width / 2F, -height / 2F);
		if (flipped < 0.5F) {
			style.drawBack(graphics, 0, 0, width, height);
		} else if (large) {
			style.drawLarge(graphics, found.card(), items.of(found.card()), 0, 0, CardLook.dropped(found.timesFound()), sway(time));
		} else {
			style.drawSmall(graphics, found.card(), items.of(found.card()), 0, 0, CardLook.dropped(found.timesFound()), false,
					false);
		}
		graphics.pose().popMatrix();
	}

	/** Starts once the card is face up, and ends flat before it leaves. */
	private Tilt sway(long time) {
		return motion.left(time) > 0 ? Tilt.NONE : Tilt.swaying(Math.max(0, time - motion.revealedAt()));
	}

	private boolean summaryIsFaceUp() {
		return motion.flip() == 0;
	}

	private static void drawItem(GuiGraphicsExtractor graphics, ItemStack item, float x, float y, float scale) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(scale, scale);
		graphics.item(item, -8, -8);
		graphics.pose().popMatrix();
	}

	private static float easeOut(float t) {
		return 1 - (1 - t) * (1 - t) * (1 - t);
	}

	private static float easeIn(float t) {
		return t * t * t;
	}
}
