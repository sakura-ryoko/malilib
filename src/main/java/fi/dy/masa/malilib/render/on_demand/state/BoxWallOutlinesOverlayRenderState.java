package fi.dy.masa.malilib.render.on_demand.state;

import org.jspecify.annotations.NonNull;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

import fi.dy.masa.malilib.render.MaLiLibPipelines;
import fi.dy.masa.malilib.util.MathUtils;
import fi.dy.masa.malilib.util.data.Color4f;
import fi.dy.masa.malilib.util.position.Vec2d;
import fi.dy.masa.malilib.util.position.Vec3d;

public class BoxWallOutlinesOverlayRenderState extends AbstractWallOverlayRenderState
{
	public BoxWallOutlinesOverlayRenderState(BlockPos posStart, BlockPos posEnd,
	                                         Vec3d camPos)
	{
		this(posStart, posEnd, camPos, Color4f.WHITE);
	}

	public BoxWallOutlinesOverlayRenderState(BlockPos posStart, BlockPos posEnd,
	                                         Vec3d camPos,
	                                         Color4f linesColor)
	{
		this(posStart, posEnd, camPos,
		     linesColor, 1.6f);
	}

	public BoxWallOutlinesOverlayRenderState(BlockPos posStart, BlockPos posEnd,
	                                         Vec3d camPos,
	                                         Color4f linesColor,
	                                         float lineWidth)
	{
		this(posStart, posEnd, camPos,
		      new Vec2d(16, 16), true,
		      linesColor, lineWidth);
	}

	public BoxWallOutlinesOverlayRenderState(BlockPos posStart, BlockPos posEnd,
	                                         Vec3d camPos,
	                                         double lineIntervalH, double lineIntervalV,
	                                         boolean alignLinesToModulo,
	                                         Color4f linesColor,
	                                         float lineWidth)
	{
		this(posStart, posEnd, camPos, new Vec2d(lineIntervalH, lineIntervalV), alignLinesToModulo, linesColor, lineWidth);
	}

	public BoxWallOutlinesOverlayRenderState(BlockPos posStart, BlockPos posEnd,
	                                         Vec3d camPos,
	                                         Vec2d lineIntervals, boolean alignLinesToModulo,
	                                         Color4f linesColor,
	                                         float lineWidth)
	{
		super(posStart, posEnd, camPos,
		      lineIntervals, alignLinesToModulo,
		      Color4f.ZERO, linesColor, lineWidth);
	}

	@Override
	public @NonNull RenderPipeline pipeline()
	{
//		return this.linesWidth() > 1.0F
//		       ? MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_LEQUAL_DEPTH
//		       : MaLiLibPipelines.DEBUG_LINES_MASA_SIMPLE_LEQUAL_DEPTH;
		return MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_LEQUAL_DEPTH;
	}

	@Override
	public void update(VertexConsumer buffer)
	{
//		if (this.linesWidth() > 1.0F)
//		{
//			this.updateFakeLines(buffer);
//		}
//		else
//		{
//			this.updateDebugLines(buffer);
//		}

		this.updateFakeLines(buffer);
	}

	private void updateDebugLines(VertexConsumer buffer)
	{
		final double cx = this.camPos().x;
		final double cy = this.camPos().y;
		final double cz = this.camPos().z;
		final double lineIntervalH = this.lineIntervalH();
		final double lineIntervalV = this.lineIntervalV();
		final boolean alignLinesToModulo = this.alignLinesToModulo();
		final Color4f color = this.linesColor();
		final float lineWidth = this.linesWidth();

		for (AABB box : this.boxes())
		{
			if (lineIntervalV > 0.0)
			{
				double lineY = alignLinesToModulo ? MathUtils.roundUp(box.minY, lineIntervalV) : box.minY;

				while (lineY <= box.maxY)
				{
					buffer.addVertex((float) (box.minX - cx), (float) (lineY - cy), (float) (box.minZ - cz)).setColor(color.r, color.g, color.b, 1.0F).setLineWidth(lineWidth);
					buffer.addVertex((float) (box.maxX - cx), (float) (lineY - cy), (float) (box.maxZ - cz)).setColor(color.r, color.g, color.b, 1.0F).setLineWidth(lineWidth);

					lineY += lineIntervalV;
				}
			}

			if (lineIntervalH > 0.0)
			{
				if (box.minX == box.maxX)
				{
					double lineZ = alignLinesToModulo ? MathUtils.roundUp(box.minZ, lineIntervalH) : box.minZ;

					while (lineZ <= box.maxZ)
					{
						buffer.addVertex((float) (box.minX - cx), (float) (box.minY - cy), (float) (lineZ - cz)).setColor(color.r, color.g, color.b, 1.0F).setLineWidth(lineWidth);
						buffer.addVertex((float) (box.minX - cx), (float) (box.maxY - cy), (float) (lineZ - cz)).setColor(color.r, color.g, color.b, 1.0F).setLineWidth(lineWidth);

						lineZ += lineIntervalH;
					}
				}
				else if (box.minZ == box.maxZ)
				{
					double lineX = alignLinesToModulo ? MathUtils.roundUp(box.minX, lineIntervalH) : box.minX;

					while (lineX <= box.maxX)
					{
						buffer.addVertex((float) (lineX - cx), (float) (box.minY - cy), (float) (box.minZ - cz)).setColor(color.r, color.g, color.b, 1.0F).setLineWidth(lineWidth);
						buffer.addVertex((float) (lineX - cx), (float) (box.maxY - cy), (float) (box.minZ - cz)).setColor(color.r, color.g, color.b, 1.0F).setLineWidth(lineWidth);

						lineX += lineIntervalH;
					}
				}
			}
		}
	}

	private void updateFakeLines(VertexConsumer buffer)
	{
		final double cx = this.camPos().x;
		final double cy = this.camPos().y;
		final double cz = this.camPos().z;
		final double lineIntervalH = this.lineIntervalH();
		final double lineIntervalV = this.lineIntervalV();
		final boolean alignLinesToModulo = this.alignLinesToModulo();
		final Color4f color = this.linesColor();
		final float lineWidth = this.linesWidth();

		for (AABB box : this.boxes())
		{
			float dx = (float) (box.maxX - box.minX);
			float dz = (float) (box.maxZ - box.minZ);
			float invLen = org.joml.Math.invsqrt(dx * dx + dz * dz);

			if (Float.isFinite(invLen))
			{
				dx *= invLen;
				dz *= invLen;
			}
			else
			{
				dx = 1.0F;
				dz = 0.0F;
			}

			if (lineIntervalV > 0.0)
			{
				double lineY = alignLinesToModulo ? MathUtils.roundUp(box.minY, lineIntervalV) : box.minY;

				while (lineY <= box.maxY)
				{
					buffer.addVertex((float) (box.minX - cx), (float) (lineY - cy), (float) (box.minZ - cz)).setColor(color.r, color.g, color.b, 1.0F).setNormal(dx, 0.0F, dz).setLineWidth(lineWidth);
					buffer.addVertex((float) (box.maxX - cx), (float) (lineY - cy), (float) (box.maxZ - cz)).setColor(color.r, color.g, color.b, 1.0F).setNormal(dx, 0.0F, dz).setLineWidth(lineWidth);

					lineY += lineIntervalV;
				}
			}

			if (lineIntervalH > 0.0)
			{
				if (box.minX == box.maxX)
				{
					double lineZ = alignLinesToModulo ? MathUtils.roundUp(box.minZ, lineIntervalH) : box.minZ;

					while (lineZ <= box.maxZ)
					{
						buffer.addVertex((float) (box.minX - cx), (float) (box.minY - cy), (float) (lineZ - cz)).setColor(color.r, color.g, color.b, 1.0F).setNormal(0.0F, 1.0F, 0.0F).setLineWidth(lineWidth);
						buffer.addVertex((float) (box.minX - cx), (float) (box.maxY - cy), (float) (lineZ - cz)).setColor(color.r, color.g, color.b, 1.0F).setNormal(0.0F, 1.0F, 0.0F).setLineWidth(lineWidth);

						lineZ += lineIntervalH;
					}
				}
				else if (box.minZ == box.maxZ)
				{
					double lineX = alignLinesToModulo ? MathUtils.roundUp(box.minX, lineIntervalH) : box.minX;

					while (lineX <= box.maxX)
					{
						buffer.addVertex((float) (lineX - cx), (float) (box.minY - cy), (float) (box.minZ - cz)).setColor(color.r, color.g, color.b, 1.0F).setNormal(0.0F, 1.0F, 0.0F).setLineWidth(lineWidth);
						buffer.addVertex((float) (lineX - cx), (float) (box.maxY - cy), (float) (box.minZ - cz)).setColor(color.r, color.g, color.b, 1.0F).setNormal(0.0F, 1.0F, 0.0F).setLineWidth(lineWidth);

						lineX += lineIntervalH;
					}
				}
			}
		}
	}
}
