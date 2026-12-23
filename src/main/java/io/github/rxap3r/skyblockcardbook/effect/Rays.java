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
	private static final int STRENGTH = 0x90;
	/** The second, weaker layer of rays turns the other way. */
	private static final int BACKGROUND_STRENGTH = 0x40;
	private static final int GLOW_STRENGTH = 0x90;
	private static final int GLOW_PARTS = 24;
	private static final int[] HOLO = {0xFF8FB8, 0xFFE680, 0x7FD4FF};

	private Rays() {
	}

	/** @param strength from 0, invisible, to 1 */
	public static void draw(GuiGraphicsExtractor graphics, float x, float y, CardTier tier, float strength,
			long time) {
		if (strength <= 0) {
			return;
		}
		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		float length = (float) Math.hypot(width, height);
		int[] colors = colors(tier);
		float turned = time % FULL_TURN * Mth.TWO_PI / FULL_TURN;
		Mesh mesh = new Mesh();
		addRays(mesh, x, y, length * 0.7F, -turned, COUNT / 2, colors, Math.round(BACKGROUND_STRENGTH * strength));
		addRays(mesh, x, y, length * 0.45F, turned, COUNT, colors, Math.round(STRENGTH * strength));
		addGlow(mesh, x, y, length * 0.22F, colors[colors.length - 1], Math.round(GLOW_STRENGTH * strength));
		mesh.draw(graphics, 0, 0, width, height);
	}

	private static void addRays(Mesh mesh, float x, float y, float length, float turned, int count, int[] colors,
			int alpha) {
		float step = Mth.TWO_PI / count;
		for (int i = 0; i < count; i++) {
			int color = colors[i % colors.length];
			addWedge(mesh, x, y, length, turned + i * step, turned + (i + COVERED) * step, color, alpha);
		}
	}

	private static void addGlow(Mesh mesh, float x, float y, float radius, int color, int alpha) {
		float step = Mth.TWO_PI / GLOW_PARTS;
		for (int i = 0; i < GLOW_PARTS; i++) {
			addWedge(mesh, x, y, radius, i * step, (i + 1) * step, color, alpha);
		}
	}

	/** Strongest in the middle, and gone at the outer end. */
	private static void addWedge(Mesh mesh, float x, float y, float length, float from, float to, int color,
			int alpha) {
		int inside = ARGB.color(alpha, color);
		int outside = ARGB.color(0, color);
		mesh.add(new float[] {x, x, x + Mth.cos(to) * length, x + Mth.cos(from) * length},
				new float[] {y, y, y + Mth.sin(to) * length, y + Mth.sin(from) * length},
				inside, inside, outside, outside);
	}

	private static int[] colors(CardTier tier) {
		return tier == CardTier.HOLO ? HOLO : new int[] {tier.rgb(), ARGB.srgbLerp(0.5F, tier.rgb(), 0xFFFFFF)};
	}
}
