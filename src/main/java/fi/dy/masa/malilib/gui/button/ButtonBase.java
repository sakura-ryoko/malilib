package fi.dy.masa.malilib.gui.button;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.annotation.Nullable;
import com.google.common.collect.ImmutableList;
import fi.dy.masa.malilib.util.input.KeyCodes;
import fi.dy.masa.malilib.util.input.ScanCodes;
import net.minecraft.client.input.MouseButtonInfo;
import org.jetbrains.annotations.NotNull;

import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.resources.Identifier;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.widgets.WidgetBase;
import fi.dy.masa.malilib.interfaces.IHoverable;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.util.StringUtils;
import fi.dy.masa.malilib.util.input.InputUtils;

public abstract class ButtonBase extends WidgetBase implements IHoverable
{
    protected static final Identifier BUTTON_TEXTURE = Identifier.withDefaultNamespace("widget/button");
    protected static final Identifier BUTTON_DISABLE_TEXTURE = Identifier.withDefaultNamespace("widget/button_disabled");
    protected static final Identifier BUTTON_HOVER_TEXTURE = Identifier.withDefaultNamespace("widget/button_highlighted");

    protected final List<String> hoverStrings = new ArrayList<>();
    protected final ImmutableList<@NotNull String> hoverHelp;
    protected String displayString;
    protected boolean enabled = true;
    protected boolean visible = true;
    protected boolean hovered;
    protected boolean hoverInfoRequiresShift;
    protected boolean scrollToClick;
    @Nullable protected IButtonActionHandler actionListener;

    public ButtonBase(int x, int y, int width, int height)
    {
        this(x, y, width, height, "");
    }

    public ButtonBase(int x, int y, int width, int height, String text)
    {
        this(x, y, width, height, text, null);
    }

    public ButtonBase(int x, int y, int width, int height, String text, @Nullable IButtonActionHandler actionListener)
    {
        super(x, y, width, height);

        if (width < 0)
        {
            this.width = this.getStringWidth(text) + 10;
        }

        this.displayString = text;
        this.hoverHelp = ImmutableList.of(StringUtils.translate("malilib.gui.button.hover.hold_shift_for_info"));
        this.setActionListener(actionListener);
    }

    public ButtonBase setActionListener(@Nullable IButtonActionHandler actionListener)
    {
        this.actionListener = actionListener;
        return this;
    }

    public void setEnabled(boolean enabled)
    {
        this.enabled = enabled;
    }

    public void setDisplayString(String text)
    {
        this.displayString = text;
    }

    public void setScrollToClick(boolean enabled)
    {
        this.scrollToClick = enabled;
    }

    public boolean isMouseOver()
    {
        return this.hovered;
    }

    @Override
    protected boolean onMouseClickedImpl(MouseButtonEvent click, boolean doubleClick)
    {
        if (this.actionListener != null)
        {
            boolean handled = this.actionListener.handleAction(this, click.input());

            if (handled)
            {
                GuiBase.playMouseClick();
                return true;
            }

            return false;
        }
        else
        {
            GuiBase.playMouseClick();
            return true;
        }
    }

    @Override
    public boolean onMouseScrolledImpl(double mouseX, double mouseY, double horizontalAmount, double verticalAmount)
    {
//        int mouseButton = verticalAmount < 0 ? ScanCodes.OFFSET_MOUSE_RIGHT : ScanCodes.OFFSET_MOUSE_LEFT;
//        return this.onMouseClickedImpl(new MouseButtonEvent(mouseX, mouseY, new MouseButtonInfo(mouseButton, KeyCodes.KMOD_NONE)), false);

        if (this.actionListener != null)
        {
            if (this.scrollToClick)
            {
                int mouseButton = verticalAmount < 0 ? ScanCodes.OFFSET_MOUSE_RIGHT : ScanCodes.OFFSET_MOUSE_LEFT;
                return this.onMouseClickedImpl(new MouseButtonEvent(mouseX, mouseY, new MouseButtonInfo(mouseButton, KeyCodes.KMOD_NONE)), false);
            }

            boolean handled = this.actionListener.handleScroll(this, mouseX, mouseY, horizontalAmount, verticalAmount);

            if (handled)
            {
                GuiBase.playMouseClick();
                return true;
            }

            return false;
        }

        return super.onMouseScrolledImpl(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean isMouseOver(int mouseX, int mouseY)
    {
        return this.enabled && this.visible && super.isMouseOver(mouseX, mouseY);
    }

    public void updateDisplayString()
    {
    }

    public void setHoverInfoRequiresShift(boolean requireShift)
    {
        this.hoverInfoRequiresShift = requireShift;
    }

    public void setHoverStrings(String... hoverStrings)
    {
        this.setHoverStrings(Arrays.asList(hoverStrings));
    }

    public void setHoverStrings(List<String> hoverStrings)
    {
        this.hoverStrings.clear();

        for (String str : hoverStrings)
        {
            str = StringUtils.translate(str);

            String[] parts = str.split("\\\\n");

            for (String part : parts)
            {
                this.hoverStrings.add(StringUtils.translate(part));
            }
        }
    }

    @Deprecated
    public List<String> getHoverStrings()
    {
        return getHoverStrings(0, 0);
    }

    @Override
    public List<String> getHoverStrings(int mouseX, int mouseY)
    {
        if (this.hoverInfoRequiresShift && InputUtils.isShiftDown() == false)
        {
            return this.hoverHelp;
        }

        return this.hoverStrings;
    }

    @Override
    public boolean hasHoverText(int mouseX, int mouseY) {
        return this.hoverStrings.isEmpty() == false;
    }

    public void clearHoverStrings()
    {
        this.hoverStrings.clear();
    }

    protected int getTextureOffset(boolean isMouseOver)
    {
        return (this.enabled == false) ? 0 : (isMouseOver ? 2 : 1);
    }

    protected Identifier getTexture(boolean isMouseOver)
    {
        return (this.enabled == false) ? BUTTON_DISABLE_TEXTURE : (isMouseOver ? BUTTON_HOVER_TEXTURE : BUTTON_TEXTURE);
    }

    @Override
    public void postRenderHovered(GuiContext ctx, boolean selected)
    {
        super.postRenderHovered(ctx, selected);

        if (this.hasHoverText(ctx.mouseX(), ctx.mouseY()) && this.isMouseOver(ctx.mouseX(), ctx.mouseY()))
        {
            ctx.drawHoverText(ctx.mouseX(), ctx.mouseY(), this.getHoverStrings(ctx.mouseX(), ctx.mouseY()));
        }
    }
}
