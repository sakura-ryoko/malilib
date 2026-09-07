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
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.util.profiler.Profiler;

import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.MaLiLibReference;
import fi.dy.masa.malilib.interfaces.IOnDemandRenderer;
import fi.dy.masa.malilib.render.MaLiLibPipelines;
import fi.dy.masa.malilib.render.RenderContext;
import fi.dy.masa.malilib.render.on_demand.state.*;

public class SelectionBoxRenderer implements IOnDemandRenderer<AbstractSelectionBoxRenderState>
{
	public static final SelectionBoxRenderer INSTANCE = new SelectionBoxRenderer();
	private final CopyOnWriteArrayList<BoxEntry> pending = new CopyOnWriteArrayList<>();
	private final List<BoxEntry> currentEntries = new ArrayList<>();
	private RenderContext renderAreaSides;
	private RenderContext renderAreaOutlinesNoCorners;
	private RenderContext renderAreaOutlines;
	private RenderContext renderBlockOutlines1;
	private RenderContext renderBlockOutlines2;
	private RenderContext renderBlockOutlinesOverlapping;

	@Override
	public Supplier<String> name()
	{
		return () -> MaLiLibReference.MOD_ID+":selection_box";
	}

	@Override
	public boolean shouldUseRenderContext()
	{
		return false;
	}

	public void scheduleBlockOutline(BlockOutlineRenderState state)
	{
		this.addPendingEntry(new BlockOutlineEntry(state));
	}

	public void scheduleBlockBoxWithOutline(AreaSidesRenderState sides, BlockOutlineRenderState outline)
	{
		this.addPendingEntry(new BlockWithOutlineEntry(sides, outline));
	}

	public void scheduleBlockOutlineOverlapping(BlockOutlineOverlappingRenderState state)
	{
		this.addPendingEntry(new BlockOutlineOverlappingEntry(state));
	}

	public void scheduleAreaOutlineNoCorners(AreaOutlineNoCornersRenderState state)
	{
		this.addPendingEntry(new AreaOutlineNoCornersEntry(state));
	}

	public void scheduleAreaOutline(AreaOutlineRenderState state)
	{
		this.addPendingEntry(new AreaOutlineEntry(state));
	}

	public void scheduleAreaSides(AreaSidesRenderState state)
	{
		this.addPendingEntry(new AreaSidesEntry(state));
	}

	public void scheduleSelectionBox(AreaOutlineNoCornersRenderState areaOutlinesNoCorners, AreaSidesRenderState areaSides, BlockOutlineRenderState blockOutlines1, BlockOutlineRenderState blockOutlines2)
	{
		this.addPendingEntry(new SelectionBoxEntry(areaOutlinesNoCorners, areaSides, blockOutlines1, blockOutlines2));
	}

	private void addPendingEntry(BoxEntry entry)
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
			if (this.renderAreaSides == null)
			{
				this.renderAreaSides = new RenderContext(() -> MaLiLibReference.MOD_ID + ":selection_box/area_sides", MaLiLibPipelines.POSITION_COLOR_TRANSLUCENT_LEQUAL_DEPTH);
			}

			if (this.renderAreaOutlinesNoCorners == null)
			{
				this.renderAreaOutlinesNoCorners = new RenderContext(() -> MaLiLibReference.MOD_ID + ":selection_box/area_outlines_no_corners", MaLiLibPipelines.DEBUG_LINES_MASA_SIMPLE_LEQUAL_DEPTH);
			}

			if (this.renderAreaOutlines == null)
			{
				this.renderAreaOutlines = new RenderContext(() -> MaLiLibReference.MOD_ID + ":selection_box/area_outlines", MaLiLibPipelines.DEBUG_LINES_MASA_SIMPLE_LEQUAL_DEPTH);
			}

			if (this.renderBlockOutlines1 == null)
			{
				this.renderBlockOutlines1 = new RenderContext(() -> MaLiLibReference.MOD_ID + ":selection_box/block_outlines1", MaLiLibPipelines.DEBUG_LINES_MASA_SIMPLE_LEQUAL_DEPTH);
			}

			if (this.renderBlockOutlines2 == null)
			{
				this.renderBlockOutlines2 = new RenderContext(() -> MaLiLibReference.MOD_ID + ":selection_box/block_outlines2", MaLiLibPipelines.DEBUG_LINES_MASA_SIMPLE_LEQUAL_DEPTH);
			}

			if (this.renderBlockOutlinesOverlapping == null)
			{
				this.renderBlockOutlinesOverlapping = new RenderContext(() -> MaLiLibReference.MOD_ID + ":selection_box/block_outlines_overlap", MaLiLibPipelines.DEBUG_LINES_MASA_SIMPLE_LEQUAL_DEPTH);
			}

			this.renderAreaSides.reset();
			this.renderAreaOutlinesNoCorners.reset();
			this.renderAreaOutlines.reset();
			this.renderBlockOutlines1.reset();
			this.renderBlockOutlines2.reset();
			this.renderBlockOutlinesOverlapping.reset();
		}
	}

	@Override
	public @Nullable AbstractSelectionBoxRenderState updatePre(Camera camera, RenderTickCounter tracker, Profiler profiler)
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
	public @Nullable AbstractSelectionBoxRenderState drawPre(Matrix4fc modelViewMatrix, CameraRenderState cameraState, Profiler profiler)
	{
		if (!this.hasCurrentData()) { return null; }
		this.setupRenderContext();

		try
		{
			// Area Sides (Quads)
			List<AreaSidesRenderState> sides = this.currentEntries.stream().map(BoxEntry::areaSides).filter(s -> !s.isEmpty()).toList();

			List<AreaSidesRenderState> insideSides = sides.stream().filter(AreaSidesRenderState::isCameraInside).toList();
			this.batchAndDraw(this.renderAreaSides, insideSides);

			List<AreaSidesRenderState> outsideSides = sides.stream().filter(s -> !s.isCameraInside()).toList();
			this.batchAndDraw(this.renderAreaSides, outsideSides);

			// Area Outlines (No Corners)
			this.batchAndDraw(this.renderAreaOutlinesNoCorners,
			                  this.currentEntries.stream().map(BoxEntry::areaOutlineNoCorners).filter(s -> !s.isEmpty()).toList());

			// Area Outlines
			this.batchAndDraw(this.renderAreaOutlines,
			                  this.currentEntries.stream().map(BoxEntry::areaOutline).filter(s -> !s.isEmpty()).toList());

			// Block Outlines 1 & 2
			this.batchAndDraw(this.renderBlockOutlines1,
			                  this.currentEntries.stream().map(BoxEntry::blockOutlines).filter(s -> !s.isEmpty()).toList());

			this.batchAndDraw(this.renderBlockOutlines2,
			                  this.currentEntries.stream().map(BoxEntry::blockOutlines2).filter(s -> !s.isEmpty()).toList());

			// Overlapping Block Outlines
			this.batchAndDraw(this.renderBlockOutlinesOverlapping,
			                  this.currentEntries.stream().map(BoxEntry::blockOutlineOverlapping).filter(s -> !s.isEmpty()).toList());
		}
		catch (Exception ignored) {}

		this.currentEntries.clear();
		return null;
	}

	private void batchAndDraw(RenderContext ctx, List<? extends AbstractSelectionBoxRenderState> states)
	{
		if (states.isEmpty()) { return; }
		AbstractSelectionBoxRenderState firstState = states.getFirst();
		BufferBuilder builder = ctx.start(() -> MaLiLibReference.MOD_ID+":selection_box/batch_draw", firstState.pipeline());    // , firstState.formatIndex()
		float lineWidth = 1.0f;
		boolean setLineWidth = false;

		for (AbstractSelectionBoxRenderState state : states)
		{
			if (state.isBlockOutline() || state.isAreaOutlines() || state.isAreaOutlineNoCorners())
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

				ctx.draw(meshData, firstState.shouldResort(), setLineWidth);
			}

			ctx.reset();
		}
		catch (Exception e)
		{
			MaLiLib.LOGGER.error("SelectionBoxRenderer#batchAndDraw(): Draw Exception; {}", e.getLocalizedMessage());
		}
	}

	public interface BoxEntry
	{
		AreaOutlineNoCornersRenderState areaOutlineNoCorners();
		AreaSidesRenderState areaSides();
		AreaOutlineRenderState areaOutline();
		BlockOutlineRenderState blockOutlines();
		BlockOutlineRenderState blockOutlines2();
		BlockOutlineOverlappingRenderState blockOutlineOverlapping();
	}

	public record BlockOutlineEntry(BlockOutlineRenderState blockOutlines) implements BoxEntry
	{
		@Override
		public AreaOutlineNoCornersRenderState areaOutlineNoCorners()
		{
			return AreaOutlineNoCornersRenderState.EMPTY;
		}

		@Override
		public AreaSidesRenderState areaSides()
		{
			return AreaSidesRenderState.EMPTY;
		}

		@Override
		public AreaOutlineRenderState areaOutline()
		{
			return AreaOutlineRenderState.EMPTY;
		}

		@Override
		public BlockOutlineRenderState blockOutlines2()
		{
			return BlockOutlineRenderState.EMPTY;
		}

		@Override
		public BlockOutlineOverlappingRenderState blockOutlineOverlapping()
		{
			return BlockOutlineOverlappingRenderState.EMPTY;
		}
	}

	public record BlockWithOutlineEntry(AreaSidesRenderState areaSides, BlockOutlineRenderState blockOutlines) implements BoxEntry
	{
		@Override
		public AreaOutlineNoCornersRenderState areaOutlineNoCorners()
		{
			return AreaOutlineNoCornersRenderState.EMPTY;
		}

		@Override
		public AreaOutlineRenderState areaOutline()
		{
			return AreaOutlineRenderState.EMPTY;
		}

		@Override
		public BlockOutlineRenderState blockOutlines2()
		{
			return BlockOutlineRenderState.EMPTY;
		}

		@Override
		public BlockOutlineOverlappingRenderState blockOutlineOverlapping()
		{
			return BlockOutlineOverlappingRenderState.EMPTY;
		}
	}

	public record BlockOutlineOverlappingEntry(BlockOutlineOverlappingRenderState blockOutlineOverlapping) implements BoxEntry
	{
		@Override
		public AreaOutlineNoCornersRenderState areaOutlineNoCorners()
		{
			return AreaOutlineNoCornersRenderState.EMPTY;
		}

		@Override
		public AreaSidesRenderState areaSides()
		{
			return AreaSidesRenderState.EMPTY;
		}

		@Override
		public AreaOutlineRenderState areaOutline()
		{
			return AreaOutlineRenderState.EMPTY;
		}

		@Override
		public BlockOutlineRenderState blockOutlines()
		{
			return BlockOutlineRenderState.EMPTY;
		}

		@Override
		public BlockOutlineRenderState blockOutlines2()
		{
			return BlockOutlineRenderState.EMPTY;
		}
	}

	public record AreaOutlineNoCornersEntry(AreaOutlineNoCornersRenderState areaOutlineNoCorners) implements BoxEntry
	{
		@Override
		public AreaOutlineRenderState areaOutline()
		{
			return AreaOutlineRenderState.EMPTY;
		}

		@Override
		public AreaSidesRenderState areaSides()
		{
			return AreaSidesRenderState.EMPTY;
		}

		@Override
		public BlockOutlineRenderState blockOutlines()
		{
			return BlockOutlineRenderState.EMPTY;
		}

		@Override
		public BlockOutlineRenderState blockOutlines2()
		{
			return BlockOutlineRenderState.EMPTY;
		}

		@Override
		public BlockOutlineOverlappingRenderState blockOutlineOverlapping()
		{
			return BlockOutlineOverlappingRenderState.EMPTY;
		}
	}

	public record AreaOutlineEntry(AreaOutlineRenderState areaOutline) implements BoxEntry
	{
		@Override
		public AreaOutlineNoCornersRenderState areaOutlineNoCorners()
		{
			return AreaOutlineNoCornersRenderState.EMPTY;
		}

		@Override
		public AreaSidesRenderState areaSides()
		{
			return AreaSidesRenderState.EMPTY;
		}

		@Override
		public BlockOutlineRenderState blockOutlines()
		{
			return BlockOutlineRenderState.EMPTY;
		}

		@Override
		public BlockOutlineRenderState blockOutlines2()
		{
			return BlockOutlineRenderState.EMPTY;
		}

		@Override
		public BlockOutlineOverlappingRenderState blockOutlineOverlapping()
		{
			return BlockOutlineOverlappingRenderState.EMPTY;
		}
	}

	public record AreaSidesEntry(AreaSidesRenderState areaSides) implements BoxEntry
	{
		@Override
		public AreaOutlineNoCornersRenderState areaOutlineNoCorners()
		{
			return AreaOutlineNoCornersRenderState.EMPTY;
		}

		@Override
		public AreaOutlineRenderState areaOutline()
		{
			return AreaOutlineRenderState.EMPTY;
		}

		@Override
		public BlockOutlineRenderState blockOutlines()
		{
			return BlockOutlineRenderState.EMPTY;
		}

		@Override
		public BlockOutlineRenderState blockOutlines2()
		{
			return BlockOutlineRenderState.EMPTY;
		}

		@Override
		public BlockOutlineOverlappingRenderState blockOutlineOverlapping()
		{
			return BlockOutlineOverlappingRenderState.EMPTY;
		}
	}

	public record SelectionBoxEntry(AreaOutlineNoCornersRenderState areaOutlineNoCorners, AreaSidesRenderState areaSides,
	                                BlockOutlineRenderState blockOutlines,
	                                BlockOutlineRenderState blockOutlines2) implements BoxEntry
	{
		@Override
		public BlockOutlineOverlappingRenderState blockOutlineOverlapping()
		{
			return BlockOutlineOverlappingRenderState.EMPTY;
		}

		@Override
		public AreaOutlineRenderState areaOutline()
		{
			return AreaOutlineRenderState.EMPTY;
		}
	}
}
