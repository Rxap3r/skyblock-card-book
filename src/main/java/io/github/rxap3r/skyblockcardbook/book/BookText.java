package io.github.rxap3r.skyblockcardbook.book;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Text for places with a fixed width: it gets smaller when it is too long. */
final class BookText {
	static final int INK = 0xFF4A2C16;
	static final int INK_LIGHT = 0xFF8A6238;

	private static final int LINE = 9;
	private static final float[] SIZES = {1, 0.75F, 0.5F};
	private static final String STAR = "✯";
	private static final int STAR_COLOR = 0xFF55FFFF;
	private static final int STAR_OUTLINE = 0xFF0C4A5C;

	private BookText() {
	}

	/** @param align 0 starts at x, 0.5 has its middle there, 1 ends there */
	static void line(GuiGraphicsExtractor graphics, Component text, float x, float y, float align, int space,
			int color) {
		Font font = Minecraft.getInstance().font;
		int width = font.width(text);
		float size = Math.min(1, space / (float) Math.max(width, 1));
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y + (1 - size) * 4);
		graphics.pose().scale(size, size);
		graphics.text(font, text, -Math.round(width * align), 0, color, false);
		graphics.pose().popMatrix();
	}

	/** One or two lines around a middle, with a shadow. */
	static void title(GuiGraphicsExtractor graphics, Component text, int middleX, int middleY, int space, int color) {
		Font font = Minecraft.getInstance().font;
		for (float size : SIZES) {
			List<FormattedCharSequence> lines = font.split(text, (int) (space / size));
			if (lines.size() > 2 && size != SIZES[SIZES.length - 1]) {
				continue;
			}
			graphics.pose().pushMatrix();
			graphics.pose().translate(middleX, middleY - lines.size() * LINE * size / 2);
			graphics.pose().scale(size, size);
			for (int i = 0; i < lines.size(); i++) {
				graphics.text(font, lines.get(i), -font.width(lines.get(i)) / 2, i * LINE, color);
			}
			graphics.pose().popMatrix();
			return;
		}
	}

	/** SkyBlock's sign for Magic Find, from the game's own font. The outline makes it readable on paper. */
	static void magicFindStar(GuiGraphicsExtractor graphics, int x, int y) {
		for (int dx = -1; dx <= 1; dx++) {
			for (int dy = -1; dy <= 1; dy++) {
				star(graphics, x + dx / 2F, y + dy / 2F, STAR_OUTLINE);
			}
		}
		star(graphics, x, y, STAR_COLOR);
	}

	private static void star(GuiGraphicsExtractor graphics, float x, float y, int color) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.text(Minecraft.getInstance().font, STAR, 0, 0, color, false);
		graphics.pose().popMatrix();
	}
}
