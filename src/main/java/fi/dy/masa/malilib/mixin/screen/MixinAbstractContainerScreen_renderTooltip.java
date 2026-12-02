package fi.dy.masa.malilib.mixin.screen;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fi.dy.masa.malilib.event.RenderEventHandler;
import fi.dy.masa.malilib.render.GuiContext;

@Mixin(value = AbstractContainerScreen.class)
public abstract class MixinAbstractContainerScreen_renderTooltip
{
    @Shadow @Nullable protected abstract SlotWidget getHoveredSlot();

    @Inject(method = "extractRenderState", at = @At(value = "TAIL"))
    private void malilib_onRenderMouseoverTooltip(GuiGraphicsExtractor graphics, CallbackInfo ci)
    {
        SlotWidget hoveredSlot = this.getHoveredSlot();

        if (hoveredSlot != null && hoveredSlot.slot().hasItem())
        {
            if (!((AbstractContainerScreen<?>) (Object) this instanceof InventoryScreen))
            {
                ((RenderEventHandler) RenderEventHandler.getInstance()).onRenderTooltipLast(GuiContext.fromGuiGraphics(graphics), hoveredSlot.slot().getItem(), graphics.mouseX, graphics.mouseY);
            }
        }
    }
}
