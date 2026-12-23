package io.github.rxap3r.skyblockcardbook.mixin;

import io.github.rxap3r.skyblockcardbook.book.Silhouette;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Remembers whether an item was drawn as a shape, and in which colour. */
@Mixin(GuiItemRenderState.class)
abstract class GuiItemRenderStateMixin implements Silhouette.Marked {
	@Unique
	private final int skyblockCardBook$shapeColor = Silhouette.color();

	@Override
	public int skyblockCardBook$shapeColor() {
		return skyblockCardBook$shapeColor;
	}
}
