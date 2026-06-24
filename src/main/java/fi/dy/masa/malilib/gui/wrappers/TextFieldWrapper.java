package fi.dy.masa.malilib.gui.wrappers;

import java.util.Optional;

import net.minecraft.block.BlockState;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import fi.dy.masa.malilib.gui.GuiTextFieldGeneric;
import fi.dy.masa.malilib.gui.interfaces.ITextFieldListener;
import fi.dy.masa.malilib.util.KeyCodes;
import fi.dy.masa.malilib.util.game.BlockUtils;

public class TextFieldWrapper<T extends GuiTextFieldGeneric>
{
    private final T textField;
    private final ITextFieldListener<T> listener;
    private final TextFieldType type;

    public TextFieldWrapper(T textField, ITextFieldListener<T> listener)
    {
        this(textField, listener, TextFieldType.STRING);
    }

    public TextFieldWrapper(T textField, ITextFieldListener<T> listener, TextFieldType type)
    {
        this.textField = textField;
        this.listener = listener;
        this.type = type;

        if (type.getMaxLength() > 0 && type.getMaxLength() < textField.getMaxLength())
        {
            textField.setMaxLength(type.getMaxLength());
        }
        else if (textField.getMaxLength() > 0 && textField.getMaxLength() < type.getMaxLength())
        {
            this.type.setMaxLength(textField.getMaxLength());
        }
    }

    public T getTextField()
    {
        return this.textField;
    }

    public ITextFieldListener<T> getListener()
    {
        return this.listener;
    }

    public TextFieldType type()
    {
        return this.type;
    }

    public boolean isFocused()
    {
        return this.textField.isFocused();
    }

    public void setFocused(boolean isFocused)
    {
        this.textField.setFocused(isFocused);
    }

    public void onGuiClosed()
    {
        if (this.listener != null)
        {
            this.listener.onGuiClosed(this.textField);
        }
    }

    public void draw(DrawContext drawContext, int mouseX, int mouseY)
    {
        this.textField.render(drawContext, mouseX, mouseY, 0f);
    }

//    private void renderWidgetFix(DrawContext drawContext, int mouseX, int mouseY, float deltaTicks)
//    {
//        if (this.textField.visible)
//        {
////            this.textField.renderWidget(drawContext, mouseX, mouseY, deltaTicks);
//
//            int i = this.textField.getX() + this.textField.getWidth() - this.textField.textureWidth - 2;
//            int j = this.textField.getY() + this.textField.getHeight() / 2 - this.textField.textureHeight / 2;
////        context.goUpLayer();
//            drawContext.drawGuiTexture(RenderPipelines.GUI_TEXTURED, this.textField.texture, i, j, this.textField.textureWidth, this.textField.textureHeight);
////        context.popLayer();
//        }
//    }

    public boolean mouseClicked(int mouseX, int mouseY, int mouseButton)
    {
        if (this.textField.mouseClicked(mouseX, mouseY, mouseButton))
        {
            return true;
        }

        if (this.textField.isMouseOver(mouseX, mouseY) == false)
        {
            this.textField.setFocused(false);
        }

        return false;
    }

    public boolean onKeyTyped(int keyCode, int scanCode, int modifiers)
    {
        String textPre = this.textField.getText();

        if (this.textField.isFocused() && this.textField.keyPressed(keyCode, scanCode, modifiers))
        {
            if (this.getTextField().hasTooltip() && keyCode == KeyCodes.KEY_BACKSPACE ||
                !this.textField.getText().equals(textPre))
            {
                this.validateType();
            }

            if (this.listener != null &&
                (keyCode == KeyCodes.KEY_ENTER || keyCode == KeyCodes.KEY_TAB ||
                 this.textField.getText().equals(textPre) == false))
            {
                this.listener.onTextChange(this.textField);
            }

            return true;
        }

        return false;
    }

    public boolean onCharTyped(char charIn, int modifiers)
    {
        String textPre = this.textField.getText();

        if (this.textField.isFocused() && this.textField.charTyped(charIn, modifiers))
        {
            if (!this.textField.getText().equals(textPre))
            {
                this.validateType();
            }

            if (this.listener != null && this.textField.getText().equals(textPre) == false)
            {
                this.listener.onTextChange(this.textField);
            }

            return true;
        }

        return false;
    }

    public boolean onMouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount)
    {
        if (this.textField.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount))
        {
            return true;
        }

        if (this.textField.isMouseOver(mouseX, mouseY) == false)
        {
            this.textField.setFocused(false);
        }

        return false;
    }

    public boolean onMouseDragged(double mouseX, double mouseY, int mouseButton, double dragXAmount, double dragYAmount)
    {
        if (this.textField.mouseDragged(mouseX, mouseY, mouseButton, dragXAmount, dragYAmount))
        {
            return true;
        }

        if (this.textField.isMouseOver(mouseX, mouseY) == false)
        {
            this.textField.setFocused(false);
        }

        return false;
    }

    public void validateType()
    {
        switch (this.type)
        {
            case DOUBLE ->
            {
                try
                {
                    Double.parseDouble(this.textField.getText());
                    this.textField.clearHoverTooltip();
                }
                catch (Exception e)
                {
                    this.textField.setHoverTooltip("malilib.gui.text_field.invalid_double");
                }
            }
            case FLOAT ->
            {
                try
                {
                    Float.parseFloat(this.textField.getText());
                    this.textField.clearHoverTooltip();
                }
                catch (Exception e)
                {
                    this.textField.setHoverTooltip("malilib.gui.text_field.invalid_float");
                }
            }
            case INTEGER ->
            {
                try
                {
                    Integer.parseInt(this.textField.getText());
                    this.textField.clearHoverTooltip();
                }
                catch (Exception e)
                {
                    this.textField.setHoverTooltip("malilib.gui.text_field.invalid_integer");
                }
            }
            case BLOCK_ID ->
            {
                Identifier id = Identifier.tryParse(this.textField.getText());

                if (id != null && Registries.BLOCK.getEntry(id).isPresent())
                {
                    this.textField.clearHoverTooltip();
                }
                else
                {
                    this.textField.setHoverTooltip("malilib.gui.text_field.invalid_block_id");
                }
            }
            case BLOCK_STATE ->
            {
                Optional<BlockState> opt = BlockUtils.getBlockStateFromString(this.textField.getText());

                if (opt.isPresent())
                {
                    this.textField.clearHoverTooltip();
                }
                else
                {
                    this.textField.setHoverTooltip("malilib.gui.text_field.invalid_block_state");
                }
            }
            case VALID_STRING ->
            {
                final String val = this.textField.getText();

                if (!this.type.getValidStrings().isEmpty() && this.type.getValidStrings().contains(val))
                {
                    this.textField.clearHoverTooltip();
                }
                else
                {
                    this.textField.setHoverTooltip("malilib.gui.text_field.invalid_string", val);
                }
            }
            default ->
            {
                if (this.textField.getText().length() > this.type.getMaxLength())
                {
                    this.textField.setHoverTooltip("malilib.gui.text_field.invalid_length", this.type.getMaxLength());
                }
                else
                {
                    this.textField.clearHoverTooltip();
                }
            }
        }
    }
}
