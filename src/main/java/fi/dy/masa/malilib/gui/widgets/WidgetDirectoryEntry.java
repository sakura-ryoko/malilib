package fi.dy.masa.malilib.gui.widgets;

import java.util.List;

import fi.dy.masa.malilib.interfaces.IHoverable;
import net.minecraft.client.input.MouseButtonEvent;

import fi.dy.masa.malilib.gui.interfaces.IDirectoryNavigator;
import fi.dy.masa.malilib.gui.interfaces.IFileBrowserIconProvider;
import fi.dy.masa.malilib.gui.interfaces.IGuiIcon;
import fi.dy.masa.malilib.gui.widgets.WidgetFileBrowserBase.DirectoryEntry;
import fi.dy.masa.malilib.gui.widgets.WidgetFileBrowserBase.DirectoryEntryType;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.util.FileNameUtils;
import fi.dy.masa.malilib.util.input.ScanCodes;

public class WidgetDirectoryEntry extends WidgetListEntryBase<DirectoryEntry> implements IHoverable
{
    protected final IDirectoryNavigator navigator;
    protected final DirectoryEntry entry;
    protected final IFileBrowserIconProvider iconProvider;
    protected final boolean isOdd;

    public WidgetDirectoryEntry(int x, int y, int width, int height, boolean isOdd, DirectoryEntry entry,
            int listIndex, IDirectoryNavigator navigator, IFileBrowserIconProvider iconProvider)
    {
        super(x, y, width, height, entry, listIndex);

        this.isOdd = isOdd;
        this.entry = entry;
        this.navigator = navigator;
        this.iconProvider = iconProvider;
    }

    public DirectoryEntry getDirectoryEntry()
    {
        return this.entry;
    }

    @Override
    protected boolean onMouseClickedImpl(MouseButtonEvent click, boolean doubleClick)
    {
        if (this.entry.type() == DirectoryEntryType.DIRECTORY)
        {
            if (click.input() == ScanCodes.OFFSET_MOUSE_LEFT)
            {
                this.navigator.switchToDirectory(this.entry.getDirectory().resolve(this.entry.name()));
            }
        }
        else
        {
            return super.onMouseClickedImpl(click, doubleClick);
        }

        return true;
    }

    @Override
    public void render(GuiContext ctx, boolean selected)
    {
//        super.render(ctx, selected);

        // Draw a lighter background for the hovered and the selected entry
        if (selected || this.isSelected() || this.isMouseOver(ctx.mouseX(), ctx.mouseY()))
        {
            ctx.drawRect(this.x, this.y, this.width, this.height, 0x70FFFFFF);
        }
        else if (this.isOdd)
        {
            ctx.drawRect(this.x, this.y, this.width, this.height, 0x20FFFFFF);
        }
        // Draw a slightly lighter background for even entries
        else
        {
            ctx.drawRect(this.x, this.y, this.width, this.height, 0x38FFFFFF);
        }

        IGuiIcon icon;

        switch (this.entry.type())
        {
            case DIRECTORY -> icon = this.iconProvider.getIconDirectory();
            default -> icon = this.iconProvider.getIconForFile(this.entry.getFullPath());
        }

        int iconWidth = icon != null ? icon.getWidth() : 0;
        int xOffset = iconWidth + 2;

        if (icon != null)
        {
            icon.renderAt(ctx, this.x, this.y + (this.height - icon.getHeight()) / 2, false, false);
        }

        // FIXME
        // Draw an outline if this is the currently selected entry
        if (selected || this.isSelected())
        {
            ctx.drawOutline(this.x, this.y, this.width, this.height, 0xEEEEEEEE);
        }

        int yOffset = (this.height - this.fontHeight) / 2 + 1;
        this.drawString(ctx, this.x + xOffset + 2, this.y + yOffset, 0xFFFFFFFF, this.getDisplayName());

        super.render(ctx, selected);
    }

    protected String getDisplayName()
    {
        if (this.entry.type() == DirectoryEntryType.DIRECTORY)
        {
            return this.entry.getDisplayName();
        }
        else
        {
            return FileNameUtils.getFileNameWithoutExtension(this.entry.getDisplayName());
        }
    }

    @Override
    public List<String> getHoverStrings(int mouseX, int mouseY)
    {
        List<String> containerHover = super.getHoverStrings(mouseX, mouseY);

        if (containerHover.isEmpty())
        {
            String text = this.entry.getHoverText();

            if (text != null && !text.isEmpty())
            {
                return List.of(text);
            }
        }

        return containerHover;
    }

    @Override
    public boolean hasHoverText(int mouseX, int mouseY)
    {
        if (super.hasHoverText(mouseX, mouseY))
        {
            return true;
        }

        return this.entry.displayHoverInfo() && this.entry.getHoverText() != null && !this.entry.getHoverText().isEmpty();
    }
}
