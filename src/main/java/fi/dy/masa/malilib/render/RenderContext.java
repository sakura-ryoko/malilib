package fi.dy.masa.malilib.render;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.SamplerCache;
import com.mojang.blaze3d.vertex.*;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.pipeline.IndexType;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;

import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.mixin.render.IMixinBufferBuilder;
import fi.dy.masa.malilib.render.texture.MaLiLibComplexBinding;
import fi.dy.masa.malilib.render.texture.MaLiLibComplexTexture;

/**
 * MaLiLib 1.21.5+ RenderContext for In-Game Rendering
 * -
 * NOTE:  lineWidth is now part of the Vertex Buffer Builder params.
 */
public class RenderContext implements AutoCloseable
{
    private Supplier<String> name;
    private VertexFormat format;
    private PrimitiveTopology topology;
    private RenderPipeline pipeline;
    private GpuBuffer vertexBuffer;
    @Nullable private GpuBuffer indexBuffer;
    private RenderSystem.AutoStorageIndexBuffer shapeIndex;
    private IndexType indexType;
    private ByteBufferBuilder alloc;
    private BufferBuilder builder;
    private final HashMap<Integer, TextureResources> simpleTextures;
    private final HashMap<Integer, Identifier> simpleTextureToId;
    private final List<MaLiLibComplexTexture> complexTextures;
    @Nullable private MeshData.SortState sortState;
    private float[] offset;
    private int color;
    private boolean withOverlay;
    private boolean withLightmap;
    private boolean started;
    private boolean uploaded;
    private int indexCount;

    public RenderContext(Supplier<String> name, @Nonnull RenderPipeline shader, final int formatIndex)
            throws IllegalArgumentException
    {
        this.name = name;
        this.format = shader.getVertexFormatBinding(formatIndex);
        if (this.format == null)
        {
            throw new IllegalArgumentException("Invalid Vertex binding format index: "+formatIndex);
        }
        this.topology = shader.getPrimitiveTopology();
        this.alloc = new ByteBufferBuilder(this.format.getVertexSize() * 4);
        this.builder = new BufferBuilder(this.alloc, this.topology, this.format);
        this.shapeIndex = RenderSystem.getSequentialBuffer(this.topology);
        this.indexType = this.shapeIndex.type();
        this.pipeline = shader;
        this.vertexBuffer = null;
        this.indexBuffer = null;
        this.sortState = null;
        this.indexCount = -1;
        this.simpleTextures = new HashMap<>();
        this.simpleTextureToId = new HashMap<>();
        this.complexTextures = new ArrayList<>();
        this.withOverlay = false;
        this.withLightmap = false;
        this.offset = new float[]{0f, 0f, 0f};
        this.color = -1;
        this.started = true;
        this.uploaded = false;
    }

    public BufferBuilder start(Supplier<String> name, @Nonnull RenderPipeline shader, final int formatIndex)
    {
        this.reset();
        this.name = name;
        this.format = shader.getVertexFormatBinding(formatIndex);
        if (this.format == null)
        {
            throw new IllegalArgumentException("Invalid Vertex binding format index: "+formatIndex);
        }
        this.topology = shader.getPrimitiveTopology();
        this.alloc = new ByteBufferBuilder(this.format.getVertexSize() * 4);
        this.builder = new BufferBuilder(this.alloc, this.topology, this.format);
        this.shapeIndex = RenderSystem.getSequentialBuffer(this.topology);
        this.indexType = this.shapeIndex.type();
        this.pipeline = shader;
        this.vertexBuffer = null;
        this.indexBuffer = null;
        this.sortState = null;
        this.indexCount = -1;
        this.withOverlay = false;
        this.withLightmap = false;
        this.offset = new float[]{0f, 0f, 0f};
        this.color = -1;
        this.started = true;
        this.uploaded = false;
        return this.builder;
    }

    public boolean isStarted() { return this.started; }

    public boolean isUploaded() { return this.uploaded; }

    public String getName()
    {
        return this.name.get();
    }

    public BufferBuilder getBuilder()
    {
        return this.builder;
    }

    public VertexFormat getSelectedVertexFormat()
    {
        return this.format;
    }

    public List<VertexFormat> getShaderFormats()
    {
        return this.pipeline.getVertexFormatBindings();
    }

    public PrimitiveTopology getShaderTopology()
    {
        return this.pipeline.getPrimitiveTopology();
    }

    /**
     * BUILDER PHASE --
     * -
     * This is to simply ensure that the builder is stored again
     * @param builder ()
     * @return ()
     */
    public RenderContext setBuilder(BufferBuilder builder) throws RuntimeException
    {
        this.ensureBuilding(builder);
        this.builder = builder;
        return this;
    }

    public RenderContext offset(float[] value)
    {
        if (value.length != 3)
        {
            value = new float[]{0f, 0f, 0f};
        }

        this.offset[0] = value[0];
        this.offset[1] = value[1];
        this.offset[2] = value[2];

        return this;
    }

    public RenderContext color(int color)
    {
        this.color = color;
        return this;
    }

    public RenderContext withOverlay()
    {
        this.withOverlay = true;
        return this;
    }

    public RenderContext withLightmap()
    {
        this.withLightmap = true;
        return this;
    }

    /**
     * UPLOAD PHASE --
     * -
     * This uploads the BufferBuilder to the GpuBuffer for Drawing
     */
    public void upload() throws RuntimeException
    {
        this.upload(false);
    }

    public void upload(boolean shouldResort) throws RuntimeException
    {
        this.ensureSafeNoShader();
        this.ensureBuilding(this.builder);

        try (MeshData meshData = this.builder.build())
        {
            if (meshData != null)
            {
                this.upload(meshData, shouldResort);
            }
            else
            {
                throw new RuntimeException("Empty Mesh Data!");
            }
        }
    }

    public void upload(BufferBuilder builder) throws RuntimeException
    {
        this.upload(builder, false);
    }

    public void upload(BufferBuilder builder, boolean shouldResort) throws RuntimeException
    {
        this.ensureSafeNoShader();
        this.ensureBuilding(builder);
        this.builder = builder;

        try (MeshData meshData = this.builder.build())
        {
            if (meshData != null)
            {
                this.upload(meshData, shouldResort);
            }
            else
            {
                throw new RuntimeException("Empty Mesh Data!");
            }
        }
    }

    public void upload(MeshData meshData, boolean shouldResort) throws RuntimeException
    {
        this.ensureSafeNoShader();

        if (RenderSystem.isOnRenderThread() && meshData != null)
        {
            int expectedSize = meshData.vertexBuffer().remaining();

            if (this.vertexBuffer != null)
            {
                this.vertexBuffer.close();
            }

            if (this.indexBuffer != null)
            {
                this.indexBuffer.close();
                this.indexBuffer = null;
            }

            GpuDevice device = RenderSystem.tryGetDevice();

            if (device == null)
            {
                MaLiLib.LOGGER.warn("RenderContext#upload: GpuDevice is null for renderer '{}'", this.name.get());
                return;
            }

            if (this.vertexBuffer == null)
            {
                // BufferType.VERTICES - 40
                this.vertexBuffer = device.createBuffer(() -> this.name.get()+" VertexBuffer", 40, expectedSize);
            }
            else if (this.vertexBuffer.size() < expectedSize)
            {
                this.vertexBuffer.close();
                this.vertexBuffer = device.createBuffer(() -> this.name.get()+" VertexBuffer", 40, expectedSize);
            }

            CommandEncoder encoder = device.createCommandEncoder();

            if (!this.vertexBuffer.isClosed())
            {
                encoder.writeToBuffer(this.vertexBuffer.slice(), meshData.vertexBuffer());
            }
            else
            {
                throw new RuntimeException("Vertex Buffer is closed!");
            }

            // Resorting
            if (shouldResort && meshData.indexBuffer() != null)
            {
                if (this.indexBuffer != null && this.indexBuffer.size() >= meshData.indexBuffer().remaining())
                {
                    if (!this.indexBuffer.isClosed())
                    {
                        encoder.writeToBuffer(this.indexBuffer.slice(), meshData.indexBuffer());
                    }
                }
                else
                {
                    if (this.indexBuffer != null)
                    {
                        this.indexBuffer.close();
                    }

                    // BufferType.INDICES --> 72
                    this.indexBuffer = device.createBuffer(() -> this.name.get()+" IndexBuffer", 72, meshData.indexBuffer());
                }
            }
            else if (this.indexBuffer != null)
            {
                this.indexBuffer.close();
                this.indexBuffer = null;
            }

            this.indexCount = meshData.drawState().indexCount();
            this.indexType = meshData.drawState().indexType();
            this.uploaded = true;
//            meshData.close();
        }
    }

    /**
     * INDEX RESORTING PHASE --
     * -
     * Performs the Index Buffer Resorting
     */
    protected VertexSorting createVertexSorter(float x, float y, float z)
    {
        return VertexSorting.byDistance(x, y, z);
    }

    public VertexSorting createVertexSorter(Vec3 pos)
    {
        return this.createVertexSorter(pos, BlockPos.ZERO);
    }

    public VertexSorting createVertexSorter(Camera camera)
    {
        return this.createVertexSorter(camera.position(), BlockPos.ZERO);
    }

    public VertexSorting createVertexSorter(Camera camera, BlockPos origin)
    {
        return this.createVertexSorter(camera.position(), origin);
    }

    public VertexSorting createVertexSorter(Vec3 pos, BlockPos origin)
    {
        return VertexSorting.byDistance((float)(pos.x - (double)origin.getX()), (float)(pos.y - (double) origin.getY()), (float)(pos.z - (double) origin.getZ()));
    }

    public void startResorting(@Nonnull MeshData meshData, @Nonnull VertexSorting sorter) throws RuntimeException
    {
        this.ensureSafeNoBuffer();

        if (RenderSystem.isOnRenderThread())
        {
            this.sortState = meshData.sortQuads(this.alloc, sorter, ChunkSectionLayer.TRANSLUCENT);
            this.resortTranslucent(sorter);
        }
    }

    public boolean shouldResort()
    {
        return this.sortState != null;
    }

    public void resortTranslucent(@Nonnull VertexSorting sorter) throws RuntimeException
    {
        this.ensureSafeNoBuffer();

        if (RenderSystem.isOnRenderThread())
        {
            if (this.sortState == null)
            {
                throw new RuntimeException("Sort State is empty!");
            }

            ByteBufferBuilder.Result result = this.sortState.buildSortedIndexBuffer(this.alloc, sorter);

            if (result != null)
            {
                this.uploadIndex(result);
                result.close();
            }
            else
            {
                throw new RuntimeException("Unable to Store Sorting Data in Result Buffer!");
            }
        }
    }

    public void uploadIndex(@Nonnull ByteBufferBuilder.Result buffer) throws RuntimeException
    {
        this.ensureSafeNoBuffer();

        if (RenderSystem.isOnRenderThread())
        {
            GpuDevice device = RenderSystem.tryGetDevice();

            if (device == null)
            {
                MaLiLib.LOGGER.warn("RenderContext#uploadIndex: GpuDevice is null for renderer '{}'", this.name.get());
                return;
            }

            if (this.indexBuffer == null)
            {
                this.indexBuffer = device.createBuffer(() -> this.name.get()+" IndexBuffer", 72, buffer.byteBuffer());
            }
            else
            {
                if (!this.indexBuffer.isClosed())
                {
                    device.createCommandEncoder().writeToBuffer(this.indexBuffer.slice(), buffer.byteBuffer());
                }
                else
                {
                    throw new RuntimeException("Index Buffer is closed!");
                }
            }
        }
    }

    /**
     * BIND TEXTURE PHASE --
     * -
     * Performs the Texture Binding/Unbind for a simple "Shader Texture" layer
     * -------------------------------------------------------------------
     * [Sampler0] - Main or Atlas Texture
     * [Sampler1] - Overlay Texture
     * [Sampler2] - Lightmap Texture
     */
    public void bindTexture(Identifier id, int textureId, int width, int height) throws RuntimeException
    {
        this.ensureSafeNoBuffer();

        if (this.needsComplexTextures())
        {
            throw new RuntimeException("Needs Complex Textures!");
        }

        if (textureId < 0 || textureId > 12)
        {
            throw new RuntimeException("Invalid textureId of: "+textureId+" for texture: "+id.toString());
        }

        try
        {
            // Verify that we potentially have the correct texture by checking various values
            while (!this.isTextureValid(textureId, width, height))
            {
                this.simpleTextures.put(textureId, (TextureResources) RenderUtils.tex().getTexture(id));
                this.simpleTextureToId.put(textureId, id);

                if (this.isTextureValid(textureId, width, height))
                {
                    break;
                }
            }
        }
        catch (Exception err)
        {
            throw new RuntimeException("Exception reading Texture ["+id.toString()+"]: "+err.getMessage());
        }

        // General failure & cleanup
        if (this.simpleTextures.containsKey(textureId))
        {
            // Simple texture rebind since we already have a valid texture
            return;
        }

        MaLiLib.LOGGER.error("bindTexture: Error uploading texture [{}]", id.toString());

        if (this.simpleTextures.containsKey(textureId))
        {
            TextureResources tex = this.simpleTextures.remove(textureId);

            if (tex != null)
            {
                try
                {
                    tex.close();
                }
                catch (Exception ignored) {}
            }
        }
    }

    private boolean isTextureValid(int textureId, int width, int height)
    {
        if (this.simpleTextures.isEmpty() || !this.simpleTextures.containsKey(textureId) ||
            this.simpleTextureToId.isEmpty() || !this.simpleTextureToId.containsKey(textureId))
        {
            return false;
        }

        TextureResources tex = this.simpleTextures.get(textureId);
        Identifier id = this.simpleTextureToId.get(textureId);

		try (TextureContents content = TextureContents.load(RenderUtils.mc().getResourceManager(), id))
		{
			NativeImage image = content.image();

			if (image == null || image.getWidth() != width || image.getHeight() != height)
			{
				return false;
			}
		}
		catch (Exception e)
		{
			this.simpleTextures.remove(textureId).close();
            this.simpleTextureToId.remove(textureId);
			return false;
		}

        if (tex.textureView() == null || tex.textureView().isClosed())
        {
	        this.simpleTextures.remove(textureId).close();
            this.simpleTextureToId.remove(textureId);
            return false;
        }

        return true;
    }

    public void unbindTexture(@Nullable Identifier id)
    {
        if (id != null)
        {
            RenderUtils.tex().release(id);
        }

		List<Integer> list = new ArrayList<>();

		for (Map.Entry<Integer, Identifier> entry : this.simpleTextureToId.entrySet())
        {
			if (entry.getValue().equals(id))
			{
				list.add(entry.getKey());
			}
        }

		for (Integer key : list)
		{
            TextureResources tex = this.simpleTextures.remove(key);
            this.simpleTextureToId.remove(key);

            if (tex != null)
            {
                try
                {
                    RenderUtils.tex().release(id);
                    tex.close();
                }
                catch (Exception ignored) {}
            }
		}
    }

    /**
     * COMPLEX BIND TEXTURE PHASE --
     * -
     * Performs the Texture Binding/Unbind for a complex "Shader Texture" layer
     * -------------------------------------------------------------------
     * [Sampler0] - Main or Atlas Texture
     * [Sampler1] - Overlay Texture
     * [Sampler2] - Lightmap Texture
     */
    public void prepareComplexTextures(List<MaLiLibComplexBinding> additional)
    {
        this.ensureSafeNoBuffer();
        Minecraft mc = Minecraft.getInstance();
        SamplerCache samplers = RenderSystem.getSamplerCache();

        this.complexTextures.clear();

        if (this.withOverlay)
        {
            OverlayTexture overlay = mc.gameRenderer.overlayTexture();
            this.complexTextures.add(new MaLiLibComplexTexture("Sampler1", overlay.getTextureView(), samplers.getClampToEdge(FilterMode.LINEAR)));
        }
        if (this.withLightmap)
        {
            GpuTextureView lightmap = mc.gameRenderer.lightmap();
            this.complexTextures.add(new MaLiLibComplexTexture("Sampler2", lightmap, samplers.getClampToEdge(FilterMode.LINEAR)));
        }

        if (!additional.isEmpty())
        {
            TextureManager tex = mc.getTextureManager();

            additional.forEach((entry) ->
                               {
                                   TextureResources texture = (TextureResources) tex.getTexture(entry.location());
                                   GpuSampler sampler = entry.sampler().get();

                                   if (texture.textureView() != null)
                                   {
                                       this.complexTextures.add(
                                               new MaLiLibComplexTexture(
                                                       entry.name(), texture.textureView(),
                                                       sampler != null ? sampler : texture.sampler())
                                       );
                                   }
                               });
        }
    }

    private boolean needsComplexTextures()
    {
        return this.withOverlay || this.withLightmap;
    }

    /**
     * DRAW PHASE --
     * -
     * Performs the Renderer draw to the specified Frame Buffer
     */
    public void draw() throws RuntimeException
    {
        this.draw(false);
    }

    public void draw(boolean shouldResort) throws RuntimeException
    {
        this.ensureSafeNoBuffer();
        this.ensureBuilding(this.builder);
        MeshData meshData = this.builder.build();

        if (meshData != null)
        {
            this.draw(meshData, shouldResort);
            meshData.close();
        }
    }

    public void draw(MeshData meshData) throws RuntimeException
    {
        this.ensureSafeNoBuffer();
        this.draw(null, meshData, false, false, false);
    }

    public void draw(MeshData meshData, boolean shouldResort) throws RuntimeException
    {
        this.ensureSafeNoBuffer();
        this.draw(null, meshData, shouldResort, false, false);
    }

    public void draw(MeshData meshData, boolean shouldResort, boolean setColor) throws RuntimeException
    {
        this.ensureSafeNoBuffer();
        this.draw(null, meshData, shouldResort, setColor, false);
    }

    public void draw(MeshData meshData, boolean shouldResort, boolean setColor, boolean useOffset) throws RuntimeException
    {
        this.ensureSafeNoBuffer();
        this.draw(null, meshData, shouldResort, setColor, useOffset);
    }

    public void draw(@Nullable RenderTarget otherFb, MeshData meshData, boolean shouldResort) throws RuntimeException
    {
        this.ensureSafeNoBuffer();
        this.draw(otherFb, meshData, shouldResort, false, false);
    }

    public void draw(@Nullable RenderTarget otherFb, MeshData meshData, boolean shouldResort,
                     boolean setColor, boolean useOffset) throws RuntimeException
    {
        this.ensureSafeNoBuffer();

        if (RenderSystem.isOnRenderThread())
        {
            if (meshData == null)
            {
                this.indexCount = 0;
            }
            else
            {
                // Create & upload buffer
                if (this.indexCount < 1)
                {
                    //MaLiLib.LOGGER.warn("RenderContext#draw() [{}] --> upload()", this.name.get());
                    this.upload(meshData, shouldResort);
                }
            }

            // Draw
            if (this.indexCount > 0)
            {
                float[] rgba = {ARGB.redFloat(this.color), ARGB.greenFloat(this.color), ARGB.blueFloat(this.color), ARGB.alphaFloat(this.color)};

                //MaLiLib.LOGGER.warn("RenderContext#drawPost() [{}] --> drawInternal()", this.name.get());
                this.drawInternal(otherFb, rgba, setColor, useOffset);
            }
        }
    }

    public void drawPost() throws RuntimeException
    {
        this.ensureSafeNoTexture();
        this.drawPost(null, false, false);
    }

    public void drawPost(boolean setColor) throws RuntimeException
    {
        this.ensureSafeNoTexture();
        this.drawPost(null, setColor, false);
    }

    public void drawPost(@Nullable RenderTarget otherFb) throws RuntimeException
    {
        this.ensureSafeNoTexture();
        this.drawPost(otherFb, false, false);
    }

    public void drawPost(@Nullable RenderTarget otherFb, boolean setColor) throws RuntimeException
    {
        this.ensureSafeNoTexture();
        this.drawPost(otherFb, setColor, false);
    }

    public void drawPost(@Nullable RenderTarget otherFb, boolean setColor, boolean useOffset) throws RuntimeException
    {
        this.ensureSafeNoTexture();

        if (this.indexCount > 0)
        {
            float[] rgba = new float[]{ARGB.redFloat(this.color), ARGB.greenFloat(this.color), ARGB.blueFloat(this.color), ARGB.alphaFloat(this.color)};

            this.drawInternal(otherFb, rgba, setColor, useOffset);
        }
    }

    private void drawInternal(@Nullable RenderTarget otherTarget, float[] rgba, boolean setColor, boolean useOffset) throws RuntimeException
    {
        this.ensureSafeNoTexture();

        if (RenderSystem.isOnRenderThread())
        {
            Vector4f colorMod = new Vector4f(1f, 1f, 1f, 1f);
            Vector3f modelOffset = new Vector3f(0f, 0f, 0f);
            Matrix4f texMatrix = new Matrix4f();
//            float line = 0.0f;

            if (setColor)
            {
                colorMod.set(rgba);
            }

            if (useOffset)
            {
                modelOffset.set(this.offset);
            }

            GpuDevice device = RenderSystem.getDevice();

            if (device == null)
            {
                MaLiLib.LOGGER.warn("RenderContext#drawInternal: GpuDevice is null for renderer '{}'", this.name.get());
                return;
            }

            RenderTarget mainTarget = RenderUtils.mainTarget();
            GpuTextureView texture1;
            GpuTextureView texture2;

            if (otherTarget != null)
            {
                texture1 = otherTarget.getColorTextureView();
                texture2 = otherTarget.hasDepth() ? otherTarget.getDepthTextureView() : null;
            }
            else
            {
                texture1 = mainTarget.getColorTextureView();
                texture2 = mainTarget.hasDepth() ? mainTarget.getDepthTextureView() : null;
            }

            //MaLiLib.LOGGER.warn("RenderContext#drawInternal() [{}] --> new renderPass", this.name.get());
            GpuBuffer indexBuffer = this.shapeIndex.getBuffer(this.indexCount);

            //MaLiLib.LOGGER.warn("RenderContext#drawInternal() [{}] renderPass --> setUniform() // lineWidth [{}]", this.name.get(), width);

            GpuBufferSlice gpuSlice = RenderSystem.getDynamicUniforms()
                                                  .writeTransform(
                                                                RenderSystem.getModelViewMatrixCopy(),
                                                                colorMod,
                                                                modelOffset,
                                                                texMatrix);

            // Attach Frame buffers
            try (RenderPass pass = device.createCommandEncoder()
                                         .createRenderPass(this.name, RenderPassLayouts.COLOR_DEPTH, texture1, texture2)
            )
            {
//                MaLiLib.LOGGER.warn("RenderContext#drawInternal() [{}] renderPass --> setPipeline() [{}] // isDevelopment [{}]", this.name.get(), this.shader.getLocation().toString(), RenderPassImpl.IS_DEVELOPMENT);
                pass.setPipeline(RenderSystem.getCompiledPipeline(this.pipeline, pass.activeSubpass()));

                // TODO Add Scissor params
//                if (scissorState.enabled())
//                {
//                    pass.enableScissor(scissorState.x(), scissorState.y(), scissorState.width(), scissorState.height());
//                }

                RenderSystem.bindDefaultUniforms(pass);
                pass.setUniform("DynamicTransforms", gpuSlice);

                //MaLiLib.LOGGER.warn("RenderContext#drawInternal() [{}] renderPass --> setIndexBuffer() [{}]", this.name.get(), this.bufferIndex);
                if (this.indexBuffer == null)
                {
                    pass.setIndexBuffer(indexBuffer, this.shapeIndex.type());
                }
                else
                {
                    pass.setIndexBuffer(this.indexBuffer, this.indexType);
                }

                //MaLiLib.LOGGER.warn("RenderContext#drawInternal() [{}] renderPass --> setVertexBuffer() [0]", this.name.get());
                pass.setVertexBuffer(0, this.vertexBuffer.slice());

                if (!this.complexTextures.isEmpty())
                {
                    for (MaLiLibComplexTexture entry : this.complexTextures)
                    {
                        pass.setUniform(entry.name(), entry.texture(), entry.sampler());
                    }
                }
                else if (!this.simpleTextures.isEmpty())
                {
	                for (int i = 0; i < this.simpleTextures.size(); i++)
	                {
						if (this.simpleTextures.containsKey(i))
						{
                            TextureResources tex = this.simpleTextures.get(i);

							if (tex != null)
							{
								pass.setUniform("Sampler"+i, tex.textureView(), tex.sampler());
							}
						}
	                }
                }

                //MaLiLib.LOGGER.warn("RenderContext#drawInternal() [{}] renderPass --> drawIndexed() [0, {}]", this.name.get(), this.bufferIndex);
                pass.drawIndexed(this.indexCount, 1, 0, 0, 0);
            }

            //MaLiLib.LOGGER.warn("RenderContext#drawInternal() [{}] --> END", this.name.get());
        }
    }

    private void ensureBuilding(BufferBuilder builder) throws RuntimeException
    {
        // Check BufferBuilder status
        if (!((IMixinBufferBuilder) builder).malilib_isBuilding())
        {
            throw new RuntimeException("Buffer Builder is not building!");
        }

        if (((IMixinBufferBuilder) builder).malilib_getVertexCount() == 0)
        {
            throw new RuntimeException("Buffer Builder vertices are zero!");
        }

        if (((IMixinBufferBuilder) builder).malilib_getVertexPointer() == -1L)
        {
            throw new RuntimeException("Buffer Builder has no vertices!");
        }
    }

    private void ensureSafeNoShader() throws RuntimeException
    {
        if (!this.started)
        {
            throw new RuntimeException("Context not started!");
        }

        if (this.alloc == null)
        {
            throw new RuntimeException("Allocator not valid!");
        }

        if (this.builder == null)
        {
            throw new RuntimeException("Buffer Builder not valid!");
        }

        if (this.name.get().isEmpty())
        {
            this.name = () -> "RenderContext";
        }
    }

    private void ensureSafeNoBuffer() throws RuntimeException
    {
        this.ensureSafeNoShader();

        if (this.pipeline == null)
        {
            throw new RuntimeException("Shader Pipeline not valid!");
        }
    }

    private void ensureSafeNoTexture() throws RuntimeException
    {
        this.ensureSafeNoBuffer();

        if (this.vertexBuffer == null)
        {
            throw new RuntimeException("GpuBuffer not uploaded!");
        }
    }

    private void ensureSafe()
    {
        this.ensureSafeNoTexture();

        if (this.simpleTextures.isEmpty())
        {
            throw new RuntimeException("A Texture Object is expected to be bound");
        }
    }

    public void reset()
    {
        if (this.vertexBuffer != null)
        {
            this.vertexBuffer.close();
            this.vertexBuffer = null;
        }

        if (this.indexBuffer != null)
        {
            this.indexBuffer.close();
            this.indexBuffer = null;
        }

        if (this.sortState != null)
        {
            this.sortState = null;
        }

        if (this.builder != null)
        {
            if (((IMixinBufferBuilder) this.builder).malilib_isBuilding() &&
                ((IMixinBufferBuilder) this.builder).malilib_getVertexCount() != 0)
            {
                try
                {
                    MeshData meshData = this.builder.build();

                    if (meshData != null)
                    {
                        meshData.close();
                    }
                }
                catch (Exception ignored) { }
            }

            this.builder = null;
        }

        if (this.alloc != null)
        {
            this.alloc.close();
            this.alloc = null;
        }

        this.indexCount = -1;
        this.indexType = null;
        this.offset = new float[]{0f, 0f, 0f};
        this.color = -1;
        this.started = false;
        this.uploaded = false;
    }

    @Override
    public void close() throws Exception
    {
        if (!this.simpleTextures.isEmpty())
        {
			for (Map.Entry<Integer, TextureResources> entry : this.simpleTextures.entrySet())
			{
                Identifier id = this.simpleTextureToId.getOrDefault(entry.getKey(), null);

                if (id != null)
                {
                    RenderUtils.tex().release(id);
                }

                entry.getValue().close();
			}

            this.simpleTextures.clear();
        }

        if (!this.simpleTextureToId.isEmpty())
        {
            this.simpleTextureToId.clear();
        }

        if (!this.complexTextures.isEmpty())
        {
            this.complexTextures.clear();
        }

        this.reset();
    }
}
