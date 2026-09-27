package fi.dy.masa.malilib.compat.iris;

import net.irisshaders.iris.api.v0.IrisApi;
import net.irisshaders.iris.api.v0.IrisProgram;

import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.MaLiLibFabricData;
import fi.dy.masa.malilib.compat.ModIds;
import fi.dy.masa.malilib.render.MaLiLibPipelines;

public class IrisCompat
{
    private static boolean isSodiumLoaded = false;
    private static boolean isIrisLoaded = false;
    private static String sodiumVersion = "";
    private static String irisVersion = "";

    static
    {
	    if (MaLiLibFabricData.ALL_MOD_VERSIONS.containsKey(ModIds.sodium))
	    {
			sodiumVersion = MaLiLibFabricData.ALL_MOD_VERSIONS.get(ModIds.sodium);
			isSodiumLoaded = true;
	    }
		if (MaLiLibFabricData.ALL_MOD_VERSIONS.containsKey(ModIds.iris))
		{
			irisVersion = MaLiLibFabricData.ALL_MOD_VERSIONS.get(ModIds.iris);
			isIrisLoaded = true;
		}

        MaLiLib.LOGGER.info("Sodium: [{}], Iris: [{}]", isSodiumLoaded ? sodiumVersion : "N/F", isIrisLoaded ? irisVersion : "N/F");
    }

	public static boolean hasSodium()
	{
		return isSodiumLoaded;
	}

	public static boolean hasIris()
    {
        return isSodiumLoaded && isIrisLoaded;
    }

	/**
	 * @deprecated We only care about registering the Pipelines anymore.  If it fails to Render; then it's up to Iris to fix.
	 */
	@Deprecated
	public static boolean isShaderActive()
	{
		if (hasIris())
		{
			return IrisApi.getInstance().isShaderPackInUse();
		}

		return false;
	}

	/**
	 * @deprecated We only care about registering the Pipelines anymore.  If it fails to Render; then it's up to Iris to fix.
	 */
	@Deprecated
	public static boolean isShadowPassActive()
	{
		if (hasIris())
		{
			return IrisApi.getInstance().isRenderingShadowPass();
		}

		return false;
	}

	public static void registerPipelines()
    {
        if (hasIris())
        {
            MaLiLib.LOGGER.info("Assigning MaLiLib Pipelines to Iris Programs:");

	        // POSITION_COLOR_TRANSLUCENT
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_NO_DEPTH_NO_CULL, IrisProgram.BASIC);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_NO_DEPTH, IrisProgram.BASIC);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_1, IrisProgram.BASIC);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_2, IrisProgram.BASIC);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_3, IrisProgram.BASIC);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_LEQUAL_DEPTH_NO_CULL, IrisProgram.BASIC);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_LEQUAL_DEPTH, IrisProgram.BASIC);
//	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_LESS_DEPTH, IrisProgram.BASIC);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_GREATER_DEPTH, IrisProgram.BASIC);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_DEPTH_MASK, IrisProgram.BASIC);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT, IrisProgram.BASIC);

			// POSITION_COLOR_MASA
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_MASA_NO_DEPTH_NO_CULL, IrisProgram.BASIC);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_MASA_NO_DEPTH, IrisProgram.BASIC);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_MASA_LEQUAL_DEPTH_OFFSET_1, IrisProgram.BASIC);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_MASA_LEQUAL_DEPTH_OFFSET_2, IrisProgram.BASIC);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_MASA_LEQUAL_DEPTH_OFFSET_3, IrisProgram.BASIC);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_MASA_LEQUAL_DEPTH_NO_CULL, IrisProgram.BASIC);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_MASA_LEQUAL_DEPTH, IrisProgram.BASIC);
//	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_MASA_LESS_DEPTH, IrisProgram.BASIC);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_MASA_GREATER_DEPTH, IrisProgram.BASIC);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_MASA_DEPTH_MASK, IrisProgram.BASIC);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_MASA, IrisProgram.BASIC);

			// TEXT_PLATE_MASA
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.TEXT_PLATE_MASA_NO_DEPTH, IrisProgram.BASIC);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.TEXT_PLATE_MASA, IrisProgram.BASIC);

			// MINIHUD_SHAPE
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.MINIHUD_SHAPE_NO_DEPTH_OFFSET, IrisProgram.BASIC);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.MINIHUD_SHAPE_NO_DEPTH, IrisProgram.BASIC);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.MINIHUD_SHAPE_OFFSET_NO_CULL, IrisProgram.BASIC);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.MINIHUD_SHAPE_OFFSET, IrisProgram.BASIC);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.MINIHUD_SHAPE_DEPTH_MASK, IrisProgram.BASIC);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.MINIHUD_SHAPE_NO_CULL, IrisProgram.BASIC);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.MINIHUD_SHAPE, IrisProgram.BASIC);

	        // POSITION_COLOR_LINES_TRANSLUCENT
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_LINES_TRANSLUCENT_NO_DEPTH_NO_CULL, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_LINES_TRANSLUCENT_NO_DEPTH, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_1, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_2, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_3, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_LINES_TRANSLUCENT_LEQUAL_DEPTH_NO_CULL, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_LINES_TRANSLUCENT_LEQUAL_DEPTH, IrisProgram.LINES);
//	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_LINES_TRANSLUCENT_LESS_DEPTH, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_LINES_TRANSLUCENT_GREATER_DEPTH, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_LINES_TRANSLUCENT_DEPTH_MASK, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_LINES_TRANSLUCENT, IrisProgram.LINES);

			// POSITION_COLOR_LINES_MASA
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_LINES_MASA_NO_DEPTH_NO_CULL, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_LINES_MASA_NO_DEPTH, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_LINES_MASA_LEQUAL_DEPTH_OFFSET_1, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_LINES_MASA_LEQUAL_DEPTH_OFFSET_2, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_LINES_MASA_LEQUAL_DEPTH_OFFSET_3, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_LINES_MASA_LEQUAL_DEPTH_NO_CULL, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_LINES_MASA_LEQUAL_DEPTH, IrisProgram.LINES);
//	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_LINES_MASA_LESS_DEPTH, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_LINES_MASA_GREATER_DEPTH, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_LINES_MASA_DEPTH_MASK, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_COLOR_LINES_MASA, IrisProgram.LINES);

	        // FAKE_LINES_TRANSLUCENT
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_NO_DEPTH, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_1, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_2, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_3, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_4, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_LEQUAL_DEPTH, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.FAKE_LINES_TRANSLUCENT, IrisProgram.LINES);

			// MINIHUD_SHAPE_LINES
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.MINIHUD_SHAPE_LINES_NO_DEPTH_OFFSET, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.MINIHUD_SHAPE_LINES_NO_DEPTH, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.MINIHUD_SHAPE_LINES_OFFSET_NO_CULL, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.MINIHUD_SHAPE_LINES_OFFSET, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.MINIHUD_SHAPE_LINES_DEPTH_MASK, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.MINIHUD_SHAPE_LINES_NO_CULL, IrisProgram.LINES);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.MINIHUD_SHAPE_LINES, IrisProgram.LINES);

	        // POSITION_TEX_COLOR_TRANSLUCENT
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_NO_DEPTH_NO_CULL, IrisProgram.TEXTURED);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_NO_DEPTH, IrisProgram.TEXTURED);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_1, IrisProgram.TEXTURED);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_2, IrisProgram.TEXTURED);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_LEQUAL_DEPTH_OFFSET_3, IrisProgram.TEXTURED);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_LEQUAL_DEPTH_NO_CULL, IrisProgram.TEXTURED);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_LEQUAL_DEPTH, IrisProgram.TEXTURED);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_GREATER_DEPTH, IrisProgram.TEXTURED);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT_DEPTH_MASK, IrisProgram.TEXTURED);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_TEX_COLOR_TRANSLUCENT, IrisProgram.TEXTURED);

			// POSITION_TEX_COLOR_MASA
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_TEX_COLOR_MASA_NO_DEPTH_NO_CULL, IrisProgram.TEXTURED);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_TEX_COLOR_MASA_NO_DEPTH, IrisProgram.TEXTURED);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_TEX_COLOR_MASA_LEQUAL_DEPTH_OFFSET_1, IrisProgram.TEXTURED);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_TEX_COLOR_MASA_LEQUAL_DEPTH_OFFSET_2, IrisProgram.TEXTURED);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_TEX_COLOR_MASA_LEQUAL_DEPTH_OFFSET_3, IrisProgram.TEXTURED);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_TEX_COLOR_MASA_LEQUAL_DEPTH_NO_CULL, IrisProgram.TEXTURED);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_TEX_COLOR_MASA_LEQUAL_DEPTH, IrisProgram.TEXTURED);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_TEX_COLOR_MASA_GREATER_DEPTH, IrisProgram.TEXTURED);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_TEX_COLOR_MASA_DEPTH_MASK, IrisProgram.TEXTURED);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.POSITION_TEX_COLOR_MASA, IrisProgram.TEXTURED);

	        // DEBUG_LINES_TRANSLUCENT
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT_NO_DEPTH_NO_CULL, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT_NO_DEPTH, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT_NO_CULL, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT_LEQUAL_DEPTH, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT_OFFSET_1, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT_OFFSET_2, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT_OFFSET_3, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINES_TRANSLUCENT, IrisProgram.LINES);

			// DEBUG_LINES_MASA
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINES_MASA_SIMPLE_NO_DEPTH_NO_CULL, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINES_MASA_SIMPLE_NO_DEPTH, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINES_MASA_SIMPLE_NO_CULL, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINES_MASA_SIMPLE_LEQUAL_DEPTH, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINES_MASA_SIMPLE_OFFSET_1, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINES_MASA_SIMPLE_OFFSET_2, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINES_MASA_SIMPLE_OFFSET_3, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINES_MASA_SIMPLE, IrisProgram.LINES);

			// DEBUG_LINE_STRIP_TRANSLUCENT
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINE_STRIP_TRANSLUCENT_NO_DEPTH_NO_CULL, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINE_STRIP_TRANSLUCENT_NO_DEPTH, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINE_STRIP_TRANSLUCENT_NO_CULL, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINE_STRIP_TRANSLUCENT_OFFSET_1, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINE_STRIP_TRANSLUCENT_OFFSET_2, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINE_STRIP_TRANSLUCENT_OFFSET_3, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINE_STRIP_TRANSLUCENT, IrisProgram.LINES);

	        // DEBUG_LINE_STRIP_MASA
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINE_STRIP_MASA_SIMPLE_NO_DEPTH_NO_CULL, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINE_STRIP_MASA_SIMPLE_NO_DEPTH, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINE_STRIP_MASA_SIMPLE_NO_CULL, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINE_STRIP_MASA_SIMPLE_OFFSET_1, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINE_STRIP_MASA_SIMPLE_OFFSET_2, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINE_STRIP_MASA_SIMPLE_OFFSET_3, IrisProgram.LINES);
            IrisApi.getInstance().assignPipeline(MaLiLibPipelines.DEBUG_LINE_STRIP_MASA_SIMPLE, IrisProgram.LINES);

			// GUI
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.GUI_OVERLAY, IrisProgram.BASIC);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.GUI_TEXTURED_OVERLAY, IrisProgram.TEXTURED);

	        // TERRAIN
			IrisApi.getInstance().assignPipeline(MaLiLibPipelines.SOLID_TERRAIN_MASA, IrisProgram.TERRAIN_SOLID);
			IrisApi.getInstance().assignPipeline(MaLiLibPipelines.WIREFRAME_MASA, IrisProgram.LINES);
			IrisApi.getInstance().assignPipeline(MaLiLibPipelines.CUTOUT_TERRAIN_MASA, IrisProgram.TERRAIN_CUTOUT);
			IrisApi.getInstance().assignPipeline(MaLiLibPipelines.TRANSLUCENT_MASA, IrisProgram.TRANSLUCENT);
			IrisApi.getInstance().assignPipeline(MaLiLibPipelines.TRIPWIRE_TERRAIN_MASA, IrisProgram.TRANSLUCENT);

			IrisApi.getInstance().assignPipeline(MaLiLibPipelines.SOLID_TERRAIN_MASA_OFFSET, IrisProgram.TERRAIN_SOLID);
			IrisApi.getInstance().assignPipeline(MaLiLibPipelines.WIREFRAME_MASA_OFFSET, IrisProgram.LINES);
			IrisApi.getInstance().assignPipeline(MaLiLibPipelines.CUTOUT_TERRAIN_MASA_OFFSET, IrisProgram.TERRAIN_CUTOUT);
			IrisApi.getInstance().assignPipeline(MaLiLibPipelines.TRANSLUCENT_MASA_OFFSET, IrisProgram.TRANSLUCENT);
			IrisApi.getInstance().assignPipeline(MaLiLibPipelines.TRIPWIRE_TERRAIN_MASA_OFFSET, IrisProgram.TRANSLUCENT);

	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.SOLID_BLOCK_MASA, IrisProgram.BLOCK);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.CUTOUT_BLOCK_MASA, IrisProgram.TERRAIN_CUTOUT);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.TRIPWIRE_BLOCK_MASA, IrisProgram.BLOCK_TRANSLUCENT);

	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.SOLID_BLOCK_MASA_OFFSET, IrisProgram.BLOCK);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.CUTOUT_BLOCK_MASA_OFFSET, IrisProgram.TERRAIN_CUTOUT);
	        IrisApi.getInstance().assignPipeline(MaLiLibPipelines.TRIPWIRE_BLOCK_MASA_OFFSET, IrisProgram.BLOCK_TRANSLUCENT);

	        // LEGACY_TERRAIN
			IrisApi.getInstance().assignPipeline(MaLiLibPipelines.LEGACY_SOLID_TERRAIN_MASA, IrisProgram.TERRAIN_SOLID);
			IrisApi.getInstance().assignPipeline(MaLiLibPipelines.LEGACY_WIREFRAME_MASA, IrisProgram.LINES);
			IrisApi.getInstance().assignPipeline(MaLiLibPipelines.LEGACY_CUTOUT_TERRAIN_MASA, IrisProgram.TERRAIN_CUTOUT);
			IrisApi.getInstance().assignPipeline(MaLiLibPipelines.LEGACY_TRANSLUCENT_MASA, IrisProgram.TRANSLUCENT);
			IrisApi.getInstance().assignPipeline(MaLiLibPipelines.LEGACY_TRIPWIRE_TERRAIN_MASA, IrisProgram.TRANSLUCENT);

			IrisApi.getInstance().assignPipeline(MaLiLibPipelines.LEGACY_SOLID_TERRAIN_MASA_OFFSET, IrisProgram.TERRAIN_SOLID);
			IrisApi.getInstance().assignPipeline(MaLiLibPipelines.LEGACY_WIREFRAME_MASA_OFFSET, IrisProgram.LINES);
			IrisApi.getInstance().assignPipeline(MaLiLibPipelines.LEGACY_CUTOUT_TERRAIN_MASA_OFFSET, IrisProgram.TERRAIN_CUTOUT);
			IrisApi.getInstance().assignPipeline(MaLiLibPipelines.LEGACY_TRANSLUCENT_MASA_OFFSET, IrisProgram.TRANSLUCENT);
			IrisApi.getInstance().assignPipeline(MaLiLibPipelines.LEGACY_TRIPWIRE_TERRAIN_MASA_OFFSET, IrisProgram.TRANSLUCENT);
        }
    }
}
