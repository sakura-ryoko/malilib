package fi.dy.masa.malilib.gui.button;

/**
 * Please migrate to {@link IButtonActionHandler} instead;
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
