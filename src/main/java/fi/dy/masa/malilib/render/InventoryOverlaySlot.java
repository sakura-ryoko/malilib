package fi.dy.masa.malilib.render;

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
 * @param fgBorder
 */
public record InventoryOverlaySlot(ItemStack stack, boolean locked, boolean showBg, boolean showFg, Color4f bgColor, Color4f fgColor, boolean fgBorder)
{
	public static final InventoryOverlaySlot EMPTY = new InventoryOverlaySlot(ItemStack.EMPTY, false, false, false, Color4f.ZERO, Color4f.ZERO, false);
	public static final InventoryOverlaySlot LOCKED = new InventoryOverlaySlot(ItemStack.EMPTY, true, false, false, Color4f.ZERO, Color4f.ZERO, false);

	public static InventoryOverlaySlot item(ItemStack stack)
	{
		return new InventoryOverlaySlot(stack, false, false, false, Color4f.ZERO, Color4f.ZERO, false);
	}

	public static InventoryOverlaySlot itemWithForeground(ItemStack stack, Color4f fgColor, boolean withBorder)
	{
		return new InventoryOverlaySlot(stack, false, false, true, Color4f.ZERO, fgColor, withBorder);
	}

	public static InventoryOverlaySlot itemWithBackground(ItemStack stack, Color4f bgColor)
	{
		return new InventoryOverlaySlot(stack, false, true, false, bgColor, Color4f.ZERO, false);
	}

	public InventoryOverlaySlot withLock()
	{
		return new InventoryOverlaySlot(this.stack(), true, this.showBg(), this.showFg(), this.bgColor(), this.fgColor(), this.fgBorder());
	}

	public InventoryOverlaySlot withForeground(Color4f fgColor)
	{
		return new InventoryOverlaySlot(this.stack(), this.locked(), this.showBg(), true, this.bgColor(), fgColor, this.fgBorder());
	}

	public InventoryOverlaySlot withBorderedForeground(Color4f fgColor)
	{
		return new InventoryOverlaySlot(this.stack(), this.locked(), this.showBg(), true, this.bgColor(), fgColor, true);
	}

	public InventoryOverlaySlot withBackground(Color4f bgColor)
	{
		return new InventoryOverlaySlot(this.stack(), this.locked(), true, this.showFg(), bgColor, this.fgColor(), this.fgBorder());
	}
}
