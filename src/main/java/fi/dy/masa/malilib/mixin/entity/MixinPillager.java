package fi.dy.masa.malilib.mixin.entity;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fi.dy.masa.malilib.util.game.IEntityOwnedInventory;

@Mixin(Pillager.class)
public abstract class MixinPillager extends Entity
{
    @Shadow @Final private SimpleContainer inventory;

    public MixinPillager(EntityType<?> type, Level level)
    {
        super(type, level);
    }

    @Inject(
            method = "<init>",
            at = @At("RETURN")
    )
    private void malilib$onNewInventory(EntityType<?> type, Level level, CallbackInfo ci)
    {
        ((IEntityOwnedInventory) this.inventory).malilib$setEntityOwner(this);
    }
}
