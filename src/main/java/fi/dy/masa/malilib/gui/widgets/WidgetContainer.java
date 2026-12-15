package fi.dy.masa.malilib.gui.widgets;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;

import fi.dy.masa.malilib.gui.button.IButtonActionHandler;
import fi.dy.masa.malilib.interfaces.IHoverable;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.render.GuiContext;

public abstract class WidgetContainer extends WidgetBase implements IHoverable
{
    protected final List<WidgetBase> subWidgets = new ArrayList<>();
    @Nullable protected WidgetBase hoveredSubWidget = null;

    public WidgetContainer(int x, int y, int width, int height)
    {
        super(x, y, width, height);
    }

    protected <T extends WidgetBase> T addWidget(T widget)
    {
        this.subWidgets.add(widget);
        return widget;
    }

    protected <T extends ButtonBase> T addButton(T button, @Nullable IButtonActionHandler listener)
    {
        button.setActionListener(listener);
        return this.addWidget(button);
    }

    @Nullable
    @SuppressWarnings("unchecked")
    protected <T extends WidgetLabel> T addLabel(int x, int y, int width, int height, int textColor, String... lines)
    {
        if (lines != null && lines.length >= 1)
        {
            if (width == -1)
            {
                for (String line : lines)
                {
                    width = Math.max(width, this.getStringWidth(line));
                }
            }

            return (T) this.addWidget(new WidgetLabel(x, y, width, height, textColor, lines));
        }

        return null;
    }

    @Override
    public boolean onMouseClicked(MouseButtonEvent click, boolean doubleClick)
    {
        boolean handled = false;

        if (this.isMouseOver((int) click.x(), (int) click.y()))
        {
            if (this.subWidgets.isEmpty() == false)
            {
                for (WidgetBase widget : this.subWidgets)
                {
                    if (widget.isMouseOver((int) click.x(), (int) click.y()) && widget.onMouseClicked(click, doubleClick))
                    {
                        // Don't call super if the button press got handled
                        handled = true;
                    }
                }
            }

            if (handled == false)
            {
                handled = this.onMouseClickedImpl(click, doubleClick);
            }
        }

        return handled;
    }

    @Override
    public void onMouseReleased(MouseButtonEvent click)
    {
        if (this.subWidgets.isEmpty() == false)
        {
            for (WidgetBase widget : this.subWidgets)
            {
                widget.onMouseReleased(click);
            }
        }

        this.onMouseReleasedImpl(click);
    }

    @Override
    public boolean onMouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount)
    {
        if (this.isMouseOver((int) mouseX, (int) mouseY))
        {
            if (this.subWidgets.isEmpty() == false)
            {
                for (WidgetBase widget : this.subWidgets)
                {
                    if (widget.onMouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount))
                    {
                        return true;
                    }
                }
            }

            return this.onMouseScrolledImpl(mouseX, mouseY, horizontalAmount, verticalAmount);
        }

        return false;
    }

    @Override
    public boolean onMouseDragged(MouseButtonEvent click, double dragXAmount, double dragYAmount)
    {
        if (this.subWidgets.isEmpty() == false)
        {
            for (WidgetBase widget : this.subWidgets)
            {
                if (widget.onMouseDragged(click, dragXAmount, dragYAmount))
                {
                    return true;
                }
            }
        }

        return this.onMouseDraggedImpl(click, dragXAmount, dragYAmount);
    }

    @Override
    public boolean onKeyTyped(KeyEvent input)
    {
        boolean handled = false;

        if (this.subWidgets.isEmpty() == false)
        {
            for (WidgetBase widget : this.subWidgets)
            {
                if (widget.onKeyTyped(input))
                {
                    // Don't call super if the key press got handled
                    handled = true;
                }
            }
        }

        if (handled == false)
        {
            handled = this.onKeyTypedImpl(input);
        }

        return handled;
    }

    @Override
    public boolean onCharTyped(CharacterEvent input)
    {
        boolean handled = false;

        if (this.subWidgets.isEmpty() == false)
        {
            for (WidgetBase widget : this.subWidgets)
            {
                if (widget.onCharTyped(input))
                {
                    // Don't call super if the key press got handled
                    handled = true;
                }
            }
        }

        if (handled == false)
        {
            handled = this.onCharTypedImpl(input);
        }

        return handled;
    }

    @Override
    public void render(GuiContext ctx, boolean selected)
    {
        super.render(ctx, selected);
        this.drawSubWidgets(ctx);
    }

    @Override
    public void postRenderHovered(GuiContext ctx, boolean selected)
    {
        super.postRenderHovered(ctx, selected);
        this.drawHoveredSubWidget(ctx);
    }

    protected void drawSubWidgets(GuiContext ctx)
    {
        this.hoveredSubWidget = null;

        if (this.subWidgets.isEmpty() == false)
        {
            for (WidgetBase widget : this.subWidgets)
            {
                widget.render(ctx, false);

                if (widget.isMouseOver(ctx.mouseX(), ctx.mouseY()))
                {
                    this.hoveredSubWidget = widget;
                }
            }
        }
    }

    protected void drawHoveredSubWidget(GuiContext ctx)
    {
        if (this.hoveredSubWidget != null)
        {
            this.hoveredSubWidget.postRenderHovered(ctx, false);
        }
    }

    @Override
    public List<String> getHoverStrings(int mouseX, int mouseY)
    {
        for (var widget : this.subWidgets)
        {
            if (widget instanceof IHoverable hoverable)
            {
                if (hoverable.hasHoverText(mouseX, mouseY) && widget.isMouseOver(mouseX, mouseY))
                {
                    return hoverable.getHoverStrings(mouseX, mouseY);
                }
            }
        }
        return List.of();
    }

    @Override
    public boolean hasHoverText(int mouseX, int mouseY)
    {
        for (var widget : this.subWidgets)
        {
            if (widget instanceof IHoverable hoverable)
            {
                if (hoverable.hasHoverText(mouseX, mouseY) && widget.isMouseOver(mouseX, mouseY))
                {
                    return true;
                }
            }
        }

        return false;
    }
}
