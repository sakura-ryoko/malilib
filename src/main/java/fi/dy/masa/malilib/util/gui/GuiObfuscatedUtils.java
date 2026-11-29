package fi.dy.masa.malilib.util.gui;

import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiTextFieldGeneric;
import fi.dy.masa.malilib.gui.MaLiLibIcons;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.interfaces.ITextFieldListener;
import fi.dy.masa.malilib.gui.wrappers.TextFieldType;
import fi.dy.masa.malilib.interfaces.ICoordinateValueModifier;
import fi.dy.masa.malilib.util.GuiUtils;
import fi.dy.masa.malilib.util.StringUtils;
import fi.dy.masa.malilib.util.position.PositionUtils;
import fi.dy.masa.malilib.util.position.Vec3d;

public class GuiObfuscatedUtils
{
	public static final String OBFUSCATED_VALUE = "???";

	public static void createObfuscatedInputsVertical(int x, int y, int textFieldWidth,
	                                                  ICoordinateValueModifier modifier, boolean addButton, GuiBase gui)
	{
		createObfuscatedPosInput(x,    y     , textFieldWidth, PositionUtils.CoordinateType.X, modifier, addButton, gui);
		createObfuscatedPosInput(x, y + 17, textFieldWidth, PositionUtils.CoordinateType.Y, modifier, addButton, gui);
		createObfuscatedPosInput(x, y + 34, textFieldWidth, PositionUtils.CoordinateType.Z, modifier, addButton, gui);
	}

	private static void createObfuscatedPosInput(int x, int y, int textFieldWidth, PositionUtils.CoordinateType type,
	                                             ICoordinateValueModifier modifier, boolean addButton, GuiBase gui)
	{
		x = addLabel(x, y, type, gui);

		GuiTextFieldGeneric textField = new GuiTextFieldGeneric(x, y + 1, textFieldWidth, 14, Minecraft.getInstance().font);
		textField.setValue(OBFUSCATED_VALUE);

		addObfuscatedTextFieldAndButton(x + textFieldWidth + 4, y, type, modifier, textField, addButton, gui, TextFieldType.STRING.setMaxLength(3));
	}

	private static void addObfuscatedTextFieldAndButton(int x, int y, PositionUtils.CoordinateType type, ICoordinateValueModifier modifier,
	                                                   GuiTextFieldGeneric textField, boolean addButton,
	                                                   GuiBase gui, TextFieldType fieldType)
	{
		gui.addTextField(textField, new TextListener(type, modifier), fieldType);

		if (addButton)
		{
			String hover = StringUtils.translate("malilib.gui.button.hover.plus_minus_tip");
			ButtonGeneric button = new ButtonGeneric(x, y, MaLiLibIcons.BTN_PLUSMINUS_16, hover);
			gui.addButton(button, new GuiUtils.ButtonListenerCoordinateInput(type, modifier));
		}
	}

	private static int addLabel(int x, int y, PositionUtils.CoordinateType type, GuiBase gui)
	{
		String label = type.name() + ":";
		int labelWidth = 0;

		for (PositionUtils.CoordinateType t : PositionUtils.CoordinateType.values())
		{
			labelWidth = Math.max(labelWidth, StringUtils.getStringWidth(t.name() + ":") + 4);
		}

		gui.addLabel(x, y, labelWidth, 20, 0xFFFFFFFF, label);
		x += labelWidth;

		return x;
	}

	public static class BlockPosModifier<GUI extends GuiBase> implements ICoordinateValueModifier
	{
		private final Supplier<BlockPos> supplier;
		private final Consumer<BlockPos> consumer;
		private final GUI gui;

		public BlockPosModifier(Supplier<BlockPos> supplier, Consumer<BlockPos> consumer, GUI gui)
		{
			this.supplier = supplier;
			this.consumer = consumer;
			this.gui = gui;
		}

		public GUI gui()
		{
			return this.gui;
		}

		@Override
		public boolean modifyValue(PositionUtils.CoordinateType type, int amount)
		{
			this.consumer.accept(PositionUtils.modifyValue(type, this.supplier.get(), amount));
			this.gui.initGui();
			return true;
		}

		@Override
		public boolean setValueFromString(PositionUtils.CoordinateType type, String newValue)
		{
			return false;
		}
	}

	public static class Vec3dModifier<GUI extends GuiBase> implements ICoordinateValueModifier
	{
		private final Supplier<Vec3d> supplier;
		private final Consumer<Vec3d> consumer;
		private final GUI gui;

		public Vec3dModifier(Supplier<Vec3d> supplier, Consumer<Vec3d> consumer, GUI gui)
		{
			this.supplier = supplier;
			this.consumer = consumer;
			this.gui = gui;
		}

		public GUI gui()
		{
			return this.gui;
		}

		@Override
		public boolean modifyValue(PositionUtils.CoordinateType type, int amount)
		{
			this.consumer.accept(PositionUtils.modifyValue(type, this.supplier.get(), amount));
			this.gui.initGui();
			return true;
		}

		@Override
		public boolean setValueFromString(PositionUtils.CoordinateType type, String newValue)
		{
			return false;
		}
	}

	public static class TextListener implements ITextFieldListener<GuiTextFieldGeneric>
	{
		protected final ICoordinateValueModifier modifier;
		protected final PositionUtils.CoordinateType type;

		public TextListener(PositionUtils.CoordinateType type, ICoordinateValueModifier modifier)
		{
			this.modifier = modifier;
			this.type = type;
		}

		@Override
		public boolean onTextChange(GuiTextFieldGeneric textField)
		{
			textField.setValue(OBFUSCATED_VALUE);
			return false;
		}
	}
}
