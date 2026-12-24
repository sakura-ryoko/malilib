package fi.dy.masa.malilib.mixin.entity;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.monster.illager.Pillager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Pillager.class)
public interface IMixinPillager
{
    @Accessor("inventory")
    SimpleContainer malilib_getInventory();
}
