package io.github.rxap3r.skyblockcardbook.book;

import io.github.rxap3r.skyblockcardbook.cards.Card;
import io.github.rxap3r.skyblockcardbook.effect.Tilt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

/** How a card looks. Knows nothing about drops or saved data, so another style can be added beside it. */
public interface CardStyle {
	int SMALL_WIDTH = 42;
	int SMALL_HEIGHT = 58;
	int LARGE_WIDTH = 104;
	int LARGE_HEIGHT = 146;

	void drawSmall(GuiGraphicsExtractor graphics, Card card, ItemStack item, int x, int y, CardLook look,
			boolean hovered, boolean selected);

	void drawLarge(GuiGraphicsExtractor graphics, Card card, ItemStack item, int x, int y, CardLook look,
			Tilt tilt);

	/** The side without the item, the same for every card. Works in both card sizes. */
	void drawBack(GuiGraphicsExtractor graphics, int x, int y, int width, int height);
}
