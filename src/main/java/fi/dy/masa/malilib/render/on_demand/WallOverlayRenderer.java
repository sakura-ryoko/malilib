package fi.dy.masa.malilib.render.on_demand;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;

import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.profiler.Profiler;

import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.MaLiLibReference;
import fi.dy.masa.malilib.interfaces.IOnDemandRenderer;
import fi.dy.masa.malilib.render.MaLiLibPipelines;
import fi.dy.masa.malilib.render.RenderContext;
import fi.dy.masa.malilib.render.on_demand.state.AbstractWallOverlayRenderState;
import fi.dy.masa.malilib.render.on_demand.state.BoxWallOutlinesOverlayRenderState;
import fi.dy.masa.malilib.render.on_demand.state.BoxWallQuadsOverlayRenderState;
import fi.dy.masa.malilib.util.position.Vec3d;

public class WallOverlayRenderer implements IOnDemandRenderer<AbstractWallOverlayRenderState>
{
	public static final WallOverlayRenderer INSTANCE = new WallOverlayRenderer();
	private final CopyOnWriteArrayList<WallEntry> pending = new CopyOnWriteArrayList<>();
	private final List<WallEntry> currentEntries = new ArrayList<>();
	private RenderContext renderQuads;
	private RenderContext renderOutlines;

	@Override
	public Supplier<String> name()
	{
		return () -> MaLiLibReference.MOD_ID+":walls";
	}

	@Override
	public boolean shouldUseRenderContext()
	{
		return false;
	}

	public void scheduleWalls(BoxWallQuadsOverlayRenderState quads, BoxWallOutlinesOverlayRenderState outlines)
	{
		this.addPendingEntry(new WallEntry(quads, outlines));
	}

	private void addPendingEntry(WallEntry entry)
	{
		synchronized (this.pending)
		{
			this.pending.add(entry);
		}
	}

	@Override
	public boolean hasData()
	{
		synchronized (this.pending)
		{
			return !this.pending.isEmpty();
		}
	}

	private boolean hasCurrentData()
	{
		return !this.currentEntries.isEmpty();
	}

	private void setupRenderContext()
	{
		if (this.hasCurrentData())
		{
			if (this.renderQuads == null)
			{
				this.renderQuads = new RenderContext(() -> MaLiLibReference.MOD_ID + ":walls/quads", MaLiLibPipelines.MINIHUD_SHAPE_OFFSET_NO_CULL);
			}

			if (this.renderOutlines == null)
			{
				this.renderOutlines = new RenderContext(() -> MaLiLibReference.MOD_ID + ":walls/outlines", MaLiLibPipelines.DEBUG_LINES_MASA_SIMPLE_LEQUAL_DEPTH);
			}

			this.renderQuads.reset();
			this.renderOutlines.reset();
		}
	}

	@Override
	public @Nullable AbstractWallOverlayRenderState updatePre(Camera camera, RenderTickCounter tracker, Profiler profiler)
	{
		if (this.hasData())
		{
			synchronized (this.pending)
			{
				if (!this.pending.isEmpty())
				{
					this.currentEntries.addAll(this.pending);
					this.pending.clear();
				}
			}
		}

		return null;
	}

	@Override
	public @Nullable AbstractWallOverlayRenderState drawPre(Matrix4fc modelViewMatrix, Vec3d cameraState, Profiler profiler)
	{
		if (!this.hasCurrentData()) { return null; }
		this.setupRenderContext();

		try
		{
			// Wall Quads
			this.batchAndDraw(this.renderQuads, this.currentEntries.stream().map(WallEntry::quads).toList());

			// Wall Outlines
			this.batchAndDraw(this.renderOutlines, this.currentEntries.stream().map(WallEntry::outlines).toList());
		}
		catch (Exception ignored) {}

		this.currentEntries.clear();
		return null;
	}

	private void batchAndDraw(RenderContext ctx, List<? extends AbstractWallOverlayRenderState> states)
	{
		if (states.isEmpty()) { return; }
		AbstractWallOverlayRenderState firstState = states.getFirst();
		BufferBuilder builder = ctx.start(() -> MaLiLibReference.MOD_ID+":walls/batch_draw", firstState.pipeline()); //, firstState.formatIndex()
		boolean setLineWidth = false;
		float lineWidth = 1.0f;

		for (AbstractWallOverlayRenderState state : states)
		{
			if (state instanceof BoxWallOutlinesOverlayRenderState)
			{
				setLineWidth = true;
				lineWidth = state.lineWidth();
			}

			state.update(builder);
		}

		try (BuiltBuffer meshData = builder.endNullable())
		{
			if (meshData != null)
			{
				if (setLineWidth)
				{
					ctx.lineWidth(lineWidth);
				}

				ctx.draw(meshData, false, setLineWidth);
			}

			ctx.reset();
		}
		catch (Exception e)
		{
			MaLiLib.LOGGER.error("WallOverlayRenderer#batchAndDraw(): Draw Exception; {}", e.getLocalizedMessage());
		}
	}

	public record WallEntry(BoxWallQuadsOverlayRenderState quads, BoxWallOutlinesOverlayRenderState outlines)
	{
	}
}
