package fi.dy.masa.malilib.gui.button;

public interface IButtonActionHandler
{
	boolean handleAction(ButtonBase button, int mouseButton);

	/**
	 * 'scrollToClick' handler -- This transfer's a buttons "onMouseScrollImpl()" into the Button Action Handler.
	 * @implSpec using 'setScrollToClick(true)' is then required to be enabled
	 */
	default boolean handleScroll(ButtonBase button, double mouseX, double mouseY, double horizontalAmount, double verticalAmount)
	{
		return false;
	}
}
