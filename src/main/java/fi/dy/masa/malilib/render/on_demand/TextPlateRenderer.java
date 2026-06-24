package fi.dy.masa.malilib.render.on_demand;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.*;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import net.minecraft.util.profiler.Profiler;

import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.MaLiLibReference;
import fi.dy.masa.malilib.interfaces.IOnDemandRenderer;
import fi.dy.masa.malilib.render.MaLiLibPipelines;
import fi.dy.masa.malilib.render.RenderContext;
import fi.dy.masa.malilib.render.on_demand.state.AbstractTextPlateRenderState;
import fi.dy.masa.malilib.render.on_demand.state.TextPlateRenderState;
import fi.dy.masa.malilib.util.EntityUtils;
import fi.dy.masa.malilib.util.position.Vec3d;

public class TextPlateRenderer implements IOnDemandRenderer<AbstractTextPlateRenderState>
{
	public static final TextPlateRenderer INSTANCE = new TextPlateRenderer();
	private final CopyOnWriteArrayList<AbstractTextPlateRenderState> states = new CopyOnWriteArrayList<>();
	private final List<AbstractTextPlateRenderState> currentStates = new ArrayList<>();
	private RenderContext renderBackground;
	private RenderContext renderBackgroundNoDepth;
	private float tickDelta;

	@Override
	public Supplier<String> name()
	{
		return () -> MaLiLibReference.MOD_ID+":text_plate";
	}

	@Override
	public boolean shouldUseRenderContext()
	{
		return false;
	}

	@Override
	public void schedule(AbstractTextPlateRenderState state)
	{
		synchronized (this.states)
		{
			this.states.add(state);
		}
	}

	@Override
	public boolean hasData()
	{
		synchronized (this.states)
		{
			return !this.states.isEmpty();
		}
	}

	private boolean hasCurrentData()
	{
		return !this.currentStates.isEmpty();
	}

	private void setupRenderContext()
	{
		if (this.hasCurrentData())
		{
			if (this.renderBackground == null)
			{
				this.renderBackground = new RenderContext(() -> MaLiLibReference.MOD_ID + ":text_plate_bg", MaLiLibPipelines.TEXT_PLATE_MASA);
			}

			if (this.renderBackgroundNoDepth == null)
			{
				this.renderBackgroundNoDepth = new RenderContext(() -> MaLiLibReference.MOD_ID + ":text_plate_bg/no_depth", MaLiLibPipelines.TEXT_PLATE_MASA_NO_DEPTH);
			}

			this.renderBackground.reset();
			this.renderBackgroundNoDepth.reset();
		}
	}

	@Override
	public @Nullable AbstractTextPlateRenderState updatePre(Camera camera, RenderTickCounter tracker, Profiler profiler)
	{
		if (this.hasData())
		{
			this.tickDelta = tracker.getTickProgress(true);

			synchronized (this.states)
			{
				if (!this.states.isEmpty())
				{
					this.currentStates.addAll(this.states);
					this.states.clear();
				}
			}
		}

		return null;
	}

	@Override
	public @Nullable AbstractTextPlateRenderState drawPre(Matrix4fc modelViewMatrix, Vec3d cameraState, Profiler profiler)
	{
		if (this.hasCurrentData())
		{
			this.setupRenderContext();

			// 26.2
//			try (MaLiLibWorldTextRenderer renderer = new MaLiLibWorldTextRenderer())
//			{
//				this.currentStates.forEach(state -> this.drawEachInternal(state, cameraState, renderer));
//				renderer.close();
//			}
//			catch (Exception ignored) {}

			this.currentStates.forEach(state -> this.drawEachInternal(state, cameraState));
		}

		this.currentStates.clear();
		return null;
	}

	//, MaLiLibWorldTextRenderer renderer -- 26.2
	private void drawEachInternal(AbstractTextPlateRenderState state, Vec3d cameraState)
	{
		Entity camEntity = EntityUtils.getCameraEntity();
		if (camEntity == null) { return; }

//		double cx = cameraState.pos.getX();
//		double cy = cameraState.pos.getY();
//		double cz = cameraState.pos.getZ();
		double cx = cameraState.getX();
		double cy = cameraState.getY();
		double cz = cameraState.getZ();
		float fYaw = camEntity.getYaw(this.tickDelta);
		float fPitch = camEntity.getPitch(this.tickDelta);

		Matrix4fStack global4fStack = RenderSystem.getModelViewStack();

		global4fStack.pushMatrix();
		global4fStack.translate((float) (state.x() - cx), (float) (state.y() - cy), (float) (state.z() - cz));
		global4fStack.rotateYXZ((-fYaw) * ((float) (Math.PI / 180.0)), fPitch * ((float) (Math.PI / 180.0)), 0.0F);
		global4fStack.scale((-state.scale()), (-state.scale()), state.scale());

		TextPlateRenderState st = (TextPlateRenderState) state;
		RenderContext ctx = st.seeThrough() ? this.renderBackgroundNoDepth : this.renderBackground;
		BufferBuilder builder = ctx.start(() -> MaLiLibReference.MOD_ID + ":text_plate_bg", st.pipeline()); //, st.formatIndex()
		state.update(builder);

		try (BuiltBuffer meshData = builder.endNullable())
		{
			if (meshData != null)
			{
				ctx.draw(meshData, false, false);
				meshData.close();
			}

			ctx.reset();
		}
		catch (Exception e)
		{
			MaLiLib.LOGGER.error("TextPlateRenderer: Draw Exception; {}", e.getLocalizedMessage());
		}

		TextRenderer font = MinecraftClient.getInstance().textRenderer;
		final int textColor = st.textColor().getIntValue();
		int textY = 0;
		Matrix4f matrix4f = new Matrix4f();
		BufferAllocator allocator = new BufferAllocator(RenderLayer.DEFAULT_BUFFER_SIZE);

		for (String line : st.text())
		{
			Text comp = Text.literal(line);
			final int lineWidth = font.getWidth(comp);
			float textX = switch (st.alignment())
			{
				case LEFT -> -st.strLenHalf();
				case RIGHT -> st.strLenHalf() - lineWidth;
				case CENTER -> -(lineWidth / 2.0F);
			};

			// 26.2
//			renderer.prepare(matrix4f, RenderUtils.camPos(), st.light(), st.seeThrough() ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL);
			VertexConsumerProvider.Immediate immediate = VertexConsumerProvider.immediate(allocator);

			// 26.2
//			Font.PreparedText preparedText = font.prepareText(comp.getVisualOrderText(),
//			                                                  textX, textY,
//			                                                  st.seeThrough() ? (0x20000000 | (textColor & 0xF0FFFFFF)) : textColor,
//			                                                  false,
//			                                                  false,
//			                                                  0);
//
//			preparedText.visit(renderer);

			font.draw(comp, textX, textY,
			                 st.seeThrough() ? (0x20000000 | (textColor & 0xFFFFFFFF)) : textColor,
			                 false, matrix4f, immediate,
			                 st.seeThrough() ? TextRenderer.TextLayerType.SEE_THROUGH : TextRenderer.TextLayerType.POLYGON_OFFSET,
			                 0, 15728880
			);

			immediate.draw();
			textY += font.fontHeight;
		}

		// 26.2
//		renderer.draw(RenderUtils.camPos());
		allocator.close();
		RenderSystem.getModelViewStack().popMatrix();
	}
}
