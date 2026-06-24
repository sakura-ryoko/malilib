package fi.dy.masa.malilib.render;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.jspecify.annotations.NonNull;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Colors;

import fi.dy.masa.malilib.util.InventoryUtils;
import fi.dy.masa.malilib.util.data.Color4f;

/**
 * Used to Render Inventory Overlay slots with locks, and BG / FG colored highlights
 * @param stack
 * @param locked
 * @param background
 * @param foreground
 */
public record InventoryOverlaySlot(@Nonnull ItemStack stack, boolean locked, @Nonnull Highlight background, @Nonnull Highlight foreground)
{
	public static final InventoryOverlaySlot EMPTY = new InventoryOverlaySlot(ItemStack.EMPTY, false, Highlight.EMPTY, Highlight.EMPTY);
	public static final InventoryOverlaySlot LOCKED = new InventoryOverlaySlot(ItemStack.EMPTY, true, Highlight.EMPTY, Highlight.EMPTY);

	public static InventoryOverlaySlot item(ItemStack stack)
	{
		return new InventoryOverlaySlot(stack, false, Highlight.EMPTY, Highlight.EMPTY);
	}

	public static InventoryOverlaySlot itemWithForeground(@Nonnull ItemStack stack, @Nonnull Color4f color)
	{
		return new InventoryOverlaySlot(stack, false, Highlight.EMPTY, new Highlight(true, color, false, null));
	}

	public static InventoryOverlaySlot itemWithForeground(@Nonnull ItemStack stack, @Nonnull Color4f color, boolean withBorder, @Nullable Color4f borderColor)
	{
		return new InventoryOverlaySlot(stack, false, Highlight.EMPTY, new Highlight(true, color, withBorder, borderColor));
	}

	public static InventoryOverlaySlot itemWithBackground(@Nonnull ItemStack stack, @Nonnull Color4f color)
	{
		return new InventoryOverlaySlot(stack, false, new Highlight(true, color, false, null), Highlight.EMPTY);
	}

	public static InventoryOverlaySlot itemWithBackground(@Nonnull ItemStack stack, @Nonnull Color4f color, boolean withBorder, @Nullable Color4f borderColor)
	{
		return new InventoryOverlaySlot(stack, false, new Highlight(true, color, withBorder, borderColor), Highlight.EMPTY);
	}

	public InventoryOverlaySlot withLock()
	{
		return new InventoryOverlaySlot(this.stack(), true, Highlight.EMPTY, Highlight.EMPTY);
	}

	public InventoryOverlaySlot withForeground(@Nonnull Color4f color)
	{
		return new InventoryOverlaySlot(this.stack(), this.locked(), this.background(), new Highlight(true, color, false, null));
	}

	public InventoryOverlaySlot withBorderedForeground(@Nonnull Color4f color)
	{
		return this.withBorderedForeground(color, null);
	}

	public InventoryOverlaySlot withBorderedForeground(@Nonnull Color4f color, @Nullable Color4f borderColor)
	{
		return new InventoryOverlaySlot(this.stack(), this.locked(), this.background(), new Highlight(true, color, true, borderColor));
	}

	public InventoryOverlaySlot withBackground(@Nonnull Color4f color)
	{
		return new InventoryOverlaySlot(this.stack(), this.locked(), new Highlight(true, color, false, null), this.foreground());
	}

	public InventoryOverlaySlot withBorderedBackground(@Nonnull Color4f color)
	{
		return withBorderedBackground(color, null);
	}

	public InventoryOverlaySlot withBorderedBackground(@Nonnull Color4f color, @Nullable Color4f borderColor)
	{
		return new InventoryOverlaySlot(this.stack(), this.locked(), new Highlight(true, color, true, borderColor), this.foreground());
	}

	public void renderForegroundHighlightAt(DrawContext ctx, int x, int y)
	{
		this.renderForegroundHighlightAt(ctx, x, y, 16);
	}

	public void renderForegroundHighlightAt(DrawContext ctx, int x, int y, int size)
	{
		this.foreground().renderHighlightAt(ctx, x, y, size);
	}

	public void renderBackgroundHighlightAt(DrawContext ctx, int x, int y)
	{
		this.renderBackgroundHighlightAt(ctx, x, y, 16);
	}

	public void renderBackgroundHighlightAt(DrawContext ctx, int x, int y, int size)
	{
		this.background().renderHighlightAt(ctx, x, y, size);
	}

	public void renderStackAt(DrawContext ctx, float x, float y, MinecraftClient mc)
	{
		this.renderStackAt(ctx, x, y, 1.0f, mc);
	}

	public void renderStackAt(DrawContext ctx, float x, float y, float scale, MinecraftClient mc)
	{
		ctx.getMatrices().pushMatrix();
		ctx.getMatrices().translate(x, y);
		ctx.getMatrices().scale(scale, scale);
		ctx.drawItem(this.stack().copy(), 0, 0);
		ctx.drawStackOverlay(mc.textRenderer, this.stack().copy(), 0, 0);
		ctx.getMatrices().popMatrix();
	}

	public void renderLockedSlotAt(DrawContext ctx, float x, float y)
	{
		this.renderLockedSlotAt(ctx, x, y, 1.0f);
	}

	public void renderLockedSlotAt(DrawContext ctx, float x, float y, float scale)
	{
		int color = Colors.WHITE;

		ctx.getMatrices().pushMatrix();
		ctx.getMatrices().translate(x, y);
		ctx.getMatrices().scale(scale, scale);
		ctx.drawGuiTexture(RenderPipelines.GUI_TEXTURED, InventoryOverlay.TEXTURE_LOCKED_SLOT, 0, 0, 18, 18, color);
		ctx.getMatrices().popMatrix();
	}

	@Override
	public boolean equals(Object o)
	{
		if (this == o) { return true; }
		if (o == null || getClass() != o.getClass()) { return false; }
		InventoryOverlaySlot other = (InventoryOverlaySlot) o;

		return  InventoryUtils.areStacksEqual(this.stack(), other.stack()) &&
				this.locked() == other.locked() &&
				this.background().equals(other.background()) &&
				this.foreground().equals(other.foreground());
	}

	@Override
	public int hashCode()
	{
		int result = this.stack().hashCode();

		result = 31 * result + Boolean.hashCode(this.locked());
		result = 31 * result + this.background().hashCode();
		result = 31 * result + this.foreground().hashCode();

		return result;
	}

	@Override
	public @NonNull String toString()
	{
		return "InventoryOverlaySlot[" + "stack={" + this.stack().toString() + "}"
				+ ",locked=" + this.locked()
				+ ",background={" + this.background().toString() + "}"
				+ ",foreground={" + this.foreground().toString() + "}"
				+ ']';
	}

	public record Highlight(boolean enabled, @Nonnull Color4f color, boolean border, @Nullable Color4f borderColor)
	{
		public static final Highlight EMPTY = new Highlight(false, Color4f.ZERO, false, null);

		public void renderHighlightAt(DrawContext ctx, int x, int y, int size)
		{
			if (this.enabled())
			{
				// 18x18 Slot with a colored inset, and optional fgBorder
				if (this.border())
				{
					RenderUtils.drawRect(ctx, x + 1, y + 1, size - 2, size - 2, this.color().getIntValue());

					if (this.borderColor() != null)
					{
						RenderUtils.drawOutline(ctx, x, y, size, size, 1, this.borderColor().getIntValue() | 0xFF000000);
					}
					else
					{
						RenderUtils.drawOutline(ctx, x, y, size, size, 1, this.color().getIntValue() | 0xFF000000);
					}
				}
				else
				{
					RenderUtils.drawRect(ctx, x, y, size, size, this.color().getIntValue());
				}
			}
		}

		@Override
		public boolean equals(Object o)
		{
			if (this == o)
			{
				return true;
			}
			if (o == null || getClass() != o.getClass())
			{
				return false;
			}
			Highlight other = (Highlight) o;

			return this.enabled() == other.enabled() &&
					this.color().equals(other.color()) &&
					this.border() == other.border() &&
					(this.borderColor() == null || this.borderColor().equals(other.borderColor()));
		}


		@Override
		public int hashCode()
		{
			int result = Boolean.hashCode(this.enabled());

			result = 31 * result + this.color().hashCode();
			result = 31 * result + Boolean.hashCode(this.border());
			result = 31 * result + (this.borderColor() == null ? 0 : this.borderColor().hashCode());

			return result;
		}

		@Override
		public @NonNull String toString()
		{
			StringBuilder builder = new StringBuilder("Highlight[");

			builder.append("enabled=").append(this.enabled());
			builder.append(",color={").append(this.color().toHexString()).append("}");
			builder.append(",border=").append(this.border());

			if (this.borderColor() != null)
			{
				builder.append(",borderColor={").append(this.borderColor().toHexString()).append("}");
			}

			builder.append("]");

			return builder.toString();
		}
	}
}
