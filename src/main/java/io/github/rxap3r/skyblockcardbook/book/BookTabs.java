package io.github.rxap3r.skyblockcardbook.book;

import io.github.rxap3r.skyblockcardbook.cards.Card;
import io.github.rxap3r.skyblockcardbook.cards.CardLibrary;
import io.github.rxap3r.skyblockcardbook.collection.ProfileCollection;
import java.util.List;
import java.util.OptionalInt;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** The tabs above the book, one per activity, like bookmarks of leather. */
final class BookTabs {
	private static final int WIDTH = 30;
	private static final int SPACING = 33;
	private static final int Y = 5;
	private static final int HEIGHT = 21;
	/** The selected tab is higher, and reaches down into the page. */
	private static final int SELECTED_Y = 1;
	private static final int SELECTED_HEIGHT = 34;

	private final List<CardLibrary> activities;
	private final List<ItemStack> icons;

	BookTabs(List<CardLibrary> activities) {
		this.activities = activities;
		this.icons = activities.stream().map(activity -> CardItems.vanilla(activity.icon())).toList();
	}

	/** @param left the left edge of the first tab. The upper edge of the book's area is top. */
	void drawUnselected(GuiGraphicsExtractor graphics, int left, int top, int selected, ProfileCollection collection) {
		for (int i = 0; i < activities.size(); i++) {
			if (i != selected) {
				int x = left + i * SPACING;
				Sprites.draw(graphics, "book/tab", x, top + Y, WIDTH, HEIGHT);
				graphics.item(icons.get(i), x + 7, top + Y + 4);
				// New cards are waiting in this tab.
				if (cardIds(i).stream().anyMatch(collection::isUnseen)) {
					Sprites.draw(graphics, "book/new", x + WIDTH - 6, top + Y - 2, 7, 7);
				}
			}
		}
	}

	/** Has to be drawn after the book. Draws nothing during a search. */
	void drawSelected(GuiGraphicsExtractor graphics, int left, int top, int selected) {
		if (selected != BookContents.NO_TAB) {
			int x = left + selected * SPACING;
			Sprites.draw(graphics, "book/tab_selected", x, top + SELECTED_Y, WIDTH, SELECTED_HEIGHT);
			graphics.item(icons.get(selected), x + 7, top + SELECTED_Y + 6);
		}
	}

	OptionalInt at(double mouseX, double mouseY, int left, int top) {
		double x = mouseX - left;
		int index = (int) (x / SPACING);
		boolean inside = x >= 0 && x % SPACING < WIDTH && index < activities.size()
				&& mouseY >= top + SELECTED_Y && mouseY < top + Y + HEIGHT;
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
