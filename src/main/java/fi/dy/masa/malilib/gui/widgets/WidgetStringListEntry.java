package fi.dy.masa.malilib.gui.widgets;

import fi.dy.masa.malilib.render.GuiContext;

public class WidgetStringListEntry extends WidgetListEntryBase<String>
{
    private final boolean isOdd;

    public WidgetStringListEntry(int x, int y, int width, int height, boolean isOdd, String entry, int listIndex)
    {
        super(x, y, width, height, entry, listIndex);

        this.isOdd = isOdd;
    }

    @Override
    public void render(GuiContext ctx, boolean selected)
    {
//        super.render(ctx, selected);

        // Draw a lighter background for the hovered and the selected entry
        if (selected || this.isSelected() || this.isMouseOver(ctx.mouseX(), ctx.mouseY()))
        {
            ctx.drawRect(this.x, this.y, this.width, this.height, 0xA0707070);
        }
        else if (this.isOdd)
        {
            ctx.drawRect(this.x, this.y, this.width, this.height, 0xA0101010);
        }
        // Draw a slightly lighter background for even entries
        else
        {
            ctx.drawRect(this.x, this.y, this.width, this.height, 0xA0303030);
        }

        if (selected || this.isSelected())
        {
            ctx.drawOutline(this.x, this.y, this.width, this.height, 0xFF90D0F0);
        }

        int yOffset = (this.height - this.fontHeight) / 2 + 1;
        this.drawStringWithShadow(ctx, this.x + 2, this.y + yOffset, 0xFFFFFFFF, this.entry);

        super.render(ctx, selected);
    }
}
