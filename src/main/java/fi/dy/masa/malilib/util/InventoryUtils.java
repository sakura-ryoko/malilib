package fi.dy.masa.malilib.util;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import com.google.common.collect.ImmutableList;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import org.apache.commons.lang3.math.Fraction;
import org.apache.commons.lang3.tuple.Pair;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.commands.arguments.item.ItemParser;
import net.minecraft.core.*;
import net.minecraft.core.component.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.MaLiLibConfigs;
import fi.dy.masa.malilib.compat.carpet.CarpetCompat;
import fi.dy.masa.malilib.mixin.entity.IMixinPlayerEntity;
import fi.dy.masa.malilib.mixin.menu.*;
import fi.dy.masa.malilib.render.InventoryOverlay;
import fi.dy.masa.malilib.render.InventoryOverlaySlot;
import fi.dy.masa.malilib.render.InventoryOverlayType;
import fi.dy.masa.malilib.util.data.Color4f;
import fi.dy.masa.malilib.util.data.Constants;
import fi.dy.masa.malilib.util.data.DataEntityUtils;
import fi.dy.masa.malilib.util.data.ItemType;
import fi.dy.masa.malilib.util.data.tag.BaseData;
import fi.dy.masa.malilib.util.data.tag.CompoundData;
import fi.dy.masa.malilib.util.data.tag.ListData;
import fi.dy.masa.malilib.util.data.tag.converter.DataConverterNbt;
import fi.dy.masa.malilib.util.data.tag.util.DataOps;
import fi.dy.masa.malilib.util.log.AnsiLogger;
import fi.dy.masa.malilib.util.nbt.NbtEntityUtils;
import fi.dy.masa.malilib.util.nbt.NbtInventory;
import fi.dy.masa.malilib.util.nbt.NbtKeys;
import fi.dy.masa.malilib.util.nbt.NbtView;

public class InventoryUtils
{
    private static final AnsiLogger LOGGER = new AnsiLogger(InventoryUtils.class);
    public static final Pattern PATTERN_ITEM_BASE = Pattern.compile("^(?<name>(?:[a-z0-9\\._-]+:)[a-z0-9\\._-]+)$");

    /**
     * @return true if the stacks are identical, including their Components
     */
    public static boolean areStacksEqual(ItemStack stack1, ItemStack stack2)
    {
        return areStacksAndNbtEqual(stack1, stack2);
    }

    /**
     * @return true if the stacks are identical, including their Components
     */
    public static boolean areStacksAndNbtEqual(ItemStack stack1, ItemStack stack2)
    {
        return ItemStack.isSameItemSameComponents(stack1, stack2);
    }

    /**
     * @return true if the stacks are identical, but ignoring their Components
     */
    public static boolean areStacksEqualIgnoreNbt(ItemStack stack1, ItemStack stack2)
    {
        return ItemStack.isSameItem(stack1, stack2);
    }

    /**
     * @return true if the stacks are identical, but ignoring the stack size,
     * and if the item is damageable, then ignoring the damage too.
     */
    public static boolean areStacksEqualIgnoreDurability(ItemStack stack1, ItemStack stack2)
    {
        ItemStack ref = stack1.copy();
        ItemStack check = stack2.copy();

        // It's a little hacky, but it works.
        ref.setCount(1);
        check.setCount(1);

        if (ref.isDamageableItem() && ref.isDamaged())
        {
            ref.setDamageValue(0);
        }
        if (check.isDamageableItem() && check.isDamaged())
        {
            check.setDamageValue(0);
        }

        return ItemStack.isSameItemSameComponents(ref, check);
    }

    /**
     * Uses new ComponentMap to compare values
     *
     * @param tag1        (ComponentMap 1)
     * @param tag2        (ComponentMap 2)
     * @param type        (DataComponentType) [OPTIONAL]
     * @param ignoredKeys (keys to ignore) [OPTIONAL]
     * @param <T>         DataComponentType extendable
     * @return (return value)
     */
    public static <T> boolean areNbtEqualIgnoreKeys(@Nonnull DataComponentMap tag1, @Nonnull DataComponentMap tag2, @Nullable DataComponentType<T> type, @Nullable Set<DataComponentType<T>> ignoredKeys)
    {
        Set<DataComponentType<?>> keys1;
        Set<DataComponentType<?>> keys2;

        keys1 = tag1.keySet();
        keys2 = tag2.keySet();

        if (ignoredKeys != null)
        {
            keys1.removeAll(ignoredKeys);
            keys2.removeAll(ignoredKeys);
        }

        if (Objects.equals(keys1, keys2) == false)
        {
            return false;
        }

        if (type == null)
        {
            for (DataComponentType<?> key : keys1)
            {
                if (Objects.equals(tag1.get(key), tag2.get(key)) == false)
                {
                    return false;
                }
            }

            return true;
        }
        else
        {
            return Objects.equals(tag1.get(type), tag2.get(type));
        }
    }

    /**
     * Same as above, but still intended to compare NbtCompounds
     *
     * @param tag1        (NbtCompound tag1)
     * @param tag2        (NbtCompound tag2)
     * @param ignoredKeys (Keys to ignore) [OPTIONAL]
     * @return (result)
     * @deprecated Please Migrate to using the Data Tag system.
     */
    @Deprecated(forRemoval = true)
    public static boolean areNbtEqualIgnoreKeys(@Nonnull CompoundTag tag1, @Nonnull CompoundTag tag2, @Nullable Set<String> ignoredKeys)
    {
        Set<String> keys1;
        Set<String> keys2;

        keys1 = tag1.keySet();
        keys2 = tag2.keySet();

        if (ignoredKeys != null)
        {
            keys1.removeAll(ignoredKeys);
            keys2.removeAll(ignoredKeys);
        }

        if (Objects.equals(keys1, keys2) == false)
        {
            return false;
        }

        for (String key : keys1)
        {
            if (Objects.equals(tag1.get(key), tag2.get(key)) == false)
            {
                return false;
            }
        }

        return true;
    }

	/**
	 * Same as above, but still intended to compare CompoundData
	 *
	 * @param tag1        (CompoundData tag1)
	 * @param tag2        (CompoundData tag2)
	 * @param ignoredKeys (Keys to ignore) [OPTIONAL]
	 * @return (result)
	 */
	public static boolean areDataEqualIgnoreKeys(@Nonnull CompoundData tag1, @Nonnull CompoundData tag2, @Nullable Set<String> ignoredKeys)
	{
		Set<String> keys1;
		Set<String> keys2;

		keys1 = tag1.getKeys();
		keys2 = tag2.getKeys();

		if (ignoredKeys != null)
		{
			keys1.removeAll(ignoredKeys);
			keys2.removeAll(ignoredKeys);
		}

		if (!Objects.equals(keys1, keys2))
		{
			return false;
		}

		for (String key : keys1)
		{
			Optional<BaseData> data1 = tag1.getData(key);
			Optional<BaseData> data2 = tag2.getData(key);

			if (!data1.isPresent() || !data2.isPresent())
			{
				return false;
			}
			else if (!Objects.equals(data1.get(), data2.get()))
			{
				return false;
			}
		}

		return true;
	}

	/**
     * Swaps the stack from the slot <b>slotNum</b> to the given hotbar slot <b>hotbarSlot</b>
     *
     * @param container ()
     * @param slotNum ()
     * @param hotbarSlot ()
     */
    public static void swapSlots(AbstractContainerMenu container, int slotNum, int hotbarSlot)
    {
        Minecraft mc = Minecraft.getInstance();
        mc.gameMode.handleContainerInput(container.containerId, slotNum, hotbarSlot, ContainerInput.SWAP, mc.player);
    }

    /**
     * Assuming that the slot is from the ContainerPlayer container,
     * returns whether the given slot number is one of the regular inventory slots.
     * This means that the crafting slots and armor slots are not valid.
     *
     * @param slotNumber ()
     * @param allowOffhand ()
     * @return ()
     */
    public static boolean isRegularInventorySlot(int slotNumber, boolean allowOffhand)
    {
        return slotNumber > 8 && (allowOffhand || slotNumber < 45);
    }

    /**
     * Finds an empty slot in the player inventory. Armor slots are not valid for the return value of this method.
     * Whether or not the offhand slot is valid, depends on the <b>allowOffhand</b> argument.
     *
     * @param containerPlayer ()
     * @param allowOffhand ()
     * @param reverse ()
     * @return the slot number, or -1 if none were found
     */
    public static int findEmptySlotInPlayerInventory(AbstractContainerMenu containerPlayer, boolean allowOffhand, boolean reverse)
    {
        final int startSlot = reverse ? containerPlayer.slots.size() - 1 : 0;
        final int endSlot = reverse ? -1 : containerPlayer.slots.size();
        final int increment = reverse ? -1 : 1;

        for (int slotNum = startSlot; slotNum != endSlot; slotNum += increment)
        {
            Slot slot = containerPlayer.slots.get(slotNum);
            ItemStack stackSlot = slot.getItem();

            // Inventory crafting, armor and offhand slots are not valid
            if (stackSlot.isEmpty() && isRegularInventorySlot(slot.index, allowOffhand))
            {
                return slot.index;
            }
        }

        return -1;
    }

    /**
     * Finds a slot with an identical item than <b>stackReference</b>, ignoring the durability
     * of damageable items. Does not allow crafting or armor slots or the offhand slot
     * in the ContainerPlayer container.
     *
     * @param container ()
     * @param stackReference ()
     * @param reverse ()
     * @return the slot number, or -1 if none were found
     */
    public static int findSlotWithItem(AbstractContainerMenu container, ItemStack stackReference, boolean reverse)
    {
        final int startSlot = reverse ? container.slots.size() - 1 : 0;
        final int endSlot = reverse ? -1 : container.slots.size();
        final int increment = reverse ? -1 : 1;
        final boolean isPlayerInv = container instanceof InventoryMenu;

        for (int slotNum = startSlot; slotNum != endSlot; slotNum += increment)
        {
            Slot slot = container.slots.get(slotNum);

            if ((isPlayerInv == false || isRegularInventorySlot(slot.index, false)) &&
                areStacksEqualIgnoreDurability(slot.getItem(), stackReference))
            {
                return slot.index;
            }
        }

        return -1;
    }

    /**
     * Swap the given item to the player's main hand, if that item is found
     * in the player's inventory.
     *
     * @param stackReference ()
     * @param mc ()
     * @return true if an item was swapped to the main hand, false if it was already in the hand, or was not found in the inventory
     */
    public static boolean swapItemToMainHand(ItemStack stackReference, Minecraft mc)
    {
        Player player = mc.player;
        boolean isCreative = player.hasInfiniteMaterials();

        // Already holding the requested item
        if (areStacksEqualIgnoreNbt(stackReference, player.getMainHandItem()))
        {
            return false;
        }

        if (isCreative)
        {
            player.getInventory().addAndPickItem(stackReference);
            mc.gameMode.handleCreativeModeItemAdd(player.getMainHandItem(), 36 + player.getInventory().getSelectedSlot()); // sendSlotPacket
            return true;
        }
        else
        {
            int slot = findSlotWithItem(player.inventoryMenu, stackReference, true);

            if (slot != -1)
            {
                int currentHotbarSlot = player.getInventory().getSelectedSlot();
                mc.gameMode.handleContainerInput(player.inventoryMenu.containerId, slot, currentHotbarSlot, ContainerInput.SWAP, mc.player);
                return true;
            }
        }

        return false;
    }

    /**
     * Gets the inventory at the given position, if any.
     * Combines chest inventories into double chest inventories when applicable.
     *
     * @param world ()
     * @param pos ()
     * @return ()
     */
	@SuppressWarnings("deprecation")
    @Nullable
    public static Container getInventory(Level world, BlockPos pos)
    {
        boolean isLoaded = world.hasChunkAt(pos);
        if (!isLoaded) { return null; }

        // The method in World now checks that the caller is from the same thread...
        BlockEntity te = world.getChunkAt(pos).getBlockEntity(pos);

		// Do not "unpack" a Loot Table.  C2ME problems strikes again.
		if (te instanceof RandomizableContainer rc && rc.getLootTable() != null) { return NbtInventory.LOOTABLE_INVENTORY; }
        if (te instanceof Container inv)
        {
            BlockState state = world.getBlockState(pos);
			Pair<BlockPos, BlockState> barrelAdj = getCarpetTISLargeBarrel(world, pos, state);

			// Add "largeBarrel" logic only if Carpet-TIS is installed.
			if (barrelAdj != null)
			{
				BlockPos posAdj = barrelAdj.getLeft();
				BlockState stateAdj = barrelAdj.getRight();
				// Just recycling "ChestType" here.  Negative Axis Direction == First Side.
				ChestType type = state.getValue(BarrelBlock.FACING).getAxisDirection() == Direction.AxisDirection.NEGATIVE ? ChestType.RIGHT : ChestType.LEFT;
				BlockEntity te2 = world.getChunkAt(posAdj).getBlockEntity(posAdj);

				if (state.getBlock() == stateAdj.getBlock() && te2 instanceof Container inv2)
				{
					Container invRight = type == ChestType.RIGHT ? inv : inv2;
					Container invLeft = type == ChestType.RIGHT ? inv2 : inv;
					inv = new CompoundContainer(invRight, invLeft);
				}
			}
            else if (state.hasProperty(ChestBlock.TYPE) && state.hasProperty(ChestBlock.FACING))
            {
                ChestType type = state.getValue(ChestBlock.TYPE);

                if (type != ChestType.SINGLE)
                {
                    BlockPos posAdj = ChestBlock.getConnectedBlockPos(pos, state).immutable();
                    boolean isLoadedAdj = world.hasChunkAt(posAdj);

                    if (isLoadedAdj)
                    {
                        BlockState stateAdj = world.getBlockState(posAdj);
                        // The method in World now checks that the caller is from the same thread...
                        BlockEntity te2 = world.getChunkAt(posAdj).getBlockEntity(posAdj);

                        if (stateAdj.getBlock() == state.getBlock() &&
                            te2 instanceof ChestBlockEntity &&
                            stateAdj.getValue(ChestBlock.TYPE) != ChestType.SINGLE &&
                            stateAdj.getValue(ChestBlock.FACING) == state.getValue(ChestBlock.FACING))
                        {
                            Container invRight = type == ChestType.RIGHT ? inv : (Container) te2;
                            Container invLeft = type == ChestType.RIGHT ? (Container) te2 : inv;
                            inv = new CompoundContainer(invRight, invLeft);
                        }
                    }
                }
            }

            return inv;
        }

        return null;
    }

    @SuppressWarnings("deprecation")
    public static @Nullable Pair<BlockPos, BlockState> getAdjacentPosition(Level world, BlockPos pos)
    {
        boolean isLoaded = world.hasChunkAt(pos);
        if (!isLoaded) { return null; }
        BlockState state = world.getBlockState(pos);
        Pair<BlockPos, BlockState> barrelAdj = getCarpetTISLargeBarrel(world, pos, state);

        if (barrelAdj != null)
        {
            return barrelAdj;
        }
        else if (state.hasProperty(ChestBlock.TYPE) && state.hasProperty(ChestBlock.FACING))
        {
            ChestType type = state.getValue(ChestBlock.TYPE);

            if (type != ChestType.SINGLE)
            {
                BlockPos posAdj = ChestBlock.getConnectedBlockPos(pos, state).immutable();
                boolean isLoadedAdj = world.hasChunkAt(posAdj);

                if (isLoadedAdj)
                {
                    BlockState stateAdj = world.getBlockState(posAdj);
                    return Pair.of(posAdj, stateAdj);
                }
            }
        }

        return null;
    }

	/**
	 * Attempt to support the Carpet-TIS Large Barrel.
	 * @param world -
	 * @param pos -
	 * @param state -
	 * @return -
	 */
	@SuppressWarnings("deprecation")
	public static @Nullable Pair<BlockPos, BlockState> getCarpetTISLargeBarrel(Level world, BlockPos pos, BlockState state)
	{
		// The logic is that the "Bottom" of the Barrel's needs to connect.
		// MaLiLibFabricData.ALL_MOD_VERSIONS.containsKey(ModIds.carpetTis) &&
		if (MaLiLibConfigs.Generic.ENABLE_LARGE_BARREL_PREVIEW.getBooleanValue() ||
			(CarpetCompat.isCarpetTisLoaded && checkCarpetTisLargeBarrelRule()))
		{
			if (state.getBlock() instanceof BarrelBlock && state.hasProperty(BarrelBlock.FACING))
			{
				Direction facing = state.getValue(BarrelBlock.FACING);
				BlockPos posAdj = pos.relative(facing.getOpposite()).immutable();

				if (world.hasChunkAt(posAdj))
				{
					BlockState stateAdj = world.getBlockState(posAdj);

					if (stateAdj.getBlock() instanceof BarrelBlock)
					{
						Direction facingAdj = stateAdj.getValue(BarrelBlock.FACING);

						if (facingAdj.equals(facing.getOpposite()))
						{
							return Pair.of(posAdj, stateAdj);
						}
					}
				}
			}
		}

		return null;
	}

	private static boolean checkCarpetTisLargeBarrelRule()
	{
		if (CarpetCompat.isCarpetTisLoaded)
		{
			try
			{
				Boolean rule = (Boolean) CarpetCompat.getCarpetTisRuleValue("largeBarrel");

				if (rule != null)
				{
					return rule;
				}
			}
			catch (Exception e)
			{
				return false;
			}
		}

		return false;
	}

    /**
     * Checks if the given Shulker Box (or other storage item with the
     * same NBT data structure) currently contains any items.
     *
     * @param stack ()
     * @return ()
     */
    public static boolean shulkerBoxHasItems(ItemStack stack)
    {
        ItemContainerContents container = stack.getComponents().get(DataComponents.CONTAINER);

        if (container != null)
        {
            return container.nonEmptyItems().iterator().hasNext();
        }

        return false;
    }

    /**
     * Returns item represented as NBT if the ItemStack has NBT Items present.
     *
     * @param stack ()
     * @param registry ()
     * @return ()
     * @deprecated Please Migrate to using the Data Tag system.
     */
    @Deprecated
    public static @Nullable CompoundTag stackHasNbtItems(ItemStack stack, @Nonnull RegistryAccess registry)
    {
        if (stack.isEmpty() == false)
        {
            CompoundTag nbt = toNbtOrEmpty(stack, registry);

            if (hasNbtItems(nbt))
            {
                return nbt;
            }
        }

        return null;
    }

	/**
	 * Returns item represented as Data Tag if the ItemStack has NBT Items present.
	 *
	 * @param stack ()
	 * @param registry ()
	 * @return ()
	 */
	public static @Nullable CompoundData stackHasDataItems(ItemStack stack, @Nonnull RegistryAccess registry)
	{
		if (!stack.isEmpty())
		{
			CompoundData data = toDataOrEmpty(stack, registry);

			if (hasDataItems(data))
			{
				return data;
			}
		}

		return null;
	}

	/**
     * Checks if the given NBT currently contains any items.
     *
     * @param nbt ()
     * @return ()
	 * @deprecated Please Migrate to using the Data Tag system.
     */
	@Deprecated
    public static boolean hasNbtItems(CompoundTag nbt)
    {
        if (nbt.contains(NbtKeys.ITEMS))
        {
            ListTag tagList = nbt.getListOrEmpty(NbtKeys.ITEMS);
            return !tagList.isEmpty();
        }
        else if (nbt.contains(NbtKeys.INVENTORY))
        {
            ListTag tagList = nbt.getListOrEmpty(NbtKeys.INVENTORY);
            return !tagList.isEmpty();
        }
        else if (nbt.contains(NbtKeys.ENDER_ITEMS))
        {
            ListTag tagList = nbt.getListOrEmpty(NbtKeys.ENDER_ITEMS);
            return !tagList.isEmpty();
        }
        else if (nbt.contains(NbtKeys.ITEM))
        {
            return true;
        }
        else if (nbt.contains(NbtKeys.ITEM_2))
        {
            return true;
        }
        else if (nbt.contains(NbtKeys.BOOK))
        {
            return true;
        }
        else return nbt.contains(NbtKeys.RECORD);
    }

	/**
	 * Checks if the given Data Tag currently contains any items.
	 *
	 * @param data ()
	 * @return ()
	 */
	public static boolean hasDataItems(CompoundData data)
	{
		if (data.contains(NbtKeys.ITEMS, Constants.NBT.TAG_LIST))
		{
			ListData tagList = data.getList(NbtKeys.ITEMS);
			return tagList != null && !tagList.isEmpty();
		}
		else if (data.contains(NbtKeys.INVENTORY, Constants.NBT.TAG_LIST))
		{
			ListData tagList = data.getList(NbtKeys.INVENTORY);
			return tagList != null && !tagList.isEmpty();
		}
		else if (data.contains(NbtKeys.ENDER_ITEMS, Constants.NBT.TAG_LIST))
		{
			ListData tagList = data.getList(NbtKeys.ENDER_ITEMS);
			return tagList != null && !tagList.isEmpty();
		}
		else if (data.contains(NbtKeys.ITEM, Constants.NBT.TAG_COMPOUND))
		{
			return true;
		}
		else if (data.contains(NbtKeys.ITEM_2, Constants.NBT.TAG_COMPOUND))
		{
			return true;
		}
		else if (data.contains(NbtKeys.BOOK, Constants.NBT.TAG_COMPOUND))
		{
			return true;
		}
		else if (data.contains(NbtKeys.RECORD, Constants.NBT.TAG_COMPOUND))
        {
            return true;
        }
        else return data.containsList(NbtKeys.BEES, Constants.NBT.TAG_COMPOUND);
    }

	/**
     * Returns the list of items currently stored in the given NBT Items[] interface.
     * Does not keep empty slots.
     *
     * @param nbt The item holding the inventory contents
     * @return ()
	 * @deprecated Please Migrate to using the Data Tag system.
     */
	@Deprecated
    public static NonNullList<ItemStack> getNbtItems(@Nonnull CompoundTag nbt)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc.level == null)
        {
            return NonNullList.create();
        }

        return getNbtItems(nbt, -1, mc.level.registryAccess());
    }

    /**
     * Returns the list of items currently stored in the given NBT Items[] interface.
     * Preserves empty slots, unless the "Inventory" interface is used.
     *
     * @param nbt       The tag holding the inventory contents
     * @param slotCount the maximum number of slots, and thus also the size of the list to create
     * @param registry  the Dynamic Registry object
     * @return ()
     * @deprecated Please Migrate to using the Data Tag system.
     */
    @Deprecated
    public static NonNullList<ItemStack> getNbtItems(@Nonnull CompoundTag nbt, int slotCount, @Nonnull RegistryAccess registry)
    {
        if (slotCount > NbtInventory.MAX_SIZE)
        {
            slotCount = NbtInventory.MAX_SIZE;
        }

        // Most Common Tag --> NbtElement.LIST_TYPE ???
        if (nbt.contains(NbtKeys.ITEMS))
        {
            ListTag list = nbt.getListOrEmpty(NbtKeys.ITEMS);

            if (slotCount < 0)
            {
                // Uses slots
                slotCount = list.size();
            }

            slotCount = NbtInventory.getAdjustedSize(slotCount);

            NbtInventory nbtInv = NbtInventory.fromNbtList(list, false, registry);

            if (nbtInv == null || nbtInv.isEmpty())
            {
                return NonNullList.create();
            }

            return nbtInv.sorted().toVanillaList(slotCount);
        }
        // A few Entities use this
        else if (nbt.contains(NbtKeys.INVENTORY))
        {
	        InventoryOverlayType type = InventoryOverlay.getInventoryType(DataConverterNbt.fromVanillaCompound(nbt));
	        boolean isPlayer = type == InventoryOverlayType.PLAYER;
            ListTag list = nbt.getListOrEmpty(NbtKeys.INVENTORY);
            boolean noSlotId = list.isEmpty() ? !isPlayer : !nbtInventoryHasSlots(list);

            if (slotCount < 0)
            {
                // Doesn't use slots
                slotCount = list.size();
            }

            slotCount = NbtInventory.getAdjustedSize(slotCount);

            NbtInventory nbtInv = NbtInventory.fromNbtList(list, noSlotId, registry);

            if (nbtInv == null || nbtInv.isEmpty())
            {
                return NonNullList.create();
            }
            
            return nbtInv.sorted().toVanillaList(slotCount);
        }
        // Ender Chest
        else if (nbt.contains(NbtKeys.ENDER_ITEMS))
        {
            ListTag list = nbt.getListOrEmpty(NbtKeys.ENDER_ITEMS);

            if (slotCount < 0)
            {
                // Uses slots
                slotCount = Math.max(list.size(), NbtInventory.DEFAULT_SIZE);
            }

            slotCount = NbtInventory.getAdjustedSize(slotCount);

            NbtInventory nbtInv = NbtInventory.fromNbtList(list, false, registry);

            if (nbtInv == null || nbtInv.isEmpty())
            {
                return NonNullList.create();
            }

            return nbtInv.sorted().toVanillaList(slotCount);
        }
        else if (nbt.contains(NbtKeys.ITEM))
        {
            // item (DecoratedPot, ItemEntity)
            ItemStack entry = fromNbtOrEmpty(registry, nbt.get(NbtKeys.ITEM));
            NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
            items.set(0, entry);

            return items;
        }
        else if (nbt.contains(NbtKeys.ITEM_2))
        {
            // Item (ItemFrame)
            ItemStack entry = fromNbtOrEmpty(registry, nbt.get(NbtKeys.ITEM_2));
            NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
            items.set(0, entry);

            return items;
        }
        else if (nbt.contains(NbtKeys.BOOK))
        {
            // Book (Lectern)
            ItemStack entry = fromNbtOrEmpty(registry, nbt.get(NbtKeys.BOOK));
            NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
            items.set(0, entry);

            return items;
        }
        else if (nbt.contains(NbtKeys.RECORD))
        {
            // RecordItem (Jukebox)
            ItemStack entry = fromNbtOrEmpty(registry, nbt.get(NbtKeys.RECORD));
            NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
            items.set(0, entry);

            return items;
        }

        return NonNullList.create();
    }

	/**
	 * Returns the list of items currently stored in the given NBT Items[] interface.
	 * Does not keep empty slots.
	 *
	 * @param data The item holding the inventory contents
	 * @return ()
	 */
	public static NonNullList<ItemStack> getDataItems(@Nonnull CompoundData data)
	{
		Minecraft mc = Minecraft.getInstance();

		if (mc.level == null)
		{
			return NonNullList.create();
		}

		return getDataItems(data, -1, mc.level.registryAccess());
	}

	/**
	 * Returns the list of items currently stored in the given NBT Items[] interface.
	 * Preserves empty slots, unless the "Inventory" interface is used.
	 *
	 * @param data       The tag holding the inventory contents
	 * @param slotCount the maximum number of slots, and thus also the size of the list to create
	 * @param registry  the Dynamic Registry object
	 * @return ()
	 */
	public static NonNullList<ItemStack> getDataItems(@Nonnull CompoundData data, int slotCount, @Nonnull RegistryAccess registry)
	{
		if (slotCount > NbtInventory.MAX_SIZE)
		{
			slotCount = NbtInventory.MAX_SIZE;
		}

		// Most Common Tag --> NbtElement.LIST_TYPE ???
		if (data.contains(NbtKeys.ITEMS, Constants.NBT.TAG_LIST))
		{
			ListData list = data.getList(NbtKeys.ITEMS);

			if (slotCount < 0)
			{
				// Uses slots
				slotCount = list.size();
			}

			slotCount = NbtInventory.getAdjustedSize(slotCount);

			NbtInventory nbtInv = NbtInventory.fromDataList(list, false, registry);

			if (nbtInv == null || nbtInv.isEmpty())
			{
				return NonNullList.create();
			}

			return nbtInv.sorted().toVanillaList(slotCount);
		}
		// A few Entities use this
		else if (data.contains(NbtKeys.INVENTORY, Constants.NBT.TAG_LIST))
		{
			InventoryOverlayType type = InventoryOverlay.getInventoryType(data);
			boolean isPlayer = type == InventoryOverlayType.PLAYER;

			ListData list = data.getList(NbtKeys.INVENTORY);
			boolean noSlotId = list.isEmpty() ? !isPlayer : !dataInventoryHasSlots(list);

			if (slotCount < 0)
			{
				// Doesn't use slots
				slotCount = list.size();
			}

			slotCount = NbtInventory.getAdjustedSize(slotCount);

			NbtInventory nbtInv = NbtInventory.fromDataList(list, noSlotId, registry);

			if (nbtInv == null || nbtInv.isEmpty())
			{
				return NonNullList.create();
			}

			return nbtInv.sorted().toVanillaList(slotCount);
		}
		// Ender Chest
		else if (data.contains(NbtKeys.ENDER_ITEMS, Constants.NBT.TAG_LIST))
		{
			ListData list = data.getList(NbtKeys.ENDER_ITEMS);

			if (slotCount < 0)
			{
				// Uses slots
				slotCount = Math.max(list.size(), NbtInventory.DEFAULT_SIZE);
			}

			slotCount = NbtInventory.getAdjustedSize(slotCount);

			NbtInventory nbtInv = NbtInventory.fromDataList(list, false, registry);

			if (nbtInv == null || nbtInv.isEmpty())
			{
				return NonNullList.create();
			}

			return nbtInv.sorted().toVanillaList(slotCount);
		}
		else if (data.contains(NbtKeys.ITEM, Constants.NBT.TAG_COMPOUND))
		{
			// item (DecoratedPot, ItemEntity)
			ItemStack entry = fromDataOrEmpty(registry, data.getCompound(NbtKeys.ITEM));
			NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
			items.set(0, entry);

			return items;
		}
		else if (data.contains(NbtKeys.ITEM_2, Constants.NBT.TAG_COMPOUND))
		{
			// Item (ItemFrame)
			ItemStack entry = fromDataOrEmpty(registry, data.getCompound(NbtKeys.ITEM_2));
			NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
            items.set(0, entry);

			return items;
		}
		else if (data.contains(NbtKeys.BOOK, Constants.NBT.TAG_COMPOUND))
		{
			// Book (Lectern)
			ItemStack entry = fromDataOrEmpty(registry, data.getCompound(NbtKeys.BOOK));
			NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
            items.set(0, entry);

			return items;
		}
		else if (data.contains(NbtKeys.RECORD, Constants.NBT.TAG_COMPOUND))
		{
			// RecordItem (Jukebox)
			ItemStack entry = fromDataOrEmpty(registry, data.getCompound(NbtKeys.RECORD));
			NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
            items.set(0, entry);

			return items;
		}
        else if (data.containsList(NbtKeys.BEES, Constants.NBT.TAG_COMPOUND))
        {
            // Beehives (Bee Spawn Eggs)
            NonNullList<ItemStack> items = getEntityStacksFromData(data, registry);

            if (!items.stream().allMatch(ItemStack::isEmpty))
            {
                return items;
            }
        }

		return NonNullList.create();
	}

	/**
     * Returns Inventory of items currently stored in the given NBT Items[] interface.
     * Preserves empty slots, unless the "Inventory" interface is used.
     *
     * @param nbt     The tag holding the inventory contents
     * @return ()
	 * @deprecated Please Migrate to using the Data Tag system.
     */
	@Deprecated(forRemoval = true)
    public static Container getNbtInventory(@Nonnull CompoundTag nbt)
    {
        if (Minecraft.getInstance().level == null)
        {
            return null;
        }

        return getNbtInventory(nbt, -1, Minecraft.getInstance().level.registryAccess());
    }

	/**
	 * Returns Inventory of items currently stored in the given NBT Items[] interface.
	 * Preserves empty slots, unless the "Inventory" interface is used.
	 *
	 * @param data     The tag holding the inventory contents
	 * @return ()
	 */
	public static Container getDataInventory(@Nonnull CompoundData data)
	{
		if (Minecraft.getInstance().level == null)
		{
			return null;
		}

		return getDataInventory(data, -1, Minecraft.getInstance().level.registryAccess());
	}

	/**
     * Returns Inventory of items currently stored in the given NBT Items[] interface.
     * Preserves empty slots, unless the "Inventory" interface is used.
     *
     * @param nbt       The tag holding the inventory contents
     * @param slotCount the maximum number of slots, and thus also the size of the list to create
     * @param registry  The Dynamic Registry object
     * @return ()
	 * @deprecated Please Migrate to using the Data Tag system.
     */
	@Deprecated(forRemoval = true)
    public static Container getNbtInventory(@Nonnull CompoundTag nbt, int slotCount, @Nonnull RegistryAccess registry)
    {
        if (slotCount > NbtInventory.MAX_SIZE)
        {
            slotCount = NbtInventory.MAX_SIZE;
        }

        if (nbt.contains(NbtKeys.ITEMS))
        {
            // Standard 'Items' tag for most Block Entities --
            // -- Furnace, Brewing Stand, Shulker Box, Crafter, Barrel, Chest, Dispenser, Hopper, Bookshelf, Campfire
            if (slotCount < 0)
            {
                // Uses slots
                ListTag list = nbt.getListOrEmpty(NbtKeys.ITEMS);
                slotCount = list.size();
            }

            slotCount = NbtInventory.getAdjustedSize(slotCount);

			NbtInventory nbtInv = NbtInventory.fromNbt(nbt, NbtKeys.ITEMS, false, registry);

            if (nbtInv == null || nbtInv.isEmpty())
            {
                return null;
            }

            return nbtInv.sorted().toInventory(slotCount);
        }
        else if (nbt.contains(NbtKeys.INVENTORY))
        {
	        InventoryOverlayType type = InventoryOverlay.getInventoryType(DataConverterNbt.fromVanillaCompound(nbt));
	        boolean isPlayer = type == InventoryOverlayType.PLAYER;
            ListTag list = nbt.getListOrEmpty(NbtKeys.INVENTORY);
            boolean noSlotId = list.isEmpty() ? !isPlayer : !nbtInventoryHasSlots(list);

            // Entities use this (Piglin, Villager, a few others)
            if (slotCount < 0)
            {
                // Doesn't use slots
                slotCount = list.size();
            }

            slotCount = NbtInventory.getAdjustedSize(slotCount);

            // "Inventory" tags might not include Slot ID's, but a Player will.
            NbtInventory nbtInv = NbtInventory.fromNbt(nbt, NbtKeys.INVENTORY, noSlotId, registry);

            if (nbtInv == null || nbtInv.isEmpty())
            {
                return null;
            }

            return nbtInv.sorted().toInventory(slotCount);
        }
        else if (nbt.contains(NbtKeys.ENDER_ITEMS))
        {
            // Ender Chest
            ListTag list = nbt.getListOrEmpty(NbtKeys.ENDER_ITEMS);

            if (slotCount < 0)
            {
                // Uses slots
                slotCount = Math.max(list.size(), NbtInventory.DEFAULT_SIZE);
            }

            slotCount = NbtInventory.getAdjustedSize(slotCount);
            NbtInventory nbtInv = NbtInventory.fromNbtList(list, false, registry);

            if (nbtInv == null || nbtInv.isEmpty())
            {
                return null;
            }

            return nbtInv.sorted().toInventory(Math.max(slotCount, NbtInventory.DEFAULT_SIZE));
        }
        else if (nbt.contains(NbtKeys.ITEM))
        {
            // item (DecoratedPot, ItemEntity)
            ItemStack entry = fromNbtOrEmpty(registry, nbt.get(NbtKeys.ITEM));
            SimpleContainer inv = new SimpleContainer(1);
            inv.setItem(0, entry.copy());

            return inv;
        }
        else if (nbt.contains(NbtKeys.ITEM_2))
        {
            // Item (Item Frame)
            ItemStack entry = fromNbtOrEmpty(registry, nbt.get(NbtKeys.ITEM_2));
            SimpleContainer inv = new SimpleContainer(1);
            inv.setItem(0, entry.copy());

            return inv;
        }
        else if (nbt.contains(NbtKeys.BOOK))
        {
            // Book (Lectern)
            ItemStack entry = fromNbtOrEmpty(registry, nbt.get(NbtKeys.BOOK));
            SimpleContainer inv = new SimpleContainer(1);
            inv.setItem(0, entry.copy());

            return inv;
        }
        else if (nbt.contains(NbtKeys.RECORD))
        {
            // RecordItem (Jukebox)
            ItemStack entry = fromNbtOrEmpty(registry, nbt.get(NbtKeys.RECORD));
            SimpleContainer inv = new SimpleContainer(1);
            inv.setItem(0, entry.copy());

            return inv;
        }

        return null;
    }

	/**
	 * Returns Inventory of items currently stored in the given NBT Items[] interface.
	 * Preserves empty slots, unless the "Inventory" interface is used.
	 *
	 * @param data       The tag holding the inventory contents
	 * @param slotCount the maximum number of slots, and thus also the size of the list to create
	 * @param registry  The Dynamic Registry object
	 * @return ()
	 */
	public static Container getDataInventory(@Nonnull CompoundData data, int slotCount, @Nonnull RegistryAccess registry)
	{
		if (slotCount > NbtInventory.MAX_SIZE)
		{
			slotCount = NbtInventory.MAX_SIZE;
		}

		final int origSize = slotCount;

		if (data.contains(NbtKeys.LOOT_TABLE, Constants.NBT.TAG_COMPOUND)) { return NbtInventory.LOOTABLE_INVENTORY; }
		if (data.contains(NbtKeys.ITEMS, Constants.NBT.TAG_LIST))
		{
			// Standard 'Items' tag for most Block Entities --
			// -- Furnace, Brewing Stand, Shulker Box, Crafter, Barrel, Chest, Dispenser, Hopper, Bookshelf, Campfire
			ListData list = data.getList(NbtKeys.ITEMS);

			if (slotCount < 0)
			{
				// Uses slots
				slotCount = list.size();
			}

			slotCount = NbtInventory.getAdjustedSize(slotCount);

			NbtInventory nbtInv = NbtInventory.fromDataList(list, false, registry);

//			if (nbtInv == null) //  || (nbtInv.isEmpty() && origSize < 1)
//			{
//				return null;
//			}

			if (origSize > 0 && nbtInv.size() < origSize)
			{
				nbtInv = nbtInv.ensureSize(origSize).sorted();
			}

			return nbtInv.sorted().toInventory(slotCount);
		}
		else if (data.contains(NbtKeys.INVENTORY, Constants.NBT.TAG_LIST))
		{
			InventoryOverlayType type = InventoryOverlay.getInventoryType(data);
			boolean isPlayer = type == InventoryOverlayType.PLAYER;
			ListData list = data.getList(NbtKeys.INVENTORY);
			boolean noSlotId = list.isEmpty() ? !isPlayer : !dataInventoryHasSlots(list);

			// Entities use this (Piglin, Villager, a few others)
			if (slotCount < 0)
			{
				// Doesn't use slots
				slotCount = list.size();
			}

			slotCount = NbtInventory.getAdjustedSize(slotCount);

			// "Inventory" tags might not include Slot ID's, but a Player will.
			NbtInventory nbtInv = NbtInventory.fromDataList(list, noSlotId, registry);

//			if (nbtInv == null)  //  || (nbtInv.isEmpty() && origSize < 1)
//			{
//				return null;
//			}

			if (origSize > 0 && nbtInv.size() < origSize)
			{
				nbtInv = nbtInv.ensureSize(origSize).sorted();
			}

			return nbtInv.sorted().toInventory(slotCount);
		}
		else if (data.contains(NbtKeys.ENDER_ITEMS, Constants.NBT.TAG_LIST))
		{
			// Ender Chest
			ListData list = data.getList(NbtKeys.ENDER_ITEMS);

			if (slotCount < 0)
			{
				// Uses slots
				slotCount = Math.max(list.size(), NbtInventory.DEFAULT_SIZE);
			}

			slotCount = NbtInventory.getAdjustedSize(slotCount);
			NbtInventory nbtInv = NbtInventory.fromDataList(list, false, registry);

//			if (nbtInv == null) //  || (nbtInv.isEmpty() && origSize < 1)
//			{
//				return null;
//			}

			if (origSize > 0 && nbtInv.size() < origSize)
			{
				nbtInv = nbtInv.ensureSize(origSize).sorted();
			}

			return nbtInv.sorted().toInventory(Math.max(slotCount, NbtInventory.DEFAULT_SIZE));
		}
		else if (data.contains(NbtKeys.ITEM, Constants.NBT.TAG_COMPOUND))
		{
			// item (DecoratedPot, ItemEntity)
			ItemStack entry = fromDataOrEmpty(registry, data.getCompound(NbtKeys.ITEM));
			SimpleContainer inv = new SimpleContainer(1);
			inv.setItem(0, entry.copy());

			return inv;
		}
		else if (data.contains(NbtKeys.ITEM_2, Constants.NBT.TAG_COMPOUND))
		{
			// Item (Item Frame)
			ItemStack entry = fromDataOrEmpty(registry, data.getCompound(NbtKeys.ITEM_2));
			SimpleContainer inv = new SimpleContainer(1);
			inv.setItem(0, entry.copy());

			return inv;
		}
		else if (data.contains(NbtKeys.BOOK, Constants.NBT.TAG_COMPOUND))
		{
			// Book (Lectern)
			ItemStack entry = fromDataOrEmpty(registry, data.getCompound(NbtKeys.BOOK));
			SimpleContainer inv = new SimpleContainer(1);
			inv.setItem(0, entry.copy());

			return inv;
		}
		else if (data.contains(NbtKeys.RECORD, Constants.NBT.TAG_COMPOUND))
		{
			// RecordItem (Jukebox)
			ItemStack entry = fromDataOrEmpty(registry, data.getCompound(NbtKeys.RECORD));
			SimpleContainer inv = new SimpleContainer(1);
			inv.setItem(0, entry.copy());

			return inv;
		}
        else if (data.containsList(NbtKeys.BEES, Constants.NBT.TAG_COMPOUND))
        {
            // Beehives (Bee Spawn Eggs)
            NonNullList<ItemStack> items = getEntityStacksFromData(data, registry);

            if (!items.stream().allMatch(ItemStack::isEmpty))
            {
                return getAsInventory(items);
            }
        }

		return null;
	}

    private static boolean nbtInventoryHasSlots(@Nonnull ListTag list)
    {
        for (int i = 0; i < list.size(); i++)
        {
            CompoundTag entry = list.getCompoundOrEmpty(i);
            if (entry.contains(NbtKeys.SLOT)) { return true; }
        }

        return false;
    }

    private static boolean dataInventoryHasSlots(@Nonnull ListData list)
    {
        for (int i = 0; i < list.size(); i++)
        {
            CompoundData entry = list.getCompoundAt(i);
            if (entry.contains(NbtKeys.SLOT, Constants.NBT.TAG_BYTE)) { return true; }
        }

        return false;
    }

    /**
     * Executes the "Inventory Display Horse Fix" (Saddle Offset) for NBT-based Displays.
     *
     * @param nbt ()
     * @param slotCount ()
     * @param registry ()
     * @return ()
     * @deprecated Please Migrate to using the Data Tag system.
     */
    @Deprecated(forRemoval = true)
	public static Container getNbtInventoryHorseFix(@Nonnull CompoundTag nbt, int slotCount, @Nonnull RegistryAccess registry)
    {
        NonNullList<ItemStack> horseEquipment = NbtEntityUtils.getHorseEquipmentFromNbt(nbt, registry);

        if (slotCount > NbtInventory.MAX_SIZE)
        {
            slotCount = NbtInventory.MAX_SIZE;
        }

        // Shift inv ahead by 1 slot for horses (1.21 only)
        if (nbt.contains(NbtKeys.ITEMS))
        {
            if (slotCount < 0)
            {
                ListTag list = nbt.getListOrEmpty(NbtKeys.ITEMS);
                slotCount = list.size();
            }

            SimpleContainer inv = new SimpleContainer(slotCount + 1);

            inv.setItem(0, horseEquipment.getLast());

            NbtInventory nbtInv = NbtInventory.fromNbt(nbt, NbtKeys.ITEMS, false, registry);

            // Chested Horse
            if (nbtInv != null && !nbtInv.isEmpty())
            {
                NonNullList<ItemStack> items = nbtInv.sorted().toVanillaList(slotCount + 1);

                for (int i = 0; i < slotCount; i++)
                {
                    inv.setItem(i + 1, items.get(i));
                }
            }

            return inv;
        }
        // Saddled only fix
        else if (!horseEquipment.getLast().isEmpty())
        {
            SimpleContainer inv = new SimpleContainer(1);
            inv.setItem(0, horseEquipment.getLast().copy());

            return inv;
        }
        else if (nbt.contains(NbtKeys.ITEM))
        {
            // item (DecoratedPot, ItemEntity)
            ItemStack entry = fromNbtOrEmpty(registry, nbt.get(NbtKeys.ITEM));
            SimpleContainer inv = new SimpleContainer(1);
            inv.setItem(0, entry.copy());

            return inv;
        }

        return null;
    }

	/**
	 * Executes the "Inventory Display Horse Fix" (Saddle Offset) for NBT-based Displays.
	 *
	 * @param data ()
	 * @param slotCount ()
	 * @param registry ()
	 * @return ()
	 */
	public static Container getDataInventoryHorseFix(@Nonnull CompoundData data, int slotCount, @Nonnull RegistryAccess registry)
	{
		NonNullList<ItemStack> horseEquipment = DataEntityUtils.getHorseEquipment(data, registry);

		if (slotCount > NbtInventory.MAX_SIZE)
		{
			slotCount = NbtInventory.MAX_SIZE;
		}

		// Shift inv ahead by 1 slot for horses (1.21 only)
		if (data.contains(NbtKeys.ITEMS, Constants.NBT.TAG_LIST))
		{
			if (slotCount < 0)
			{
				ListData list = data.getList(NbtKeys.ITEMS);
				slotCount = list.size();
			}

			SimpleContainer inv = new SimpleContainer(slotCount + 1);

			inv.setItem(0, horseEquipment.getLast());

			NbtInventory nbtInv = NbtInventory.fromData(data, NbtKeys.ITEMS, false, registry);

			// Chested Horse
			if (nbtInv != null && !nbtInv.isEmpty())
			{
				NonNullList<ItemStack> items = nbtInv.sorted().toVanillaList(slotCount + 1);

				for (int i = 0; i < slotCount; i++)
				{
					inv.setItem(i + 1, items.get(i));
				}
			}

			return inv;
		}
		// Saddled only fix
		else if (!horseEquipment.getLast().isEmpty())
		{
			SimpleContainer inv = new SimpleContainer(1);
			inv.setItem(0, horseEquipment.getLast().copy());

			return inv;
		}
		else if (data.contains(NbtKeys.ITEM, Constants.NBT.TAG_COMPOUND))
		{
			// item (DecoratedPot, ItemEntity)
			ItemStack entry = fromDataOrEmpty(registry, data.getCompound(NbtKeys.ITEM));
			SimpleContainer inv = new SimpleContainer(1);
			inv.setItem(0, entry.copy());

			return inv;
		}

		return null;
	}

    @Nullable
    public static PlayerEnderChestContainer getPlayerEnderItems(Player player)
    {
        if (player != null)
        {
            return ((IMixinPlayerEntity) player).malilib_getEnderItems();
        }

        return null;
    }

	/**
	 * @deprecated Please Migrate to using the Data Tag system.
	 */
    @Nullable
    @Deprecated(forRemoval = true)
    public static PlayerEnderChestContainer getPlayerEnderItemsFromNbt(@Nonnull CompoundTag nbt, @Nonnull RegistryAccess registry)
    {
        if (nbt.contains(NbtKeys.ENDER_ITEMS))
        {
            PlayerEnderChestContainer inv = new PlayerEnderChestContainer();
            NbtView view = NbtView.getReader(nbt, registry);

            inv.fromSlots(view.getReader().listOrEmpty(NbtKeys.ENDER_ITEMS, ItemStackWithSlot.CODEC));

            return inv;
        }

        return null;
    }

	@Nullable
	public static PlayerEnderChestContainer getPlayerEnderItemsFromData(@Nonnull CompoundData data, @Nonnull RegistryAccess registry)
	{
//		LOGGER.debug("getPlayerEnderItemsFromData: containsList({}) : containsLeinient({})", data.contains(NbtKeys.ENDER_ITEMS, Constants.NBT.TAG_LIST), data.containsLenient(NbtKeys.ENDER_ITEMS));
		if (data.contains(NbtKeys.ENDER_ITEMS, Constants.NBT.TAG_LIST))
		{
			PlayerEnderChestContainer inv = new PlayerEnderChestContainer();
			NbtView view = NbtView.getReader(data, registry);

			inv.fromSlots(view.getReader().listOrEmpty(NbtKeys.ENDER_ITEMS, ItemStackWithSlot.CODEC));

//			LOGGER.debug("getPlayerEnderItemsFromData: inv [{}]", inv.size());
			return inv;
		}

//		LOGGER.debug("getPlayerEnderItemsFromData: inv: [NULL]");
		return null;
	}

	/**
	 * @deprecated Please Migrate to using the Data Tag system.
	 */
	@Deprecated(forRemoval = true)
    public static NonNullList<ItemStack> getSellingItemsFromNbt(@Nonnull CompoundTag nbt, @Nonnull RegistryAccess registry)
    {
        MerchantOffers offers = NbtEntityUtils.getTradeOffersFromNbt(nbt, registry);

        if (offers != null)
        {
            return getSellingItems(offers);
        }

        return NonNullList.create();
    }

	public static NonNullList<ItemStack> getSellingItemsFromData(@Nonnull CompoundData data, @Nonnull RegistryAccess registry)
	{
		MerchantOffers offers = DataEntityUtils.getTradeOffers(data, registry);

		if (offers != null)
		{
			return getSellingItems(offers);
		}

		return NonNullList.create();
	}

	public static NonNullList<ItemStack> getSellingItems(@Nonnull MerchantOffers offers)
    {
        if (!offers.isEmpty())
        {
            NonNullList<ItemStack> result = NonNullList.create();

			for (MerchantOffer entry : offers)
			{
				if (entry != null)
				{
					ItemStack sellItem = entry.getResult();
					result.add(sellItem.copy());
				}
			}

            return result;
        }

        return NonNullList.create();
    }

    /**
     * Returns the list of items currently stored in the given Shulker Box
     * (or other storage item with the same NBT data structure).
     * Does not keep empty slots.
     *
     * @param stackIn The item holding the inventory contents
     * @return ()
     */
    public static NonNullList<ItemStack> getStoredItems(ItemStack stackIn)
    {
        ItemContainerContents container = stackIn.getComponents().get(DataComponents.CONTAINER);

        if (container != null)
        {
            Iterator<ItemStack> iter = container.nonEmptyItemCopyStream().iterator();
            NonNullList<ItemStack> items = NonNullList.createWithCapacity((int) container.nonEmptyItemCopyStream().count());
            int i = 0;

            // Using 'container.copyTo(items)' will break Litematica's Material List
            while (iter.hasNext())
            {
                items.add(iter.next().copy());
                i++;
            }

            return items;
        }

        return NonNullList.create();
    }

    /**
     * Returns the list of items currently stored in the given Shulker Box
     * (or other storage item with the same NBT data structure).
     * Preserves empty slots.
     *
     * @param stackIn   The item holding the inventory contents
     * @param slotCount the maximum number of slots, and thus also the size of the list to create
     * @return ()
     */
    public static NonNullList<ItemStack> getStoredItems(ItemStack stackIn, int slotCount)
    {
        ItemContainerContents itemContainer = stackIn.getComponents().get(DataComponents.CONTAINER);

        // Using itemContainer.copyTo() does not preserve empty stacks.
        if (itemContainer != null)
        {
            long defSlotCount = itemContainer.allItemsCopyStream().count();

            // ContainerComponent.MAX_SLOTS = 256
            if (slotCount < 1)
            {
                slotCount = defSlotCount < 256 ? (int) defSlotCount : 256;
            }
            else
            {
                slotCount = Math.min(slotCount, 256);
            }

            // Fix slotCount for obvious items
            if ((stackIn.is(ItemTags.SHULKER_BOXES) ||
                stackIn.is(Items.CHEST) || stackIn.is(Items.TRAPPED_CHEST) ||
                stackIn.is(BlockItemTags.COPPER_CHESTS.item()) ||
                stackIn.is(Items.BARREL)) &&
                slotCount < NbtInventory.DEFAULT_SIZE)
            {
                slotCount = NbtInventory.DEFAULT_SIZE;
            }
            else if (stackIn.is(Items.CRAFTER) && slotCount < CrafterBlockEntity.CONTAINER_SIZE)
            {
                slotCount = CrafterBlockEntity.CONTAINER_SIZE;
            }

            NonNullList<ItemStack> items = NonNullList.createWithCapacity(slotCount);
            Iterator<ItemStack> iter = itemContainer.allItemsCopyStream().iterator();

            for (int i = 0; i < slotCount; i++)
            {
                ItemStack entry;

                if (iter.hasNext())
                {
                    entry = iter.next();
                }
                else
                {
                    entry = ItemStack.EMPTY;
                }

                items.add(entry.copy());
//                LOGGER.debug("getStoredItems()[{}] entry [{}], items [{}]", i, entry.toString(), items.get(i).toString());
            }

            return items;
        }
        else
        {
            return NonNullList.create();
        }
    }

	/**
	 * Returns whether a bundle item stack has Items
	 * @param stack ()
	 * @return ()
	 */
    public static boolean bundleHasItems(ItemStack stack)
    {
        BundleContents bundleContainer = stack.getComponents().get(DataComponents.BUNDLE_CONTENTS);

        if (bundleContainer != null)
        {
            return bundleContainer.isEmpty() == false;
        }

        return false;
    }

    /**
     * Returns a Fraction value, probably indicating fill % value, rather than an actual item count.
     *
     * @param stack ()
     * @return ()
     */
    public static Fraction bundleOccupancy(ItemStack stack)
    {
        BundleContents bundleContainer = stack.getComponents().get(DataComponents.BUNDLE_CONTENTS);

        if (bundleContainer != null)
        {
            return bundleContainer.weight().getOrThrow();
        }

        return Fraction.ZERO;
    }

    /**
     * Returns the "slot count" (Item Stacks) in the Bundle.
     *
     * @param stack ()
     * @return ()
     */
    public static int bundleCountItems(ItemStack stack)
    {
        BundleContents bundleContainer = stack.getComponents().get(DataComponents.BUNDLE_CONTENTS);

        if (bundleContainer != null)
        {
            return bundleContainer.size();
        }

        return -1;
    }

    /**
     * Returns a list of ItemStacks from the Bundle.  Does not preserve Empty Stacks.
     *
     * @param stackIn ()
     * @return ()
     */
    public static NonNullList<ItemStack> getBundleItems(ItemStack stackIn)
    {
        BundleContents bundleContainer = stackIn.getComponents().getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);

        if (bundleContainer != null && bundleContainer.equals(BundleContents.EMPTY) == false)
        {
            int maxSlots = bundleContainer.size();
            NonNullList<ItemStack> items = NonNullList.createWithCapacity(maxSlots);
            Iterator<ItemStack> iter = bundleContainer.itemCopyStream().iterator();

            while (iter.hasNext())
            {
                ItemStack slot = iter.next();

                if (slot.isEmpty() == false)
                {
                    items.add(slot.copy());
                }
            }

            return items;
        }

        return NonNullList.create();
    }

    /**
     * Returns a list of ItemStacks from the Bundle.  Preserves Empty Stacks up to maxSlots.
     *
     * @param stackIn ()
     * @param maxSlots ()
     * @return ()
     */
    public static NonNullList<ItemStack> getBundleItems(ItemStack stackIn, int maxSlots)
    {
        BundleContents bundleContainer = stackIn.getComponents().getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);

        if (bundleContainer != null && bundleContainer.equals(BundleContents.EMPTY) == false)
        {
            int defMaxSlots = bundleContainer.size();

            if (maxSlots < 1)
            {
                maxSlots = defMaxSlots;
            }
            else
            {
                maxSlots = maxSlots < 64 ? maxSlots : defMaxSlots;
            }

            NonNullList<ItemStack> items = NonNullList.createWithCapacity(maxSlots);
            Iterator<ItemStack> iter = bundleContainer.itemCopyStream().iterator();
            int limit = 0;

            while (iter.hasNext() && limit < maxSlots)
            {
                items.add(iter.next().copy());
                limit++;
            }

            return items;
        }

        return NonNullList.create();
    }

    /**
     * Returns a map of the stored item counts in the given Shulker Box
     * (or other storage item with the same NBT data structure).
     *
     * @param stackShulkerBox ()
     * @return ()
     */
    public static Object2IntOpenHashMap<ItemType> getStoredItemCounts(ItemStack stackShulkerBox)
    {
        Object2IntOpenHashMap<ItemType> map = new Object2IntOpenHashMap<>();
        NonNullList<ItemStack> items = getStoredItems(stackShulkerBox);

        for (ItemStack stack : items)
        {
            if (stack.isEmpty() == false)
            {
                map.addTo(new ItemType(stack), stack.getCount());
            }
        }

        return map;
    }

    /**
     * Returns a map of the stored item counts in the given inventory.
     * This also counts the contents of any Shulker Boxes
     * (or other storage item with the same NBT data structure).
     *
     * @param inv ()
     * @return ()
     */
    public static Object2IntOpenHashMap<ItemType> getInventoryItemCounts(Container inv)
    {
        Object2IntOpenHashMap<ItemType> map = new Object2IntOpenHashMap<>();
        final int slots = inv.getContainerSize();

        for (int slot = 0; slot < slots; ++slot)
        {
            ItemStack stack = inv.getItem(slot);

            if (stack.isEmpty() == false)
            {
                map.addTo(new ItemType(stack, false, true), stack.getCount());

                if (stack.getItem() instanceof BlockItem &&
                    ((BlockItem) stack.getItem()).getBlock() instanceof ShulkerBoxBlock)
                {
                    Object2IntOpenHashMap<ItemType> boxCounts = getStoredItemCounts(stack);

                    for (ItemType type : boxCounts.keySet())
                    {
                        map.addTo(type, boxCounts.getInt(type));
                    }
                }
            }
        }

        return map;
    }

    /**
     * Returns the given Inventory wrapped as a list of items
     *
     * @param inv ()
     * @return ()
     */
    public static NonNullList<ItemStack> getAsItemList(Container inv)
    {
        if (inv == null || inv.isEmpty())
        {
            return NonNullList.create();
        }

        int size = inv.getContainerSize();
        NonNullList<ItemStack> list = NonNullList.withSize(size, ItemStack.EMPTY);

        for (int i = 0; i < size; i++)
        {
            ItemStack entry = inv.getItem(i);

            if (!entry.isEmpty())
            {
                list.set(i, entry.copy());
            }
        }

        return list;
    }

    /**
     * Returns the given list of items wrapped as an InventoryBasic
     *
     * @param items ()
     * @return ()
     */
    public static @Nullable Container getAsInventory(NonNullList<ItemStack> items)
    {
        if (items == null || items.isEmpty())
        {
            return null;
        }

        SimpleContainer inv = new SimpleContainer(items.size());

        for (int slot = 0; slot < items.size(); ++slot)
        {
            inv.setItem(slot, items.get(slot).copy());
//            LOGGER.debug("getAsInventory()[{}] inv [{}], items [{}]", slot, inv.getStack(slot).toString(), items.get(slot).toString());
        }

        return inv;
    }

    /**
     * Creates an ItemStack via a String
     *
     * @param itemNameIn (String containing the item name)
     * @return (The ItemStack object or ItemStack.EMPTY, aka Air)
     */
    @Nullable
    public static ItemStack getItemStackFromString(String itemNameIn)
    {
        return getItemStackFromString(itemNameIn, -1, DataComponentMap.EMPTY);
    }

    /**
     * Creates an ItemStack via a String
     *
     * @param itemNameIn (String containing the item name)
     * @param data       (ComponentMap data to import)
     * @return (The ItemStack object or ItemStack.EMPTY, aka Air)
     */
    @Nullable
    public static ItemStack getItemStackFromString(String itemNameIn, DataComponentMap data)
    {
        return getItemStackFromString(itemNameIn, -1, data);
    }

    /**
     * Creates an ItemStack via a String
     *
     * @param itemNameIn (String containing the item name)
     * @param count      (How many in this stack)
     * @return (The ItemStack object or ItemStack.EMPTY, aka Air)
     */
    @Nullable
    public static ItemStack getItemStackFromString(String itemNameIn, int count)
    {
        return getItemStackFromString(itemNameIn, count, DataComponentMap.EMPTY);
    }

    /**
     * Creates an ItemStack via a String
     *
     * @param itemNameIn (String containing the item name)
     * @param count      (How many in this stack)
     * @param data       (ComponentMap data to import)
     * @return (The ItemStack object or ItemStack.EMPTY, aka Air)
     */
    @Nullable
    public static ItemStack getItemStackFromString(String itemNameIn, int count, @Nonnull DataComponentMap data)
    {
        if (itemNameIn.isEmpty() || itemNameIn.equals("empty") || itemNameIn.equals("minecraft:air") || itemNameIn.equals("air"))
        {
            return ItemStack.EMPTY;
        }
        Matcher matcherBase = PATTERN_ITEM_BASE.matcher(itemNameIn);
        String itemName;
        ItemStack stackOut;

        if (matcherBase.matches())
        {
            itemName = matcherBase.group("name");

            if (itemName != null)
            {
                Identifier itemId = Identifier.tryParse(itemName);
                Holder<Item> itemEntry = BuiltInRegistries.ITEM.get(itemId).orElse(null);

                if (itemEntry != null && itemEntry.isBound())
                {
                    if (count < 0)
                    {
                        stackOut = new ItemStack(itemEntry);
                    }
                    else
                    {
                        stackOut = new ItemStack(itemEntry, count);
                    }
                    if (data.isEmpty() == false && data.equals(DataComponentMap.EMPTY) == false)
                    {
                        stackOut.applyComponents(data);
                    }

                    return stackOut;
                }
                else
                {
                    MaLiLib.LOGGER.warn(StringUtils.translate("malilib.error.invalid_item_stack_entry.string", itemName));
                }
            }
        }

        return null;
    }

    /**
     * Create ItemStack from a string, using a Data Components aware method, wrapping the Vanilla ItemStringReader method
     *
     * @param stringIn (The string to parse)
     * @param registry (Dynamic Registry)
     * @return (The item stack with components, or null)
     */
    @Nullable
    public static ItemStack getItemStackFromString(String stringIn, @Nonnull RegistryAccess registry)
    {
        ItemParser itemStringReader = new ItemParser(registry);
	    ItemInput results;

        try
        {
            results = itemStringReader.parse(new StringReader(stringIn));
        }
        catch (CommandSyntaxException e)
        {
            MaLiLib.LOGGER.warn(StringUtils.translate("malilib.error.invalid_item_stack_entry.nbt_syntax", stringIn));
            return null;
        }

        ItemStack stackOut = new ItemStack(results.item());
        stackOut.applyComponentsAndValidate(results.components());

        return stackOut;
    }

    /**
     * Get an Item's Registry Entry.
     *
     * @param id ()
     * @param registry ()
     * @return ()
     */
    public static Holder<Item> getItemEntry(Identifier id, @Nonnull RegistryAccess registry)
    {
        try
        {
            return registry.lookupOrThrow(BuiltInRegistries.ITEM.key()).get(id).orElseThrow();
        }
        catch (Exception e)
        {
            return null;
        }
    }

    /**
     * Return whether the stack has Block Entity Nbt Data
     *
     * @param stack ()
     * @return ()
     */
    public static boolean hasStoredBlockEntityData(ItemStack stack)
    {
        return stack.has(DataComponents.BLOCK_ENTITY_DATA);
    }

    /**
     * Get the NBT Data out of a Stored Block Entity contained within an Item Stack.
     *
     * @param stack ()
     * @return ()
     * @deprecated Please Migrate to using the Data Tag system.
     */
    @Deprecated(forRemoval = true)
    public static CompoundTag getStoredBlockEntityNbt(ItemStack stack)
    {
        if (stack.has(DataComponents.BLOCK_ENTITY_DATA))
        {
            TypedEntityData<BlockEntityType<?>> component = stack.get(DataComponents.BLOCK_ENTITY_DATA);

            if (component != null)
            {
                return component.copyTagWithoutId();
            }
        }

        return new CompoundTag();
    }

	/**
	 * Get the Data Tag out of a Stored Block Entity contained within an Item Stack.
	 *
	 * @param stack ()
	 * @return ()
	 */
	public static CompoundData getStoredBlockEntityDataTag(ItemStack stack)
	{
		if (stack.has(DataComponents.BLOCK_ENTITY_DATA))
		{
			TypedEntityData<BlockEntityType<?>> component = stack.get(DataComponents.BLOCK_ENTITY_DATA);

			if (component != null)
			{
				return DataConverterNbt.fromVanillaCompound(component.copyTagWithoutId());
			}
		}

		return new CompoundData();
	}

	/**
	 * Return an item stack from NBT, or Empty
	 * @param tag ()
	 * @return ()
	 * @deprecated Please Migrate to using the Data Tag system.
	 */
	@Deprecated(forRemoval = true)
    public static ItemStack fromNbtOrEmpty(@Nullable Tag tag)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc.level != null)
        {
            return fromNbtOrEmpty(mc.level.registryAccess(), tag);
        }

        return ItemStack.EMPTY;
    }

	/**
	 * Return an item stack from Data Tag, or Empty
	 * @param data ()
	 * @return ()
	 */
	public static ItemStack fromDataOrEmpty(@Nullable CompoundData data)
	{
		Minecraft mc = Minecraft.getInstance();

		if (mc.level != null)
		{
			return fromDataOrEmpty(mc.level.registryAccess(), data);
		}

		return ItemStack.EMPTY;
	}

	/**
	 * Return an item stack from an NBT key
	 * @param nbt ()
	 * @param key ()
	 * @return ()
	 * @deprecated Please Migrate to using the Data Tag system.
	 */
	@Deprecated(forRemoval = true)
    public static ItemStack getStackCodec(@Nonnull CompoundTag nbt, String key)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc.level != null)
        {
            return getStackCodec(nbt, mc.level.registryAccess(), key);
        }

        return ItemStack.EMPTY;
    }

	/**
	 * Return an item stack from a Data Tag key
	 * @param data ()
	 * @param key ()
	 * @return ()
	 */
	public static ItemStack getStackCodec(@Nonnull CompoundData data, String key)
	{
		Minecraft mc = Minecraft.getInstance();

		if (mc.level != null)
		{
			return getStackCodec(data, mc.level.registryAccess(), key);
		}

		return ItemStack.EMPTY;
	}

	/**
	 * Insert an item stack into NBT using a key
	 * @param nbt ()
	 * @param stack ()
	 * @param key ()
	 * @return ()
	 * @deprecated Please Migrate to using the Data Tag system.
	 */
	@Deprecated(forRemoval = true)
    public static CompoundTag putStackCodec(@Nonnull CompoundTag nbt, @Nonnull ItemStack stack, String key)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc.level != null)
        {
            return putStackCodec(nbt, mc.level.registryAccess(), stack, key);
        }

        return new CompoundTag();
    }

	/**
	 * Insert an item stack into Data Tag using a key
	 * @param data ()
	 * @param stack ()
	 * @param key ()
	 * @return ()
	 */
	public static CompoundData putStackCodec(@Nonnull CompoundData data, @Nonnull ItemStack stack, String key)
	{
		Minecraft mc = Minecraft.getInstance();

		if (mc.level != null)
		{
			return putStackCodec(data, mc.level.registryAccess(), stack, key);
		}

		return new CompoundData();
	}

	/**
	 * Return an item stack from NBT, or Empty
	 * @param tag ()
	 * @param registry ()
	 * @return ()
	 * @deprecated Please Migrate to using the Data Tag system.
	 */
	@Deprecated(forRemoval = true)
    public static ItemStack fromNbtOrEmpty(@Nonnull RegistryAccess registry, @Nullable Tag tag)
    {
        if (tag == null)
        {
            return ItemStack.EMPTY;
        }

        return ItemStack.CODEC.parse(registry.createSerializationContext(NbtOps.INSTANCE), tag).resultOrPartial().orElse(ItemStack.EMPTY);
    }

	/**
	 * Return an item stack from Data Tag, or Empty
	 * @param tag ()
	 * @param registry ()
	 * @return ()
	 */
	public static ItemStack fromDataOrEmpty(@Nonnull RegistryAccess registry, @Nullable CompoundData tag)
	{
		if (tag == null)
		{
			return ItemStack.EMPTY;
		}

		return ItemStack.CODEC.parse(registry.createSerializationContext(NbtOps.INSTANCE), DataConverterNbt.toVanillaCompound(tag)).resultOrPartial().orElse(ItemStack.EMPTY);
	}

	/**
	 * Return a new NBT from an item stack
	 * @param stack ()
	 * @param registry ()
	 * @return ()
	 */
	public static CompoundTag toNbtOrEmpty(@Nonnull ItemStack stack, @Nonnull RegistryAccess registry)
	{
		return (CompoundTag) ItemStack.CODEC.encodeStart(registry.createSerializationContext(NbtOps.INSTANCE), stack).resultOrPartial().orElse(new CompoundTag());
	}

	/**
	 * Return a new Data Tag from an item stack
	 * @param stack ()
	 * @param registry ()
	 * @return ()
	 */
	public static CompoundData toDataOrEmpty(@Nonnull ItemStack stack, @Nonnull RegistryAccess registry)
	{
		return DataConverterNbt.fromVanillaCompound((CompoundTag) ItemStack.CODEC.encodeStart(registry.createSerializationContext(NbtOps.INSTANCE), stack).resultOrPartial().orElse(new CompoundTag()));
	}

	/**
	 * Return an item stack from an NBT key
	 * @param nbt ()
	 * @param registry ()
	 * @param key ()
	 * @return ()
	 * @deprecated Please Migrate to using the Data Tag system.
	 */
	@Deprecated(forRemoval = true)
    public static ItemStack getStackCodec(@Nonnull CompoundTag nbt, @Nonnull RegistryAccess registry, String key)
    {
        return nbt.read(key, ItemStack.CODEC, registry.createSerializationContext(NbtOps.INSTANCE)).orElse(ItemStack.EMPTY);
    }

	/**
	 * Return an item stack from a Data Tag key
	 * @param data ()
	 * @param registry ()
	 * @param key ()
	 * @return ()
	 */
	public static ItemStack getStackCodec(@Nonnull CompoundData data, @Nonnull RegistryAccess registry, String key)
	{
		return data.getCodec(key, ItemStack.CODEC, registry.createSerializationContext(DataOps.INSTANCE)).orElse(ItemStack.EMPTY);
	}

	/**
	 * Insert an item stack into NBT using a key
	 * @param nbt ()
	 * @param registry ()
	 * @param stack ()
	 * @param key ()
	 * @return ()
	 * @deprecated Please Migrate to using the Data Tag system.
	 */
	@Deprecated(forRemoval = true)
    public static CompoundTag putStackCodec(@Nonnull CompoundTag nbt, @Nonnull RegistryAccess registry, @Nonnull ItemStack stack, String key)
    {
        nbt.store(key, ItemStack.CODEC, registry.createSerializationContext(NbtOps.INSTANCE), stack);
        return nbt;
    }

	/**
	 * Insert an item stack into Data Tag using a key
	 * @param data ()
	 * @param registry ()
	 * @param stack ()
	 * @param key ()
	 * @return ()
	 */
	public static CompoundData putStackCodec(@Nonnull CompoundData data, @Nonnull RegistryAccess registry, @Nonnull ItemStack stack, String key)
	{
		return data.putCodec(key, ItemStack.CODEC, registry.createSerializationContext(DataOps.INSTANCE), stack);
	}

	/**
	 * Return the {@link InteractionHand} defined by the Slot config.
	 * If the config is set to 'ANY', then pick whichever hand is empty first; such that:<br>
	 * - If Both hands are Empty, return the Main Hand.<br>
	 * - If One Hand is Empty and not the other; use that Hand.<br>
	 * - If both hands are full, then return the Main Hand.
	 *
	 * @param slot      The {@link HandSlot} configuration.  If this is null, then the "Any" Hand Slot logic applies.
	 * @return          The {@link InteractionHand} associated with the {@link HandSlot} value, or the Main Hand.
	 */
	public static InteractionHand getHandSlot(@Nullable HandSlot slot)
	{
		if (slot == null)
		{
			slot = HandSlot.ANY;
		}

		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null) return slot.getHand();

		if (slot.getHand() == null)
		{
			return player.getOffhandItem().isEmpty()
			       ? (player.getMainHandItem().isEmpty() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND)
			       : InteractionHand.MAIN_HAND;
		}

		return slot.getHand();
	}

	/**
	 * Returns the Container object from any Compatible Menu Type.
	 * @param menu -
	 * @return -
	 */
	@Nullable
	public static Container getMenuAsContainer(@Nonnull AbstractContainerMenu menu)
	{
		return switch (menu)
		{
			case ChestMenu cm -> cm.getContainer();
			case DispenserMenu dm -> ((IMixinDispenserMenu) dm).malilib_getDispenser();
			case CrafterMenu cm -> cm.getContainer();
			case AbstractFurnaceMenu fm -> ((IMixinAbstractFurnaceMenu) fm).malilib_getContainer();
			case BrewingStandMenu bm -> ((IMixinBrewingStandMenu) bm).malilib_getBrewingStand();
			case HopperMenu hm -> ((IMixinHopperMenu) hm).malilib_getHopper();
			case LecternMenu lm -> ((IMixinLecternMenu) lm).malilib_getLectern();
			case ShulkerBoxMenu sbm -> ((IMixinShulkerBoxMenu) sbm).malilib_getContainer();
			default -> null;
		};
	}

	/**
	 * Return an Item List from a slotted Menu Screen.<br>
	 * This should Ignore the Player Inventory; by only checking the containerSize.
	 * The First slot refers to the "top most" container on the screen; meaning it will be
	 * the actual containerSize; because each "Slot" actually holds a copy of the entire Inventory; but
	 * checking each slot by slot number; is the correct way to get a copy of the Container's inventory.
	 * @param slots As obtained from an {@link AbstractContainerMenu}, synced by the Server.
	 * @return Return a slotted {@link NonNullList} of items
	 */
	public static NonNullList<ItemStack> getItemsFromSlots(@Nonnull final NonNullList<Slot> slots)
	{
		final int containerSize = slots.getFirst().container.getContainerSize();

		if (containerSize < 1 || containerSize > NbtInventory.MAX_SIZE)
		{
			return NonNullList.create();
		}

		NonNullList<ItemStack> list = NonNullList.withSize(containerSize, ItemStack.EMPTY);

		for (int i = 0; i < containerSize; i++)
		{
			// Don't crash if the slots *happen* to be smaller than containerSize
			if (slots.size() > i)
			{
				Slot slot = slots.get(i);

				if (slot.getContainerSlot() == slot.index ||
					slot.getContainerSlot() > containerSize)
				{
					if (slot.hasItem() && !slot.isFake())
					{
						list.set(i, slot.getItem().copy());
					}
					else
					{
						list.set(i, ItemStack.EMPTY);
					}
				}
			}
			else
			{
				list.set(i, ItemStack.EMPTY);
			}
		}

		return list;
	}

	public static ImmutableList<InventoryOverlaySlot> getSlotsFromContainer(@Nonnull Container inv)
	{
		return getSlotsFromContainer(inv, Set.of(), Set.of(), Color4f.ZERO, false, null, Set.of(), Color4f.ZERO, false, null);
	}

	public static ImmutableList<InventoryOverlaySlot> getSlotsFromContainer(@Nonnull Container inv, @Nonnull Set<Integer> disabledSlots)
	{
		return getSlotsFromContainer(inv, disabledSlots, Set.of(), Color4f.ZERO, false, null, Set.of(), Color4f.ZERO, false, null);
	}

	public static ImmutableList<InventoryOverlaySlot> getSlotsFromContainer(@Nonnull Container inv,
	                                                                        @Nonnull Set<Integer> bgSlots, Color4f bgColor)
	{
		return getSlotsFromContainer(inv, Set.of(), bgSlots, bgColor, false, null, Set.of(), Color4f.ZERO, false, null);
	}

	public static ImmutableList<InventoryOverlaySlot> getSlotsFromContainer(@Nonnull Container inv,
	                                                                        @Nonnull Set<Integer> fgSlots, Color4f fgColor, boolean fgBorder)
	{
		return getSlotsFromContainer(inv, Set.of(), Set.of(), Color4f.ZERO, false, null, fgSlots, fgColor, fgBorder, null);
	}

	public static ImmutableList<InventoryOverlaySlot> getSlotsFromContainer(@Nonnull Container inv, @Nonnull Set<Integer> disabledSlots,
	                                                                        @Nonnull Set<Integer> bgSlots, Color4f bgColor)
	{
		return getSlotsFromContainer(inv, disabledSlots, bgSlots, bgColor, false, null, Set.of(), Color4f.ZERO, false, null);
	}

	/**
	 * Build a List of InventoryOverlaySlot's with locked slots, or Highlight Colors
	 * @param inv The Container
	 * @param disabledSlots Any Locked Slots
	 * @param bgSlots Any Slots that needs a Background Highlight
	 * @param bgColor The Color to use for the Background Highlight
	 * @param bgBorder Display a colored Border
	 * @param bgBorderColor Optional Border color
	 * @param fgSlots Any Slots that needs a Foreground Highlight
	 * @param fgColor The Color to use for the Foreground Highlight
	 * @param fgBorder Display a colored Border
	 * @param fgBorderColor Optional Border color
	 * @return -
	 */
	public static ImmutableList<InventoryOverlaySlot> getSlotsFromContainer(@Nonnull Container inv, @Nonnull Set<Integer> disabledSlots,
	                                                                        @Nonnull Set<Integer> bgSlots, Color4f bgColor, boolean bgBorder, @Nullable Color4f bgBorderColor,
	                                                                        @Nonnull Set<Integer> fgSlots, Color4f fgColor, boolean fgBorder, @Nullable Color4f fgBorderColor)
	{
		ImmutableList.Builder<InventoryOverlaySlot> builder = ImmutableList.builder();

		for (int i = 0; i < inv.getContainerSize(); i++)
		{
			InventoryOverlaySlot result;
			ItemStack stack = inv.getItem(i);

			if (disabledSlots.contains(i))
			{
				result = InventoryOverlaySlot.LOCKED;
			}
			else if (stack.isEmpty())
			{
				result = InventoryOverlaySlot.EMPTY;
			}
			else
			{
				result = InventoryOverlaySlot.item(stack.copy());
			}

			if (bgSlots.contains(i))
			{
				if (bgBorder)
				{
					result = result.withBorderedBackground(bgColor, bgBorderColor);
				}
				else
				{
					result = result.withBackground(bgColor);
				}
			}

			if (fgSlots.contains(i))
			{
				if (fgBorder)
				{
					result = result.withBorderedForeground(fgColor, fgBorderColor);
				}
				else
				{
					result = result.withForeground(fgColor);
				}
			}

			builder.add(result);
		}

		return builder.build();
	}

	public static ImmutableList<InventoryOverlaySlot> getSlotsFromInventory(@Nonnull NonNullList<ItemStack> inv)
	{
		return getSlotsFromInventory(inv, Set.of(), Set.of(), Color4f.ZERO, false, null, Set.of(), Color4f.ZERO, false, null);
	}

	public static ImmutableList<InventoryOverlaySlot> getSlotsFromInventory(@Nonnull NonNullList<ItemStack> inv, @Nonnull Set<Integer> disabledSlots)
	{
		return getSlotsFromInventory(inv, disabledSlots, Set.of(), Color4f.ZERO, false, null, Set.of(), Color4f.ZERO, false, null);
	}

	public static ImmutableList<InventoryOverlaySlot> getSlotsFromInventory(@Nonnull NonNullList<ItemStack> inv,
	                                                                        @Nonnull Set<Integer> fgSlots, @Nonnull Color4f fgColor, boolean fgBorder)
	{
		return getSlotsFromInventory(inv, Set.of(), Set.of(), Color4f.ZERO, false, null, fgSlots, fgColor, fgBorder, null);
	}

	public static ImmutableList<InventoryOverlaySlot> getSlotsFromInventory(@Nonnull NonNullList<ItemStack> inv, @Nonnull Set<Integer> disabledSlots,
	                                                                        @Nonnull Set<Integer> bgSlots, @Nonnull Color4f bgColor)
	{
		return getSlotsFromInventory(inv, disabledSlots, bgSlots, bgColor, false, null, Set.of(), Color4f.ZERO, false, null);
	}

	/**
	 * Build a List of InventoryOverlaySlot's with locked slots, or Highlight Colors
	 * @param inv The Inventory
	 * @param disabledSlots Any Locked Slots
	 * @param bgSlots Any Slots that needs a Background Highlight
	 * @param bgColor The Color to use for the Background Highlight
	 * @param bgBorder Display a colored Border
	 * @param bgBorderColor Optional Border color
	 * @param fgSlots Any Slots that needs a Foreground Highlight
	 * @param fgColor The Color to use for the Foreground Highlight
	 * @param fgBorder Display a colored Border
	 * @param fgBorderColor Optional Border color
	 * @return -
	 */
	public static ImmutableList<InventoryOverlaySlot> getSlotsFromInventory(@Nonnull NonNullList<ItemStack> inv, @Nonnull Set<Integer> disabledSlots,
	                                                                        @Nonnull Set<Integer> bgSlots, Color4f bgColor, boolean bgBorder, @Nullable Color4f bgBorderColor,
	                                                                        @Nonnull Set<Integer> fgSlots, Color4f fgColor, boolean fgBorder, @Nullable Color4f fgBorderColor)
	{
		ImmutableList.Builder<InventoryOverlaySlot> builder = ImmutableList.builder();

		for (int i = 0; i < inv.size(); i++)
		{
			InventoryOverlaySlot result;
			ItemStack stack = inv.get(i);

			if (disabledSlots.contains(i))
			{
				result = InventoryOverlaySlot.LOCKED;
			}
			else if (stack.isEmpty())
			{
				result = InventoryOverlaySlot.EMPTY;
			}
			else
			{
				result = InventoryOverlaySlot.item(stack.copy());
			}

			if (bgSlots.contains(i))
			{
				if (bgBorder)
				{
					result = result.withBorderedBackground(bgColor, bgBorderColor);
				}
				else
				{
					result = result.withBackground(bgColor);
				}
			}

			if (fgSlots.contains(i))
			{
				if (fgBorder)
				{
					result = result.withBorderedForeground(fgColor, fgBorderColor);
				}
				else
				{
					result = result.withForeground(fgColor);
				}
			}

			builder.add(result);
		}

		return builder.build();
	}

    public static NonNullList<ItemStack> getEntityStacksFromData(@Nonnull CompoundData data, @Nonnull RegistryAccess registry)
    {
        // Beehive
        if (data.containsList(NbtKeys.BEES, Constants.NBT.TAG_COMPOUND))
        {
            NonNullList<ItemStack> stacks = NonNullList.withSize(6, ItemStack.EMPTY);
            Optional<List<BeehiveBlockEntity.Occupant>> beeOpt = data.getCodec(NbtKeys.BEES, BeehiveBlockEntity.Occupant.LIST_CODEC);
            List<BeehiveBlockEntity.Occupant> bees = new ArrayList<>();
            int count = 0;

            beeOpt.ifPresent(bees::addAll);

            for (BeehiveBlockEntity.Occupant bee : bees)
            {
                Optional<Holder<Item>> eggOpt = SpawnEggItem.byId(bee.entityData().type());

                if (eggOpt.isPresent())
                {
                    DataComponentPatch.Builder builder = DataComponentPatch.builder();
                    CompoundData tags = DataConverterNbt.fromVanillaCompound(bee.entityData().copyTagWithoutId());
                    Component name = DataEntityUtils.getCustomName(tags, registry);
                    PatchedDataComponentMap comp = new PatchedDataComponentMap(eggOpt.get().components());
                    List<Component> lore = new ArrayList<>();

                    boolean ageLocked = DataEntityUtils.isAgeLocked(tags);
                    int age = DataEntityUtils.getAge(tags).getLeft();
                    int hiveTicks = bee.ticksInHive();

                    if (name != null)
                    {
                        builder.set(DataComponents.CUSTOM_NAME, name);
                    }

                    if (age + hiveTicks < 0)
                    {
                        lore.add(StringUtils.translateAsText("malilib.gui.tooltip.lore.is_baby"));
                    }

                    if (ageLocked)
                    {
                        lore.add(StringUtils.translateAsText("malilib.gui.tooltip.lore.is_age_locked"));
                    }

                    if (!lore.isEmpty())
                    {
                        builder.set(DataComponents.LORE, new ItemLore(lore));
                    }

                    builder.set(DataComponents.ENTITY_DATA, bee.entityData());
                    comp.applyPatch(builder.build());
                    stacks.set(count, new ItemStack(eggOpt.get(), 1, comp));
                    count++;
                }
            }

            return stacks;
        }

        return NonNullList.create();
    }

    @Nullable
    public static ItemStack entityToStackOrNull(Entity entity)
    {
        if (entity == null) { return null; }
        return entity.getPickResult();
    }
}
