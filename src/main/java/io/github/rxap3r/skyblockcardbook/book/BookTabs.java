package io.github.rxap3r.skyblockcardbook.book;

import io.github.rxap3r.skyblockcardbook.cards.Card;
import io.github.rxap3r.skyblockcardbook.cards.CardLibrary;
import io.github.rxap3r.skyblockcardbook.collection.ProfileCollection;
import java.util.List;
import java.util.OptionalInt;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** The tabs above the book, one per activity, with the textures of the advancements window. */
final class BookTabs {
	static final int WIDTH = 28;
	static final int HEIGHT = 32;
	/** How far a tab reaches into the window, so that the selected one covers its edge. */
	static final int OVERLAP = 4;

	private static final int SPACING = 30;

	private final List<CardLibrary> activities;
	private final List<ItemStack> icons;

	BookTabs(List<CardLibrary> activities) {
		this.activities = activities;
		this.icons = activities.stream().map(activity -> CardItems.vanilla(activity.icon())).toList();
	}

	/** @param top the upper edge of the window below the tabs */
	void drawUnselected(GuiGraphicsExtractor graphics, int left, int top, int selected, ProfileCollection collection) {
		for (int i = 0; i < activities.size(); i++) {
			if (i != selected) {
				draw(graphics, left, top, i, "");
				if (cardIds(i).stream().anyMatch(collection::isUnseen)) {
					drawDot(graphics, left + i * SPACING + WIDTH - 9, top - HEIGHT + OVERLAP + 5);
				}
			}
		}
	}

	/** New cards are waiting in this tab. */
	private static void drawDot(GuiGraphicsExtractor graphics, int x, int y) {
		graphics.fill(x, y, x + 5, y + 5, 0xFF000000);
		graphics.fill(x + 1, y + 1, x + 4, y + 4, 0xFFFFE94A);
	}

	/** Has to be drawn after the window. Draws nothing during a search. */
	void drawSelected(GuiGraphicsExtractor graphics, int left, int top, int selected) {
		if (selected != BookContents.NO_TAB) {
			draw(graphics, left, top, selected, "_selected");
		}
	}

	private void draw(GuiGraphicsExtractor graphics, int left, int top, int index, String ending) {
		Identifier sprite = Identifier.withDefaultNamespace(
				"advancements/tab_above_" + (index == 0 ? "left" : "middle") + ending);
		int x = left + index * SPACING;
		int y = top - HEIGHT + OVERLAP;
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, WIDTH, HEIGHT);
		graphics.item(icons.get(index), x + 6, y + 9);
	}

	OptionalInt at(double mouseX, double mouseY, int left, int top) {
		double x = mouseX - left;
		int index = (int) (x / SPACING);
		boolean inside = x >= 0 && x % SPACING < WIDTH && index < activities.size()
				&& mouseY >= top - HEIGHT + OVERLAP && mouseY < top;
		return inside ? OptionalInt.of(index) : OptionalInt.empty();
	}

	private List<String> cardIds(int index) {
		return activities.get(index).pages().stream().flatMap(page -> page.cards().stream()).map(Card::id).toList();
	}

	List<Component> tooltip(int index, ProfileCollection collection) {
		List<String> cards = cardIds(index);
		return List.of(Component.literal(activities.get(index).name()),
				Component.translatable("skyblock-card-book.book.progress",
						cards.stream().filter(collection::has).count(), cards.size()).withStyle(ChatFormatting.GRAY));
	}
}
