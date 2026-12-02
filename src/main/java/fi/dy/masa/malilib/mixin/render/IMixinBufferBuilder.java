package fi.dy.masa.malilib.mixin.render;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = BufferBuilder.class)
public interface IMixinBufferBuilder
{
    @Accessor("building")
    boolean malilib_isBuilding();

    @Accessor("vertices")
    int malilib_getVertexCount();

    @Accessor("vertexPointer")
    long malilib_getVertexPointer();

    @Accessor("buffer")
    ByteBufferBuilder malilib_getBuffer();

    @Accessor("format")
    VertexFormat malilib_getFormat();

    @Accessor("primitiveTopology")
    PrimitiveTopology malilib_getPrimitiveTopology();
}
