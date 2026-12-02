package fi.dy.masa.malilib.mixin.test;

import net.minecraft.util.DevUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fi.dy.masa.malilib.MaLiLibReference;

@Mixin(value = DevUtil.class)
public class MixinDevUtil
{
    @Shadow public static boolean IS_RUNNING_IN_IDE;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void malilib_sharedConstants(CallbackInfo ci)
    {
        IS_RUNNING_IN_IDE = MaLiLibReference.RUNNING_IN_IDE || MaLiLibReference.EXPERIMENTAL_MODE;
    }
}
