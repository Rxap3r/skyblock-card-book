package io.github.rxap3r.skyblockcardbook.book;

import io.github.rxap3r.skyblockcardbook.SkyBlockCardBook;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/** The mod's own pictures, drawn by tools/make_textures.py. Resource packs can replace them. */
final class Sprites {
	private Sprites() {
	}

	/** @param name file in textures/gui/sprites, without its ending */
	static Identifier of(String name) {
		return Identifier.fromNamespaceAndPath(SkyBlockCardBook.MOD_ID, name);
	}

	static void draw(GuiGraphicsExtractor graphics, String name, int x, int y, int width, int height) {
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, of(name), x, y, width, height);
	}
}
