package fi.dy.masa.malilib.gui;

import javax.annotation.Nullable;
import org.jetbrains.annotations.NotNull;

import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

import fi.dy.masa.malilib.gui.interfaces.ISelectionListener;
import fi.dy.masa.malilib.gui.widgets.WidgetListBase;
import fi.dy.masa.malilib.gui.widgets.WidgetListEntryBase;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.util.input.ScanCodes;
import net.minecraft.client.input.PreeditEvent;
import org.jspecify.annotations.NonNull;

public abstract class GuiListBase<TYPE, WIDGET extends WidgetListEntryBase<TYPE>, WIDGETLIST extends WidgetListBase<TYPE, WIDGET>> extends GuiBase
{
    private int listX;
    private int listY;
    private WIDGETLIST widget;

    protected GuiListBase(int listX, int listY)
    {
        this.setListPosition(listX, listY);
    }

    protected void setListPosition(int listX, int listY)
    {
        this.listX = listX;
        this.listY = listY;
    }

    protected int getListX()
    {
        return this.listX;
    }

    protected int getListY()
    {
        return this.listY;
    }

    protected abstract WIDGETLIST createListWidget(int listX, int listY);

    protected abstract int getBrowserWidth();

    protected abstract int getBrowserHeight();

    @Nullable
    protected ISelectionListener<TYPE> getSelectionListener()
    {
        return null;
    }

    @Nullable
    protected WIDGETLIST getListWidget()
    {
        if (this.widget == null)
        {
            this.reCreateListWidget();
        }

        return this.widget;
    }

    protected void reCreateListWidget()
    {
        // TODO?: test this more? but should be fine
        var oldList = this.widget;
        this.widget = this.createListWidget(this.listX, this.listY);
        if (oldList != null && this.widget != null)
        {
            this.widget.getScrollbar().setValue(oldList.getScrollbar().getValue());
        }
    }

    @Override
    public void initGui()
    {
        super.initGui();

        if (this.getListWidget() != null)
        {
            this.getListWidget().setSize(this.getBrowserWidth(), this.getBrowserHeight());
            this.getListWidget().initGui();
        }

        this.startTextInput();
    }

    /**
     * Turn on text input so the search bar can receive text events from SDL3.
     */
    protected void startTextInput()
    {
        if (this.mc.gui.screen() == this && this.getListWidget() != null && this.getListWidget().getSearchBarWidget() != null)
        {
            this.mc.textInputManager().startTextInput(this);
        }
    }

    @Override
    public void removed()
    {
        super.removed();

        if (this.getListWidget() != null)
        {
            this.getListWidget().removed();
        }
    }

    @Override
    public boolean mouseClicked(@NotNull MouseButtonEvent click, boolean doubleClick)
    {
        boolean handled = super.mouseClicked(click, doubleClick);
        // re-enable text input for the screen if a text field lost focus by clicking
        // needs to run after setFocused(false) in super.mouseClicked()
        this.startTextInput();
        return handled;
    }

    @Override
    public boolean keyPressed(@NotNull KeyEvent input)
    {
        boolean handled = super.keyPressed(input);
        // re-enable text input for the screen if a text field lost focus by ESC
        // needs to run after setFocused(false) in super.keyPressed()
        this.startTextInput();
        return handled;
    }

    @Override
    public boolean onMouseClicked(MouseButtonEvent click, boolean doubleClick)
    {
        if (super.onMouseClicked(click, doubleClick))
        {
            return true;
        }

        return this.getListWidget() != null && this.getListWidget().onMouseClicked(click, doubleClick);
    }

    @Override
    public boolean onMouseReleased(MouseButtonEvent click)
    {
        if (super.onMouseReleased(click))
        {
            return true;
        }

        return this.getListWidget() != null && this.getListWidget().onMouseReleased(click);
    }

    @Override
    public boolean onMouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount)
    {
        if (super.onMouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount))
        {
            return true;
        }

        return this.getListWidget() != null && this.getListWidget().onMouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean onMouseDragged(@NonNull MouseButtonEvent click, double dragXAmount, double dragYAmount)
    {
        if (super.onMouseDragged(click, dragXAmount, dragYAmount))
        {
            return true;
        }

        return this.getListWidget() != null && this.getListWidget().onMouseDragged(click, dragXAmount, dragYAmount);
    }

    @Override
    public boolean onKeyTyped(KeyEvent input)
    {
        // Try to handle everything except ESC in the parent first
        if (input.key() != ScanCodes.SCAN_ESCAPE && super.onKeyTyped(input))
        {
            return true;
        }

        if (this.getListWidget() != null && this.getListWidget().onKeyTyped(input))
        {
            return true;
        }

        // If the list widget or its sub widgets didn't consume the ESC, then send that to the parent (to close the GUI)
	    return input.key() == ScanCodes.SCAN_ESCAPE && super.onKeyTyped(input);
    }

    @Override
    public boolean onCharTyped(CharacterEvent input)
    {
        // Try to handle everything except ESC in the parent first
        if (super.onCharTyped(input))
        {
            return true;
        }

        if (this.getListWidget() != null && this.getListWidget().onCharTyped(input))
        {
            return true;
        }

        return super.onCharTyped(input);
    }

    @Override
    public boolean preeditUpdated(PreeditEvent event)
    {
        if (super.preeditUpdated(event))
        {
            return true;
        }

        return this.getListWidget() != null && this.getListWidget().preeditUpdated(event);
    }

    @Override
    public void resize(int width, int height)
    {
        super.resize(width, height);

        if (this.getListWidget() != null)
        {
            this.getListWidget().resize(width, height);
        }
    }

    @Override
    public void drawContents(GuiContext ctx, int mouseX, int mouseY, float partialTicks)
    {
        if (this.getListWidget() != null)
        {
            this.getListWidget().drawContents(ctx, mouseX, mouseY, partialTicks);
        }
    }

    @Override
    protected void drawHoveredWidget(GuiContext ctx, int mouseX, int mouseY)
    {
        super.drawHoveredWidget(ctx, mouseX, mouseY);

        if (this.getListWidget() != null && this.shouldRenderHoverStuff())
        {
            this.getListWidget().drawHoveredWidget(ctx, mouseX, mouseY);
            this.getListWidget().drawHoverTexts(ctx, mouseX, mouseY, 0f);
        }
    }
}
