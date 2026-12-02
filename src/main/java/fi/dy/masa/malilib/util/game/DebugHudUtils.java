package fi.dy.masa.malilib.util.game;

import java.util.Objects;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import fi.dy.masa.malilib.MaLiLib;

/**
 * You need to add the AW for the "ENTRIES" in the downstream mod.
 * There really is no other more "elegant" method for this to be able
 * to reliably register / unregister them.
 */
public class DebugHudUtils
{
	public static void register(@Nonnull ResourceKey<DebugScreenEntry> key, @Nonnull DebugScreenEntry entry)
	{
		if (Objects.equals(key.identifier().getNamespace(), "minecraft")) { return; }
		DebugScreenEntry val = BuiltInClientRegistries.DEBUG_SCREEN_ENTRY.getValue(key);

		if (val == null)
		{
			Minecraft mc = Minecraft.getInstance();

			try
			{
				Registry.register(BuiltInClientRegistries.DEBUG_SCREEN_ENTRY, key, entry);

				MaLiLib.debugLog("DebugHudUtils#register(): Registered [{}]", key.identifier().toString());

				if (mc.debugEntries == null) return;

				if (!mc.debugEntries.allStatuses.containsKey(key))
				{
					mc.debugEntries.allStatuses.put(key, DebugScreenEntryStatus.NEVER);
					mc.debugEntries.save();
				}
			}
			catch (Throwable e)
			{
				MaLiLib.LOGGER.error("DebugHudUtils#register(): Exception registering Debug Hud Entry: '{}'; {}", key.identifier().toString(), e.getLocalizedMessage());
			}
		}
	}

	public static void unregister(ResourceKey<DebugScreenEntry> key)
	{
		if (Objects.equals(key.identifier().getNamespace(), "minecraft")) { return; }
		Minecraft mc = Minecraft.getInstance();

		try
		{
			// Can't delete something from the registry, but we can remove it from the list.
//			DebugScreenEntries.ENTRIES_BY_ID.remove(id);
			MaLiLib.debugLog("DebugHudUtils#unregister(): Removing listing [{}]", key.identifier().toString());

			if (mc.debugEntries != null)
			{
				mc.debugEntries.allStatuses.remove(key);
				mc.debugEntries.currentlyEnabled.remove(key);
				mc.debugEntries.save();
			}
		}
		catch (Throwable e)
		{
			MaLiLib.LOGGER.error("DebugHudUtils#unregister(): Exception unregistering Debug Hud Entry: '{}'; {}", key.identifier().toString(), e.getLocalizedMessage());
		}
	}

	public static @Nullable DebugScreenEntryStatus getVisibility(ResourceKey<DebugScreenEntry> key)
	{
		Minecraft mc = Minecraft.getInstance();
		DebugScreenEntry entry = BuiltInClientRegistries.DEBUG_SCREEN_ENTRY.getValue(key);

		if (entry != null && mc.debugEntries != null &&
			mc.debugEntries.allStatuses.containsKey(key))
		{
			return mc.debugEntries.allStatuses.get(key);
		}

		return null;
	}

	public static void setVisibility(ResourceKey<DebugScreenEntry> key, DebugScreenEntryStatus visibility)
	{
		Minecraft mc = Minecraft.getInstance();
		DebugScreenEntry entry = BuiltInClientRegistries.DEBUG_SCREEN_ENTRY.getValue(key);

		if (entry != null && mc.debugEntries != null)
		{
			mc.debugEntries.allStatuses.put(key, visibility);
		}
	}
}
