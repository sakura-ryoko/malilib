package fi.dy.masa.malilib.render.on_demand.state;

import org.jspecify.annotations.NonNull;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.core.BlockPos;

import fi.dy.masa.malilib.render.MaLiLibPipelines;
import fi.dy.masa.malilib.util.data.Color4f;
import fi.dy.masa.malilib.util.position.Vec3d;

public class AreaOutlineRenderState extends AbstractSelectionBoxRenderState
{
	public static final AreaOutlineRenderState EMPTY = new AreaOutlineRenderState(Vec3d.ZERO, BlockPos.ZERO, BlockPos.ZERO, 1.0f, Color4f.ZERO, Color4f.ZERO, Color4f.ZERO, false)
	{
		@Override
		public boolean isEmpty() { return true; }
	};

	public AreaOutlineRenderState(Vec3d camPos,
	                              BlockPos pos1, BlockPos pos2,
	                              float lineWidth,
	                              Color4f colorX,
	                              Color4f colorY,
	                              Color4f colorZ,
	                              boolean renderThrough)
	{
		super(camPos, pos1, pos2, null,
		      0.001f, lineWidth,
		      colorX, colorY, colorZ,
		      Color4f.ZERO,
		      renderThrough, false
		);
	}

	@Override
	public boolean isAreaOutlineNoCorners()
	{
		return true;
	}

	@Override
	public boolean isEmpty()
	{
		return false;
	}

	@Override
	public @NonNull RenderPipeline pipeline()
	{
//		return this.lineWidth() > 1.0F
//		       ? this.renderThrough()
//		         ? MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_NO_DEPTH
//		         : MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_LEQUAL_DEPTH
//	           : this.renderThrough()
//	             ? MaLiLibPipelines.DEBUG_LINES_MASA_SIMPLE_NO_DEPTH_NO_CULL
//	             : MaLiLibPipelines.DEBUG_LINES_MASA_SIMPLE_LEQUAL_DEPTH;
		return this.renderThrough()
		       ? MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_NO_DEPTH
		       : MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_LEQUAL_DEPTH;
	}

	@Override
	public double x()
	{
		return this.pos1().getX();
	}

	@Override
	public double y()
	{
		return this.pos1().getY();
	}

	@Override
	public double z()
	{
		return this.pos1().getZ();
	}

	@Override
	public void update(VertexConsumer buffer)
	{
		final BlockPos pos1 = this.pos1();
		final BlockPos pos2 = this.pos2();
		final double dx = this.camPos().x;
		final double dy = this.camPos().y;
		final double dz = this.camPos().z;

		final double minX = Math.min(pos1.getX(), pos2.getX()) - dx;
		final double minY = Math.min(pos1.getY(), pos2.getY()) - dy;
		final double minZ = Math.min(pos1.getZ(), pos2.getZ()) - dz;
		final double maxX = Math.max(pos1.getX(), pos2.getX()) - dx + 1;
		final double maxY = Math.max(pos1.getY(), pos2.getY()) - dy + 1;
		final double maxZ = Math.max(pos1.getZ(), pos2.getZ()) - dz + 1;

		final Color4f colorX = this.color1();
		final Color4f colorY = this.color2();
		final Color4f colorZ = this.color3();
		final float lineWidth = this.lineWidth();

//		if (this.lineWidth() > 1.0F)
//		{
//			this.drawBoundingBoxFakeLinesX(buffer, (float) minX, (float) minY, (float) minZ, (float) maxX, (float) maxY, (float) maxZ, colorX, lineWidth);
//			this.drawBoundingBoxFakeLinesY(buffer, (float) minX, (float) minY, (float) minZ, (float) maxX, (float) maxY, (float) maxZ, colorY, lineWidth);
//			this.drawBoundingBoxFakeLinesZ(buffer, (float) minX, (float) minY, (float) minZ, (float) maxX, (float) maxY, (float) maxZ, colorZ, lineWidth);
//		}
//		else
//		{
//			this.drawBoundingBoxDebugLinesX(buffer, (float) minX, (float) minY, (float) minZ, (float) maxX, (float) maxY, (float) maxZ, colorX, lineWidth);
//			this.drawBoundingBoxDebugLinesY(buffer, (float) minX, (float) minY, (float) minZ, (float) maxX, (float) maxY, (float) maxZ, colorY, lineWidth);
//			this.drawBoundingBoxDebugLinesZ(buffer, (float) minX, (float) minY, (float) minZ, (float) maxX, (float) maxY, (float) maxZ, colorZ, lineWidth);
//		}

        this.drawBoundingBoxFakeLinesX(buffer, (float) minX, (float) minY, (float) minZ, (float) maxX, (float) maxY, (float) maxZ, colorX, lineWidth);
        this.drawBoundingBoxFakeLinesY(buffer, (float) minX, (float) minY, (float) minZ, (float) maxX, (float) maxY, (float) maxZ, colorY, lineWidth);
        this.drawBoundingBoxFakeLinesZ(buffer, (float) minX, (float) minY, (float) minZ, (float) maxX, (float) maxY, (float) maxZ, colorZ, lineWidth);
	}

	private void drawBoundingBoxFakeLinesX(VertexConsumer buffer, final float minX, final float minY, final float minZ, final float maxX, final float maxY, final float maxZ, final Color4f color, final float lineWidth)
	{
		buffer.addVertex(minX, minY, minZ).setColor(color.r, color.g, color.b, color.a).setNormal(1.0F, 0.0F, 0.0F).setLineWidth(lineWidth);
		buffer.addVertex(maxX, minY, minZ).setColor(color.r, color.g, color.b, color.a).setNormal(1.0F, 0.0F, 0.0F).setLineWidth(lineWidth);

		buffer.addVertex(minX, maxY, minZ).setColor(color.r, color.g, color.b, color.a).setNormal(1.0F, 0.0F, 0.0F).setLineWidth(lineWidth);
		buffer.addVertex(maxX, maxY, minZ).setColor(color.r, color.g, color.b, color.a).setNormal(1.0F, 0.0F, 0.0F).setLineWidth(lineWidth);

		buffer.addVertex(minX, minY, maxZ).setColor(color.r, color.g, color.b, color.a).setNormal(1.0F, 0.0F, 0.0F).setLineWidth(lineWidth);
		buffer.addVertex(maxX, minY, maxZ).setColor(color.r, color.g, color.b, color.a).setNormal(1.0F, 0.0F, 0.0F).setLineWidth(lineWidth);

		buffer.addVertex(minX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a).setNormal(1.0F, 0.0F, 0.0F).setLineWidth(lineWidth);
		buffer.addVertex(maxX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a).setNormal(1.0F, 0.0F, 0.0F).setLineWidth(lineWidth);
	}

	private void drawBoundingBoxFakeLinesY(VertexConsumer buffer, final float minX, final float minY, final float minZ, final float maxX, final float maxY, final float maxZ, final Color4f color, final float lineWidth)
	{
		buffer.addVertex(minX, minY, minZ).setColor(color.r, color.g, color.b, color.a).setNormal(0.0F, 1.0F, 0.0F).setLineWidth(lineWidth);
		buffer.addVertex(minX, maxY, minZ).setColor(color.r, color.g, color.b, color.a).setNormal(0.0F, 1.0F, 0.0F).setLineWidth(lineWidth);

		buffer.addVertex(maxX, minY, minZ).setColor(color.r, color.g, color.b, color.a).setNormal(0.0F, 1.0F, 0.0F).setLineWidth(lineWidth);
		buffer.addVertex(maxX, maxY, minZ).setColor(color.r, color.g, color.b, color.a).setNormal(0.0F, 1.0F, 0.0F).setLineWidth(lineWidth);

		buffer.addVertex(minX, minY, maxZ).setColor(color.r, color.g, color.b, color.a).setNormal(0.0F, 1.0F, 0.0F).setLineWidth(lineWidth);
		buffer.addVertex(minX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a).setNormal(0.0F, 1.0F, 0.0F).setLineWidth(lineWidth);

		buffer.addVertex(maxX, minY, maxZ).setColor(color.r, color.g, color.b, color.a).setNormal(0.0F, 1.0F, 0.0F).setLineWidth(lineWidth);
		buffer.addVertex(maxX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a).setNormal(0.0F, 1.0F, 0.0F).setLineWidth(lineWidth);
	}

	private void drawBoundingBoxFakeLinesZ(VertexConsumer buffer, final float minX, final float minY, final float minZ, final float maxX, final float maxY, final float maxZ, final Color4f color, final float lineWidth)
	{
		buffer.addVertex(minX, minY, minZ).setColor(color.r, color.g, color.b, color.a).setNormal(0.0F, 0.0F, 1.0F).setLineWidth(lineWidth);
		buffer.addVertex(minX, minY, maxZ).setColor(color.r, color.g, color.b, color.a).setNormal(0.0F, 0.0F, 1.0F).setLineWidth(lineWidth);

		buffer.addVertex(maxX, minY, minZ).setColor(color.r, color.g, color.b, color.a).setNormal(0.0F, 0.0F, 1.0F).setLineWidth(lineWidth);
		buffer.addVertex(maxX, minY, maxZ).setColor(color.r, color.g, color.b, color.a).setNormal(0.0F, 0.0F, 1.0F).setLineWidth(lineWidth);

		buffer.addVertex(minX, maxY, minZ).setColor(color.r, color.g, color.b, color.a).setNormal(0.0F, 0.0F, 1.0F).setLineWidth(lineWidth);
		buffer.addVertex(minX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a).setNormal(0.0F, 0.0F, 1.0F).setLineWidth(lineWidth);

		buffer.addVertex(maxX, maxY, minZ).setColor(color.r, color.g, color.b, color.a).setNormal(0.0F, 0.0F, 1.0F).setLineWidth(lineWidth);
		buffer.addVertex(maxX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a).setNormal(0.0F, 0.0F, 1.0F).setLineWidth(lineWidth);
	}

	private void drawBoundingBoxDebugLinesX(VertexConsumer buffer, final float minX, final float minY, final float minZ, final float maxX, final float maxY, final float maxZ, final Color4f color, final float lineWidth)
	{
		buffer.addVertex(minX, minY, minZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);
		buffer.addVertex(maxX, minY, minZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);

		buffer.addVertex(minX, maxY, minZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);
		buffer.addVertex(maxX, maxY, minZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);

		buffer.addVertex(minX, minY, maxZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);
		buffer.addVertex(maxX, minY, maxZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);

		buffer.addVertex(minX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);
		buffer.addVertex(maxX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);
	}

	private void drawBoundingBoxDebugLinesY(VertexConsumer buffer, final float minX, final float minY, final float minZ, final float maxX, final float maxY, final float maxZ, final Color4f color, final float lineWidth)
	{
		buffer.addVertex(minX, minY, minZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);
		buffer.addVertex(minX, maxY, minZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);

		buffer.addVertex(maxX, minY, minZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);
		buffer.addVertex(maxX, maxY, minZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);

		buffer.addVertex(minX, minY, maxZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);
		buffer.addVertex(minX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);

		buffer.addVertex(maxX, minY, maxZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);
		buffer.addVertex(maxX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);
	}

	private void drawBoundingBoxDebugLinesZ(VertexConsumer buffer, final float minX, final float minY, final float minZ, final float maxX, final float maxY, final float maxZ, final Color4f color, final float lineWidth)
	{
		buffer.addVertex(minX, minY, minZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);
		buffer.addVertex(minX, minY, maxZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);

		buffer.addVertex(maxX, minY, minZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);
		buffer.addVertex(maxX, minY, maxZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);

		buffer.addVertex(minX, maxY, minZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);
		buffer.addVertex(minX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);

		buffer.addVertex(maxX, maxY, minZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);
		buffer.addVertex(maxX, maxY, maxZ).setColor(color.r, color.g, color.b, color.a).setLineWidth(lineWidth);
	}
}
