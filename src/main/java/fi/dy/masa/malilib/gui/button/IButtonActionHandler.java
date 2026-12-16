package fi.dy.masa.malilib.gui.button;

public interface IButtonActionHandler
{
	boolean handleAction(ButtonBase button, int mouseButton);

	default boolean handleScroll(ButtonBase button, double mouseX, double mouseY, double horizontalAmount, double verticalAmount)
	{
		return false;
	}
}
