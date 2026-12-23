package io.github.rxap3r.skyblockcardbook.book;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import io.github.rxap3r.skyblockcardbook.SkyBlockCardBook;
import io.github.rxap3r.skyblockcardbook.mixin.RenderPipelinesAccessor;
import net.minecraft.resources.Identifier;

/** The shader that fills the shape of an item with one colour, see Silhouette. */
public final class ItemShapes {
	public static final RenderPipeline PIPELINE = RenderPipelinesAccessor.skyblockCardBook$register(
			RenderPipeline.builder(RenderPipelinesAccessor.skyblockCardBook$menuPictures())
					.withLocation(id("pipeline/item_shape"))
					.withFragmentShader(id("core/item_shape"))
					.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA))
					.build());

	private ItemShapes() {
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(SkyBlockCardBook.MOD_ID, path);
	}

	/** Has to happen before the game loads its shaders. */
	public static void register() {
		// Using this class creates the pipeline.
	}
}
