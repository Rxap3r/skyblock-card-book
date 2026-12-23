package io.github.rxap3r.skyblockcardbook.mixin;

import io.github.rxap3r.skyblockcardbook.book.Silhouette;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Items that a resource pack makes larger than their slot are drawn in another way, without the shader for
 * shapes. They get no outline, instead of several normal copies beside each other.
 */
@Mixin(GuiRenderState.class)
abstract class GuiRenderStateMixin {
	@Inject(method = "addItem", at = @At("HEAD"), cancellable = true, require = 0)
	private void skyblockCardBook$skipLargeOutlines(GuiItemRenderState item, CallbackInfo info) {
		if (item.oversizedItemBounds() != null && Silhouette.isOutline()) {
			info.cancel();
		}
	}
}
