package fi.dy.masa.malilib.mixin.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.PillagerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fi.dy.masa.malilib.util.game.IEntityOwnedInventory;

@Mixin(PillagerEntity.class)
public abstract class MixinPillager extends Entity
{
    @Shadow @Final private SimpleInventory inventory;

    public MixinPillager(EntityType<?> type, World level)
    {
        super(type, level);
    }

    @Inject(
            method = "<init>",
            at = @At("RETURN")
    )
    private void malilib$onNewInventory(EntityType<?> type, World level, CallbackInfo ci)
    {
        ((IEntityOwnedInventory) this.inventory).malilib$setEntityOwner(this);
    }
}
