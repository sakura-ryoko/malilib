package fi.dy.masa.malilib.gui.wrappers;

import org.jetbrains.annotations.ApiStatus;

import net.minecraft.client.gui.DrawContext;

import fi.dy.masa.malilib.gui.GuiTextFieldMultiLine;
import fi.dy.masa.malilib.gui.interfaces.ITextFieldMultiLineListener;
import fi.dy.masa.malilib.util.KeyCodes;

@ApiStatus.Experimental
public class TextFieldMultiLineWrapper<T extends GuiTextFieldMultiLine>
{
	private final T textField;
	private final ITextFieldMultiLineListener<T> listener;

	public TextFieldMultiLineWrapper(T textField, int lines, ITextFieldMultiLineListener<T> listener)
	{
		this.textField = textField;
		this.listener = listener;
		this.textField.setMaxLines(lines);
	}

	public T textField()
	{
		return this.textField;
	}

	public ITextFieldMultiLineListener<T> listener()
	{
		return this.listener;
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

	// Using the GuiContext here breaks the Hover Text from working
	public void draw(DrawContext ctx, int mouseX, int mouseY)
	{
		this.textField.renderWidget(ctx, mouseX, mouseY, 0f);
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
			if (this.listener != null && !this.textField.getText().equals(textPre))
			{
				this.listener.onTextChange(this.textField);
			}

			return true;
		}

		return false;
	}
}
