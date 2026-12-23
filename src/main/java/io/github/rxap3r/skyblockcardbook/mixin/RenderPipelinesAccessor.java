package io.github.rxap3r.skyblockcardbook.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Lets the mod add its own shader to the ones the game loads at the start. */
@Mixin(RenderPipelines.class)
public interface RenderPipelinesAccessor {
	@Accessor("GUI_TEXTURED_SNIPPET")
	static RenderPipeline.Snippet skyblockCardBook$menuPictures() {
		throw new AssertionError();
	}

	@Invoker("register")
	static RenderPipeline skyblockCardBook$register(RenderPipeline pipeline) {
		throw new AssertionError();
	}
}
