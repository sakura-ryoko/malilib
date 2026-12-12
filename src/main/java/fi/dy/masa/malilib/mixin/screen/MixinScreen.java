package fi.dy.masa.malilib.mixin.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fi.dy.masa.malilib.event.RenderEventHandler;
import fi.dy.masa.malilib.render.GuiContext;

@Mixin(Screen.class)
public abstract class MixinScreen
{
    @Inject(method = "extractRenderStateWithTooltipAndSubtitles",
            at = @At(value = "INVOKE",
                     target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;extractDeferredElements()V"))
    private void malilib_onRenderMouseoverTooltip(GuiGraphicsExtractor graphics, CallbackInfo ci)
    {
        if ((Object) this instanceof AbstractContainerScreen<?> screen)
        {
            SlotWidget hoveredSlot = ((IMixinAbstractContainerScreen) screen).malilib_getHoveredSlot();

            if (hoveredSlot != null && hoveredSlot.slot().hasItem())
            {
                graphics.nextStratum();
                ((RenderEventHandler) RenderEventHandler.getInstance()).onRenderTooltipLast(
                        GuiContext.fromGuiGraphics(graphics), hoveredSlot.slot().getItem(), graphics.mouseX(), graphics.mouseY());
            }
        }
    }
}
