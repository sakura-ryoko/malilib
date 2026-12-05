package fi.dy.masa.malilib.render;

import javax.annotation.Nullable;

import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.ItemStack;

import fi.dy.masa.malilib.util.data.Color4f;

/**
 * Used to Render Inventory Overlay slots with locks, and BG / FG colored highlights
 * @param stack
 * @param locked
 * @param showBg
 * @param showFg
 * @param bgColor
 * @param fgColor
 * @param bgBorder
 * @param fgBorder
 */
public record InventoryOverlaySlot(ItemStack stack, boolean locked, boolean showBg, boolean showFg, Color4f bgColor, Color4f fgColor, boolean bgBorder, boolean fgBorder)
{
	public static final InventoryOverlaySlot EMPTY = new InventoryOverlaySlot(ItemStack.EMPTY, false, false, false, Color4f.ZERO, Color4f.ZERO, false, false);
	public static final InventoryOverlaySlot LOCKED = new InventoryOverlaySlot(ItemStack.EMPTY, true, false, false, Color4f.ZERO, Color4f.ZERO, false, false);

	public static InventoryOverlaySlot item(ItemStack stack)
	{
		return new InventoryOverlaySlot(stack, false, false, false, Color4f.ZERO, Color4f.ZERO, false, false);
	}

	public static InventoryOverlaySlot itemWithForeground(ItemStack stack, Color4f fgColor, boolean withBorder)
	{
		return new InventoryOverlaySlot(stack, false, false, true, Color4f.ZERO, fgColor, false, withBorder);
	}

	public static InventoryOverlaySlot itemWithBackground(ItemStack stack, Color4f bgColor, boolean withBorder)
	{
		return new InventoryOverlaySlot(stack, false, true, false, bgColor, Color4f.ZERO, withBorder, false);
	}

	public InventoryOverlaySlot withLock()
	{
		return new InventoryOverlaySlot(this.stack(), true, this.showBg(), this.showFg(), this.bgColor(), this.fgColor(), this.bgBorder(), this.fgBorder());
	}

	public InventoryOverlaySlot withForeground(Color4f fgColor)
	{
		return new InventoryOverlaySlot(this.stack(), this.locked(), this.showBg(), true, this.bgColor(), fgColor, this.bgBorder(), this.fgBorder());
	}

	public InventoryOverlaySlot withBorderedForeground(Color4f fgColor)
	{
		return new InventoryOverlaySlot(this.stack(), this.locked(), this.showBg(), true, this.bgColor(), fgColor, this.bgBorder(), true);
	}

	public InventoryOverlaySlot withBackground(Color4f bgColor)
	{
		return new InventoryOverlaySlot(this.stack(), this.locked(), true, this.showFg(), bgColor, this.fgColor(), this.bgBorder(), this.fgBorder());
	}

	public InventoryOverlaySlot withBorderedBackground(Color4f bgColor)
	{
		return new InventoryOverlaySlot(this.stack(), this.locked(), true, this.showFg(), bgColor, this.fgColor(), true, this.fgBorder());
	}

	public void renderHighlightAt(GuiContext ctx, int x, int y, int size, Color4f color, boolean border)
	{
		this.renderHighlightAt(ctx, x, y, size, color, border, null);
	}

	public void renderHighlightAt(GuiContext ctx, int x, int y, int size, Color4f color, boolean border, @Nullable Color4f borderColor)
	{
		// 18x18 Slot with a colored inset, and optional fgBorder
		if (border)
		{
			ctx.drawRect(x + 1, y + 1, size - 2, size - 2, color.getIntValue());

			if (borderColor != null)
			{
				ctx.drawOutline(x, y, size, size, 1, borderColor.withAlpha(1.0f).getIntValue());
			}
			else
			{
				ctx.drawOutline(x, y, size, size, 1, color.getIntValue() | 0xFF000000);
			}
		}
		else
		{
			ctx.drawRect(x, y, size, size, color.getIntValue());
		}
	}

	public void renderStackAt(GuiContext ctx, float x, float y)
	{
		this.renderStackAt(ctx, x, y, 1.0f);
	}

	public void renderStackAt(GuiContext ctx, float x, float y, float scale)
	{
		ctx.pose().pushMatrix();
		ctx.pose().translate(x, y);
		ctx.pose().scale(scale, scale);
		ctx.item(this.stack().copy(), 0, 0);
		ctx.itemDecorations(ctx.fontRenderer(), this.stack().copy(), 0, 0);
		ctx.pose().popMatrix();
	}

	public void renderLockedSlotAt(GuiContext ctx, float x, float y)
	{
		this.renderLockedSlotAt(ctx, x, y, 1.0f);
	}

	public void renderLockedSlotAt(GuiContext ctx, float x, float y, float scale)
	{
		int color = CommonColors.WHITE;

		ctx.pose().pushMatrix();
		ctx.pose().translate(x, y);
		ctx.pose().scale(scale, scale);
		ctx.blitSprite(GuiPipeline.TEXTURED, InventoryOverlay.TEXTURE_LOCKED_SLOT, 0, 0, 18, 18, color);
		ctx.pose().popMatrix();
	}
}
