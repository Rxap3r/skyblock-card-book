package io.github.rxap3r.skyblockcardbook.book;

import io.github.rxap3r.skyblockcardbook.cards.CardLibrary;
import io.github.rxap3r.skyblockcardbook.collection.ProfileCollection;
import java.util.ArrayList;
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
	void drawUnselected(GuiGraphicsExtractor graphics, int left, int top, int selected) {
		for (int i = 0; i < activities.size(); i++) {
			if (i != selected) {
				draw(graphics, left, top, i, "");
			}
		}
	}

	/** Has to be drawn after the window. */
	void drawSelected(GuiGraphicsExtractor graphics, int left, int top, int selected) {
		draw(graphics, left, top, selected, "_selected");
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

	List<Component> tooltip(int index, ProfileCollection collection) {
		CardLibrary activity = activities.get(index);
		List<String> cards = new ArrayList<>();
		activity.pages().forEach(page -> page.cards().forEach(card -> cards.add(card.id())));
		return List.of(Component.literal(activity.name()),
				Component.translatable("skyblock-card-book.book.progress",
						cards.stream().filter(collection::has).count(), cards.size()).withStyle(ChatFormatting.GRAY));
	}
}
