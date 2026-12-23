package io.github.rxap3r.skyblockcardbook.effect;

import net.minecraft.util.Mth;
import org.joml.Matrix3x2f;

/**
 * How a card is held: the side it is turned towards, from -1 to 1 in each direction.
 *
 * @param x -1 for left, 1 for right
 * @param y -1 for up, 1 for down
 */
public record Tilt(float x, float y) {
	public static final Tilt NONE = new Tilt(0, 0);

	private static final float STRONGEST = 18 * Mth.DEG_TO_RAD;
	/** Below this the difference can't be seen. */
	private static final float NOTHING = 0.005F;
	/** The time in milliseconds after which about two thirds of the way are done. */
	private static final float SPEED = 90;

	/** The tilt towards a point of the card, given as its distance from the middle. */
	public static Tilt towards(double x, double y, int width, int height) {
		return new Tilt((float) Math.clamp(2 * x / width, -1, 1), (float) Math.clamp(2 * y / height, -1, 1));
	}

	/** A gentle movement for a card nobody touches. Starts flat. */
	public static Tilt swaying(long time) {
		return new Tilt(0.8F * Mth.sin(time / 450F), 0.5F * Mth.sin(time / 700F));
	}

	/** Moves smoothly on to another tilt. */
	public Tilt follow(Tilt target, long passed) {
		float part = 1 - (float) Math.exp(-passed / SPEED);
		Tilt next = new Tilt(Mth.lerp(part, x, target.x), Mth.lerp(part, y, target.y));
		return Math.abs(next.x - target.x) + Math.abs(next.y - target.y) < NOTHING ? target : next;
	}

	/** Turns a flat card in space, seen from the front, around the point 0, 0. */
	public Matrix3x2f matrix() {
		float sideways = x * STRONGEST;
		float upwards = y * STRONGEST;
		return new Matrix3x2f(Mth.cos(sideways), 0, -Mth.sin(sideways) * Mth.sin(upwards), Mth.cos(upwards), 0, 0);
	}
}
