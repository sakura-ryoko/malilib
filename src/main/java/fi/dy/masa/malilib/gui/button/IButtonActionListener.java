package fi.dy.masa.malilib.gui.button;

/**
 * Please migrate to {@link IButtonActionHandler} instead;
 * @implSpec return true if the action was handled; false if not
 */
@Deprecated
public interface IButtonActionListener extends IButtonActionHandler
{
    void actionPerformedWithButton(ButtonBase button, int mouseButton);

    @Override
    default boolean handleAction(ButtonBase button, int mouseButton)
    {
        this.actionPerformedWithButton(button, mouseButton);
        return true;
    }
}
