package fi.dy.masa.malilib.render.on_demand.state;

import javax.annotation.Nonnull;
import org.jspecify.annotations.NonNull;

import com.mojang.blaze3d.pipeline.RenderPipeline;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.math.BlockPos;

import fi.dy.masa.malilib.render.MaLiLibPipelines;
import fi.dy.masa.malilib.util.data.Color4f;
import fi.dy.masa.malilib.util.position.Vec3d;

public class BlockOutlineOverlappingRenderState extends AbstractSelectionBoxRenderState
{
	public static final BlockOutlineOverlappingRenderState EMPTY = new BlockOutlineOverlappingRenderState(Vec3d.ZERO, BlockPos.ORIGIN, 0f, 1.0f, Color4f.ZERO, Color4f.ZERO, Color4f.ZERO, false)
	{
		@Override
		public boolean isEmpty() {return true;}
	};
	public BlockOutlineOverlappingRenderState(Vec3d camPos,
	                                          @Nonnull BlockPos simplePos,
	                                          float expand, float lineWidth,
	                                          Color4f colorPos1, Color4f colorPos2,
	                                          Color4f colorOverlapping,
	                                          boolean renderThrough)
	{
		super(camPos,
		      BlockPos.ORIGIN, BlockPos.ORIGIN, simplePos,
		      expand, lineWidth,
		      colorPos1, colorPos2, colorOverlapping,
		      Color4f.ZERO,
		      renderThrough, false
		);
	}

	@Override
	public boolean isBlockOutline()
	{
		return true;
	}

	@Override
	public boolean isOverlapping()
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
		return this.renderThrough()
		       ? MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_NO_DEPTH
		       : MaLiLibPipelines.FAKE_LINES_TRANSLUCENT_LEQUAL_DEPTH;
	}

	@Override
	public double x()
	{
		this.ensureSimplePos();
		return this.simplePos().getX();
	}

	@Override
	public double y()
	{
		this.ensureSimplePos();
		return this.simplePos().getY();
	}

	@Override
	public double z()
	{
		this.ensureSimplePos();
		return this.simplePos().getZ();
	}

	@Override
	public void update(VertexConsumer buffer)
	{
//		if (this.lineWidth() > 1.0F)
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
		final double dx = this.camPos().x;
		final double dy = this.camPos().y;
		final double dz = this.camPos().z;

		this.ensureSimplePos();
		final BlockPos pos = this.simplePos();

		final float minX = (float) (pos.getX() - dx - this.expand());
		final float minY = (float) (pos.getY() - dy - this.expand());
		final float minZ = (float) (pos.getZ() - dz - this.expand());
		final float maxX = (float) (pos.getX() - dx + this.expand() + 1);
		final float maxY = (float) (pos.getY() - dy + this.expand() + 1);
		final float maxZ = (float) (pos.getZ() - dz + this.expand() + 1);
		final Color4f color1 = this.color1();
		final Color4f color2 = this.color2();
		final Color4f color3 = this.color3();
		final float lineWidth = this.lineWidth();

		// Min corner   // .setLineWidth(lineWidth)
		buffer.vertex(minX, minY, minZ).color(color1.r, color1.g, color1.b, color1.a);
		buffer.vertex(maxX, minY, minZ).color(color1.r, color1.g, color1.b, color1.a);

		buffer.vertex(minX, minY, minZ).color(color1.r, color1.g, color1.b, color1.a);
		buffer.vertex(minX, maxY, minZ).color(color1.r, color1.g, color1.b, color1.a);

		buffer.vertex(minX, minY, minZ).color(color1.r, color1.g, color1.b, color1.a);
		buffer.vertex(minX, minY, maxZ).color(color1.r, color1.g, color1.b, color1.a);

		// Max corner
		buffer.vertex(minX, maxY, maxZ).color(color2.r, color2.g, color2.b, color2.a);
		buffer.vertex(maxX, maxY, maxZ).color(color2.r, color2.g, color2.b, color2.a);

		buffer.vertex(maxX, minY, maxZ).color(color2.r, color2.g, color2.b, color2.a);
		buffer.vertex(maxX, maxY, maxZ).color(color2.r, color2.g, color2.b, color2.a);

		buffer.vertex(maxX, maxY, minZ).color(color2.r, color2.g, color2.b, color2.a);
		buffer.vertex(maxX, maxY, maxZ).color(color2.r, color2.g, color2.b, color2.a);

		// The rest of the edges
		buffer.vertex(minX, maxY, minZ).color(color3.r, color3.g, color3.b, color3.a);
		buffer.vertex(maxX, maxY, minZ).color(color3.r, color3.g, color3.b, color3.a);

		buffer.vertex(minX, minY, maxZ).color(color3.r, color3.g, color3.b, color3.a);
		buffer.vertex(maxX, minY, maxZ).color(color3.r, color3.g, color3.b, color3.a);

		buffer.vertex(maxX, minY, minZ).color(color3.r, color3.g, color3.b, color3.a);
		buffer.vertex(maxX, maxY, minZ).color(color3.r, color3.g, color3.b, color3.a);

		buffer.vertex(minX, minY, maxZ).color(color3.r, color3.g, color3.b, color3.a);
		buffer.vertex(minX, maxY, maxZ).color(color3.r, color3.g, color3.b, color3.a);

		buffer.vertex(maxX, minY, minZ).color(color3.r, color3.g, color3.b, color3.a);
		buffer.vertex(maxX, minY, maxZ).color(color3.r, color3.g, color3.b, color3.a);

		buffer.vertex(minX, maxY, minZ).color(color3.r, color3.g, color3.b, color3.a);
		buffer.vertex(minX, maxY, maxZ).color(color3.r, color3.g, color3.b, color3.a);
	}

	private void updateFakeLines(VertexConsumer buffer)
	{
		final double dx = this.camPos().x;
		final double dy = this.camPos().y;
		final double dz = this.camPos().z;

		this.ensureSimplePos();
		final BlockPos pos = this.simplePos();

		final float minX = (float) (pos.getX() - dx - this.expand());
		final float minY = (float) (pos.getY() - dy - this.expand());
		final float minZ = (float) (pos.getZ() - dz - this.expand());
		final float maxX = (float) (pos.getX() - dx + this.expand() + 1);
		final float maxY = (float) (pos.getY() - dy + this.expand() + 1);
		final float maxZ = (float) (pos.getZ() - dz + this.expand() + 1);
		final Color4f color1 = this.color1();
		final Color4f color2 = this.color2();
		final Color4f color3 = this.color3();
		final float lineWidth = this.lineWidth();

		//todo 1.21.11+ ( .setLineWidth(lineWidth) )
		// Min corner
		buffer.vertex(minX, minY, minZ).color(color1.r, color1.g, color1.b, color1.a).normal(1.0F, 0.0F, 0.0F);
		buffer.vertex(maxX, minY, minZ).color(color1.r, color1.g, color1.b, color1.a).normal(1.0F, 0.0F, 0.0F);

		buffer.vertex(minX, minY, minZ).color(color1.r, color1.g, color1.b, color1.a).normal(0.0F, 1.0F, 0.0F);
		buffer.vertex(minX, maxY, minZ).color(color1.r, color1.g, color1.b, color1.a).normal(0.0F, 1.0F, 0.0F);

		buffer.vertex(minX, minY, minZ).color(color1.r, color1.g, color1.b, color1.a).normal(0.0F, 0.0F, 1.0F);
		buffer.vertex(minX, minY, maxZ).color(color1.r, color1.g, color1.b, color1.a).normal(0.0F, 0.0F, 1.0F);

		// Max corner
		buffer.vertex(minX, maxY, maxZ).color(color2.r, color2.g, color2.b, color2.a).normal(1.0F, 0.0F, 0.0F);
		buffer.vertex(maxX, maxY, maxZ).color(color2.r, color2.g, color2.b, color2.a).normal(1.0F, 0.0F, 0.0F);

		buffer.vertex(maxX, minY, maxZ).color(color2.r, color2.g, color2.b, color2.a).normal(0.0F, 1.0F, 0.0F);
		buffer.vertex(maxX, maxY, maxZ).color(color2.r, color2.g, color2.b, color2.a).normal(0.0F, 1.0F, 0.0F);

		buffer.vertex(maxX, maxY, minZ).color(color2.r, color2.g, color2.b, color2.a).normal(0.0F, 0.0F, 1.0F);
		buffer.vertex(maxX, maxY, maxZ).color(color2.r, color2.g, color2.b, color2.a).normal(0.0F, 0.0F, 1.0F);

		// The rest of the edges
		buffer.vertex(minX, maxY, minZ).color(color3.r, color3.g, color3.b, color3.a).normal(1.0F, 0.0F, 0.0F);
		buffer.vertex(maxX, maxY, minZ).color(color3.r, color3.g, color3.b, color3.a).normal(1.0F, 0.0F, 0.0F);

		buffer.vertex(minX, minY, maxZ).color(color3.r, color3.g, color3.b, color3.a).normal(1.0F, 0.0F, 0.0F);
		buffer.vertex(maxX, minY, maxZ).color(color3.r, color3.g, color3.b, color3.a).normal(1.0F, 0.0F, 0.0F);

		buffer.vertex(maxX, minY, minZ).color(color3.r, color3.g, color3.b, color3.a).normal(0.0F, 1.0F, 0.0F);
		buffer.vertex(maxX, maxY, minZ).color(color3.r, color3.g, color3.b, color3.a).normal(0.0F, 1.0F, 0.0F);

		buffer.vertex(minX, minY, maxZ).color(color3.r, color3.g, color3.b, color3.a).normal(0.0F, 1.0F, 0.0F);
		buffer.vertex(minX, maxY, maxZ).color(color3.r, color3.g, color3.b, color3.a).normal(0.0F, 1.0F, 0.0F);

		buffer.vertex(maxX, minY, minZ).color(color3.r, color3.g, color3.b, color3.a).normal(0.0F, 0.0F, 1.0F);
		buffer.vertex(maxX, minY, maxZ).color(color3.r, color3.g, color3.b, color3.a).normal(0.0F, 0.0F, 1.0F);

		buffer.vertex(minX, maxY, minZ).color(color3.r, color3.g, color3.b, color3.a).normal(0.0F, 0.0F, 1.0F);
		buffer.vertex(minX, maxY, maxZ).color(color3.r, color3.g, color3.b, color3.a).normal(0.0F, 0.0F, 1.0F);
	}
}
