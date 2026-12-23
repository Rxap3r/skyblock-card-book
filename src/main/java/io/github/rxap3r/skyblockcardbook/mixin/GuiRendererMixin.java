package io.github.rxap3r.skyblockcardbook.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import io.github.rxap3r.skyblockcardbook.book.ItemShapes;
import io.github.rxap3r.skyblockcardbook.book.Silhouette;
import net.minecraft.client.gui.render.GuiItemAtlas;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Draws marked items with the shader for shapes, in their colour. */
@Mixin(GuiRenderer.class)
abstract class GuiRendererMixin {
	@ModifyExpressionValue(method = "submitBlitFromItemAtlas", require = 0, at = @At(value = "FIELD",
			target = "Lnet/minecraft/client/renderer/RenderPipelines;GUI_TEXTURED_PREMULTIPLIED_ALPHA:Lcom/mojang/blaze3d/pipeline/RenderPipeline;"))
	private RenderPipeline skyblockCardBook$pipeline(RenderPipeline normal, GuiItemRenderState item,
			GuiItemAtlas.SlotView slot) {
		return skyblockCardBook$colorOf(item) == Silhouette.NONE ? normal : ItemShapes.PIPELINE;
	}

	/** The game always uses white (-1), which means "no tint". */
	@ModifyConstant(method = "submitBlitFromItemAtlas", constant = @Constant(intValue = -1), require = 0)
	private int skyblockCardBook$tint(int white, GuiItemRenderState item, GuiItemAtlas.SlotView slot) {
		int color = skyblockCardBook$colorOf(item);
		return color == Silhouette.NONE ? white : color;
	}

	@Unique
	private static int skyblockCardBook$colorOf(GuiItemRenderState item) {
		return ((Silhouette.Marked) (Object) item).skyblockCardBook$shapeColor();
	}
}
