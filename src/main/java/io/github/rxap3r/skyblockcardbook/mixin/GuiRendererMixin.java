package io.github.rxap3r.skyblockcardbook.mixin;

import io.github.rxap3r.skyblockcardbook.book.Silhouette;
import net.minecraft.client.gui.render.GuiItemAtlas;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Changes the tint of marked items. The game always uses white (-1), which means "no tint". */
@Mixin(GuiRenderer.class)
abstract class GuiRendererMixin {
	@ModifyConstant(method = "submitBlitFromItemAtlas", constant = @Constant(intValue = -1), require = 0)
	private int skyblockCardBook$tint(int white, GuiItemRenderState item, GuiItemAtlas.SlotView slot) {
		return ((Silhouette.Marked) (Object) item).skyblockCardBook$isSilhouette() ? Silhouette.COLOR : white;
	}
}
