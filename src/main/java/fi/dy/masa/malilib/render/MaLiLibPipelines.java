package fi.dy.masa.malilib.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;

/**
 * This is meant as a central place to manage all custom Render Pipelines
 */
public class MaLiLibPipelines
{
	// todo POSITION_COLOR Snippet
	public static RenderPipeline.Snippet POSITION_COLOR_STAGE;
	public static RenderPipeline.Snippet POSITION_COLOR_TRANSLUCENT_STAGE;
	public static RenderPipeline.Snippet POSITION_COLOR_MASA_STAGE;

    // POSITION_COLOR_TRANSLUCENT
    public static RenderPipeline POSITION_COLOR_TRANSLUCENT_NO_DEPTH;
    public static RenderPipeline POSITION_COLOR_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_1;
    public static RenderPipeline POSITION_COLOR_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_2;
    public static RenderPipeline POSITION_COLOR_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_3;
	public static RenderPipeline POSITION_COLOR_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_4;
    public static RenderPipeline POSITION_COLOR_TRANSLUCENT_LEQUAL_DEPTH;
    public static RenderPipeline POSITION_COLOR_TRANSLUCENT;

    // POSITION_COLOR_MASA
    public static RenderPipeline POSITION_COLOR_MASA_NO_DEPTH;
    public static RenderPipeline POSITION_COLOR_MASA_LEQUAL_DEPTH_OFFSET_1;
    public static RenderPipeline POSITION_COLOR_MASA_LEQUAL_DEPTH_OFFSET_2;
    public static RenderPipeline POSITION_COLOR_MASA_LEQUAL_DEPTH_OFFSET_3;
	public static RenderPipeline POSITION_COLOR_MASA_LEQUAL_DEPTH_OFFSET_4;
    public static RenderPipeline POSITION_COLOR_MASA_LEQUAL_DEPTH;
    public static RenderPipeline POSITION_COLOR_MASA;

	// TEXT_PLATE_BG
	public static RenderPipeline TEXT_PLATE_BG_MASA_NO_DEPTH;
	public static RenderPipeline TEXT_PLATE_BG_MASA;

	// todo FAKE_LINES Snippet
	public static RenderPipeline.Snippet FAKE_LINES_STAGE;
	public static RenderPipeline.Snippet FAKE_LINES_TRANSLUCENT_STAGE;

	// FAKE_LINES_TRANSLUCENT
	public static RenderPipeline FAKE_LINES_TRANSLUCENT_NO_DEPTH;
	public static RenderPipeline FAKE_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_1;
	public static RenderPipeline FAKE_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_2;
	public static RenderPipeline FAKE_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_3;
	public static RenderPipeline FAKE_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_4;
	public static RenderPipeline FAKE_LINES_TRANSLUCENT_LEQUAL_DEPTH;
	public static RenderPipeline FAKE_LINES_TRANSLUCENT;

	// todo POSITION_TEX_COLOR Snippet
	public static RenderPipeline.Snippet POSITION_TEX_COLOR_STAGE;
	public static RenderPipeline.Snippet POSITION_TEX_COLOR_TRANSLUCENT_STAGE;
	public static RenderPipeline.Snippet POSITION_TEX_COLOR_MASA_STAGE;

	// POSITION_TEX_COLOR_TRANSLUCENT
    public static RenderPipeline POSITION_TEX_COLOR_TRANSLUCENT_NO_DEPTH;
    public static RenderPipeline POSITION_TEX_COLOR_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_1;
    public static RenderPipeline POSITION_TEX_COLOR_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_2;
    public static RenderPipeline POSITION_TEX_COLOR_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_3;
	public static RenderPipeline POSITION_TEX_COLOR_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_4;
    public static RenderPipeline POSITION_TEX_COLOR_TRANSLUCENT_LEQUAL_DEPTH;
    public static RenderPipeline POSITION_TEX_COLOR_TRANSLUCENT;

    // POSITION_TEX_COLOR_MASA
    public static RenderPipeline POSITION_TEX_COLOR_MASA_NO_DEPTH;
    public static RenderPipeline POSITION_TEX_COLOR_MASA_LEQUAL_DEPTH_OFFSET_1;
    public static RenderPipeline POSITION_TEX_COLOR_MASA_LEQUAL_DEPTH_OFFSET_2;
    public static RenderPipeline POSITION_TEX_COLOR_MASA_LEQUAL_DEPTH_OFFSET_3;
	public static RenderPipeline POSITION_TEX_COLOR_MASA_LEQUAL_DEPTH_OFFSET_4;
    public static RenderPipeline POSITION_TEX_COLOR_MASA_LEQUAL_DEPTH;
    public static RenderPipeline POSITION_TEX_COLOR_MASA;

	// todo DEBUG_LINES Snippet
	public static RenderPipeline.Snippet DEBUG_LINES_STAGE;
	public static RenderPipeline.Snippet DEBUG_LINES_TRANSLUCENT_STAGE;

    // DEBUG_LINES_TRANSLUCENT
    public static RenderPipeline DEBUG_LINES_TRANSLUCENT_NO_DEPTH;
    public static RenderPipeline DEBUG_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_1;
    public static RenderPipeline DEBUG_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_2;
    public static RenderPipeline DEBUG_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_3;
	public static RenderPipeline DEBUG_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_4;
	public static RenderPipeline DEBUG_LINES_TRANSLUCENT_LEQUAL_DEPTH;
    public static RenderPipeline DEBUG_LINES_TRANSLUCENT;

	// todo DEBUG_LINE_STRIP Snippet
	public static RenderPipeline.Snippet DEBUG_LINE_STRIP_STAGE;
	public static RenderPipeline.Snippet DEBUG_LINE_STRIP_TRANSLUCENT_STAGE;

    // DEBUG_LINE_STRIP_TRANSLUCENT
    public static RenderPipeline DEBUG_LINE_STRIP_TRANSLUCENT_NO_DEPTH;
    public static RenderPipeline DEBUG_LINE_STRIP_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_1;
    public static RenderPipeline DEBUG_LINE_STRIP_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_2;
    public static RenderPipeline DEBUG_LINE_STRIP_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_3;
	public static RenderPipeline DEBUG_LINE_STRIP_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_4;
	public static RenderPipeline DEBUG_LINE_STRIP_TRANSLUCENT_LEQUAL_DEPTH;
    public static RenderPipeline DEBUG_LINE_STRIP_TRANSLUCENT;

	// todo TEXT Snippet
	public static RenderPipeline.Snippet TEXT_STAGE;
	public static RenderPipeline.Snippet TEXT_TRANSLUCENT_STAGE;
	public static RenderPipeline.Snippet TEXT_LIGHTMAP_STAGE;
	public static RenderPipeline.Snippet TEXT_LIGHTMAP_TRANSLUCENT_STAGE;

	// TEXT
	public static RenderPipeline TEXT_LIGHTMAP_TRANSLUCENT;
	public static RenderPipeline TEXT_LIGHTMAP_TRANSLUCENT_GRAYSCALE;
	public static RenderPipeline TEXT_LIGHTMAP_TRANSLUCENT_OFFSET;
	public static RenderPipeline TEXT_LIGHTMAP_TRANSLUCENT_OFFSET_GRAYSCALE;
	public static RenderPipeline TEXT_LIGHTMAP_TRANSLUCENT_OFFSET_NO_DEPTH;
	public static RenderPipeline TEXT_LIGHTMAP_TRANSLUCENT_OFFSET_NO_DEPTH_GRAYSCALE;
}
