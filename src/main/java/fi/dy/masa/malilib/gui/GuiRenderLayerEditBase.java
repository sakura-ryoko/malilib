package fi.dy.masa.malilib.gui;

import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.IButtonActionHandler;
import fi.dy.masa.malilib.gui.interfaces.IGuiIcon;
import fi.dy.masa.malilib.gui.interfaces.ISelectionListener;
import fi.dy.masa.malilib.gui.interfaces.ITextFieldListener;
import fi.dy.masa.malilib.gui.widgets.WidgetCheckBox;
import fi.dy.masa.malilib.gui.wrappers.TextFieldType;
import fi.dy.masa.malilib.util.EntityUtils;
import fi.dy.masa.malilib.util.LayerMode;
import fi.dy.masa.malilib.util.input.InputUtils;
import fi.dy.masa.malilib.util.input.ScanCodes;
import fi.dy.masa.malilib.util.position.LayerRange;
import fi.dy.masa.malilib.util.StringUtils;
import net.minecraft.core.Direction;

public abstract class GuiRenderLayerEditBase extends GuiBase
{
    protected GuiTextFieldGeneric textField1;
    protected GuiTextFieldGeneric textField2;
    protected int nextY;

    protected abstract LayerRange getLayerRange();

    protected IGuiIcon getValueAdjustButtonIcon()
    {
        return MaLiLibIcons.BTN_PLUSMINUS_16;
    }

    protected void createLayerEditControls(int x, int y, LayerRange layerRange)
    {
        x += this.createLayerConfigButton(x, y, ButtonListenerLayerEdit.Type.MODE, layerRange);
        this.createLayerConfigButton(x, y, ButtonListenerLayerEdit.Type.AXIS, layerRange);
        y += 26;

        this.nextY = this.createTextFields(10, y, 60, layerRange);
    }

    protected int createLayerConfigButton(int x, int y, ButtonListenerLayerEdit.Type type, LayerRange layerRange)
    {
        if (type == ButtonListenerLayerEdit.Type.MODE || layerRange.getLayerMode() != LayerMode.ALL)
        {
            ButtonListenerLayerEdit listener = new ButtonListenerLayerEdit(type, layerRange, this);
            ButtonGeneric button = new ButtonGeneric(x, y, -1, 20, type.getDisplayName(layerRange));
            this.addButton(button, listener);

            return button.getWidth() + 2;
        }

        return 0;
    }

    protected int createHotkeyCheckBoxes(int x, int y, LayerRange layerRange)
    {
        return y;
    }

    protected int createTextFields(int x, int y, int width, LayerRange layerRange)
    {
        LayerMode layerMode = layerRange.getLayerMode();

        if (layerMode == LayerMode.ALL)
        {
            return y;
        }

        if (layerMode == LayerMode.LAYER_RANGE)
        {
            String labelMin = StringUtils.translate("malilib.gui.label.render_layers.layer_min") + ":";
            String labelMax = StringUtils.translate("malilib.gui.label.render_layers.layer_max") + ":";
            int w1 = this.getStringWidth(labelMin);
            int w2 = this.getStringWidth(labelMax);

            this.addLabel(x, y     , w1, 20, 0xFFFFFFFF, labelMax);
            this.addLabel(x, y + 23, w2, 20, 0xFFFFFFFF, labelMin);

            x += Math.max(w1, w2) + 10;
        }
        else
        {
            String label = StringUtils.translate("malilib.gui.label.render_layers.layer") + ":";
            int w = this.getStringWidth(label);
            this.addLabel(x, y, w, 20, 0xFFFFFFFF, label);

            x += w + 10;
        }

        IGuiIcon valueAdjustIcon = this.getValueAdjustButtonIcon();

        if (layerMode == LayerMode.LAYER_RANGE)
        {
            this.textField2 = new GuiTextFieldInteger(x, y, width, 20, this.font);
            this.addTextField(this.textField2, new TextFieldListener(layerMode, layerRange, true), TextFieldType.INTEGER);

            this.createHotkeyCheckBoxes(x + width + 24, y, layerRange);

            this.createValueAdjustButton(x + width + 3, y, true, layerRange, valueAdjustIcon);
            y += 23;
        }
        else
        {
            this.textField2 = null;
        }

        this.textField1 = new GuiTextFieldInteger(x, y, width, 20, this.font);
        this.addTextField(this.textField1, new TextFieldListener(layerMode, layerRange, false), TextFieldType.INTEGER);
        this.createValueAdjustButton(x + width + 3, y, false, layerRange, valueAdjustIcon);
        y += 23;

        this.updateTextFieldValues(layerRange);

        this.createLayerConfigButton(x - 1, y, ButtonListenerLayerEdit.Type.SET_HERE, layerRange);

        return y + 22;
    }

    protected void updateTextFieldValues(LayerRange layerRange)
    {
        if (this.textField1 != null)
        {
            this.textField1.setValue(String.valueOf(layerRange.getCurrentLayerValue(false)));
        }

        if (this.textField2 != null)
        {
            this.textField2.setValue(String.valueOf(layerRange.getCurrentLayerValue(true)));
        }
    }

    protected void createValueAdjustButton(int x, int y, boolean isSecondValue, LayerRange layerRange, IGuiIcon icon)
    {
        LayerMode layerMode = layerRange.getLayerMode();
        ButtonListenerChangeValue listener = new ButtonListenerChangeValue(layerMode, layerRange, isSecondValue, this);
        ButtonGeneric button = new ButtonGeneric(x, y + 2, icon);
		button.setScrollToClick(true);
        this.addButton(button, listener);
    }

	protected record ButtonListenerLayerEdit(Type type, LayerRange layerRange, GuiRenderLayerEditBase parent)
			implements IButtonActionHandler
	{
		@Override
		public boolean handleAction(ButtonBase button, int mouseButton)
		{
			if ((mouseButton < ScanCodes.OFFSET_MOUSE_LEFT || mouseButton > ScanCodes.OFFSET_MOUSE_RIGHT)) { return false; }

			if (this.type == Type.MODE)
			{
				// Reset with Middle click
				if (mouseButton == ScanCodes.OFFSET_MOUSE_MIDDLE)
				{
					this.layerRange.setLayerMode(LayerMode.ALL);
				}
				else
				{
					this.layerRange.setLayerMode((LayerMode) this.layerRange.getLayerMode().cycle(mouseButton == ScanCodes.OFFSET_MOUSE_LEFT));
				}
			}
			else if (this.type == Type.AXIS)
			{
				// Reset with Middle click
				if (mouseButton == ScanCodes.OFFSET_MOUSE_MIDDLE)
				{
					this.layerRange.setAxis(Direction.Axis.Y);
					this.parent().textField1.setValue(String.valueOf(this.layerRange.getCurrentLayerValue(false)));
				}
				else
				{
					Direction.Axis axis = this.layerRange.getAxis();
					int next = mouseButton == ScanCodes.OFFSET_MOUSE_LEFT ? ((axis.ordinal() + 1) % 3) : (axis.ordinal() == 0 ? 2 : axis.ordinal() - 1);
					axis = Direction.Axis.values()[next % 3];
					this.layerRange.setAxis(axis);
				}
			}
			else if (this.type == Type.SET_HERE && this.parent.mc.player != null)
			{
				if (mouseButton != ScanCodes.OFFSET_MOUSE_LEFT) { return false; }
				this.layerRange.setToPosition(EntityUtils.getCameraEntity());
			}

			this.parent.initGui();
			return true;
		}

		public enum Type
		{
			MODE        ("malilib.gui.button.render_layers_gui.layers"),
			AXIS        ("malilib.gui.button.render_layers_gui.axis"),
			SET_HERE    ("malilib.gui.button.render_layers_gui.set_here");

			private final String translationKey;

			Type(String translationKey)
			{
				this.translationKey = translationKey;
			}

			public String getDisplayName(LayerRange layerRange)
			{
				if (this == SET_HERE)
				{
					return StringUtils.translate(this.translationKey);
				}
				else
				{
					String valueStr = this == MODE ? layerRange.getLayerMode().getDisplayName() : layerRange.getAxis().name();
					return StringUtils.translate(this.translationKey, valueStr);
				}
			}
		}
	}

	protected record ButtonListenerChangeValue(LayerMode mode, LayerRange layerRange, boolean isSecondLimit, GuiRenderLayerEditBase parent)
			implements IButtonActionHandler
	{
		@Override
		public boolean handleAction(ButtonBase button, int mouseButton)
		{
			if (!(mouseButton == ScanCodes.OFFSET_MOUSE_LEFT || mouseButton == ScanCodes.OFFSET_MOUSE_RIGHT)) { return false; }
			int change = mouseButton == ScanCodes.OFFSET_MOUSE_RIGHT ? -1 : 1;

			if (InputUtils.isShiftDown())
			{
				change *= 16;
			}

			if (InputUtils.isCtrlDown())
			{
				change *= 64;
			}

			if (this.mode == LayerMode.LAYER_RANGE)
			{
				if (this.isSecondLimit)
				{
					this.layerRange.setLayerRangeMax(this.layerRange.getLayerRangeMax() + change);
				}
				else
				{
					this.layerRange.setLayerRangeMin(this.layerRange.getLayerRangeMin() + change);
				}
			}
			else
			{
				this.layerRange.moveLayer(change);
			}

			this.parent.updateTextFieldValues(this.layerRange);
			return true;
		}

		@Override
		public boolean handleScroll(ButtonBase button, double mouseX, double mouseY, double horizontalAmount, double verticalAmount)
		{
			int mouseButton = verticalAmount < 0 ? ScanCodes.OFFSET_MOUSE_RIGHT : ScanCodes.OFFSET_MOUSE_LEFT;
			return this.handleAction(button, mouseButton);
		}
	}

	protected record TextFieldListener(LayerMode mode, LayerRange layerRange, boolean isSecondLimit)
			implements ITextFieldListener<GuiTextFieldGeneric>
	{
		@Override
		public boolean onTextChange(GuiTextFieldGeneric textField)
		{
			int value = 0;

			try
			{
				value = Integer.parseInt(textField.getValue());
			}
			catch (NumberFormatException e)
			{
				return false;
			}

			switch (this.mode)
			{
				case ALL_ABOVE:
					this.layerRange.setLayerAbove(value);
					break;

				case ALL_BELOW:
					this.layerRange.setLayerBelow(value);
					break;

				case SINGLE_LAYER:
					this.layerRange.setLayerSingle(value);
					break;

				case LAYER_RANGE:
					if (this.isSecondLimit)
					{
						this.layerRange.setLayerRangeMax(value);
					}
					else
					{
						this.layerRange.setLayerRangeMin(value);
					}
					break;

				default:
			}

			return true;
		}
	}

	public record RangeHotkeyListener(LayerRange layerRange, boolean isMax)
			implements ISelectionListener<WidgetCheckBox>
	{
		@Override
		public void onSelectionChange(WidgetCheckBox entry)
		{
			if (this.isMax)
			{
				this.layerRange.toggleHotkeyMoveRangeMax();
			}
			else
			{
				this.layerRange.toggleHotkeyMoveRangeMin();
			}
		}
	}
}
