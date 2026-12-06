package fi.dy.masa.malilib.mixin.test;

import net.minecraft.client.Minecraft;
import net.minecraft.client.main.GameConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fi.dy.masa.malilib.MaLiLibReference;

@Mixin(value = Minecraft.class, priority = 1001)
public abstract class MixinMinecraft_offlineDeveloperMode
{
	/**
	 * This stops the annoying authorization Server checks while running in an IDE / DEBUG MODE
	 */
	@Inject(method = "<init>", at = @At("HEAD"))
	private static void malilib_enableOfflineMode(GameConfig gameConfig, CallbackInfo ci)
	{
		if (MaLiLibReference.DEBUG_MODE && MaLiLibReference.RUNNING_IN_IDE && !gameConfig.game.offlineDeveloperMode)
		{
			gameConfig.game.offlineDeveloperMode = true;
		}
	}
}
