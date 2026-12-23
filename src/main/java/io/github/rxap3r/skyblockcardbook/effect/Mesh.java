package io.github.rxap3r.skyblockcardbook.effect;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.rxap3r.skyblockcardbook.mixin.GuiGraphicsExtractorAccessor;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.joml.Matrix3x2f;

/**
 * Shapes with four corners and a colour for each corner. Minecraft itself only offers upright
 * rectangles. If a Minecraft update closes the way in, the effects are left out and the rest still works.
 */
final class Mesh {
	/** The corners go against the clock, starting at the top left, or the graphics card skips the shape. */
	private record Quad(float[] x, float[] y, int[] colors) {
	}

	private final List<Quad> quads = new ArrayList<>();

	void add(float[] x, float[] y, int... colors) {
		quads.add(new Quad(x, y, colors));
	}

	/** An upright rectangle with the colours of its top left, bottom left, bottom right and top right corner. */
	void addRectangle(float left, float top, float right, float bottom, int... colors) {
		add(new float[] {left, left, right, right}, new float[] {top, bottom, bottom, top}, colors);
	}

	/** Draws everything that was added. All of it has to be inside the given area. */
	void draw(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
		if ((Object) graphics instanceof GuiGraphicsExtractorAccessor access) {
			Matrix3x2f pose = new Matrix3x2f(graphics.pose());
			ScreenRectangle bounds = new ScreenRectangle(x, y, width, height).transformMaxBounds(pose);
			access.skyblockCardBook$renderState().addGuiElement(new State(List.copyOf(quads), pose, bounds));
		}
	}

	private record State(List<Quad> quads, Matrix3x2f pose, ScreenRectangle bounds) implements GuiElementRenderState {
		@Override
		public void buildVertices(VertexConsumer vertices) {
			for (Quad quad : quads) {
				for (int i = 0; i < 4; i++) {
					vertices.addVertexWith2DPose(pose, quad.x[i], quad.y[i]).setColor(quad.colors[i]);
				}
			}
		}

		@Override
		public RenderPipeline pipeline() {
			return RenderPipelines.GUI;
		}

		@Override
		public TextureSetup textureSetup() {
			return TextureSetup.noTexture();
		}

		@Override
		public ScreenRectangle scissorArea() {
			return null;
		}
	}
}
