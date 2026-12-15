package fi.dy.masa.malilib.config.gui;

import javax.annotation.Nullable;

import fi.dy.masa.malilib.gui.button.IButtonActionHandler;
import fi.dy.masa.malilib.util.input.ScanCodes;
import net.minecraft.client.gui.components.EditBox;
import fi.dy.masa.malilib.config.IConfigResettable;
import fi.dy.masa.malilib.config.IStringRepresentable;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;

public record ConfigOptionListenerResetConfig(IConfigResettable config, @Nullable ConfigResetterBase reset,
                                              ButtonGeneric buttonReset,
                                              @Nullable ButtonPressDirtyListenerSimple dirtyListener) implements IButtonActionHandler
{
	@Override
	public boolean handleAction(ButtonBase button, int mouseButton)
	{
		if (mouseButton != ScanCodes.OFFSET_MOUSE_LEFT) { return false; }

		this.config.resetToDefault();
		this.buttonReset.setEnabled(this.config.isModified());

		if (this.reset != null)
		{
			this.reset.resetConfigOption();
		}

		if (this.dirtyListener != null)
		{
			this.dirtyListener.handleAction(button, mouseButton);
		}

		return true;
	}

	public abstract static class ConfigResetterBase
	{
		public abstract void resetConfigOption();
	}

	public static class ConfigResetterButton extends ConfigResetterBase
	{
		private final ButtonBase button;

		public ConfigResetterButton(ButtonBase button)
		{
			this.button = button;
		}

		@Override
		public void resetConfigOption()
		{
			this.button.updateDisplayString();
		}
	}

	public static class ConfigResetterTextField extends ConfigResetterBase
	{
		private final IStringRepresentable config;
		private final EditBox textField;

		public ConfigResetterTextField(IStringRepresentable config, EditBox textField)
		{
			this.config = config;
			this.textField = textField;
		}

		@Override
		public void resetConfigOption()
		{
			this.textField.setValue(this.config.getStringValue());
		}
	}
}
