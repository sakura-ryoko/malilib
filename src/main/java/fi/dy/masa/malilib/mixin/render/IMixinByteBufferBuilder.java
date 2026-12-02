package fi.dy.masa.malilib.mixin.render;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ByteBufferBuilder.class)
public interface IMixinByteBufferBuilder
{
	@Invoker("ensureCapacity")
	void malilib_ensureCapacity(final long requiredCapacity);

	@Invoker("resize")
	void malilib_resize(final long requiredCapacity);
}
