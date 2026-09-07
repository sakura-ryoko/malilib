package fi.dy.masa.malilib.mixin.entity;

import net.minecraft.entity.mob.PillagerEntity;
import net.minecraft.inventory.SimpleInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PillagerEntity.class)
public interface IMixinPillager
{
    @Accessor("inventory")
    SimpleInventory malilib_getInventory();
}
