package io.github.rxap3r.skyblockcardbook.effect;

import io.github.rxap3r.skyblockcardbook.cards.CardTier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

/** Rays of light that turn slowly behind a card on the full screen. */
public final class Rays {
	/** Divisible by the number of colours, so no two neighbours are the same. */
	private static final int COUNT = 18;
	/** How much of the circle is covered by rays. */
	private static final float COVERED = 0.45F;
	private static final int FULL_TURN = 40_000;
	private static final int STRENGTH = 0xB0;
	private static final int[] HOLO = {0xFF8FB8, 0xFFE680, 0x7FD4FF};

	private Rays() {
	}

	/** @param strength from 0, invisible, to 1 */
	public static void draw(GuiGraphicsExtractor graphics, float x, float y, CardTier tier, float strength,
			long time) {
		int alpha = Math.round(STRENGTH * strength);
		if (alpha == 0) {
			return;
		}
		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		float length = (float) Math.hypot(width, height);
		int[] colors = colors(tier);
		float step = Mth.TWO_PI / COUNT;
		float turned = time % FULL_TURN * Mth.TWO_PI / FULL_TURN;
		Mesh mesh = new Mesh();
		for (int i = 0; i < COUNT; i++) {
			float from = turned + i * step;
			float to = from + step * COVERED;
			int inside = ARGB.color(alpha, colors[i % colors.length]);
			int outside = ARGB.color(0, colors[i % colors.length]);
			mesh.add(new float[] {x, x, x + Mth.cos(to) * length, x + Mth.cos(from) * length},
					new float[] {y, y, y + Mth.sin(to) * length, y + Mth.sin(from) * length},
					inside, inside, outside, outside);
		}
		mesh.draw(graphics, 0, 0, width, height);
	}

	private static int[] colors(CardTier tier) {
		return tier == CardTier.HOLO ? HOLO : new int[] {tier.rgb(), ARGB.srgbLerp(0.5F, tier.rgb(), 0xFFFFFF)};
	}
}
