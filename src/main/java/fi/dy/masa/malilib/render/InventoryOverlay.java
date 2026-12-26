package fi.dy.masa.malilib.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Matrix3x2fStack;
import com.google.common.collect.ImmutableList;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;

import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.block.*;
import net.minecraft.block.entity.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.PiglinEntity;
import net.minecraft.entity.mob.PillagerEntity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.LlamaEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.vehicle.AbstractChestBoatEntity;
import net.minecraft.entity.vehicle.ChestMinecartEntity;
import net.minecraft.entity.vehicle.HopperMinecartEntity;
import net.minecraft.inventory.DoubleInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.*;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtOps;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.MaLiLibReference;
import fi.dy.masa.malilib.event.RenderEventHandler;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.mixin.item.IMixinContainerComponent;
import fi.dy.masa.malilib.util.InventoryUtils;
import fi.dy.masa.malilib.util.MathUtils;
import fi.dy.masa.malilib.util.WorldUtils;
import fi.dy.masa.malilib.util.data.Color4f;
import fi.dy.masa.malilib.util.data.Constants;
import fi.dy.masa.malilib.util.data.DataBlockUtils;
import fi.dy.masa.malilib.util.data.DataEntityUtils;
import fi.dy.masa.malilib.util.data.tag.CompoundData;
import fi.dy.masa.malilib.util.data.tag.ListData;
import fi.dy.masa.malilib.util.game.IEntityOwnedInventory;
import fi.dy.masa.malilib.util.log.AnsiLogger;
import fi.dy.masa.malilib.util.nbt.NbtBlockUtils;
import fi.dy.masa.malilib.util.nbt.NbtEntityUtils;
import fi.dy.masa.malilib.util.nbt.NbtKeys;

public class InventoryOverlay
{
    private static final AnsiLogger LOGGER = new AnsiLogger(InventoryOverlay.class);

    public static final Identifier TEXTURE_BREWING_STAND    = Identifier.ofVanilla("textures/gui/container/brewing_stand.png");
    public static final Identifier TEXTURE_CRAFTER          = Identifier.ofVanilla("textures/gui/container/crafter.png");
    public static final Identifier TEXTURE_DISPENSER        = Identifier.ofVanilla("textures/gui/container/dispenser.png");
    public static final Identifier TEXTURE_DOUBLE_CHEST     = Identifier.ofVanilla("textures/gui/container/generic_54.png");
    public static final Identifier TEXTURE_FURNACE          = Identifier.ofVanilla("textures/gui/container/furnace.png");
    public static final Identifier TEXTURE_HOPPER           = Identifier.ofVanilla("textures/gui/container/hopper.png");
    public static final Identifier TEXTURE_PLAYER_INV       = Identifier.ofVanilla("textures/gui/container/inventory.png");
    public static final Identifier TEXTURE_SINGLE_CHEST     = Identifier.ofVanilla("textures/gui/container/shulker_box.png");

    // 1.21.3-
    //public static final Identifier TEXTURE_EMPTY_SHIELD     = Identifier.ofVanilla("item/empty_armor_slot_shield");
    // 1.21.4+
    public static final Identifier TEXTURE_EMPTY_SHIELD     = Identifier.ofVanilla("container/slot/shield");
    public static final Identifier TEXTURE_LOCKED_SLOT      = Identifier.ofVanilla("container/crafter/disabled_slot");

    // Additional Empty Slot Textures
    public static final Identifier TEXTURE_EMPTY_HORSE_ARMOR = Identifier.ofVanilla("container/slot/horse_armor");
    public static final Identifier TEXTURE_EMPTY_LLAMA_ARMOR = Identifier.ofVanilla("container/slot/llama_armor");
    public static final Identifier TEXTURE_EMPTY_SADDLE      = Identifier.ofVanilla("container/slot/saddle");

    // Brewer Slots (1.21.4+)
    public static final Identifier TEXTURE_EMPTY_BREWER_FUEL = Identifier.ofVanilla("container/slot/brewing_fuel");
    public static final Identifier TEXTURE_EMPTY_POTION      = Identifier.ofVanilla("container/slot/potion");

    // Other Misc Empty Slots (1.21.4+)
    public static final Identifier TEXTURE_EMPTY_SLOT_AMETHYST   = Identifier.ofVanilla("container/slot/amethyst_shard");
    public static final Identifier TEXTURE_EMPTY_SLOT_AXE        = Identifier.ofVanilla("container/slot/axe");
    public static final Identifier TEXTURE_EMPTY_SLOT_BANNER     = Identifier.ofVanilla("container/slot/banner");
    public static final Identifier TEXTURE_EMPTY_SLOT_PATTERN    = Identifier.ofVanilla("container/slot/banner_pattern");
    public static final Identifier TEXTURE_EMPTY_SLOT_DIAMOND    = Identifier.ofVanilla("container/slot/diamond");
    public static final Identifier TEXTURE_EMPTY_SLOT_DYE        = Identifier.ofVanilla("container/slot/dye");
    public static final Identifier TEXTURE_EMPTY_SLOT_EMERALD    = Identifier.ofVanilla("container/slot/emerald");
    public static final Identifier TEXTURE_EMPTY_SLOT_HOE        = Identifier.ofVanilla("container/slot/hoe");
    public static final Identifier TEXTURE_EMPTY_SLOT_INGOT      = Identifier.ofVanilla("container/slot/ingot");
    public static final Identifier TEXTURE_EMPTY_SLOT_LAPIS      = Identifier.ofVanilla("container/slot/lapis_lazuli");
    public static final Identifier TEXTURE_EMPTY_SLOT_PICKAXE    = Identifier.ofVanilla("container/slot/pickaxe");
    public static final Identifier TEXTURE_EMPTY_SLOT_QUARTZ     = Identifier.ofVanilla("container/slot/quartz");
    public static final Identifier TEXTURE_EMPTY_SLOT_REDSTONE   = Identifier.ofVanilla("container/slot/redstone_dust");
    public static final Identifier TEXTURE_EMPTY_SLOT_SHOVEL     = Identifier.ofVanilla("container/slot/shovel");
    public static final Identifier TEXTURE_EMPTY_SLOT_ARMOR_TRIM = Identifier.ofVanilla("container/slot/smithing_template_armor_trim");
    public static final Identifier TEXTURE_EMPTY_SLOT_UPGRADE    = Identifier.ofVanilla("container/slot/smithing_template_netherite_upgrade");
    public static final Identifier TEXTURE_EMPTY_SLOT_SWORD      = Identifier.ofVanilla("container/slot/sword");

    // Other Slot-Related textures (Nine-Slice Slots w/mcmeta)
    public static final Identifier TEXTURE_EMPTY_SLOT            = Identifier.ofVanilla("container/slot");
    public static final Identifier TEXTURE_HIGHLIGHT_BACK        = Identifier.ofVanilla("container/slot_highlight_back");
    public static final Identifier TEXTURE_HIGHLIGHT_FRONT       = Identifier.ofVanilla("container/slot_highlight_front");

    private static final EquipmentSlot[] VALID_EQUIPMENT_SLOTS = new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
    public static final InventoryProperties INV_PROPS_TEMP = new InventoryProperties();

    private static final Identifier[] EMPTY_SLOT_TEXTURES = new Identifier[]
    {
            /* 1.21.3-
        Identifier.ofVanilla("item/empty_armor_slot_boots"),
        Identifier.ofVanilla("item/empty_armor_slot_leggings"),
        Identifier.ofVanilla("item/empty_armor_slot_chestplate"),
        Identifier.ofVanilla("item/empty_armor_slot_helmet")
             */
        // 1.21.4+
        Identifier.ofVanilla("container/slot/boots"),
        Identifier.ofVanilla("container/slot/leggings"),
        Identifier.ofVanilla("container/slot/chestplate"),
        Identifier.ofVanilla("container/slot/helmet")
    };

    private static ItemStack hoveredStack = null;

    public static void renderInventoryBackground(DrawContext context, InventoryRenderType type, int x, int y, int slotsPerRow, int totalSlots, MinecraftClient mc)
    {
        renderInventoryBackground(context, type, x, y, slotsPerRow, totalSlots, -1, mc);
    }

    public static void renderInventoryBackground(DrawContext context, InventoryRenderType type, int x, int y, int slotsPerRow, int totalSlots, int color, MinecraftClient mc)
    {
//        VertexConsumer buffer;
//        Matrix4f posMatrix;
        //RenderUtils.blend(true);
//        RenderContext ctx = new RenderContext(MaLiLibPipelines.POSITION_TEX_COLOR_MASA);
//        BufferBuilder buffer = ctx.getBuilder();

        if (type == InventoryRenderType.FURNACE)
        {
//            buffer = RenderUtils.bindGuiTexture(TEXTURE_FURNACE, context);
//            posMatrix = context.getMatrices().peek().getPositionMatrix();
            GpuTextureView gpuTextureView = RenderUtils.bindGpuTextureView(TEXTURE_FURNACE);
//            ctx.bindTexture(TEXTURE_FURNACE, 0, 256, 256);
            if (gpuTextureView == null) return;
            
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x     , y     ,   0,   0,   4,  64, color); // left (top)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +  4, y     ,  84,   0,  92,   4, color); // top (right)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x     , y + 64,   0, 162,  92,   4, color); // bottom (left)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + 92, y +  4, 172, 102,   4,  64, color); // right (bottom)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +  4, y +  4,  52,  13,  88,  60, color); // middle
        }
        else if (type == InventoryRenderType.BREWING_STAND)
        {
//            buffer = RenderUtils.bindGuiTexture(TEXTURE_BREWING_STAND, context);
//            posMatrix = context.getMatrices().peek().getPositionMatrix();
            GpuTextureView gpuTextureView = RenderUtils.bindGpuTextureView(TEXTURE_BREWING_STAND);
            if (gpuTextureView == null) return;

            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x      , y     ,   0,   0,   4,  68, color); // left (top)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +   4, y     ,  63,   0, 113,   4, color); // top (right)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x      , y + 68,   0, 162, 113,   4, color); // bottom (left)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + 113, y +  4, 172,  98,   4,  68, color); // right (bottom)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +   4, y +  4,  13,  13, 109,  64, color); // middle
        }
        else if (type == InventoryRenderType.CRAFTER)
        {
            // We just hack in the Dispenser Texture, so it displays right.  Easy.
//            buffer = RenderUtils.bindGuiTexture(TEXTURE_DISPENSER, context);
//            posMatrix = context.getMatrices().peek().getPositionMatrix();
            GpuTextureView gpuTextureView = RenderUtils.bindGpuTextureView(TEXTURE_DISPENSER);
            if (gpuTextureView == null) return;

            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x     , y     ,   0,   0,   7,  61, color); // left (top)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +  7, y     , 115,   0,  61,   7, color); // top (right)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x     , y + 61,   0, 159,  61,   7, color); // bottom (left)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + 61, y +  7, 169, 105,   7,  61, color); // right (bottom)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +  7, y +  7,  61,  16,  54,  54, color); // middle
        }
        else if (type == InventoryRenderType.DISPENSER)
        {
//            buffer = RenderUtils.bindGuiTexture(TEXTURE_DISPENSER, context);
//            posMatrix = context.getMatrices().peek().getPositionMatrix();
            GpuTextureView gpuTextureView = RenderUtils.bindGpuTextureView(TEXTURE_DISPENSER);
            if (gpuTextureView == null) return;

            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x     , y     ,   0,   0,   7,  61, color); // left (top)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +  7, y     , 115,   0,  61,   7, color); // top (right)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x     , y + 61,   0, 159,  61,   7, color); // bottom (left)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + 61, y +  7, 169, 105,   7,  61, color); // right (bottom)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +  7, y +  7,  61,  16,  54,  54, color); // middle
        }
        else if (type == InventoryRenderType.HOPPER)
        {
//            buffer = RenderUtils.bindGuiTexture(TEXTURE_HOPPER, context);
//            posMatrix = context.getMatrices().peek().getPositionMatrix();
            GpuTextureView gpuTextureView = RenderUtils.bindGpuTextureView(TEXTURE_HOPPER);
            if (gpuTextureView == null) return;

            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x      , y     ,   0,   0,   7,  25, color); // left (top)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +   7, y     ,  79,   0,  97,   7, color); // top (right)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x      , y + 25,   0, 126,  97,   7, color); // bottom (left)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +  97, y +  7, 169, 108,   7,  25, color); // right (bottom)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +   7, y +  7,  43,  19,  90,  18, color); // middle
        }
        // Most likely a Villager, or possibly a Llama
        else if (type == InventoryRenderType.VILLAGER)
        {
//            buffer = RenderUtils.bindGuiTexture(TEXTURE_DOUBLE_CHEST, context);
//            posMatrix = context.getMatrices().peek().getPositionMatrix();
            GpuTextureView gpuTextureView = RenderUtils.bindGpuTextureView(TEXTURE_DOUBLE_CHEST);
            if (gpuTextureView == null) return;

            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x     , y     ,   0,   0,   7,  79, color); // left (top)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +  7, y     , 133,   0,  43,   7, color); // top (right)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x     , y + 79,   0, 215,  43,   7, color); // bottom (left)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + 43, y +  7, 169, 143,   7,  79, color); // right (bottom)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +  7, y +  7,   7,  17,  36,  72, color); // 2x4 slots
        }
        else if (type == InventoryRenderType.FIXED_27)
        {
            renderInventoryBackground27(x, y, color, mc, context);
        }
        else if (type == InventoryRenderType.FIXED_54)
        {
            renderInventoryBackground54(x, y, color, mc, context);
        }
        else
        {
//            buffer = RenderUtils.bindGuiTexture(TEXTURE_DOUBLE_CHEST, context);
//            posMatrix = context.getMatrices().peek().getPositionMatrix();
            GpuTextureView gpuTextureView = RenderUtils.bindGpuTextureView(TEXTURE_DOUBLE_CHEST);
            if (gpuTextureView == null) return;

            // Draw the slot backgrounds according to how many slots there actually are
            int rows = (int) (Math.ceil((double) totalSlots / (double) slotsPerRow));
            int bgw = Math.min(totalSlots, slotsPerRow) * 18 + 7;
            int bgh = rows * 18 + 7;

            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x      , y      ,         0,         0,   7, bgh, color); // left (top)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +   7, y      , 176 - bgw,         0, bgw,   7, color); // top (right)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x      , y + bgh,         0,       215, bgw,   7, color); // bottom (left)
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + bgw, y +   7,       169, 222 - bgh,   7, bgh, color); // right (bottom)

            for (int row = 0; row < rows; row++)
            {
                int rowLen = MathHelper.clamp(totalSlots - (row * slotsPerRow), 1, slotsPerRow);
                RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + 7, y + row * 18 + 7, 7, 17, rowLen * 18, 18, color);

                // Render the background for the last non-existing slots on the last row,
                // in two strips of the background texture from the double chest texture's top part.
                if (rows > 1 && rowLen < slotsPerRow)
                {
                    RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + rowLen * 18 + 7, y + row * 18 +  7, 7, 3, (slotsPerRow - rowLen) * 18, 9, color);
                    RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + rowLen * 18 + 7, y + row * 18 + 16, 7, 3, (slotsPerRow - rowLen) * 18, 9, color);
                }
            }
        }

        //RenderUtils.depthTest(true); X
        //RenderUtils.blend(true);

//        try
//        {
//            BuiltBuffer meshData = buffer.endNullable();
//
//            if (meshData != null)
//            {
//                ctx.draw(buffer.end());
//            }
//
//            ctx.close();
//        }
//        catch (Exception ignored) { }
    }

	@ApiStatus.Experimental
	public static void renderInventoryBackgroundNew(DrawContext context, InventoryOverlayType type, int x, int y, int slotsPerRow, int totalSlots, MinecraftClient mc)
	{
		renderInventoryBackgroundNew(context, type, x, y, slotsPerRow, totalSlots, -1, mc);
	}

	@ApiStatus.Experimental
	public static void renderInventoryBackgroundNew(DrawContext context, InventoryOverlayType type, int x, int y, int slotsPerRow, int totalSlots, int color, MinecraftClient mc)
	{
		if (type == InventoryOverlayType.FURNACE)
		{
			GpuTextureView gpuTextureView = RenderUtils.bindGpuTextureView(TEXTURE_FURNACE);
			if (gpuTextureView == null) return;

			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x     , y     ,   0,   0,   4,  64, color); // left (top)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +  4, y     ,  84,   0,  92,   4, color); // top (right)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x     , y + 64,   0, 162,  92,   4, color); // bottom (left)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + 92, y +  4, 172, 102,   4,  64, color); // right (bottom)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +  4, y +  4,  52,  13,  88,  60, color); // middle
		}
		else if (type == InventoryOverlayType.BREWING_STAND)
		{
			GpuTextureView gpuTextureView = RenderUtils.bindGpuTextureView(TEXTURE_BREWING_STAND);
			if (gpuTextureView == null) return;

			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x      , y     ,   0,   0,   4,  68, color); // left (top)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +   4, y     ,  63,   0, 113,   4, color); // top (right)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x      , y + 68,   0, 162, 113,   4, color); // bottom (left)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + 113, y +  4, 172,  98,   4,  68, color); // right (bottom)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +   4, y +  4,  13,  13, 109,  64, color); // middle
		}
		else if (type == InventoryOverlayType.CRAFTER)
		{
			// We just hack in the Dispenser Texture, so it displays right.  Easy.
			GpuTextureView gpuTextureView = RenderUtils.bindGpuTextureView(TEXTURE_DISPENSER);
			if (gpuTextureView == null) return;

			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x     , y     ,   0,   0,   7,  61, color); // left (top)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +  7, y     , 115,   0,  61,   7, color); // top (right)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x     , y + 61,   0, 159,  61,   7, color); // bottom (left)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + 61, y +  7, 169, 105,   7,  61, color); // right (bottom)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +  7, y +  7,  61,  16,  54,  54, color); // middle
		}
		else if (type == InventoryOverlayType.DISPENSER)
		{
			GpuTextureView gpuTextureView = RenderUtils.bindGpuTextureView(TEXTURE_DISPENSER);
			if (gpuTextureView == null) return;

			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x     , y     ,   0,   0,   7,  61, color); // left (top)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +  7, y     , 115,   0,  61,   7, color); // top (right)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x     , y + 61,   0, 159,  61,   7, color); // bottom (left)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + 61, y +  7, 169, 105,   7,  61, color); // right (bottom)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +  7, y +  7,  61,  16,  54,  54, color); // middle
		}
		else if (type == InventoryOverlayType.HOPPER)
		{
			GpuTextureView gpuTextureView = RenderUtils.bindGpuTextureView(TEXTURE_HOPPER);
			if (gpuTextureView == null) return;

			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x      , y     ,   0,   0,   7,  25, color); // left (top)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +   7, y     ,  79,   0,  97,   7, color); // top (right)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x      , y + 25,   0, 126,  97,   7, color); // bottom (left)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +  97, y +  7, 169, 108,   7,  25, color); // right (bottom)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +   7, y +  7,  43,  19,  90,  18, color); // middle
		}
		// Most likely a Villager, or possibly a Llama
		else if (type == InventoryOverlayType.VILLAGER)
		{
			GpuTextureView gpuTextureView = RenderUtils.bindGpuTextureView(TEXTURE_DOUBLE_CHEST);
			if (gpuTextureView == null) return;

			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x     , y     ,   0,   0,   7,  79, color); // left (top)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +  7, y     , 133,   0,  43,   7, color); // top (right)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x     , y + 79,   0, 215,  43,   7, color); // bottom (left)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + 43, y +  7, 169, 143,   7,  79, color); // right (bottom)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +  7, y +  7,   7,  17,  36,  72, color); // 2x4 slots
		}
		else if (type == InventoryOverlayType.FIXED_27)
		{
			renderInventoryBackground27(x, y, color, mc, context);
		}
		else if (type == InventoryOverlayType.FIXED_54)
		{
			renderInventoryBackground54(x, y, color, mc, context);
		}
		else
		{
			GpuTextureView gpuTextureView = RenderUtils.bindGpuTextureView(TEXTURE_DOUBLE_CHEST);
			if (gpuTextureView == null) return;

			// Draw the slot backgrounds according to how many slots there actually are
			int rows = (int) (Math.ceil((double) totalSlots / (double) slotsPerRow));
			int bgw = Math.min(totalSlots, slotsPerRow) * 18 + 7;
			int bgh = rows * 18 + 7;

			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x      , y      ,         0,         0,   7, bgh, color); // left (top)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +   7, y      , 176 - bgw,         0, bgw,   7, color); // top (right)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x      , y + bgh,         0,       215, bgw,   7, color); // bottom (left)
			RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + bgw, y +   7,       169, 222 - bgh,   7, bgh, color); // right (bottom)

			for (int row = 0; row < rows; row++)
			{
				int rowLen = MathHelper.clamp(totalSlots - (row * slotsPerRow), 1, slotsPerRow);
				RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + 7, y + row * 18 + 7, 7, 17, rowLen * 18, 18, color);

				// Render the background for the last non-existing slots on the last row,
				// in two strips of the background texture from the double chest texture's top part.
				if (rows > 1 && rowLen < slotsPerRow)
				{
					RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + rowLen * 18 + 7, y + row * 18 +  7, 7, 3, (slotsPerRow - rowLen) * 18, 9, color);
					RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + rowLen * 18 + 7, y + row * 18 + 16, 7, 3, (slotsPerRow - rowLen) * 18, 9, color);
				}
			}
		}
	}

    public static void renderInventoryBackground27(int x, int y, int color, MinecraftClient mc, DrawContext context)
    {
//        VertexConsumer buffer = RenderUtils.bindGuiTexture(TEXTURE_SINGLE_CHEST, context);
//        Matrix4f posMatrix = context.getMatrices().peek().getPositionMatrix();
        GpuTextureView gpuTextureView = RenderUtils.bindGpuTextureView(TEXTURE_SINGLE_CHEST);
        if (gpuTextureView == null) return;

        RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x      , y     ,   0,   0,   7,  61, color); // left (top)
        RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +   7, y     ,   7,   0, 169,   7, color); // top (right)
        RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x      , y + 61,   0, 159, 169,   7, color); // bottom (left)
        RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + 169, y +  7, 169, 105,   7,  61, color); // right (bottom)
        RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +   7, y +  7,   7,  17, 162,  54, color); // middle
    }

    public static void renderInventoryBackground54(int x, int y, int color, MinecraftClient mc, DrawContext context)
    {
//        VertexConsumer buffer = RenderUtils.bindGuiTexture(TEXTURE_DOUBLE_CHEST, context);
//        Matrix4f posMatrix = context.getMatrices().peek().getPositionMatrix();
        GpuTextureView gpuTextureView = RenderUtils.bindGpuTextureView(TEXTURE_DOUBLE_CHEST);
        if (gpuTextureView == null) return;

        RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x      , y      ,   0,   0,   7, 115, color); // left (top)
        RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +   7, y      ,   7,   0, 169,   7, color); // top (right)
        RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x      , y + 115,   0, 215, 169,   7, color); // bottom (left)
        RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + 169, y +   7, 169, 107,   7, 115, color); // right (bottom)
        RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x +   7, y +   7,   7,  17, 162, 108, color); // middle
    }

    public static void renderInventoryBackgroundSlots(DrawContext drawContext, InventoryRenderType type, Inventory inv, int x, int y)
    {
        if (type == InventoryRenderType.BREWING_STAND)
        {
            renderBrewerBackgroundSlots(drawContext, inv, x, y);
        }
        else if (type == InventoryRenderType.HORSE)
        {
            renderHorseArmorBackgroundSlots(drawContext, inv, x, y);
        }
        else if (type == InventoryRenderType.LLAMA)
        {
            renderLlamaArmorBackgroundSlots(drawContext, inv, x, y);
        }
        else if (type == InventoryRenderType.WOLF || type == InventoryRenderType.HAPPY_GHAST || type == InventoryRenderType.COPPER_GOLEM)
        {
            renderWolfArmorBackgroundSlots(drawContext, inv, x, y);
        }
    }

	@ApiStatus.Experimental
	public static void renderInventoryBackgroundSlotsNew(DrawContext drawContext, InventoryOverlayType type, Inventory inv, int x, int y)
	{
		if (type == InventoryOverlayType.BREWING_STAND)
		{
			renderBrewerBackgroundSlots(drawContext, inv, x, y);
		}
		else if (type == InventoryOverlayType.HORSE)
		{
			renderHorseArmorBackgroundSlots(drawContext, inv, x, y);
		}
		else if (type == InventoryOverlayType.LLAMA)
		{
			renderLlamaArmorBackgroundSlots(drawContext, inv, x, y);
		}
		else if (type == InventoryOverlayType.WOLF || type == InventoryOverlayType.HAPPY_GHAST || type == InventoryOverlayType.COPPER_GOLEM)
		{
			renderWolfArmorBackgroundSlots(drawContext, inv, x, y);
		}
	}

	public static void renderBrewerBackgroundSlots(DrawContext drawContext, Inventory inv, int x, int y)
    {
        renderBrewerBackgroundSlots(drawContext, inv, x, y, 0.9f, 0, 0);
    }

    public static void renderBrewerBackgroundSlots(DrawContext drawContext, Inventory inv, int x, int y, float scale, double mouseX, double mouseY)
    {
        if (inv.getStack(0).isEmpty())
        {
            renderBackgroundSlotAt(drawContext, TEXTURE_EMPTY_POTION, x + 47, y + 42, scale, mouseX, mouseY);
        }
        if (inv.getStack(1).isEmpty())
        {
            renderBackgroundSlotAt(drawContext, TEXTURE_EMPTY_POTION, x + 70, y + 49, scale, mouseX, mouseY);
        }
        if (inv.getStack(2).isEmpty())
        {
            renderBackgroundSlotAt(drawContext, TEXTURE_EMPTY_POTION, x + 93, y + 42, scale, mouseX, mouseY);
        }
        if (inv.getStack(4).isEmpty())
        {
            renderBackgroundSlotAt(drawContext, TEXTURE_EMPTY_BREWER_FUEL, x + 8, y + 8, scale, mouseX, mouseY);
        }
    }

    public static void renderHorseArmorBackgroundSlots(DrawContext drawContext, Inventory inv, int x, int y)
    {
        renderHorseArmorBackgroundSlots(drawContext, inv, x, y, 0.9f, 0, 0);
    }

    public static void renderHorseArmorBackgroundSlots(DrawContext drawContext, Inventory inv, int x, int y, float scale, double mouseX, double mouseY)
    {
        if (inv.getStack(0).isEmpty())
        {
            renderBackgroundSlotAt(drawContext, TEXTURE_EMPTY_HORSE_ARMOR, x, y, scale, mouseX, mouseY);
        }

        if (inv.getStack(1).isEmpty())
        {
            renderBackgroundSlotAt(drawContext, TEXTURE_EMPTY_SADDLE, x, y + 18, scale, mouseX, mouseY);
        }
    }

    public static void renderLlamaArmorBackgroundSlots(DrawContext drawContext, Inventory inv, int x, int y)
    {
        renderLlamaArmorBackgroundSlots(drawContext, inv, x, y, 0.9f, 0, 0);
    }

    public static void renderLlamaArmorBackgroundSlots(DrawContext drawContext, Inventory inv, int x, int y, float scale, double mouseX, double mouseY)
    {
        if (inv.getStack(0).isEmpty())
        {
            renderBackgroundSlotAt(drawContext, TEXTURE_EMPTY_LLAMA_ARMOR, x, y, scale, mouseX, mouseY);
        }
    }

    public static void renderWolfArmorBackgroundSlots(DrawContext drawContext, Inventory inv, int x, int y)
    {
        renderWolfArmorBackgroundSlots(drawContext, inv, x, y, 0.9f, 0, 0);
    }

    public static void renderWolfArmorBackgroundSlots(DrawContext drawContext, Inventory inv, int x, int y, float scale, double mouseX, double mouseY)
    {
        if (inv.getStack(0).isEmpty())
        {
            renderBackgroundSlotAt(drawContext, TEXTURE_EMPTY_HORSE_ARMOR, x, y, scale, mouseX, mouseY);
        }
    }

    public static void renderEquipmentOverlayBackground(DrawContext context, int x, int y, LivingEntity entity)
    {
//        RenderUtils.color(1f, 1f, 1f, 1f);
        /*
        RenderContext ctx = new RenderContext(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE, ShaderPipelines.POSITION_TEX_PANORAMA);
        BufferBuilder buffer = ctx.getBuilder();
         */

//        VertexConsumer buffer = RenderUtils.bindGuiTexture(TEXTURE_DISPENSER, drawContext);
//        Matrix4f posMatrix = drawContext.getMatrices().peek().getPositionMatrix();
        GpuTextureView gpuTextureView = RenderUtils.bindGpuTextureView(TEXTURE_DISPENSER);
        if (gpuTextureView == null) return;

        RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x     , y     ,   0,   0, 50, 83); // top-left (main part)
        RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + 50, y     , 173,   0,  3, 83); // right edge top
        RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x     , y + 83,   0, 163, 50,  3); // bottom edge left
        RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + 50, y + 83, 173, 163,  3,  3); // bottom right corner

        for (int i = 0, xOff = 7, yOff = 7; i < 4; ++i, yOff += 18)
        {
            RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + xOff, y + yOff, 61, 16, 18, 18);
        }

        // Main hand and offhand
        RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + 28, y + 2 * 18 + 7, 61, 16, 18, 18);
        RenderUtils.drawTexturedRectBatched(context, gpuTextureView, x + 28, y + 3 * 18 + 7, 61, 16, 18, 18);

        /*
        try
        {
            ctx.draw(RenderUtils.fb(), buffer.end());
            ctx.close();
        }
        catch (Exception ignored) { }
         */

        if (entity.getEquippedStack(EquipmentSlot.MAINHAND).isEmpty())
        {
            renderBackgroundSlotAt(context, TEXTURE_EMPTY_SLOT_SWORD, x + 28 + 1, y + 2 * 18 + 7 + 1);
        }
        if (entity.getEquippedStack(EquipmentSlot.OFFHAND).isEmpty())
        {
            renderBackgroundSlotAt(context, TEXTURE_EMPTY_SHIELD, x + 28 + 1, y + 3 * 18 + 7 + 1);
        }

        for (int i = 0, xOff = 7, yOff = 7; i < 4; ++i, yOff += 18)
        {
            final EquipmentSlot eqSlot = VALID_EQUIPMENT_SLOTS[i];

            if (entity.getEquippedStack(eqSlot).isEmpty())
            {
                Identifier texture = EMPTY_SLOT_TEXTURES[eqSlot.getEntitySlotId()];
                //RenderUtils.renderSprite(x + xOff + 1, y + yOff + 1, 16, 16, SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE, texture, drawContext);
                renderBackgroundSlotAt(context, texture, x + xOff + 1, y + yOff + 1);
            }
        }
    }

    public static InventoryRenderType getInventoryType(@Nullable Inventory inv)
    {
        if (inv == null)
        {
            return InventoryRenderType.GENERIC;
        }

        if (inv instanceof ShulkerBoxBlockEntity)
        {
            return InventoryRenderType.FIXED_27;
        }
        else if (inv instanceof DoubleInventory)
        {
            return InventoryRenderType.FIXED_54;
        }
        else if (inv instanceof AbstractChestBoatEntity)
        {
            return InventoryRenderType.FIXED_27;
        }
        else if (inv instanceof ChestMinecartEntity)
        {
            return InventoryRenderType.FIXED_27;
        }
        else if (inv instanceof AbstractFurnaceBlockEntity)
        {
            return InventoryRenderType.FURNACE;
        }
        else if (inv instanceof BrewingStandBlockEntity)
        {
            return InventoryRenderType.BREWING_STAND;
        }
        else if (inv instanceof CrafterBlockEntity)
        {
            return InventoryRenderType.CRAFTER;
        }
        else if (inv instanceof DispenserBlockEntity)
        {
            // this includes the Dropper as a subclass
            return InventoryRenderType.DISPENSER;
        }
        else if (inv instanceof HopperBlockEntity)
        {
            return InventoryRenderType.HOPPER;
        }
        else if (inv instanceof HopperMinecartEntity)
        {
            return InventoryRenderType.HOPPER;
        }
        else if (inv instanceof ChiseledBookshelfBlockEntity)
        {
            return InventoryRenderType.BOOKSHELF;
        }
        else if (inv instanceof BeehiveBlockEntity)
        {
            return InventoryRenderType.BOOKSHELF;
        }
        // todo 1.21.10+
//        else if (inv instanceof ShelfBlockEntity)
//        {
//            return InventoryRenderType.WALL_SHELF;
//        }
		else if (inv instanceof SimpleInventory sc)
        {
	        return (sc.size() == 54) ? InventoryRenderType.FIXED_54 :
	               (sc.size() == 27) ? InventoryRenderType.FIXED_27 :
	               InventoryRenderType.GENERIC;
        }
        else if (inv instanceof PlayerInventory)
        {
            return InventoryRenderType.PLAYER;
        }
        else if (inv instanceof IEntityOwnedInventory inventory)
        {
            if (inventory.malilib$getEntityOwner() instanceof LlamaEntity)
            {
                return InventoryRenderType.LLAMA;
            }
            else if (inventory.malilib$getEntityOwner() instanceof WolfEntity)
            {
                return InventoryRenderType.WOLF;
            }
            // todo 1.21.10+
//			else if (inventory.malilib$getEntityOwner() instanceof CopperGolemEntity)
//			{
//				return InventoryRenderType.COPPER_GOLEM;
//			}
            else if (inventory.malilib$getEntityOwner() instanceof AbstractHorseEntity)
            {
                return InventoryRenderType.HORSE;
            }
            else if (inventory.malilib$getEntityOwner() instanceof PiglinEntity)
            {
                return InventoryRenderType.VILLAGER;
            }
            else if (inventory.malilib$getEntityOwner() instanceof PillagerEntity)
            {
                return InventoryRenderType.VILLAGER;
            }
        }

        return InventoryRenderType.GENERIC;
    }

	@ApiStatus.Experimental
	public static InventoryOverlayType getInventoryTypeNew(@Nullable Inventory inv)
	{
		if (inv == null)
		{
			return InventoryOverlayType.GENERIC;
		}

		if (inv instanceof ShulkerBoxBlockEntity)
		{
			return InventoryOverlayType.FIXED_27;
		}
		else if (inv instanceof DoubleInventory)
		{
			return InventoryOverlayType.FIXED_54;
		}
		else if (inv instanceof AbstractChestBoatEntity)
		{
			return InventoryOverlayType.FIXED_27;
		}
		else if (inv instanceof ChestMinecartEntity)
		{
			return InventoryOverlayType.FIXED_27;
		}
		else if (inv instanceof AbstractFurnaceBlockEntity)
		{
			return InventoryOverlayType.FURNACE;
		}
		else if (inv instanceof BrewingStandBlockEntity)
		{
			return InventoryOverlayType.BREWING_STAND;
		}
		else if (inv instanceof CrafterBlockEntity)
		{
			return InventoryOverlayType.CRAFTER;
		}
		else if (inv instanceof DispenserBlockEntity)
		{
			// this includes the Dropper as a subclass
			return InventoryOverlayType.DISPENSER;
		}
		else if (inv instanceof HopperBlockEntity)
		{
			return InventoryOverlayType.HOPPER;
		}
		else if (inv instanceof HopperMinecartEntity)
		{
			return InventoryOverlayType.HOPPER;
		}
		else if (inv instanceof ChiseledBookshelfBlockEntity)
		{
			return InventoryOverlayType.BOOKSHELF;
		}
        else if (inv instanceof BeehiveBlockEntity)
        {
            return InventoryOverlayType.BOOKSHELF;
        }
        // todo 1.21.10+
//		else if (inv instanceof ShelfBlockEntity)
//		{
//			return InventoryOverlayType.WALL_SHELF;
//		}
		else if (inv instanceof SimpleInventory sc)
		{
			return (sc.size() == 54) ? InventoryOverlayType.FIXED_54 :
			       (sc.size() == 27) ? InventoryOverlayType.FIXED_27 :
			       InventoryOverlayType.GENERIC;
		}
		else if (inv instanceof PlayerInventory)
		{
			return InventoryOverlayType.PLAYER;
		}
		else if (inv instanceof IEntityOwnedInventory inventory)
		{
			if (inventory.malilib$getEntityOwner() instanceof LlamaEntity)
			{
				return InventoryOverlayType.LLAMA;
			}
			else if (inventory.malilib$getEntityOwner() instanceof WolfEntity)
			{
				return InventoryOverlayType.WOLF;
			}
            // todo 1.21.10+
//			else if (inventory.malilib$getEntityOwner() instanceof CopperGolemEntity)
//			{
//				return InventoryOverlayType.COPPER_GOLEM;
//			}
			else if (inventory.malilib$getEntityOwner() instanceof AbstractHorseEntity)
			{
				return InventoryOverlayType.HORSE;
			}
			else if (inventory.malilib$getEntityOwner() instanceof PiglinEntity)
			{
				return InventoryOverlayType.VILLAGER;
			}
            else if (inventory.malilib$getEntityOwner() instanceof PillagerEntity)
            {
                return InventoryOverlayType.VILLAGER;
            }
		}

		return InventoryOverlayType.GENERIC;
	}

	public static InventoryRenderType getInventoryType(ItemStack stack)
    {
        Item item = stack.getItem();
        ContainerComponent container = stack.getOrDefault(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT);

        if (item instanceof BlockItem)
        {
            Block block = ((BlockItem) item).getBlock();

            if (block instanceof ShulkerBoxBlock || block instanceof ChestBlock || block instanceof BarrelBlock)
            {
                final int size = ((IMixinContainerComponent) (Object) container).malilib_getStacks().size();

                // For "Double Inventory" Barrels, etc.
                if (size >= 0 && size <= 27)
                {
                    return InventoryRenderType.FIXED_27;
                }
                else if (size == 36)
                {
	                return InventoryRenderType.PLAYER;
                }
                else if (size > 27 && size <= 54)
                {
                    return InventoryRenderType.FIXED_54;
                }
                else if (size > 54 && size < 256)
                {
                    return InventoryRenderType.GENERIC;
                }
            }
            else if (block instanceof AbstractFurnaceBlock)
            {
                return InventoryRenderType.FURNACE;
            }
            else if (block instanceof DispenserBlock) // this includes the Dropper as a sub class
            {
                return InventoryRenderType.DISPENSER;
            }
            else if (block instanceof HopperBlock)
            {
                return InventoryRenderType.HOPPER;
            }
            else if (block instanceof BrewingStandBlock)
            {
                return InventoryRenderType.BREWING_STAND;
            }
            else if (block instanceof CrafterBlock)
            {
                return InventoryRenderType.CRAFTER;
            }
            else if (block instanceof DecoratedPotBlock || block instanceof JukeboxBlock || block instanceof LecternBlock)
            {
                return InventoryRenderType.SINGLE_ITEM;
            }
            else if (block instanceof ChiseledBookshelfBlock)
            {
                return InventoryRenderType.BOOKSHELF;
            }
            else if (block instanceof BeehiveBlock)
            {
                return InventoryRenderType.BOOKSHELF;
            }
            // todo 1.21.10+
//            else if (block instanceof ShelfBlock)
//            {
//                return InventoryRenderType.WALL_SHELF;
//            }
            else if (block instanceof EnderChestBlock)
            {
                return InventoryRenderType.ENDER_CHEST;
            }
        }
        else if (item instanceof BundleItem)
        {
            return InventoryRenderType.BUNDLE;
        }

        return InventoryRenderType.GENERIC;
    }

	@ApiStatus.Experimental
	public static InventoryOverlayType getInventoryTypeNew(ItemStack stack)
	{
		Item item = stack.getItem();
		ContainerComponent container = stack.getOrDefault(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT);

		if (item instanceof BlockItem)
		{
			Block block = ((BlockItem) item).getBlock();

			if (block instanceof ShulkerBoxBlock || block instanceof ChestBlock || block instanceof BarrelBlock)
			{
				final int size = ((IMixinContainerComponent) (Object) container).malilib_getStacks().size();

				// For "Double Inventory" Barrels, etc.
				if (size >= 0 && size <= 27)
				{
					return InventoryOverlayType.FIXED_27;
				}
				else if (size == 36)
				{
					return InventoryOverlayType.PLAYER;
				}
				else if (size > 27 && size <= 54)
				{
					return InventoryOverlayType.FIXED_54;
				}
				else if (size > 54 && size < 256)
				{
					return InventoryOverlayType.GENERIC;
				}
			}
			else if (block instanceof AbstractFurnaceBlock)
			{
				return InventoryOverlayType.FURNACE;
			}
			else if (block instanceof DispenserBlock) // this includes the Dropper as a sub class
			{
				return InventoryOverlayType.DISPENSER;
			}
			else if (block instanceof HopperBlock)
			{
				return InventoryOverlayType.HOPPER;
			}
			else if (block instanceof BrewingStandBlock)
			{
				return InventoryOverlayType.BREWING_STAND;
			}
			else if (block instanceof CrafterBlock)
			{
				return InventoryOverlayType.CRAFTER;
			}
			else if (block instanceof DecoratedPotBlock || block instanceof JukeboxBlock || block instanceof LecternBlock)
			{
				return InventoryOverlayType.SINGLE_ITEM;
			}
			else if (block instanceof ChiseledBookshelfBlock)
			{
				return InventoryOverlayType.BOOKSHELF;
			}
            else if (block instanceof BeehiveBlock)
            {
                return InventoryOverlayType.BOOKSHELF;
            }
            // todo 1.21.10+
//			else if (block instanceof ShelfBlock)
//			{
//				return InventoryOverlayType.WALL_SHELF;
//			}
			else if (block instanceof EnderChestBlock)
			{
				return InventoryOverlayType.ENDER_CHEST;
			}
		}
		else if (item instanceof BundleItem)
		{
			return InventoryOverlayType.BUNDLE;
		}

		return InventoryOverlayType.GENERIC;
	}

	/**
     * Attempts to get the Inventory Type based on raw NBT tags.
     * @param nbt
     * @return
     */
    public static InventoryRenderType getInventoryType(@Nonnull NbtCompound nbt)
    {
        BlockEntityType<?> blockType = NbtBlockUtils.getBlockEntityTypeFromNbt(nbt);

        if (blockType != null)
        {
            if (blockType.equals(BlockEntityType.SHULKER_BOX) ||
                blockType.equals(BlockEntityType.BARREL) ||
                blockType.equals(BlockEntityType.CHEST) ||
                blockType.equals(BlockEntityType.TRAPPED_CHEST))
            {
                if (nbt.contains(NbtKeys.ITEMS))
                {
                    NbtList list = nbt.getList(NbtKeys.ITEMS).orElse(new NbtList());

                    if (list.size() > 27)
                    {
                        return InventoryRenderType.FIXED_54;
                    }
                    else
                    {
	                    int highSlot = -1;
	                    for (int i = 0; i < list.size(); i++)
	                    {
		                    NbtCompound tag = list.getCompoundOrEmpty(i);
		                    int entry = tag.getByte(NbtKeys.SLOT, (byte) 0) & 0xFF;
		                    if (entry >  highSlot)
		                    {
			                    highSlot = entry;
		                    }
	                    }
	                    if (highSlot > 27)
	                    {
		                    return InventoryRenderType.FIXED_54;
	                    }
                    }
                }

                return InventoryRenderType.FIXED_27;
            }
            else if (blockType.equals(BlockEntityType.FURNACE) ||
                blockType.equals(BlockEntityType.BLAST_FURNACE) ||
                blockType.equals(BlockEntityType.SMOKER))
            {
                return InventoryRenderType.FURNACE;
            }
            else if (blockType.equals(BlockEntityType.DISPENSER) ||
                    blockType.equals(BlockEntityType.DROPPER))
            {
                return InventoryRenderType.DISPENSER;
            }
            else if (blockType.equals(BlockEntityType.HOPPER))
            {
                return InventoryRenderType.HOPPER;
            }
            else if (blockType.equals(BlockEntityType.BREWING_STAND))
            {
                return InventoryRenderType.BREWING_STAND;
            }
            else if (blockType.equals(BlockEntityType.CRAFTER))
            {
                return InventoryRenderType.CRAFTER;
            }
            else if (blockType.equals(BlockEntityType.DECORATED_POT) ||
                    blockType.equals(BlockEntityType.JUKEBOX) ||
                    blockType.equals(BlockEntityType.LECTERN))
            {
                return InventoryRenderType.SINGLE_ITEM;
            }
            else if (blockType.equals(BlockEntityType.CHISELED_BOOKSHELF))
            {
                return InventoryRenderType.BOOKSHELF;
            }
            else if (blockType.equals(BlockEntityType.BEEHIVE))
            {
                return InventoryRenderType.BOOKSHELF;
            }
            // todo 1.21.10+
//            else if (blockType.equals(BlockEntityType.SHELF))
//            {
//                return InventoryRenderType.WALL_SHELF;
//            }
            else if (blockType.equals(BlockEntityType.ENDER_CHEST))
            {
                return InventoryRenderType.ENDER_CHEST;
            }
        }

        EntityType<?> entityType = NbtEntityUtils.getEntityTypeFromNbt(nbt);

        if (entityType != null)
        {
            if (entityType.equals(EntityType.CHEST_MINECART) ||
                entityType.equals(EntityType.ACACIA_CHEST_BOAT) ||
                entityType.equals(EntityType.BAMBOO_CHEST_RAFT) ||
                entityType.equals(EntityType.BIRCH_CHEST_BOAT) ||
                entityType.equals(EntityType.CHERRY_CHEST_BOAT) ||
                entityType.equals(EntityType.DARK_OAK_CHEST_BOAT) ||
                entityType.equals(EntityType.JUNGLE_CHEST_BOAT) ||
                entityType.equals(EntityType.MANGROVE_CHEST_BOAT) ||
                entityType.equals(EntityType.OAK_CHEST_BOAT) ||
                entityType.equals(EntityType.PALE_OAK_CHEST_BOAT) ||
//                entityType.equals(EntityType.POPLAR_CHEST_BOAT) ||
                entityType.equals(EntityType.SPRUCE_CHEST_BOAT))
            {
                return InventoryRenderType.FIXED_27;
            }
            else if (entityType.equals(EntityType.HOPPER_MINECART))
            {
                return InventoryRenderType.HOPPER;
            }
            else if (entityType.equals(EntityType.HORSE) ||
                     entityType.equals(EntityType.DONKEY) ||
                     entityType.equals(EntityType.MULE) ||
                     entityType.equals(EntityType.CAMEL) ||
                     entityType.equals(EntityType.SKELETON_HORSE) ||
//                     entityType.equals(EntityType.CAMEL_HUSK) ||
                     entityType.equals(EntityType.ZOMBIE_HORSE))
            {
                return InventoryRenderType.HORSE;
            }
            else if (entityType.equals(EntityType.LLAMA) ||
                     entityType.equals(EntityType.TRADER_LLAMA))
            {
                return InventoryRenderType.LLAMA;
            }
//            else if (entityType.equals(EntityType.NAUTILUS) ||
//                     entityType.equals(EntityType.ZOMBIE_NAUTILUS))
//            {
//                return InventoryRenderType.NAUTILUS;
//            }
            else if (entityType.equals(EntityType.WOLF))
            {
                return InventoryRenderType.WOLF;
            }
            else if (entityType.equals(EntityType.HAPPY_GHAST))
            {
                return InventoryRenderType.HAPPY_GHAST;
            }
            // todo 1.21.10+
//			else if (entityType.equals(EntityType.COPPER_GOLEM))
//			{
//				return InventoryRenderType.COPPER_GOLEM;
//			}
            else if (entityType.equals(EntityType.VILLAGER) ||
                     entityType.equals(EntityType.ALLAY) ||
                     entityType.equals(EntityType.PILLAGER) ||
                     entityType.equals(EntityType.PIGLIN) ||
                     entityType.equals(EntityType.WANDERING_TRADER) ||
                     entityType.equals(EntityType.ZOMBIE_VILLAGER))
            {
                return InventoryRenderType.VILLAGER;
            }
            else if (entityType.equals(EntityType.PLAYER))
            {
                return InventoryRenderType.PLAYER;
            }
            else if (entityType.equals(EntityType.ARMOR_STAND))
            {
                return InventoryRenderType.ARMOR_STAND;
            }
            else if (nbt.contains(NbtKeys.ATTRIB) || nbt.contains(NbtKeys.EFFECTS) || nbt.contains(NbtKeys.FALL_FLYING))
            {
                return InventoryRenderType.LIVING_ENTITY;
            }
        }

        return InventoryRenderType.GENERIC;
    }

	/**
	 * Attempts to get the Inventory Type based on raw NBT tags.
	 * @param data
	 * @return
	 */
	@ApiStatus.Experimental
	public static InventoryOverlayType getInventoryTypeNew(@Nonnull CompoundData data)
	{
		BlockEntityType<?> blockType = DataBlockUtils.getBlockEntityType(data);

		if (blockType != null)
		{
			if (blockType.equals(BlockEntityType.SHULKER_BOX) ||
				blockType.equals(BlockEntityType.BARREL) ||
				blockType.equals(BlockEntityType.CHEST) ||
				blockType.equals(BlockEntityType.TRAPPED_CHEST))
			{
				if (data.contains(NbtKeys.ITEMS, Constants.NBT.TAG_LIST))
				{
					ListData list = data.getList(NbtKeys.ITEMS);

					if (list.size() > 27)
					{
						return InventoryOverlayType.FIXED_54;
					}
					else
					{
						int highSlot = -1;
						for (int i = 0; i < list.size(); i++)
						{
							CompoundData tag = list.getCompoundAt(i);
							int entry = tag.getByteOrDefault(NbtKeys.SLOT, (byte) 0) & 0xFF;
							if (entry >  highSlot)
							{
								highSlot = entry;
							}
						}
						if (highSlot > 27)
						{
							return InventoryOverlayType.FIXED_54;
						}
					}
				}

				return InventoryOverlayType.FIXED_27;
			}
			else if (blockType.equals(BlockEntityType.FURNACE) ||
					blockType.equals(BlockEntityType.BLAST_FURNACE) ||
					blockType.equals(BlockEntityType.SMOKER))
			{
				return InventoryOverlayType.FURNACE;
			}
			else if (blockType.equals(BlockEntityType.DISPENSER) ||
					blockType.equals(BlockEntityType.DROPPER))
			{
				return InventoryOverlayType.DISPENSER;
			}
			else if (blockType.equals(BlockEntityType.HOPPER))
			{
				return InventoryOverlayType.HOPPER;
			}
			else if (blockType.equals(BlockEntityType.BREWING_STAND))
			{
				return InventoryOverlayType.BREWING_STAND;
			}
			else if (blockType.equals(BlockEntityType.CRAFTER))
			{
				return InventoryOverlayType.CRAFTER;
			}
			else if (blockType.equals(BlockEntityType.DECORATED_POT) ||
					blockType.equals(BlockEntityType.JUKEBOX) ||
					blockType.equals(BlockEntityType.LECTERN))
			{
				return InventoryOverlayType.SINGLE_ITEM;
			}
			else if (blockType.equals(BlockEntityType.CHISELED_BOOKSHELF))
			{
				return InventoryOverlayType.BOOKSHELF;
			}
            else if (blockType.equals(BlockEntityType.BEEHIVE))
            {
                return InventoryOverlayType.BOOKSHELF;
            }
            // todo 1.21.10+
//			else if (blockType.equals(BlockEntityType.SHELF))
//			{
//				return InventoryOverlayType.WALL_SHELF;
//			}
			else if (blockType.equals(BlockEntityType.ENDER_CHEST))
			{
				return InventoryOverlayType.ENDER_CHEST;
			}
		}

		EntityType<?> entityType = DataEntityUtils.getEntityType(data);

		if (entityType != null)
		{
			if (entityType.equals(EntityType.CHEST_MINECART) ||
				entityType.equals(EntityType.ACACIA_CHEST_BOAT) ||
				entityType.equals(EntityType.BAMBOO_CHEST_RAFT) ||
				entityType.equals(EntityType.BIRCH_CHEST_BOAT) ||
				entityType.equals(EntityType.CHERRY_CHEST_BOAT) ||
				entityType.equals(EntityType.DARK_OAK_CHEST_BOAT) ||
				entityType.equals(EntityType.JUNGLE_CHEST_BOAT) ||
				entityType.equals(EntityType.MANGROVE_CHEST_BOAT) ||
				entityType.equals(EntityType.OAK_CHEST_BOAT) ||
				entityType.equals(EntityType.PALE_OAK_CHEST_BOAT) ||
//				entityType.equals(EntityTypes.POPLAR_CHEST_BOAT) ||
				entityType.equals(EntityType.SPRUCE_CHEST_BOAT))
			{
				return InventoryOverlayType.FIXED_27;
			}
			else if (entityType.equals(EntityType.HOPPER_MINECART))
			{
				return InventoryOverlayType.HOPPER;
			}
			else if (entityType.equals(EntityType.HORSE) ||
					 entityType.equals(EntityType.DONKEY) ||
					 entityType.equals(EntityType.MULE) ||
					 entityType.equals(EntityType.CAMEL) ||
					 entityType.equals(EntityType.SKELETON_HORSE) ||
//					 entityType.equals(EntityType.CAMEL_HUSK) ||
					 entityType.equals(EntityType.ZOMBIE_HORSE))
			{
				return InventoryOverlayType.HORSE;
			}
			else if (entityType.equals(EntityType.LLAMA) ||
					 entityType.equals(EntityType.TRADER_LLAMA))
			{
				return InventoryOverlayType.LLAMA;
			}
//			else if (entityType.equals(EntityType.NAUTILUS) ||
//					 entityType.equals(EntityType.ZOMBIE_NAUTILUS))
//			{
//				return InventoryOverlayType.NAUTILUS;
//			}
			else if (entityType.equals(EntityType.WOLF))
			{
				return InventoryOverlayType.WOLF;
			}
			// todo 26.2+
//			else if (entityType.equals(EntityType.SULFUR_CUBE))
//			{
//				return InventoryOverlayType.SULFUR_CUBE;
//			}
			else if (entityType.equals(EntityType.HAPPY_GHAST))
			{
				return InventoryOverlayType.HAPPY_GHAST;
			}
            // todo 1.21.10+
//			else if (entityType.equals(EntityType.COPPER_GOLEM))
//			{
//				return InventoryOverlayType.COPPER_GOLEM;
//			}
			else if (entityType.equals(EntityType.VILLAGER) ||
					 entityType.equals(EntityType.ALLAY) ||
					 entityType.equals(EntityType.PILLAGER) ||
					 entityType.equals(EntityType.PIGLIN) ||
					 entityType.equals(EntityType.WANDERING_TRADER) ||
					 entityType.equals(EntityType.ZOMBIE_VILLAGER))
			{
				return InventoryOverlayType.VILLAGER;
			}
			else if (entityType.equals(EntityType.PLAYER))
			{
				return InventoryOverlayType.PLAYER;
			}
			else if (entityType.equals(EntityType.ARMOR_STAND))
			{
				return InventoryOverlayType.ARMOR_STAND;
			}
			else if (data.containsLenient(NbtKeys.ATTRIB) || data.containsLenient(NbtKeys.EFFECTS) || data.containsLenient(NbtKeys.FALL_FLYING))
			{
				return InventoryOverlayType.LIVING_ENTITY;
			}
		}

		return InventoryOverlayType.GENERIC;
	}

    /**
     * Two-Way match to try to get the Best Inventory Type based on the INV Object, or NBT Tags.
     * @param inv
     * @param nbt
     * @return
     */
    public static InventoryRenderType getBestInventoryType(@Nonnull Inventory inv, @Nonnull NbtCompound nbt)
    {
        InventoryRenderType i = getInventoryType(inv);
        InventoryRenderType n = getInventoryType(nbt);

        // Don't use the NBT value if the INV result is FIXED_54.
	    if (i != n && (i == InventoryRenderType.GENERIC || i == InventoryRenderType.FIXED_27) &&
		    nbt.contains("id"))
        {
            return n;
        }

        return i;
    }

    /**
     * Three-Way match to try to get the Best Inventory Type based on the INV Object, NBT tags, or an Overlay Context.
     * @param inv
     * @param nbt
     * @param ctx
     * @return
     */
    public static InventoryRenderType getBestInventoryType(@Nullable Inventory inv, @Nonnull NbtCompound nbt, Context ctx)
    {
        InventoryRenderType i = getInventoryType(inv);
        InventoryRenderType n = getInventoryType(nbt);

        // Don't use the NBT value if the INV result is FIXED_54.
        if (i != n && i == InventoryRenderType.GENERIC)
        {
            if (n != ctx.type() && ctx.type() != InventoryRenderType.GENERIC)
            {
                return ctx.type();
            }

            return n;
        }

        return i;
    }

	/**
	 * Two-Way match to try to get the Best Inventory Type based on the INV Object, or NBT Tags.
	 * @param inv
	 * @param data
	 * @return
	 */
	@ApiStatus.Experimental
	public static InventoryOverlayType getBestInventoryTypeNew(@Nonnull Inventory inv, @Nonnull CompoundData data)
	{
		InventoryOverlayType i = getInventoryTypeNew(inv);
		InventoryOverlayType n = getInventoryTypeNew(data);

		// Don't use the NBT value if the INV result is FIXED_54.
		if (i != n && (i == InventoryOverlayType.GENERIC || i == InventoryOverlayType.FIXED_27) &&
			data.contains("id", Constants.NBT.TAG_STRING))
		{
			return n;
		}

		return i;
	}

	/**
	 * Three-Way match to try to get the Best Inventory Type based on the INV Object, NBT tags, or an Overlay Context.
	 * @param inv
	 * @param data
	 * @param ctx
	 * @return
	 */
	@ApiStatus.Experimental
	public static InventoryOverlayType getBestInventoryTypeNew(@Nullable Inventory inv, @Nonnull CompoundData data, InventoryOverlayContext ctx)
	{
		InventoryOverlayType i = getInventoryTypeNew(inv);
		InventoryOverlayType n = getInventoryTypeNew(data);

		// Don't use the NBT value if the INV result is FIXED_54.
		if (i != n && i == InventoryOverlayType.GENERIC)
		{
			if (n != ctx.type() && ctx.type() != InventoryOverlayType.GENERIC)
			{
				return ctx.type();
			}

			return n;
		}

		return i;
	}

	/**
     * Returns the instance of the shared/temporary properties instance,
     * with the values set for the type of inventory provided.
     * Don't hold on to the instance, as the values will mutate when this
     * method is called again!
     * @param type ()
     * @param totalSlots ()
     * @return ()
     */
    public static InventoryProperties getInventoryPropsTemp(InventoryRenderType type, int totalSlots)
    {
        // Default slotsPerARow is only used for Bundles
        return getInventoryPropsTemp(type, totalSlots, 9);
    }

    /**
     * Returns the instance of the shared/temporary properties instance,
     * with the values set for the type of inventory provided.
     * Don't hold on to the instance, as the values will mutate when this
     * method is called again!
     * @param type ()
     * @param totalSlots ()
     * @param slotsPerARow ()
     * @return
     */
    public static InventoryProperties getInventoryPropsTemp(InventoryRenderType type, int totalSlots, int slotsPerARow)
    {
        INV_PROPS_TEMP.totalSlots = totalSlots;

        if (type == InventoryRenderType.FURNACE)
        {
            INV_PROPS_TEMP.slotsPerRow = 1;
            INV_PROPS_TEMP.slotOffsetX = 0;
            INV_PROPS_TEMP.slotOffsetY = 0;
            INV_PROPS_TEMP.width = 96;
            INV_PROPS_TEMP.height = 68;
        }
        else if (type == InventoryRenderType.BREWING_STAND)
        {
            INV_PROPS_TEMP.slotsPerRow = 9;
            INV_PROPS_TEMP.slotOffsetX = 0;
            INV_PROPS_TEMP.slotOffsetY = 0;
            //INV_PROPS_TEMP.width = 127;
            INV_PROPS_TEMP.width = 109;
            INV_PROPS_TEMP.height = 72;
        }
        else if (type == InventoryRenderType.CRAFTER || type == InventoryRenderType.DISPENSER)
        {
            INV_PROPS_TEMP.slotsPerRow = 3;
            INV_PROPS_TEMP.slotOffsetX = 8;
            INV_PROPS_TEMP.slotOffsetY = 8;
            INV_PROPS_TEMP.width = 68;
            INV_PROPS_TEMP.height = 68;
        }
        else if (type == InventoryRenderType.HORSE || type == InventoryRenderType.LLAMA ||
                 type == InventoryRenderType.WOLF || type == InventoryRenderType.COPPER_GOLEM ||
                 type == InventoryRenderType.HAPPY_GHAST || type == InventoryRenderType.NAUTILUS)
        {
            INV_PROPS_TEMP.slotsPerRow = Math.max(1, totalSlots / 3);
            INV_PROPS_TEMP.slotOffsetX = 8;
            INV_PROPS_TEMP.slotOffsetY = 8;
            INV_PROPS_TEMP.width = totalSlots * 18 / 3 + 14;
            INV_PROPS_TEMP.height = 68;
        }
        else if (type == InventoryRenderType.HOPPER)
        {
            INV_PROPS_TEMP.slotsPerRow = 5;
            INV_PROPS_TEMP.slotOffsetX = 8;
            INV_PROPS_TEMP.slotOffsetY = 8;
            INV_PROPS_TEMP.width = 105;
            INV_PROPS_TEMP.height = 32;
        }
        else if (type == InventoryRenderType.VILLAGER)
        {
            INV_PROPS_TEMP.slotsPerRow = 2;
            INV_PROPS_TEMP.slotOffsetX = 8;
            INV_PROPS_TEMP.slotOffsetY = 8;
            INV_PROPS_TEMP.width = 50;
            INV_PROPS_TEMP.height = 86;
        }
        else if (type == InventoryRenderType.SINGLE_ITEM)
        {
            INV_PROPS_TEMP.slotsPerRow = 1;
            INV_PROPS_TEMP.slotOffsetX = 8;
            INV_PROPS_TEMP.slotOffsetY = 8;
            INV_PROPS_TEMP.width = 32;
            INV_PROPS_TEMP.height = 32;
        }
        else if (type == InventoryRenderType.BOOKSHELF)
        {
            INV_PROPS_TEMP.slotsPerRow = 3;
            INV_PROPS_TEMP.slotOffsetX = 8;
            INV_PROPS_TEMP.slotOffsetY = 8;
            INV_PROPS_TEMP.width = 68;
            INV_PROPS_TEMP.height = 50;
            INV_PROPS_TEMP.totalSlots = 6;
        }
        else if (type == InventoryRenderType.WALL_SHELF)
        {
            INV_PROPS_TEMP.slotsPerRow = 3;
            INV_PROPS_TEMP.slotOffsetX = 8;
            INV_PROPS_TEMP.slotOffsetY = 8;
            INV_PROPS_TEMP.width = 68;
            INV_PROPS_TEMP.height = 50;
            INV_PROPS_TEMP.totalSlots = 3;
        }
        else if (type == InventoryRenderType.BUNDLE)
        {
            INV_PROPS_TEMP.slotsPerRow = slotsPerARow != 9 ? MathUtils.clamp(slotsPerARow, 6, 9) : 9;
            INV_PROPS_TEMP.slotOffsetX = 8;
            INV_PROPS_TEMP.slotOffsetY = 8;
            int rows = (int) (Math.ceil((double) totalSlots / (double) INV_PROPS_TEMP.slotsPerRow));
            INV_PROPS_TEMP.width = Math.min(INV_PROPS_TEMP.slotsPerRow, totalSlots) * 18 + 14;
            INV_PROPS_TEMP.height = rows * 18 + 14;
            INV_PROPS_TEMP.totalSlots = rows * INV_PROPS_TEMP.slotsPerRow;
        }
        else
        {
            if (type == InventoryRenderType.FIXED_27 || type == InventoryRenderType.PLAYER || type == InventoryRenderType.ENDER_CHEST)
            {
                totalSlots = 27;
            }
            else if (type == InventoryRenderType.FIXED_54)
            {
                totalSlots = 54;
            }

            INV_PROPS_TEMP.slotsPerRow = 9;
            INV_PROPS_TEMP.slotOffsetX = 8;
            INV_PROPS_TEMP.slotOffsetY = 8;
            int rows = (int) (Math.ceil((double) totalSlots / (double) INV_PROPS_TEMP.slotsPerRow));
            INV_PROPS_TEMP.width = Math.min(INV_PROPS_TEMP.slotsPerRow, totalSlots) * 18 + 14;
            INV_PROPS_TEMP.height = rows * 18 + 14;
        }

        return INV_PROPS_TEMP;
    }

	/**
	 * Returns the instance of the shared/temporary properties instance,
	 * with the values set for the type of inventory provided.
	 * Don't hold on to the instance, as the values will mutate when this
	 * method is called again!
	 * @param type ()
	 * @param totalSlots ()
	 * @return ()
	 */
	@ApiStatus.Experimental
	public static InventoryProperties getInventoryPropsTempNew(InventoryOverlayType type, int totalSlots)
	{
		// Default slotsPerARow is only used for Bundles
		return getInventoryPropsTempNew(type, totalSlots, 9);
	}

	/**
	 * Returns the instance of the shared/temporary properties instance,
	 * with the values set for the type of inventory provided.
	 * Don't hold on to the instance, as the values will mutate when this
	 * method is called again!
	 * @param type ()
	 * @param totalSlots ()
	 * @param slotsPerARow ()
	 * @return
	 */
	@ApiStatus.Experimental
	public static InventoryProperties getInventoryPropsTempNew(InventoryOverlayType type, int totalSlots, int slotsPerARow)
	{
		INV_PROPS_TEMP.totalSlots = totalSlots;

		if (type == InventoryOverlayType.FURNACE)
		{
			INV_PROPS_TEMP.slotsPerRow = 1;
			INV_PROPS_TEMP.slotOffsetX = 0;
			INV_PROPS_TEMP.slotOffsetY = 0;
			INV_PROPS_TEMP.width = 96;
			INV_PROPS_TEMP.height = 68;
		}
		else if (type == InventoryOverlayType.BREWING_STAND)
		{
			INV_PROPS_TEMP.slotsPerRow = 9;
			INV_PROPS_TEMP.slotOffsetX = 0;
			INV_PROPS_TEMP.slotOffsetY = 0;
			//INV_PROPS_TEMP.width = 127;
			INV_PROPS_TEMP.width = 109;
			INV_PROPS_TEMP.height = 72;
		}
		else if (type == InventoryOverlayType.CRAFTER || type == InventoryOverlayType.DISPENSER)
		{
			INV_PROPS_TEMP.slotsPerRow = 3;
			INV_PROPS_TEMP.slotOffsetX = 8;
			INV_PROPS_TEMP.slotOffsetY = 8;
			INV_PROPS_TEMP.width = 68;
			INV_PROPS_TEMP.height = 68;
		}
		else if (type == InventoryOverlayType.HORSE || type == InventoryOverlayType.LLAMA ||
				 type == InventoryOverlayType.WOLF || type == InventoryOverlayType.COPPER_GOLEM ||
                 type == InventoryOverlayType.NAUTILUS || type == InventoryOverlayType.HAPPY_GHAST)
		{
			INV_PROPS_TEMP.slotsPerRow = Math.max(1, totalSlots / 3);
			INV_PROPS_TEMP.slotOffsetX = 8;
			INV_PROPS_TEMP.slotOffsetY = 8;
			INV_PROPS_TEMP.width = totalSlots * 18 / 3 + 14;
			INV_PROPS_TEMP.height = 68;
		}
		else if (type == InventoryOverlayType.HOPPER)
		{
			INV_PROPS_TEMP.slotsPerRow = 5;
			INV_PROPS_TEMP.slotOffsetX = 8;
			INV_PROPS_TEMP.slotOffsetY = 8;
			INV_PROPS_TEMP.width = 105;
			INV_PROPS_TEMP.height = 32;
		}
		else if (type == InventoryOverlayType.VILLAGER)
		{
			INV_PROPS_TEMP.slotsPerRow = 2;
			INV_PROPS_TEMP.slotOffsetX = 8;
			INV_PROPS_TEMP.slotOffsetY = 8;
			INV_PROPS_TEMP.width = 50;
			INV_PROPS_TEMP.height = 86;
		}
		else if (type == InventoryOverlayType.SINGLE_ITEM)
		{
			INV_PROPS_TEMP.slotsPerRow = 1;
			INV_PROPS_TEMP.slotOffsetX = 8;
			INV_PROPS_TEMP.slotOffsetY = 8;
			INV_PROPS_TEMP.width = 32;
			INV_PROPS_TEMP.height = 32;
		}
		else if (type == InventoryOverlayType.BOOKSHELF)
		{
			INV_PROPS_TEMP.slotsPerRow = 3;
			INV_PROPS_TEMP.slotOffsetX = 8;
			INV_PROPS_TEMP.slotOffsetY = 8;
			INV_PROPS_TEMP.width = 68;
			INV_PROPS_TEMP.height = 50;
			INV_PROPS_TEMP.totalSlots = 6;
		}
		else if (type == InventoryOverlayType.WALL_SHELF)
		{
			INV_PROPS_TEMP.slotsPerRow = 3;
			INV_PROPS_TEMP.slotOffsetX = 8;
			INV_PROPS_TEMP.slotOffsetY = 8;
			INV_PROPS_TEMP.width = 68;
			INV_PROPS_TEMP.height = 50;
			INV_PROPS_TEMP.totalSlots = 3;
		}
		else if (type == InventoryOverlayType.BUNDLE)
		{
			INV_PROPS_TEMP.slotsPerRow = slotsPerARow != 9 ? MathUtils.clamp(slotsPerARow, 6, 9) : 9;
			INV_PROPS_TEMP.slotOffsetX = 8;
			INV_PROPS_TEMP.slotOffsetY = 8;
			int rows = (int) (Math.ceil((double) totalSlots / (double) INV_PROPS_TEMP.slotsPerRow));
			INV_PROPS_TEMP.width = Math.min(INV_PROPS_TEMP.slotsPerRow, totalSlots) * 18 + 14;
			INV_PROPS_TEMP.height = rows * 18 + 14;
			INV_PROPS_TEMP.totalSlots = rows * INV_PROPS_TEMP.slotsPerRow;
		}
		else
		{
			if (type == InventoryOverlayType.FIXED_27 || type == InventoryOverlayType.PLAYER || type == InventoryOverlayType.ENDER_CHEST)
			{
				totalSlots = 27;
			}
			else if (type == InventoryOverlayType.FIXED_54)
			{
				totalSlots = 54;
			}

			INV_PROPS_TEMP.slotsPerRow = 9;
			INV_PROPS_TEMP.slotOffsetX = 8;
			INV_PROPS_TEMP.slotOffsetY = 8;
			int rows = (int) (Math.ceil((double) totalSlots / (double) INV_PROPS_TEMP.slotsPerRow));
			INV_PROPS_TEMP.width = Math.min(INV_PROPS_TEMP.slotsPerRow, totalSlots) * 18 + 14;
			INV_PROPS_TEMP.height = rows * 18 + 14;
		}

		return INV_PROPS_TEMP;
	}

    /**
     * Supports lockable Crafter Slots
     * @param type
     * @param inv
     * @param startX
     * @param startY
     * @param slotsPerRow
     * @param startSlot
     * @param maxSlots
     * @param mc
     * @param drawContext
     */
    public static void renderInventoryStacks(DrawContext drawContext, InventoryRenderType type, Inventory inv, int startX, int startY, int slotsPerRow, int startSlot, int maxSlots, MinecraftClient mc, double mouseX, double mouseY)
    {
        renderInventoryStacks(drawContext, type, inv, startX, startY, slotsPerRow, startSlot, maxSlots, Set.of(), mc, mouseX, mouseY);
    }

	/**
	 * Supports lockable Crafter Slots
	 * @param type
	 * @param inv
	 * @param startX
	 * @param startY
	 * @param slotsPerRow
	 * @param startSlot
	 * @param maxSlots
	 * @param mc
	 * @param drawContext
	 */
	@ApiStatus.Experimental
	public static void renderInventoryStacksNew(DrawContext drawContext, InventoryOverlayType type, Inventory inv, int startX, int startY, int slotsPerRow, int startSlot, int maxSlots, MinecraftClient mc, double mouseX, double mouseY)
	{
		renderInventoryStacksNew(drawContext, type, inv, startX, startY, slotsPerRow, startSlot, maxSlots, Set.of(), mc, mouseX, mouseY);
	}

    public static void renderInventoryStacks(DrawContext drawContext, InventoryRenderType type, Inventory inv, int startX, int startY, int slotsPerRow, int startSlot, int maxSlots, MinecraftClient mc)
    {
        renderInventoryStacks(drawContext, type, inv, startX, startY, slotsPerRow, startSlot, maxSlots, Set.of(), mc, 0, 0);
    }

    public static void renderInventoryStacks(DrawContext drawContext, InventoryRenderType type, Inventory inv, int startX, int startY, int slotsPerRow, int startSlot, int maxSlots, Set<Integer> disabledSlots, MinecraftClient mc)
    {
        renderInventoryStacks(drawContext, type, inv, startX, startY, slotsPerRow, startSlot, maxSlots, disabledSlots, mc, 0, 0);
    }

	/**
     * Render the Inventory Stacks.  Now Supports Lockable Crafter Slots.
     *
     * @param type
     * @param inv
     * @param startX
     * @param startY
     * @param slotsPerRow
     * @param startSlot
     * @param maxSlots
     * @param disabledSlots  (Locked Crafter Slots as a numbered Set)
     * @param mc
     * @param drawContext
     * @param mouseX
     * @param mouseY
     */
    public static void renderInventoryStacks(DrawContext drawContext, InventoryRenderType type, Inventory inv, int startX, int startY, int slotsPerRow, int startSlot, int maxSlots, Set<Integer> disabledSlots, MinecraftClient mc, double mouseX, double mouseY)
    {
        if (inv == null)
        {
            // Only so this doesn't crash if inv was set to null
            inv = new SimpleInventory(maxSlots > 0 ? maxSlots : INV_PROPS_TEMP.totalSlots);
        }

        if (type == InventoryRenderType.FURNACE)
        {
            renderStackAt(drawContext, inv.getStack(0), startX + 8, startY + 8, 1, mc, mouseX, mouseY);
            renderStackAt(drawContext, inv.getStack(1), startX + 8, startY + 44, 1, mc, mouseX, mouseY);
            renderStackAt(drawContext, inv.getStack(2), startX + 68, startY + 26, 1, mc, mouseX, mouseY);
        }
        else if (type == InventoryRenderType.BREWING_STAND)
        {
            renderStackAt(drawContext, inv.getStack(0), startX + 47, startY + 42, 1, mc, mouseX, mouseY);
            renderStackAt(drawContext, inv.getStack(1), startX + 70, startY + 49, 1, mc, mouseX, mouseY);
            renderStackAt(drawContext, inv.getStack(2), startX + 93, startY + 42, 1, mc, mouseX, mouseY);
            renderStackAt(drawContext, inv.getStack(3), startX + 70, startY + 8, 1, mc, mouseX, mouseY);
            renderStackAt(drawContext, inv.getStack(4), startX + 8, startY + 8, 1, mc, mouseX, mouseY);
        }
        else
        {
            if (maxSlots < 0)
            {
                maxSlots = inv.size();
            }

//            LOGGER.debug("renderInventoryStacks: slotsPerRow [{}], startSlot [{}], maxSlots [{}]", slotsPerRow, startSlot, maxSlots);

            renderItemStacks(drawContext, inv, startX, startY, slotsPerRow, startSlot, maxSlots, disabledSlots, mc, mouseX, mouseY);
        }

        renderHoveredStack(drawContext, mc, mouseX, mouseY);
    }

	/**
	 * Render the Inventory Stacks.  Now Supports Lockable Crafter Slots.
	 *
	 * @param type
	 * @param inv
	 * @param startX
	 * @param startY
	 * @param slotsPerRow
	 * @param startSlot
	 * @param maxSlots
	 * @param disabledSlots  (Locked Crafter Slots as a numbered Set)
	 * @param mc
	 * @param drawContext
	 * @param mouseX
	 * @param mouseY
	 */
	@ApiStatus.Experimental
	public static void renderInventoryStacksNew(DrawContext drawContext, InventoryOverlayType type, Inventory inv, int startX, int startY, int slotsPerRow, int startSlot, int maxSlots, Set<Integer> disabledSlots, MinecraftClient mc, double mouseX, double mouseY)
	{
		if (inv == null)
		{
			// Only so this doesn't crash if inv was set to null
			inv = new SimpleInventory(maxSlots > 0 ? maxSlots : INV_PROPS_TEMP.totalSlots);
		}

		if (type == InventoryOverlayType.FURNACE)
		{
			renderStackAt(drawContext, inv.getStack(0), startX + 8, startY + 8, 1, mc, mouseX, mouseY);
			renderStackAt(drawContext, inv.getStack(1), startX + 8, startY + 44, 1, mc, mouseX, mouseY);
			renderStackAt(drawContext, inv.getStack(2), startX + 68, startY + 26, 1, mc, mouseX, mouseY);
		}
		else if (type == InventoryOverlayType.BREWING_STAND)
		{
			renderStackAt(drawContext, inv.getStack(0), startX + 47, startY + 42, 1, mc, mouseX, mouseY);
			renderStackAt(drawContext, inv.getStack(1), startX + 70, startY + 49, 1, mc, mouseX, mouseY);
			renderStackAt(drawContext, inv.getStack(2), startX + 93, startY + 42, 1, mc, mouseX, mouseY);
			renderStackAt(drawContext, inv.getStack(3), startX + 70, startY + 8, 1, mc, mouseX, mouseY);
			renderStackAt(drawContext, inv.getStack(4), startX + 8, startY + 8, 1, mc, mouseX, mouseY);
		}
		else
		{
			if (maxSlots < 0)
			{
				maxSlots = inv.size();
			}

//            LOGGER.debug("renderInventoryStacks: slotsPerRow [{}], startSlot [{}], maxSlots [{}]", slotsPerRow, startSlot, maxSlots);

			renderItemStacks(drawContext, inv, startX, startY, slotsPerRow, startSlot, maxSlots, disabledSlots, mc, mouseX, mouseY);
		}

		renderHoveredStack(drawContext, mc, mouseX, mouseY);
	}

	public static void renderInventoryStacks(DrawContext ctx, InventoryOverlayType type, ImmutableList<InventoryOverlaySlot> slots, int startX, int startY, int slotsPerRow, int startSlot, int maxSlots, MinecraftClient mc, double mouseX, double mouseY)
	{
		if (slots == null || slots.isEmpty())
		{
			// Only so this doesn't crash if inv was set to null
			int totalSlots = maxSlots > 0 ? maxSlots : INV_PROPS_TEMP.totalSlots;
			ImmutableList.Builder<InventoryOverlaySlot> builder = ImmutableList.builder();

			for (int i = 0; i < totalSlots; i++)
			{
				builder.add(InventoryOverlaySlot.EMPTY);
			}

			slots = builder.build();
		}

		if (type == InventoryOverlayType.FURNACE && slots.size() >= 3)
		{
			renderBatchedSlotAt(ctx, slots.get(0), startX + 8, startY + 8, mc, mouseX, mouseY);
			renderBatchedSlotAt(ctx, slots.get(1), startX + 8, startY + 44, mc, mouseX, mouseY);
			renderBatchedSlotAt(ctx, slots.get(2), startX + 68, startY + 26, mc, mouseX, mouseY);
		}
		else if (type == InventoryOverlayType.BREWING_STAND && slots.size() >= 5)
		{
			renderBatchedSlotAt(ctx, slots.get(0), startX + 47, startY + 42, mc, mouseX, mouseY);
			renderBatchedSlotAt(ctx, slots.get(1), startX + 70, startY + 49, mc, mouseX, mouseY);
			renderBatchedSlotAt(ctx, slots.get(2), startX + 93, startY + 42, mc, mouseX, mouseY);
			renderBatchedSlotAt(ctx, slots.get(3), startX + 70, startY +  8, mc, mouseX, mouseY);
			renderBatchedSlotAt(ctx, slots.get(4), startX +  8, startY +  8, mc, mouseX, mouseY);
		}
		else
		{
			if (maxSlots < 0)
			{
				maxSlots = slots.size();
			}

			renderItemStacks(ctx, slots, startX, startY, slotsPerRow, startSlot, maxSlots, mc, mouseX, mouseY);
		}

		renderHoveredStack(ctx, mc, mouseX, mouseY);
	}

    public static void renderEquipmentStacks(DrawContext drawContext, LivingEntity entity, int x, int y, MinecraftClient mc)
    {
        renderEquipmentStacks(drawContext, entity, x, y, mc, 0, 0);
    }

    public static void renderEquipmentStacks(DrawContext drawContext, LivingEntity entity, int x, int y, MinecraftClient mc, double mouseX, double mouseY)
    {
        for (int i = 0, xOff = 7, yOff = 7; i < 4; ++i, yOff += 18)
        {
            final EquipmentSlot eqSlot = VALID_EQUIPMENT_SLOTS[i];
            ItemStack stack = entity.getEquippedStack(eqSlot);

            if (stack.isEmpty() == false)
            {
                renderStackAt(drawContext, stack.copy(), x + xOff + 1, y + yOff + 1, 1, mc, mouseX, mouseY);
            }
        }

        ItemStack stack = entity.getEquippedStack(EquipmentSlot.MAINHAND);

        if (stack.isEmpty() == false)
        {
            renderStackAt(drawContext, stack.copy(), x + 28, y + 2 * 18 + 7 + 1, 1, mc, mouseX, mouseY);
        }

        stack = entity.getEquippedStack(EquipmentSlot.OFFHAND);

        if (stack.isEmpty() == false)
        {
            renderStackAt(drawContext, stack.copy(), x + 28, y + 3 * 18 + 7 + 1, 1, mc, mouseX, mouseY);
        }

	    renderHoveredStack(drawContext, mc, mouseX, mouseY);
    }

	public static void renderItemStacks(DrawContext drawContext, Inventory inv, int startX, int startY, int slotsPerRow, int startSlot, int maxSlots, MinecraftClient mc, double mouseX, double mouseY)
	{
		renderItemStacks(drawContext, inv, startX, startY, slotsPerRow, startSlot, maxSlots, Set.of(), mc, mouseX, mouseY);
	}

	/**
	 * Renders a Container.  Now supports Lockable Crafter Slots.
	 *
	 * @param drawContext   ()
	 * @param inv           ()
	 * @param startX        ()
	 * @param startY        ()
	 * @param slotsPerRow   ()
	 * @param startSlot     ()
	 * @param maxSlots      ()
	 * @param disabledSlots (Locked Crafter Slots as a numbered Set)
	 */
	public static void renderItemStacks(DrawContext drawContext, Inventory inv, int startX, int startY, int slotsPerRow, int startSlot, int maxSlots, Set<Integer> disabledSlots, MinecraftClient mc, double mouseX, double mouseY)
	{
		final int slots = inv.size();
		int x = startX;
		int y = startY;

		if (maxSlots < 0)
		{
			maxSlots = slots;
		}

//		if (MaLiLibReference.DEBUG_MODE)
//		{
//			MaLiLib.LOGGER.error("renderItemStacks(inv): maxSlots: [{}], inv.size(): [{}], disabledSlots: [{}]", maxSlots, inv.size(), disabledSlots.toString());
//		}

		for (int slot = startSlot, i = 0; slot < slots && i < maxSlots; )
		{
			for (int column = 0; column < slotsPerRow && slot < slots && i < maxSlots; ++column, ++slot, ++i)
			{
				ItemStack stack = inv.getStack(slot).copy();

//				if (MaLiLibReference.DEBUG_MODE)
//				{
//					MaLiLib.LOGGER.warn("renderItemStacks(inv): SLOT[{}]: stack: [{}], hasDisabled: [{}]", slot, stack.toString(), disabledSlots.contains(slot));
//				}

				if (disabledSlots.contains(slot))
				{
					// Requires -1 offset, because locked texture is 18 x 18.
					renderLockedSlotAt(drawContext, x - 1, y - 1, 1, mouseX, mouseY);
				}
				else if (!stack.isEmpty())
				{
					renderStackAt(drawContext, stack, x, y, 1, mc, mouseX, mouseY);
				}

				x += 18;
			}

			x = startX;
			y += 18;
		}
	}

	public static void renderItemStacks(DrawContext drawContext, DefaultedList<@NotNull ItemStack> items, int startX, int startY, int slotsPerRow, int startSlot, int maxSlots, MinecraftClient mc, double mouseX, double mouseY)
	{
		renderItemStacks(drawContext, items, startX, startY, slotsPerRow, startSlot, maxSlots, Set.of(), mc, mouseX, mouseY);
	}

	/**
     * Renders an ItemList.  Now supports Lockable Crafter Slots.
     *
     * @param items
     * @param startX
     * @param startY
     * @param slotsPerRow
     * @param startSlot
     * @param maxSlots
     * @param disabledSlots  (Locked Crafter Slots as a numbered Set)
     * @param drawContext
     */
    public static void renderItemStacks(DrawContext drawContext, DefaultedList<@NotNull ItemStack> items, int startX, int startY, int slotsPerRow, int startSlot, int maxSlots, Set<Integer> disabledSlots, MinecraftClient mc, double mouseX, double mouseY)
    {
        final int slots = items.size();
        int x = startX;
        int y = startY;

        if (maxSlots < 0)
        {
            maxSlots = slots;
        }

//	    if (MaLiLibReference.DEBUG_MODE)
//	    {
//		    MaLiLib.LOGGER.error("renderItemStacks(items): maxSlots: [{}], items.size(): [{}], disabledSlots: [{}]", maxSlots, items.size(), disabledSlots.toString());
//	    }

	    for (int slot = startSlot, i = 0; slot < slots && i < maxSlots;)
        {
            for (int column = 0; column < slotsPerRow && slot < slots && i < maxSlots; ++column, ++slot, ++i)
            {
                ItemStack stack = items.get(slot).copy();

//				if (MaLiLibReference.DEBUG_MODE)
//				{
//					MaLiLib.LOGGER.warn("renderItemStacks(items): SLOT[{}]: stack: [{}], hasDisabled: [{}]", slot, stack.toString(), disabledSlots.contains(slot));
//				}

                if (disabledSlots.contains(slot))
                {
                    // Requires -1 offset, because locked texture is 18 x 18.
                    renderLockedSlotAt(drawContext, x - 1, y - 1, 1, mouseX, mouseY);
                }
                else if (!stack.isEmpty())
                {
                    renderStackAt(drawContext, stack, x, y, 1, mc, mouseX, mouseY);
                }

                x += 18;
            }

            x = startX;
            y += 18;
        }
    }

	/**
	 * Renders an InventoryOverlaySlot List.
	 *
	 * @param drawContext ()
	 * @param items ()
	 * @param startX ()
	 * @param startY ()
	 * @param slotsPerRow ()
	 * @param startSlot ()
	 * @param maxSlots ()
	 */
	public static void renderItemStacks(DrawContext drawContext, ImmutableList<InventoryOverlaySlot> items, int startX, int startY, int slotsPerRow, int startSlot, int maxSlots, MinecraftClient mc, double mouseX, double mouseY)
	{
		final int slots = items.size();
		int x = startX;
		int y = startY;

		if (maxSlots < 0)
		{
			maxSlots = slots;
		}

//		if (MaLiLibReference.DEBUG_MODE)
//		{
//			MaLiLib.LOGGER.error("renderItemStacks(): maxSlots: [{}], items.size(): [{}]", maxSlots, items.size());
//		}

		for (int slot = startSlot, i = 0; slot < slots && i < maxSlots;)
		{
			for (int column = 0; column < slotsPerRow && slot < slots && i < maxSlots; ++column, ++slot, ++i)
			{
				InventoryOverlaySlot entry = items.get(slot);

//				if (MaLiLibReference.DEBUG_MODE)
//				{
//					MaLiLib.LOGGER.warn("renderItemStacks(): Slot[{}]; entry: [{}]", slot, entry.toString());
//				}

				renderBatchedSlotAt(drawContext, entry, x, y, mc, mouseX, mouseY);
				x += 18;
			}

			x = startX;
			y += 18;
		}
	}

	public static void renderBatchedSlotAt(DrawContext drawContext, InventoryOverlaySlot slot, int x, int y, MinecraftClient mc, double mouseX, double mouseY)
	{
		renderBatchedSlotAt(drawContext, slot, x, y, 1.0f, mc, mouseX, mouseY);
	}

	public static void renderBatchedSlotAt(DrawContext drawContext, InventoryOverlaySlot slot, int x, int y, float scale, MinecraftClient mc)
	{
		renderBatchedSlotAt(drawContext, slot, x, y, scale, mc, 0, 0);
	}

	public static void renderBatchedSlotAt(DrawContext drawContext, InventoryOverlaySlot slot, int x, int y, float scale, MinecraftClient mc, double mouseX, double mouseY)
	{
		int size = 16;      // slot Size

		// Render behind the Item (Checks whether it's enabled)
		slot.renderBackgroundHighlightAt(drawContext, x, y, (int) (size * scale));

		if (slot.locked())
		{
			slot.renderLockedSlotAt(drawContext, x - 1, y - 1, scale);
		}
		else if (!slot.stack().isEmpty())
		{
			slot.renderStackAt(drawContext, x, y, scale, mc);
		}

		// Render Over the Item (Checks whether it's enabled)
		slot.renderForegroundHighlightAt(drawContext, x, y, (int) (size * scale));


		if (mouseX >= x && mouseX < x + (size * scale) && mouseY >= y && mouseY < y + (size * scale))
		{
			if (slot.stack().isEmpty())
			{
				hoveredStack = null;
			}
			else
			{
				hoveredStack = slot.stack().copy();
			}
		}
	}

	public static void renderHighlightAt(DrawContext drawContext, int x, int y, int size, Color4f color)
	{
		renderHighlightAt(drawContext, x, y, size, color, false, null);
	}

	public static void renderHighlightAt(DrawContext drawContext, int x, int y, int size, Color4f color, boolean border)
	{
		// 18x18 Slot with a Colored inset
		renderHighlightAt(drawContext, x, y, size, color, border, null);
	}

	public static void renderHighlightAt(DrawContext drawContext, int x, int y, int size, Color4f color, boolean border, @Nullable Color4f borderColor)
	{
		// 18x18 Slot with a colored inset, and optional border
		if (border)
		{
			RenderUtils.drawRect(drawContext, x + 1, y + 1, size - 2, size - 2, color.getIntValue());

			if (borderColor != null)
			{
				RenderUtils.drawOutline(drawContext, x, y, size, size, 1, borderColor.getIntValue() | 0xFF000000);
			}
			else
			{
				RenderUtils.drawOutline(drawContext, x, y, size, size, 1, color.getIntValue() | 0xFF000000);
			}
		}
		else
		{
			RenderUtils.drawRect(drawContext, x, y, size, size, color.getIntValue());
		}
	}

    public static void renderStackAt(DrawContext drawContext, ItemStack stack, float x, float y, float scale, MinecraftClient mc, double mouseX, double mouseY)
    {
        Matrix3x2fStack matrixStack = drawContext.getMatrices();

        matrixStack.pushMatrix();
        matrixStack.translate(x, y);
        matrixStack.scale(scale, scale);

//        RenderUtils.enableDiffuseLightingGui3D();
//        color = Colors.WHITE;
        drawContext.drawItem(stack.copy(), 0, 0);
        drawContext.drawStackOverlay(mc.textRenderer, stack.copy(), 0, 0);

        matrixStack.popMatrix();

        if (mouseX >= x && mouseX < x + 16 * scale && mouseY >= y && mouseY < y + 16 * scale)
        {
            hoveredStack = stack.copy();
        }
    }

    /**
     * Render's a locked Crafter Slot at the specified location.
     *
     * @param x
     * @param y
     * @param scale
     * @param drawContext
     * @param mouseX
     * @param mouseY
     */
    public static void renderLockedSlotAt(DrawContext drawContext, float x, float y, float scale, double mouseX, double mouseY)
    {
        Matrix3x2fStack matrixStack = drawContext.getMatrices();
        int color;

        matrixStack.pushMatrix();
        matrixStack.translate(x, y);
        matrixStack.scale(scale, scale);

//        RenderUtils.enableDiffuseLightingGui3D();
        color = Colors.WHITE;
        drawContext.drawGuiTexture(RenderPipelines.GUI_TEXTURED, TEXTURE_LOCKED_SLOT, 0, 0, 18, 18, color);
        matrixStack.popMatrix();

        if (mouseX >= x && mouseX < x + 16 * scale && mouseY >= y && mouseY < y + 16 * scale)
        {
            hoveredStack = null;
        }
    }

    public static void renderBackgroundSlotAt(DrawContext drawContext, Identifier texture, float x, float y)
    {
        renderBackgroundSlotAt(drawContext, texture, x, y, 0.9f, 0, 0);
    }

    public static void renderBackgroundSlotAt(DrawContext drawContext, Identifier texture, float x, float y, float scale, double mouseX, double mouseY)
    {
        Matrix3x2fStack matrixStack = drawContext.getMatrices();
        int color;

        matrixStack.pushMatrix();
        matrixStack.translate(x, y);
        matrixStack.scale(scale, scale);

//        RenderUtils.enableDiffuseLightingGui3D();
        color = Colors.WHITE;
        drawContext.drawGuiTexture(RenderPipelines.GUI_TEXTURED, texture, 0, 0, 18, 18, color);

        matrixStack.popMatrix();

        if (mouseX >= x && mouseX < x + 16 * scale && mouseY >= y && mouseY < y + 16 * scale)
        {
            hoveredStack = null;
        }
    }

	public static void renderHoveredStack(DrawContext drawContext, MinecraftClient mc, double mouseX, double mouseY)
	{
		if (mc.currentScreen instanceof InventoryOverlayScreen &&
			hoveredStack != null)
		{
			var stack = hoveredStack.copy();
			hoveredStack = null;
			// Some mixin / side effects can happen here
			renderStackToolTipStyled(drawContext, (int) mouseX, (int) mouseY, stack, mc);
		}
	}

    /**
     * This is a more "basic" hover tooltip
     * @param x
     * @param y
     * @param stack
     * @param mc
     * @param drawContext
     */
    public static void renderStackToolTip(DrawContext drawContext, int x, int y, ItemStack stack, MinecraftClient mc)
    {
        List<Text> list = stack.getTooltip(Item.TooltipContext.create(mc.world), mc.player, mc.options.advancedItemTooltips ? TooltipType.ADVANCED : TooltipType.BASIC);
        List<String> lines = new ArrayList<>();

//        if (MaLiLibReference.DEBUG_MODE)
//        {
//            dumpStack(stack, list);
//        }
        for (int i = 0; i < list.size(); ++i)
        {
            if (i == 0)
            {
                lines.add(stack.getRarity().getFormatting() + list.get(i).getString());
            }
            else
            {
                lines.add(GuiBase.TXT_DARK_GRAY + list.get(i).getString());
            }
        }

        RenderUtils.drawHoverText(drawContext, x, y, lines);
    }

    /**
     * This is a more Advanced version, with full Color Style, etc; just like Vanilla's display.
     * This should even be able to display the Bundle pop up interface.
     * @param x
     * @param y
     * @param stack
     * @param mc
     * @param drawContext
     */
    public static void renderStackToolTipStyled(DrawContext drawContext, int x, int y, ItemStack stack, MinecraftClient mc)
    {
        if (stack.isEmpty() == false && mc.world != null && mc.player != null)
        {
            // Not sure why getBestWorld() is required here,
            // it's also required when connected to a server;
            // or else not be able to see Enchantment tooltips. (>.>)
            List<Text> toolTips = stack.getTooltip(Item.TooltipContext.create(WorldUtils.getBestWorld(mc)), mc.player, mc.options.advancedItemTooltips ? TooltipType.ADVANCED : TooltipType.BASIC);
            List<Text> toolTips2 = stack.getTooltip(Item.TooltipContext.create(mc.world), mc.player, mc.options.advancedItemTooltips ? TooltipType.ADVANCED : TooltipType.BASIC);
//            if (MaLiLibReference.DEBUG_MODE)
//            {
//                dumpStack(stack, mc, toolTips);
//            }

            // And why is that not the same across the board?  Stable vs Experimental Lifecycle shenanigans?
            if (toolTips2.size() > toolTips.size())
            {
                toolTips.clear();
                toolTips.addAll(toolTips2);
            }

            drawContext.drawTooltip(mc.textRenderer,
                                    toolTips,
                                    stack.getTooltipData(), // Bundle/Optional Data
                                    x, y,
                                    stack.get(DataComponentTypes.TOOLTIP_STYLE));

            // Extra Hook for this tooltip style
            ((RenderEventHandler) RenderEventHandler.getInstance()).onRenderTooltipLast(drawContext, stack, x, y);
        }
    }

    private static void dumpStack(ItemStack stack, MinecraftClient mc, @Nullable List<Text> list)
    {
        if (stack.isEmpty())
        {
            LOGGER.info("dumpStack(): [{}]", ItemStack.EMPTY.toString());
            return;
        }

        LOGGER.info("dumpStack(): [{}}]", InventoryUtils.toNbtOrEmpty(stack, mc.world.getRegistryManager()).toString());

        if (list != null && !list.isEmpty())
        {
            int i = 0;

            for (Text entry : list)
            {
                LOGGER.info("ToolTip[{}]: {}", i, entry.getString());
                i++;
            }
        }
    }

    public static class InventoryProperties
    {
        public int totalSlots = 1;
        public int width = 176;
        public int height = 83;
        public int slotsPerRow = 9;
        public int slotOffsetX = 8;
        public int slotOffsetY = 8;
    }

    public enum InventoryRenderType
    {
        BREWING_STAND,
        CRAFTER,
        DISPENSER,
        FURNACE,
        HOPPER,
        HORSE,
        LLAMA,
        NAUTILUS,
        WOLF,
        HAPPY_GHAST,
        COPPER_GOLEM,
        FIXED_27,
        FIXED_54,
        VILLAGER,
        PLAYER,
        ENDER_CHEST,
        BOOKSHELF,
        WALL_SHELF,
        SINGLE_ITEM,
        BUNDLE,
        ARMOR_STAND,
        LIVING_ENTITY,
        GENERIC;
    }

   /**
     * New InventoryOverlay Context interface.
     *
     * @param type
     * @param inv
     * @param be
     * @param entity
     * @param nbt
     * @param handler
     */
    public record Context(InventoryRenderType type, @Nullable Inventory inv, @Nullable BlockEntity be, @Nullable LivingEntity entity, @Nullable NbtCompound nbt, Refresher handler) {}

    public interface Refresher
    {
        Context onContextRefresh(Context data, World world);
    }
}
