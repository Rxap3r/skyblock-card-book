package io.github.rxap3r.skyblockcardbook.mixin;

import io.github.rxap3r.skyblockcardbook.book.Silhouette;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Remembers whether an item was drawn as a silhouette. */
@Mixin(GuiItemRenderState.class)
abstract class GuiItemRenderStateMixin implements Silhouette.Marked {
	@Unique
	private final boolean skyblockCardBook$silhouette = Silhouette.isDrawing();

	@Override
	public boolean skyblockCardBook$isSilhouette() {
		return skyblockCardBook$silhouette;
	}
}
