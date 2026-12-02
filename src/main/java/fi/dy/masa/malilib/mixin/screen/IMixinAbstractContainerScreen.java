package fi.dy.masa.malilib.mixin.screen;

import java.util.List;

import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractContainerScreen.class)
public interface IMixinAbstractContainerScreen
{
    @Accessor("slotGroups")
    List<SlotGroup> malilib_getSlots();

    @Accessor("leftPos")
    int malilib_getX();

    @Accessor("topPos")
    int malilib_getY();

    @Invoker("getHoveredSlot")
    SlotWidget malilib_getHoveredSlot();
}
