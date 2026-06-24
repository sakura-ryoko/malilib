package fi.dy.masa.malilib.render.on_demand.state;

import org.jspecify.annotations.NonNull;

import com.mojang.blaze3d.pipeline.RenderPipeline;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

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
		return MaLiLibPipelines.DEBUG_LINES_MASA_SIMPLE_LEQUAL_DEPTH;
	}

	@Override
	public void update(VertexConsumer buffer)
	{
		if (this.lineWidth() > 1.0F)
		{
			this.updateFakeLines(buffer);
		}
		else
		{
			this.updateDebugLines(buffer);
		}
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
		final float lineWidth = this.lineWidth();

		// todo 1.21.11+ ( .setLineWidth(lineWidth); )
		for (Box box : this.boxes())
		{
			if (lineIntervalV > 0.0)
			{
				double lineY = alignLinesToModulo ? MathUtils.roundUp(box.minY, lineIntervalV) : box.minY;

				while (lineY <= box.maxY)
				{
					buffer.vertex((float) (box.minX - cx), (float) (lineY - cy), (float) (box.minZ - cz)).color(color.r, color.g, color.b, 1.0F);
					buffer.vertex((float) (box.maxX - cx), (float) (lineY - cy), (float) (box.maxZ - cz)).color(color.r, color.g, color.b, 1.0F);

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
						buffer.vertex((float) (box.minX - cx), (float) (box.minY - cy), (float) (lineZ - cz)).color(color.r, color.g, color.b, 1.0F);
						buffer.vertex((float) (box.minX - cx), (float) (box.maxY - cy), (float) (lineZ - cz)).color(color.r, color.g, color.b, 1.0F);

						lineZ += lineIntervalH;
					}
				}
				else if (box.minZ == box.maxZ)
				{
					double lineX = alignLinesToModulo ? MathUtils.roundUp(box.minX, lineIntervalH) : box.minX;

					while (lineX <= box.maxX)
					{
						buffer.vertex((float) (lineX - cx), (float) (box.minY - cy), (float) (box.minZ - cz)).color(color.r, color.g, color.b, 1.0F);
						buffer.vertex((float) (lineX - cx), (float) (box.maxY - cy), (float) (box.minZ - cz)).color(color.r, color.g, color.b, 1.0F);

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
		final float lineWidth = this.lineWidth();

		for (Box box : this.boxes())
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

				while (lineY <= box.maxY)   // .setLineWidth(lineWidth)
				{
					buffer.vertex((float) (box.minX - cx), (float) (lineY - cy), (float) (box.minZ - cz)).color(color.r, color.g, color.b, 1.0F).normal(dx, 0.0F, dz);
					buffer.vertex((float) (box.maxX - cx), (float) (lineY - cy), (float) (box.maxZ - cz)).color(color.r, color.g, color.b, 1.0F).normal(dx, 0.0F, dz);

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
						buffer.vertex((float) (box.minX - cx), (float) (box.minY - cy), (float) (lineZ - cz)).color(color.r, color.g, color.b, 1.0F).normal(0.0F, 1.0F, 0.0F);
						buffer.vertex((float) (box.minX - cx), (float) (box.maxY - cy), (float) (lineZ - cz)).color(color.r, color.g, color.b, 1.0F).normal(0.0F, 1.0F, 0.0F);

						lineZ += lineIntervalH;
					}
				}
				else if (box.minZ == box.maxZ)
				{
					double lineX = alignLinesToModulo ? MathUtils.roundUp(box.minX, lineIntervalH) : box.minX;

					while (lineX <= box.maxX)
					{
						buffer.vertex((float) (lineX - cx), (float) (box.minY - cy), (float) (box.minZ - cz)).color(color.r, color.g, color.b, 1.0F).normal(0.0F, 1.0F, 0.0F);
						buffer.vertex((float) (lineX - cx), (float) (box.maxY - cy), (float) (box.minZ - cz)).color(color.r, color.g, color.b, 1.0F).normal(0.0F, 1.0F, 0.0F);

						lineX += lineIntervalH;
					}
				}
			}
		}
	}
}
