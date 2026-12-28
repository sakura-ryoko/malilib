package fi.dy.masa.malilib.mixin.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.*;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fi.dy.masa.malilib.MaLiLibReference;
import fi.dy.masa.malilib.compat.iris.IrisCompat;
import fi.dy.masa.malilib.render.MaLiLibPipelines;

@Mixin(value = RenderPipelines.class)
public abstract class MixinRenderPipelines
{
	@Shadow
	@Final
	public static RenderPipeline.Snippet GLOBALS_SNIPPET;
	// AKA, the legacy Vanilla "default blend mode".
    @Unique private static final BlendFunction MASA_BLEND = new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA, BlendFactor.ONE, BlendFactor.ZERO);
    @Unique private static final BlendFunction MASA_BLEND_SIMPLE = new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);

	@Unique
	private static Identifier getId(String id)
	{
		return Identifier.fromNamespaceAndPath(MaLiLibReference.MOD_ID, id);
	}

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void malilib_onRegisterPipelines(CallbackInfo ci)
    {
		// todo POSITION_COLOR Snippet
	    MaLiLibPipelines.POSITION_COLOR_STAGE =
			    RenderPipeline.builder()
			                  .withVertexShader(getId("int_position_color"))
			                  .withFragmentShader(getId("int_position_color"))
			                  .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			                  .withBindGroupLayout(BindGroupLayouts.PROJECTION)
			                  .withPrimitiveTopology(PrimitiveTopology.QUADS)
			                  .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
			                  .buildSnippet();

	    MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_STAGE =
			    RenderPipeline.builder(MaLiLibPipelines.POSITION_COLOR_STAGE)
			                  .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			                  .buildSnippet();

	    MaLiLibPipelines.POSITION_COLOR_MASA_STAGE =
			    RenderPipeline.builder(MaLiLibPipelines.POSITION_COLOR_STAGE)
			                  .withColorTargetState(new ColorTargetState(MASA_BLEND))
			                  .buildSnippet();

	    // todo POSITION_COLOR_TRANSLUCENT
	    MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_NO_DEPTH =
			    RenderPipeline.builder(MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/position_color/translucent/no_depth"))
			                  .withCull(false)
			                  .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
			                  .build();

	    MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_1 =
			    RenderPipeline.builder(MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/position_color/translucent/lequal_depth/offset_1"))
			                  .withCull(false)
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 0.3f, 0.6f))
			                  .build();

	    MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_2 =
			    RenderPipeline.builder(MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/position_color/translucent/lequal_depth/offset_2"))
			                  .withCull(false)
			                  // The slope part is zero when looking at a face head-on, so the constant alone must cover float rounding differences
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 0.4f, 256f))
			                  .build();

	    MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_3 =
			    RenderPipeline.builder(MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/position_color/translucent/lequal_depth/offset_3"))
			                  .withCull(false)
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 3f, 3f))
			                  .build();

	    MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_4 =
			    RenderPipeline.builder(MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/position_color/translucent/lequal_depth/offset_4"))
			                  .withCull(false)
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 4f, 4f))
			                  .build();

	    MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_LEQUAL_DEPTH =
			    RenderPipeline.builder(MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/position_color/translucent/lequal_depth"))
			                  .withCull(false)
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
			                  .build();

	    MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT =
			    RenderPipeline.builder(MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/position_color/translucent"))
			                  .build();

	    // todo POSITION_COLOR_MASA
	    MaLiLibPipelines.POSITION_COLOR_MASA_NO_DEPTH =
			    RenderPipeline.builder(MaLiLibPipelines.POSITION_COLOR_MASA_STAGE)
			                  .withLocation(getId("pipeline/position_color/masa/no_depth"))
			                  .withCull(false)
			                  .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
			                  .build();

	    MaLiLibPipelines.POSITION_COLOR_MASA_LEQUAL_DEPTH_OFFSET_1 =
			    RenderPipeline.builder(MaLiLibPipelines.POSITION_COLOR_MASA_STAGE)
			                  .withLocation(getId("pipeline/position_color/masa/lequal_depth/offset_1"))
			                  .withCull(false)
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 0.3f, 0.6f))
			                  .build();

	    MaLiLibPipelines.POSITION_COLOR_MASA_LEQUAL_DEPTH_OFFSET_2 =
			    RenderPipeline.builder(MaLiLibPipelines.POSITION_COLOR_MASA_STAGE)
			                  .withLocation(getId("pipeline/position_color/masa/lequal_depth/offset_2"))
			                  .withCull(false)
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 0.4f, 0.8f))
			                  .build();

	    MaLiLibPipelines.POSITION_COLOR_MASA_LEQUAL_DEPTH_OFFSET_3 =
			    RenderPipeline.builder(MaLiLibPipelines.POSITION_COLOR_MASA_STAGE)
			                  .withLocation(getId("pipeline/position_color/masa/lequal_depth/offset_3"))
			                  .withCull(false)
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 3f, 3f))
			                  .build();

	    MaLiLibPipelines.POSITION_COLOR_MASA_LEQUAL_DEPTH_OFFSET_4 =
			    RenderPipeline.builder(MaLiLibPipelines.POSITION_COLOR_MASA_STAGE)
			                  .withLocation(getId("pipeline/position_color/masa/lequal_depth/offset_4"))
			                  .withCull(false)
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 4f, 4f))
			                  .build();

	    MaLiLibPipelines.POSITION_COLOR_MASA_LEQUAL_DEPTH =
			    RenderPipeline.builder(MaLiLibPipelines.POSITION_COLOR_MASA_STAGE)
			                  .withLocation(getId("pipeline/position_color/masa/lequal_depth"))
			                  .withCull(false)
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
			                  .build();

	    MaLiLibPipelines.POSITION_COLOR_MASA =
			    RenderPipeline.builder(MaLiLibPipelines.POSITION_COLOR_MASA_STAGE)
			                  .withLocation(getId("pipeline/position_color/masa"))
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
			                  .build();

		// todo TEXT_PLATE_BG
	    MaLiLibPipelines.TEXT_PLATE_BG_MASA_NO_DEPTH =
			    RenderPipeline.builder(MaLiLibPipelines.POSITION_COLOR_MASA_STAGE)
			                              .withLocation(getId("pipeline/text_plate_bg/no_depth"))
			                              .withCull(false)
			                              .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
			                              .build();

	    MaLiLibPipelines.TEXT_PLATE_BG_MASA =
			    RenderPipeline.builder(MaLiLibPipelines.POSITION_COLOR_MASA_STAGE)
			                              .withLocation(getId("pipeline/text_plate_bg"))
			                              .withCull(false)
			                              .build();

	    // todo FAKE_LINES Snippet
	    MaLiLibPipelines.FAKE_LINES_STAGE =
			    RenderPipeline.builder()
			                  .withVertexShader(getId("fake_lines"))
			                  .withFragmentShader(getId("fake_lines"))
			                  .withBindGroupLayout(BindGroupLayouts.GLOBALS)
			                  .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			                  .withBindGroupLayout(BindGroupLayouts.PROJECTION)
			                  .withPrimitiveTopology(PrimitiveTopology.LINES)
			                  .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH)
			                  .buildSnippet();

	    MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_STAGE =
			    RenderPipeline.builder(MaLiLibPipelines.FAKE_LINES_STAGE)
			                  .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			                  .buildSnippet();

	    // todo FAKE_LINES_TRANSLUCENT
	    MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_NO_DEPTH =
			    RenderPipeline.builder(MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/fake_lines/translucent/no_depth"))
			                  .withCull(false)
			                  .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
			                  .build();

	    MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_1 =
			    RenderPipeline.builder(MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/fake_lines/translucent/lequal_depth/offset_1"))
			                  .withCull(false)
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 0.3f, 0.6f))
			                  .build();

	    MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_2 =
			    RenderPipeline.builder(MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/fake_lines/translucent/lequal_depth/offset_2"))
			                  .withCull(false)
			                  // The slope part is zero when looking at a face head-on, so the constant alone must cover float rounding differences
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 0.4f, 256f))
			                  .build();

	    MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_3 =
			    RenderPipeline.builder(MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/fake_lines/translucent/lequal_depth/offset_3"))
			                  .withCull(false)
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 3f, 3f))
			                  .build();

	    MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_4 =
			    RenderPipeline.builder(MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/fake_lines/translucent/lequal_depth/offset_4"))
			                  .withCull(false)
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 4f, 4f))
			                  .build();

	    MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_LEQUAL_DEPTH =
			    RenderPipeline.builder(MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/fake_lines/translucent/lequal_depth"))
			                  .withCull(false)
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
			                  .build();

	    MaLiLibPipelines.FAKE_LINES_TRANSLUCENT =
			    RenderPipeline.builder(MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/fake_lines/translucent"))
			                  .withCull(false)
			                  .build();

	    // todo POSITION_TEX_COLOR
	    MaLiLibPipelines.POSITION_TEX_COLOR_STAGE =
			    RenderPipeline.builder()
			                  .withVertexShader(getId("int_position_tex_color"))
			                  .withFragmentShader(getId("int_position_tex_color"))
			                  .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			                  .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                              .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                              .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
                              .withPrimitiveTopology(PrimitiveTopology.QUADS)
			                  .buildSnippet();

	    MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_STAGE =
			    RenderPipeline.builder(MaLiLibPipelines.POSITION_TEX_COLOR_STAGE)
			                  .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			                  .buildSnippet();

	    MaLiLibPipelines.POSITION_TEX_COLOR_MASA_STAGE =
			    RenderPipeline.builder(MaLiLibPipelines.POSITION_TEX_COLOR_STAGE)
			                  .withColorTargetState(new ColorTargetState(MASA_BLEND))
			                  .buildSnippet();

	    // todo POSITION_TEX_COLOR_TRANSLUCENT
        MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_NO_DEPTH =
                RenderPipeline.builder(MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_STAGE)
                              .withLocation(getId("pipeline/position_tex_color/translucent/no_depth"))
                              .withCull(false)
                              .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
                              .build();

        MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_1 =
                RenderPipeline.builder(MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_STAGE)
                              .withLocation(getId("pipeline/position_tex_color/translucent/lequal_depth/offset_1"))
                              .withCull(false)
                              .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 0.3f, 0.6f))
                              .build();

        MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_2 =
                RenderPipeline.builder(MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_STAGE)
                              .withLocation(getId("pipeline/position_tex_color/translucent/lequal_depth/offset_2"))
                              .withCull(false)
                              .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 0.4f, 0.8f))
                              .build();

        MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_3 =
                RenderPipeline.builder(MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_STAGE)
                              .withLocation(getId("pipeline/position_tex_color/translucent/lequal_depth/offset_3"))
                              .withCull(false)
                              .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 3f, 3f))
                              .build();

	    MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_4 =
			    RenderPipeline.builder(MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/position_tex_color/translucent/lequal_depth/offset_4"))
			                  .withCull(false)
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 4f, 4f))
			                  .build();

	    MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_LEQUAL_DEPTH =
                RenderPipeline.builder(MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_STAGE)
                              .withLocation(getId("pipeline/position_tex_color/translucent/lequal_depth"))
                              .withCull(false)
                              .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
                              .build();

        MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT =
                RenderPipeline.builder(MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_STAGE)
                              .withLocation(getId("pipeline/position_tex_color/translucent"))
                              .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
                              .build();

        // todo POSITION_TEX_COLOR_MASA
        MaLiLibPipelines.POSITION_TEX_COLOR_MASA_NO_DEPTH =
                RenderPipeline.builder(MaLiLibPipelines.POSITION_TEX_COLOR_MASA_STAGE)
                              .withLocation(getId("pipeline/position_tex_color/masa/no_depth"))
                              .withCull(false)
                              .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
                              .build();

        MaLiLibPipelines.POSITION_TEX_COLOR_MASA_LEQUAL_DEPTH_OFFSET_1 =
                RenderPipeline.builder(MaLiLibPipelines.POSITION_TEX_COLOR_MASA_STAGE)
                              .withLocation(getId("pipeline/position_tex_color/masa/lequal_depth/offset_1"))
                              .withCull(false)
                              .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 0.3f, 0.6f))
                              .build();

        MaLiLibPipelines.POSITION_TEX_COLOR_MASA_LEQUAL_DEPTH_OFFSET_2 =
                RenderPipeline.builder(MaLiLibPipelines.POSITION_TEX_COLOR_MASA_STAGE)
                              .withLocation(getId("pipeline/position_tex_color/masa/lequal_depth/offset_2"))
                              .withCull(false)
                              .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 0.4f, 0.8f))
                              .build();

        MaLiLibPipelines.POSITION_TEX_COLOR_MASA_LEQUAL_DEPTH_OFFSET_3 =
                RenderPipeline.builder(MaLiLibPipelines.POSITION_TEX_COLOR_MASA_STAGE)
                              .withLocation(getId("pipeline/position_tex_color/masa/lequal_depth/offset_3"))
                              .withCull(false)
                              .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 3f, 3f))
                              .build();

	    MaLiLibPipelines.POSITION_TEX_COLOR_MASA_LEQUAL_DEPTH_OFFSET_4 =
			    RenderPipeline.builder(MaLiLibPipelines.POSITION_TEX_COLOR_MASA_STAGE)
			                  .withLocation(getId("pipeline/position_tex_color/masa/lequal_depth/offset_4"))
			                  .withCull(false)
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 4f, 4f))
			                  .build();

	    MaLiLibPipelines.POSITION_TEX_COLOR_MASA_LEQUAL_DEPTH =
                RenderPipeline.builder(MaLiLibPipelines.POSITION_TEX_COLOR_MASA_STAGE)
                              .withLocation(getId("pipeline/position_tex_color/masa/lequal_depth"))
                              .withCull(false)
                              .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
                              .build();

        MaLiLibPipelines.POSITION_TEX_COLOR_MASA =
                RenderPipeline.builder(MaLiLibPipelines.POSITION_TEX_COLOR_MASA_STAGE)
                              .withLocation(getId("pipeline/position_tex_color/masa"))
                              .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
                              .build();

	    // todo DEBUG_LINES Snippet
	    MaLiLibPipelines.DEBUG_LINES_STAGE =
			    RenderPipeline.builder()
                              .withVertexShader(getId("int_position_color"))
                              .withFragmentShader(getId("int_position_color"))
                              .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                              .withBindGroupLayout(BindGroupLayouts.PROJECTION)
			                  .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
			                  .withPrimitiveTopology(PrimitiveTopology.DEBUG_LINES)
			                  .buildSnippet();

	    MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT_STAGE =
			    RenderPipeline.builder(MaLiLibPipelines.DEBUG_LINES_STAGE)
			                  .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			                  .buildSnippet();

	    // todo DEBUG_LINES_TRANSLUCENT
        MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT_NO_DEPTH =
                RenderPipeline.builder(MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT_STAGE)
                              .withLocation(getId("pipeline/debug_lines/translucent/no_depth"))
                              .withCull(false)
                              .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
                              .build();

        MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_1 =
                RenderPipeline.builder(MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT_STAGE)
                              .withLocation(getId("pipeline/debug_lines/translucent/lequal_depth/offset_1"))
                              .withCull(false)
                              .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 0.8f, 1.8f))
                              .build();

        MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_2 =
                RenderPipeline.builder(MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT_STAGE)
                              .withLocation(getId("pipeline/debug_lines/translucent/lequal_depth/offset_2"))
                              .withCull(false)
                              .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 1.2f, 0.2f))
                              .build();

        MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_3 =
                RenderPipeline.builder(MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT_STAGE)
                              .withLocation(getId("pipeline/debug_lines/translucent/lequal_depth/offset_3"))
                              .withCull(false)
                              .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 3.0f, 3.0f))
                              .build();

	    MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_4 =
			    RenderPipeline.builder(MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/debug_lines/translucent/lequal_depth/offset_4"))
			                  .withCull(false)
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 4.0f, 4.0f))
			                  .build();

	    MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT_LEQUAL_DEPTH =
			    RenderPipeline.builder(MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/debug_lines/translucent/lequal_depth"))
			                  .withCull(false)
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
			                  .build();

	    MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT =
                RenderPipeline.builder(MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT_STAGE)
                              .withLocation(getId("pipeline/debug_lines/translucent"))
                              .build();

	    // todo DEBUG_LINE_STRIP
	    MaLiLibPipelines.DEBUG_LINE_STRIP_STAGE =
			    RenderPipeline.builder()
                              .withVertexShader(getId("int_position_color"))
                              .withFragmentShader(getId("int_position_color"))
                              .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                              .withBindGroupLayout(BindGroupLayouts.PROJECTION)
			                  .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
			                  .withPrimitiveTopology(PrimitiveTopology.DEBUG_LINE_STRIP)
			                  .buildSnippet();

	    MaLiLibPipelines.DEBUG_LINE_STRIP_TRANSLUCENT_STAGE =
			    RenderPipeline.builder(MaLiLibPipelines.DEBUG_LINE_STRIP_STAGE)
			                  .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			                  .buildSnippet();

	    // todo DEBUG_LINE_STRIP_TRANSLUCENT
        MaLiLibPipelines.DEBUG_LINE_STRIP_TRANSLUCENT_NO_DEPTH =
                RenderPipeline.builder(MaLiLibPipelines.DEBUG_LINE_STRIP_TRANSLUCENT_STAGE)
                              .withLocation(getId("pipeline/debug_line_strip/translucent/no_depth"))
                              .withCull(false)
                              .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
                              .build();

        MaLiLibPipelines.DEBUG_LINE_STRIP_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_1 =
                RenderPipeline.builder(MaLiLibPipelines.DEBUG_LINE_STRIP_TRANSLUCENT_STAGE)
                              .withLocation(getId("pipeline/debug_line_strip/translucent/lequal_depth/offset_1"))
                              .withCull(false)
                              .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 0.8f, 1.8f))
                              .build();

        MaLiLibPipelines.DEBUG_LINE_STRIP_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_2 =
                RenderPipeline.builder(MaLiLibPipelines.DEBUG_LINE_STRIP_TRANSLUCENT_STAGE)
                              .withLocation(getId("pipeline/debug_line_strip/translucent/lequal_depth/offset_2"))
                              .withCull(false)
                              .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 1.2f, 0.2f))
                              .build();

        MaLiLibPipelines.DEBUG_LINE_STRIP_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_3 =
                RenderPipeline.builder(MaLiLibPipelines.DEBUG_LINE_STRIP_TRANSLUCENT_STAGE)
                              .withLocation(getId("pipeline/debug_line_strip/translucent/lequal_depth/offset_3"))
                              .withCull(false)
                              .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 3.0f, 3.0f))
                              .build();

	    MaLiLibPipelines.DEBUG_LINE_STRIP_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_4 =
			    RenderPipeline.builder(MaLiLibPipelines.DEBUG_LINE_STRIP_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/debug_line_strip/translucent/lequal_depth/offset_4"))
			                  .withCull(false)
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 4.0f, 4.0f))
			                  .build();

	    MaLiLibPipelines.DEBUG_LINE_STRIP_TRANSLUCENT_LEQUAL_DEPTH =
			    RenderPipeline.builder(MaLiLibPipelines.DEBUG_LINE_STRIP_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/debug_line_strip/translucent/lequal_depth"))
			                  .withCull(false)
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 4.0f, 4.0f))
			                  .build();

	    MaLiLibPipelines.DEBUG_LINE_STRIP_TRANSLUCENT =
                RenderPipeline.builder(MaLiLibPipelines.DEBUG_LINE_STRIP_TRANSLUCENT_STAGE)
                              .withLocation(getId("pipeline/debug_line_strip/translucent"))
                              .build();

	    // todo TEXT Snippet
	    MaLiLibPipelines.TEXT_STAGE =
			    RenderPipeline.builder(GLOBALS_SNIPPET)
			                  .withVertexShader("core/text")
			                  .withFragmentShader("core/text")
			                  .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			                  .withBindGroupLayout(BindGroupLayouts.PROJECTION)
			                  .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
			                  .withPrimitiveTopology(PrimitiveTopology.QUADS)
			                  .buildSnippet();

	    MaLiLibPipelines.TEXT_LIGHTMAP_STAGE =
			    RenderPipeline.builder(GLOBALS_SNIPPET)
			                  .withVertexShader("core/text")
			                  .withFragmentShader("core/text")
			                  .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			                  .withBindGroupLayout(BindGroupLayouts.PROJECTION)
			                  .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
			                  .withBindGroupLayout(BindGroupLayouts.FOG)
			                  .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
			                  .withPrimitiveTopology(PrimitiveTopology.QUADS)
			                  .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_LIGHTMAP_COLOR)
			                  .withShaderDefine("AFFECTED_BY_FOG_AND_LIGHT")
			                  .buildSnippet();

	    MaLiLibPipelines.TEXT_TRANSLUCENT_STAGE =
			    RenderPipeline.builder(MaLiLibPipelines.TEXT_STAGE)
			                  .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			                  .buildSnippet();

	    MaLiLibPipelines.TEXT_LIGHTMAP_TRANSLUCENT_STAGE =
			    RenderPipeline.builder(MaLiLibPipelines.TEXT_LIGHTMAP_STAGE)
			                  .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			                  .buildSnippet();

		// todo TEXT
	    MaLiLibPipelines.TEXT_LIGHTMAP_TRANSLUCENT =
			    RenderPipeline.builder(MaLiLibPipelines.TEXT_LIGHTMAP_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/text/lightmap/translucent"))
			                  .withDepthStencilState(DepthStencilState.DEFAULT)
			                  .build();

	    MaLiLibPipelines.TEXT_LIGHTMAP_TRANSLUCENT_GRAYSCALE =
			    RenderPipeline.builder(MaLiLibPipelines.TEXT_LIGHTMAP_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/text/lightmap/translucent/grayscale"))
			                  .withShaderDefine("IS_GRAYSCALE")
			                  .withDepthStencilState(DepthStencilState.DEFAULT)
			                  .build();

	    MaLiLibPipelines.TEXT_LIGHTMAP_TRANSLUCENT_OFFSET =
			    RenderPipeline.builder(MaLiLibPipelines.TEXT_LIGHTMAP_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/text/lightmap/translucent/offset"))
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true, 1.0F, 10.0F))
			                  .build();

	    MaLiLibPipelines.TEXT_LIGHTMAP_TRANSLUCENT_OFFSET_GRAYSCALE =
			    RenderPipeline.builder(MaLiLibPipelines.TEXT_LIGHTMAP_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/text/lightmap/translucent/offset/grayscale"))
			                  .withShaderDefine("IS_GRAYSCALE")
			                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true, 1.0F, 10.0F))
			                  .build();

	    MaLiLibPipelines.TEXT_LIGHTMAP_TRANSLUCENT_OFFSET_NO_DEPTH =
			    RenderPipeline.builder(MaLiLibPipelines.TEXT_LIGHTMAP_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/text/lightmap/translucent/offset/no_depth"))
			                  .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, true, 1.0F, 10.0F))
			                  .build();

	    MaLiLibPipelines.TEXT_LIGHTMAP_TRANSLUCENT_OFFSET_NO_DEPTH_GRAYSCALE =
			    RenderPipeline.builder(MaLiLibPipelines.TEXT_LIGHTMAP_TRANSLUCENT_STAGE)
			                  .withLocation(getId("pipeline/text/lightmap/translucent/offset/no_depth/grayscale"))
			                  .withShaderDefine("IS_GRAYSCALE")
			                  .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, true, 1.0F, 10.0F))
			                  .build();

	    // Try registering with Iris.
        IrisCompat.registerPipelines();
    }
}
