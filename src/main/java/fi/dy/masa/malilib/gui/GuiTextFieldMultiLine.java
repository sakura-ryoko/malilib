package fi.dy.masa.malilib.gui;

import org.jetbrains.annotations.ApiStatus;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.EditBoxWidget;
import net.minecraft.client.gui.widget.ScrollableWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

import fi.dy.masa.malilib.mixin.gui.IMixinClickableWidget;
import fi.dy.masa.malilib.util.StringUtils;
import fi.dy.masa.malilib.util.data.Color4f;

@ApiStatus.Experimental
public class GuiTextFieldMultiLine extends EditBoxWidget
{
    protected int x;
    protected int y;
    protected int width;
    protected int height;
    protected boolean hasScrollbar;

    private GuiTextFieldMultiLine(int x, int y, int width, int height, String defaultText,
                                  Color4f textColor, Color4f cursorColor,
                                  boolean shadow, boolean background, boolean decorations, boolean scrollbar,
                                  TextRenderer textRenderer)
    {
        super(textRenderer, x, y, width, height,
              ScreenTexts.EMPTY, Text.literal(defaultText),
              textColor.getIntValue(), shadow,
              cursorColor.getIntValue(), background, decorations);

        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.hasScrollbar = scrollbar;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int mouseButton)
    {
        boolean ret = super.mouseClicked(mouseX, mouseY, mouseButton);

        if (this.isMouseOver(mouseX, mouseY))
        {
            if (mouseButton == 1)
            {
                this.setText("");
            }

            this.setFocused(true);
            return true;
        }
        else
        {
            this.setFocused(false);
        }

        return ret;
    }

    @Override
    public int getX()
    {
        return this.x;
    }

    @Override
    public int getY()
    {
        return this.y;
    }

    @Override
    public void setX(int x)
    {
        this.x = x;
    }

    @Override
    public void setY(int y)
    {
        this.y = y;
    }

    public boolean isMouseOver(int mouseX, int mouseY)
    {
        return mouseX >= this.x && mouseX < this.x + (this.hasScrollbar() ? this.width + ScrollableWidget.SCROLLBAR_WIDTH : this.width) &&
               mouseY >= this.y && mouseY < this.y + this.height;
    }

    public boolean hasScrollbar()
    {
        return this.hasScrollbar;
    }

//    @Override
//    public void renderWidget(@NotNull GuiGraphics context, int mouseX, int mouseY, float delta)
//    {
//            super.renderWidget(context, mouseX, mouseY, delta);
//    }

	/**
	 * Render a hover tooltip for this Text Field
	 * @param translationKey ()
	 * @param args ()
	 */
	public void setHoverTooltip(String translationKey, Object... args)
	{
		if (translationKey != null && !translationKey.isEmpty())
		{
			if (StringUtils.hasTranslation(translationKey))
			{
				this.setTooltip(Tooltip.of(StringUtils.translateAsText(translationKey, args)));
			}
			else
			{
				if (args != null && args.length > 0)
				{
					this.setTooltip(Tooltip.of(Text.of(String.format(translationKey, args))));
				}
				else
				{
					this.setTooltip(Tooltip.of(Text.of(translationKey)));
				}
			}
		}
	}

    public boolean hasTooltip()
    {
        return ((IMixinClickableWidget) this).malilib_getTooltipHolder().getTooltip() != null;
    }

	/**
	 * Clear the Hover tooltip
	 */
	public void clearHoverTooltip()
	{
		this.setTooltip(null);
	}

	/**
     * For Compat/Crash prevention reasons
     * @param text ()
     */
    public void setValueWrapper(String text)
    {
        this.setText(text);
    }

    /**
     * For Compat/Crash prevention reasons
     * @return ()
     */
    public String getValueWrapper()
    {
        return this.getText();
    }

    /**
     * For Compat/Crash prevention reasons
     * @param focus ()
     */
    public void setFocusedWrapper(boolean focus)
    {
        this.setFocused(focus);
    }

    /**
     * For Compat/Crash prevention reasons
     * @return ()
     */
    public boolean isFocusedWrapper()
    {
        return this.isFocused();
    }

    /**
     * For Compat/Crash prevention reasons
     * @return ()
     */
    public int getXWrapper()
    {
        return this.getX();
    }

    /**
     * For Compat/Crash prevention reasons
     * @return ()
     */
    public int getYWrapper()
    {
        return this.getY();
    }

    /**
     * For Compat/Crash prevention reasons
     * @param x ()
     */
    public void setXWrapper(int x)
    {
        this.setX(x);
    }

    /**
     * For Compat/Crash prevention reasons
     * @param y ()
     */
    public void setYWrapper(int y)
    {
        this.setY(y);
    }

    /**
     * For Compat/Crash prevention reasons
     * @return ()
     */
    public int getWidthWrapper()
    {
        return this.getWidth();
    }

    /**
     * For Compat/Crash prevention reasons
     * @param context ()
     * @param mouseX ()
     * @param mouseY ()
     * @param delta ()
     */
    public void renderWrapper(DrawContext context, int mouseX, int mouseY, float delta)
    {
        this.renderWidget(context, mouseX, mouseY, delta);
    }

    /**
     * For Compat/Crash prevention reasons
     */
    public boolean keyPressedWrapper(int keyCode, int scanCode, int modifiers)
    {
        return this.keyPressed(keyCode, scanCode, modifiers);
    }

    /**
     * For Compat/Crash prevention reasons
     */
    public boolean charTypedWrapper(char charIn, int modifiers)
    {
        return this.charTyped(charIn, modifiers);
    }

    /**
     * For Compat/Crash prevention reasons
     */
    public boolean mouseClickedWrapper(double mouseX, double mouseY, int mouseButton)
    {
        return this.mouseClicked(mouseX, mouseY, mouseButton);
    }

    public static class Builder
    {
        private int x;
        private int y;
        private int width;
        private int height;
        private Color4f textColor = Color4f.WHITE;
        private Color4f cursorColor = this.textColor;
        private boolean shadow = true;
        private boolean background = true;
        private boolean decorations = true;
        private boolean scrollbar = false;

        public Builder setX(int x)
        {
            this.x = x;
            return this;
        }

        public Builder setY(int y)
        {
            this.y = y;
            return this;
        }

        public Builder setWidth(int width)
        {
            this.width = width;
            return this;
        }

        public Builder setHeight(int height)
        {
            this.height = height;
            return this;
        }

        public Builder setTextColor(Color4f color)
        {
            this.textColor = color;
            return this;
        }

        public Builder setCursorColor(Color4f color)
        {
            this.cursorColor = color;
            return this;
        }

        public Builder setShadow(boolean shadow)
        {
            this.shadow = shadow;
            return this;
        }

        public Builder setBackground(boolean background)
        {
            this.background = background;
            return this;
        }

        public Builder setDecorations(boolean decorations)
        {
            this.decorations = decorations;
            return this;
        }

        public Builder setScrollbar(boolean toggle)
        {
            this.scrollbar = toggle;
            return this;
        }

        public GuiTextFieldMultiLine build(TextRenderer textRenderer, String defaultText)
        {
            if (this.scrollbar)
            {
                this.width = this.width - ScrollableWidget.SCROLLBAR_WIDTH;
            }
            return new GuiTextFieldMultiLine(this.x, this.y, this.width, this.height, defaultText,
                                             this.textColor, this.cursorColor,
                                             this.shadow, this.background, this.decorations, this.scrollbar,
                                             textRenderer);
        }
    }
}
