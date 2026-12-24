package fi.dy.masa.malilib.test.gui;

import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraft.core.BlockPos;

import net.minecraft.world.phys.Vec3;
import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.gui.GuiRenderLayerEditBase;
import fi.dy.masa.malilib.interfaces.ICoordinateValueModifier;
import fi.dy.masa.malilib.interfaces.IRangeChangeListener;
import fi.dy.masa.malilib.util.GuiUtils;
import fi.dy.masa.malilib.util.LayerRange;
import fi.dy.masa.malilib.util.StringUtils;
import fi.dy.masa.malilib.util.gui.GuiObfuscatedUtils;
import fi.dy.masa.malilib.util.position.PositionUtils;
import fi.dy.masa.malilib.util.position.Vec3d;

public class GuiTestPosEditor extends GuiRenderLayerEditBase
{
	private final TestVec3dSupplier vec3dSupplier;
	private final TestBlockPosSupplier blockPosSupplier;
	private final LayerRange layerRange;

	public GuiTestPosEditor()
	{
		this.title = StringUtils.translate("malilib.gui.title.test_pos_editor");
		this.vec3dSupplier = new TestVec3dSupplier();
		this.blockPosSupplier = new TestBlockPosSupplier();
		this.layerRange = new LayerRange(new LayerRangeEditor(this));
	}

	@Override
	public void initGui()
	{
		super.initGui();

		int x = 10;
		int y = 10;

		this.createPosEditorElements(x, y);
	}

	private void createPosEditorElements(int x, int y)
	{
		int startX = x;
		int contentY = y;
		int xOffset = 12;

		y += 22;
		this.addLabel(x + xOffset, y, -1, 20, -1, StringUtils.translate("malilib.gui.label.test_pos_editor.vec3d_inputs"));
		contentY += 44;
		GuiUtils.createVec3dInputsVertical(x, contentY, 120, this.vec3dSupplier.get(), new TestVec3dEditor(this.vec3dSupplier::get, this.vec3dSupplier::set, this), true, this);
		x += 180;
		this.addLabel(x + xOffset, y, -1, 20, -1, StringUtils.translate("malilib.gui.label.test_pos_editor.blockpos_inputs"));
		GuiUtils.createBlockPosInputsVertical(x, contentY, 120, this.blockPosSupplier.get(), new TestBlockPosEditor(this.blockPosSupplier::get, this.blockPosSupplier::set, this), true, this);
		x += 180;
		this.addLabel(x + xOffset, y, -1, 20, -1, StringUtils.translate("malilib.gui.label.test_pos_editor.obfuscated_inputs"));
		GuiObfuscatedUtils.createObfuscatedInputsVertical(x, contentY, 120, new GuiObfuscatedUtils.Vec3dModifier<>(this.vec3dSupplier::get, this.vec3dSupplier::set, this), true, this);
		contentY += 54;

		// Layer Editor
		this.addLabel(startX + xOffset, contentY, -1, 20, -1, StringUtils.translate("malilib.gui.label.test_pos_editor.layer_editor"));
		contentY += 22;
		this.createLayerEditControls(startX + 10, contentY, this.getLayerRange());
	}

	@Override
	protected LayerRange getLayerRange()
	{
		return this.layerRange;
	}

	public static class TestVec3dSupplier
	{
		private Vec3 pos;

		public TestVec3dSupplier()
		{
			this.pos = Vec3.ZERO;
		}

		public Vec3 get()
		{
			return this.pos;
		}

		public void set(Vec3 pos)
		{
			this.pos = pos;
			this.debug();
		}

		public void debug()
		{
			MaLiLib.LOGGER.warn("TestVec3dSupplier: [{}]", this.get().toString());
		}
	}

	public static class TestVec3dObfuscatedSupplier
	{
		private Vec3 pos;

		public TestVec3dObfuscatedSupplier()
		{
			this.pos = Vec3.ZERO;
		}

		public Vec3 get()
		{
			return this.pos;
		}

		public void set(Vec3 pos)
		{
			this.pos = pos;
			this.debug();
		}

		public void debug()
		{
			MaLiLib.LOGGER.warn("TestVec3dObfuscatedSupplier: [{}]", this.get().toString());
		}
	}

	public static class TestBlockPosSupplier
	{
		private BlockPos pos;

		public TestBlockPosSupplier()
		{
			this.pos = BlockPos.ZERO;
		}

		public BlockPos get()
		{
			return this.pos;
		}

		public void set(BlockPos pos)
		{
			this.pos = pos;
			this.debug();
		}

		public void debug()
		{
			MaLiLib.LOGGER.warn("TestBlockPosSupplier: [{}]", this.get().toString());
		}
	}

	public record TestVec3dEditor(Supplier<Vec3> supplier, Consumer<Vec3> consumer, GuiTestPosEditor gui) implements ICoordinateValueModifier
	{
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
			try
			{
				this.consumer.accept(PositionUtils.setValue(type, this.supplier.get(), Double.parseDouble(newValue)));
				return true;
			}
			catch (Exception ignore) {}

			return false;
		}
	}

	public record TestBlockPosEditor(Supplier<BlockPos> supplier, Consumer<BlockPos> consumer, GuiTestPosEditor gui) implements ICoordinateValueModifier
	{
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
			try
			{
				this.consumer.accept(PositionUtils.setValue(type, this.supplier.get(), Integer.parseInt(newValue)));
				return true;
			}
			catch (Exception ignore) {}

			return false;
		}
	}

	public static class LayerRangeEditor implements IRangeChangeListener
	{
		private final GuiTestPosEditor gui;

		public LayerRangeEditor(GuiTestPosEditor gui)
		{
			this.gui = gui;
		}

		@Override
		public void updateAll()
		{
			MaLiLib.LOGGER.warn("LayerRangeEditor: updateAll(): [{}]", this.gui.layerRange.toString());
		}

		@Override
		public void updateBetweenX(int minX, int maxX)
		{
			MaLiLib.LOGGER.warn("LayerRangeEditor: updateBetweenX({}, {}): [{}]", minX, maxX, this.gui.layerRange.toString());
		}

		@Override
		public void updateBetweenY(int minY, int maxY)
		{
			MaLiLib.LOGGER.warn("LayerRangeEditor: updateBetweenY({}, {}): [{}]", minY, maxY, this.gui.layerRange.toString());
		}

		@Override
		public void updateBetweenZ(int minZ, int maxZ)
		{
			MaLiLib.LOGGER.warn("LayerRangeEditor: updateBetweenZ({}, {}): [{}]", minZ, maxZ, this.gui.layerRange.toString());
		}
	}
}
