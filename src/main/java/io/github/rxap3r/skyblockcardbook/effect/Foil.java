package io.github.rxap3r.skyblockcardbook.effect;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

/** Light on a card: the rainbow of a Holo card, and the shine on a tilted one. */
public final class Foil {
	/** The colours change smoothly between the corners of these squares. */
	private static final int CELLS = 12;
	private static final int FULL_CYCLE = 6000;
	private static final float SLANT = 0.6F;
	private static final float RAINBOWS = 0.9F;
	/** How far a tilt moves the colours, so that they react to the mouse. */
	private static final float TILT_MOVES = 0.5F;
	private static final int WEAKEST = 0x30;
	private static final int STRONGEST = 0x78;
	private static final int SHINE = 0x60;

	private Foil() {
	}

	/** A rainbow that wanders over the card. */
	public static void drawRainbow(GuiGraphicsExtractor graphics, int x, int y, int width, int height, Tilt tilt) {
		float moved = Util.getMillis() % FULL_CYCLE / (float) FULL_CYCLE + (tilt.x() + tilt.y()) * TILT_MOVES;
		Mesh mesh = new Mesh();
		for (int row = 0; row < CELLS; row++) {
			for (int column = 0; column < CELLS; column++) {
				float left = column / (float) CELLS;
				float top = row / (float) CELLS;
				float right = (column + 1) / (float) CELLS;
				float bottom = (row + 1) / (float) CELLS;
				mesh.addRectangle(x + left * width, y + top * height, x + right * width, y + bottom * height,
						rainbow(left, top, moved), rainbow(left, bottom, moved), rainbow(right, bottom, moved),
						rainbow(right, top, moved));
			}
		}
		mesh.draw(graphics, x, y, width, height);
	}

	/** Stripes of strong and weak colour, so that it looks like reflected light and not like paint. */
	private static int rainbow(float x, float y, float moved) {
		float place = (x + y * SLANT) * RAINBOWS + moved;
		float strength = 0.5F + 0.5F * Mth.sin(place * 2 * Mth.TWO_PI);
		return ARGB.color(Math.round(Mth.lerp(strength, WEAKEST, STRONGEST)),
				Mth.hsvToRgb(Mth.positiveModulo(place, 1), 0.65F, 1));
	}

	/** The side of a tilted card that faces the light is brighter. */
	public static void drawShine(GuiGraphicsExtractor graphics, int x, int y, int width, int height, Tilt tilt) {
		if (tilt.equals(Tilt.NONE)) {
			return;
		}
		Mesh mesh = new Mesh();
		mesh.addRectangle(x, y, x + width, y + height, shine(-tilt.x() - tilt.y()), shine(-tilt.x() + tilt.y()),
				shine(tilt.x() + tilt.y()), shine(tilt.x() - tilt.y()));
		mesh.draw(graphics, x, y, width, height);
	}

	private static int shine(float towardsLight) {
		return ARGB.color(Math.round(SHINE * Math.clamp(towardsLight / 2, 0, 1)), 0xFFFFFF);
	}
}
