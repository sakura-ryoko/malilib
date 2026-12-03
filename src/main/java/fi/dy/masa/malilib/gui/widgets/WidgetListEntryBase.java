package fi.dy.masa.malilib.gui.widgets;

import javax.annotation.Nullable;

public class WidgetListEntryBase<TYPE> extends WidgetContainer
{
    @Nullable protected final TYPE entry;
    protected final int listIndex;
    protected boolean selected;

    public WidgetListEntryBase(int x, int y, int width, int height, @Nullable TYPE entry, int listIndex)
    {
        super(x, y, width, height);

        this.entry = entry;
        this.listIndex = listIndex;
        this.selected = false;
    }

    @Nullable
    public TYPE getEntry()
    {
        return this.entry;
    }

    public int getListIndex()
    {
        return this.listIndex;
    }

    public boolean isSelected()
    {
        return this.selected;
    }

    public void setSelected(boolean selected)
    {
        this.selected = selected;
    }
}
