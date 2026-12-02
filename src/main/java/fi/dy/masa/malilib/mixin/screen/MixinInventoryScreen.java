package fi.dy.masa.malilib.mixin.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fi.dy.masa.malilib.event.RenderEventHandler;
import fi.dy.masa.malilib.render.GuiContext;

@Mixin(value = InventoryScreen.class)
public abstract class MixinInventoryScreen
{
    // Fix the Status Effects from overtaking the Tooltip rendering (Shulker Box Preview, etc.)
    @Inject(method = "extractRenderState",
            at = @At(value = "INVOKE",
                     target = "Lnet/minecraft/client/gui/screens/inventory/EffectsInInventory;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
                     shift = At.Shift.AFTER
            )
    )
    private void malilib_onPostInventoryStatusEffects(GuiGraphicsExtractor graphics, CallbackInfo ci)
    {
        SlotWidget focused = ((IMixinAbstractContainerScreen) this).malilib_getHoveredSlot();

        if (focused != null && focused.slot().hasItem())
        {
            ((RenderEventHandler) RenderEventHandler.getInstance()).onRenderTooltipLast(GuiContext.fromGuiGraphics(graphics), focused.slot().getItem(), graphics.mouseX, graphics.mouseY);
        }
    }
}
