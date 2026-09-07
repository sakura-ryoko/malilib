package fi.dy.masa.malilib.render.on_demand.state;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import fi.dy.masa.malilib.util.WorldUtils;
import fi.dy.masa.malilib.util.data.Color4f;
import fi.dy.masa.malilib.util.position.Vec3d;

public class CenterRangeWallQuadsOverlayRenderState extends BoxWallQuadsOverlayRenderState
{
	private CenterRangeWallQuadsOverlayRenderState(BlockPos posStart, BlockPos posEnd, Vec3d camPos, Color4f quadsColor)
	{
		super(posStart, posEnd, camPos, quadsColor);
	}

	public static CenterRangeWallQuadsOverlayRenderState create(BlockPos posCenter, int chunkRange, World level,
	                                                            Vec3d camPos, Color4f quadsColor)
	{
		final int cx = (posCenter.getX() >> 4);
		final int cz = (posCenter.getZ() >> 4);
		final int minY = level != null ? level.getBottomY() : WorldUtils.DEFAULT_MIN_WORLD_HEIGHT;
		final int maxY = level != null ? level.getTopYInclusive() : WorldUtils.DEFAULT_MAX_WORLD_HEIGHT;
		BlockPos pos1 = new BlockPos((cx - chunkRange) << 4       , minY, (cz - chunkRange) << 4);
		BlockPos pos2 = new BlockPos(((cx + chunkRange) << 4) + 15, maxY, ((cz + chunkRange) << 4) + 15);

		return new CenterRangeWallQuadsOverlayRenderState(pos1, pos2, camPos, quadsColor);
	}
}
