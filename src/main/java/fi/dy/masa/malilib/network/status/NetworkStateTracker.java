package fi.dy.masa.malilib.network.status;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.annotation.Nullable;
import com.google.common.collect.ImmutableList;
import org.apache.commons.lang3.tuple.Pair;

import fi.dy.masa.malilib.MaLiLibConfigs;
import fi.dy.masa.malilib.gui.Message;
import fi.dy.masa.malilib.util.InfoUtils;
import fi.dy.masa.malilib.util.StringUtils;

public class NetworkStateTracker
{
	private final String name;
	private final ConcurrentHashMap<NetworkState, Integer> states;
	private boolean isLocked;

	public NetworkStateTracker(final String name)
	{
		this.name = name;
		this.states = new ConcurrentHashMap<>(8, .9f, 1);
		this.isLocked = false;
	}

	public String name()
	{
		return this.name;
	}

	public void tickState(NetworkState state)
	{
		if (this.states.containsKey(state))
		{
			int count = this.states.remove(state);
			this.states.put(state, count + 1);
		}
		else
		{
			this.states.put(state, 1);
		}
	}

	public ImmutableList<NetworkState> states()
	{
		return ImmutableList.copyOf(this.states.keySet());
	}

	public boolean isEmpty()
	{
		return this.states.isEmpty();
	}

	public int size()
	{
		return this.states.size();
	}

	public int stateCount(NetworkState state)
	{
		return this.states.getOrDefault(state, 0);
	}

	public void lock()
	{
		this.isLocked = true;
	}

	public void unlock()
	{
		this.isLocked = false;
	}

	public boolean isLocked()
	{
		return this.isLocked;
	}

	public int failureCount()
	{
		if (!this.isEmpty())
		{
			int total = 0;

			for (Map.Entry<NetworkState, Integer> entry : this.states.entrySet())
			{
				if (entry == null) { continue; }
				final NetworkState state = entry.getKey();
				final int count = entry.getValue();

				if (state == NetworkState.VERSION_MISMATCH || state == NetworkState.GENERAL_ERROR)
				{
					total += count;
				}
			}

			return total;
		}

		return 0;
	}

	@Nullable
	public Pair<NetworkState, Integer> getTopState()
	{
		AtomicInteger lastCount = new AtomicInteger(0);
		AtomicReference<NetworkState> lastState = new AtomicReference<>(null);

		this.states.forEach(
				(state, count) ->
				{
					if (count >= lastCount.get())
					{
						lastCount.set(count);
						lastState.set(state);
					}
				}
		);

		if (lastState.get() != null)
		{
			return Pair.of(lastState.get(), lastCount.get());
		}

		return null;
	}

	public void displayGenericConnectedMessage()
	{
		if (MaLiLibConfigs.Generic.ENABLE_NETWORK_STATUS_MESSAGES.getBooleanValue())
		{
			final String fmt = StringUtils.translate("malilib.message.formatting_code.success");
			InfoUtils.showGuiOrInGameMessage(Message.MessageType.SUCCESS, "malilib.message.network_status", this.name(), fmt, NetworkState.CONNECTED.getDisplayName());
		}
	}

	public void displayGenericDisconnectedMessage()
	{
		if (MaLiLibConfigs.Generic.ENABLE_NETWORK_STATUS_MESSAGES.getBooleanValue())
		{
			final String fmt = StringUtils.translate("malilib.message.formatting_code.warning");
			InfoUtils.showGuiOrInGameMessage(Message.MessageType.WARNING, "malilib.message.network_status", this.name(), fmt, NetworkState.DISCONNECTED.getDisplayName());
		}
	}

	public void displayGenericErrorMessage()
	{
		if (MaLiLibConfigs.Generic.ENABLE_NETWORK_STATUS_MESSAGES.getBooleanValue())
		{
			final String fmt = StringUtils.translate("malilib.message.formatting_code.error");
			InfoUtils.showGuiOrInGameMessage(Message.MessageType.ERROR, "malilib.message.network_status", this.name(), fmt, NetworkState.GENERAL_ERROR.getDisplayName());
		}
	}

	public void displayTopStatusMessage()
	{
		if (!MaLiLibConfigs.Generic.ENABLE_NETWORK_STATUS_MESSAGES.getBooleanValue()) { return; }
		Pair<NetworkState, Integer> pair = this.getTopState();

		if (pair != null)
		{
			final NetworkState state = pair.getLeft();
			final int count = pair.getRight();
			final String status = state.getStateWithCount(count);

			if (state == NetworkState.CONNECTED)
			{
				final String fmt = StringUtils.translate("malilib.message.formatting_code.success");
				InfoUtils.showGuiOrInGameMessage(Message.MessageType.SUCCESS, "malilib.message.network_status", this.name(), fmt, status);
			}
			else if (state == NetworkState.DISCONNECTED)
			{
				final String fmt = StringUtils.translate("malilib.message.formatting_code.warning");
				InfoUtils.showGuiOrInGameMessage(Message.MessageType.WARNING, "malilib.message.network_status", this.name(), fmt, status);
			}
			else
			{
				final String fmt = StringUtils.translate("malilib.message.formatting_code.error");
				InfoUtils.showGuiOrInGameMessage(Message.MessageType.ERROR,"malilib.message.network_status", this.name(), fmt, status);
			}
		}
	}

	public void displayStatusAllMessages()
	{
		if (!MaLiLibConfigs.Generic.ENABLE_NETWORK_STATUS_MESSAGES.getBooleanValue()) { return; }
		if (!this.states.isEmpty())
		{
			for (Map.Entry<NetworkState, Integer> entry : this.states.entrySet())
			{
				if (entry == null) { continue; }
				final NetworkState state = entry.getKey();
				final int count = entry.getValue();
				final String status = state.getStateWithCount(count);

				if (state == NetworkState.CONNECTED)
				{
					final String fmt = StringUtils.translate("malilib.message.formatting_code.success");
					InfoUtils.showGuiOrInGameMessage(Message.MessageType.SUCCESS, "malilib.message.network_status", this.name(), fmt, status);
				}
				else if (state == NetworkState.DISCONNECTED)
				{
					final String fmt = StringUtils.translate("malilib.message.formatting_code.warning");
					InfoUtils.showGuiOrInGameMessage(Message.MessageType.WARNING, "malilib.message.network_status", this.name(), fmt, status);
				}
				else
				{
					final String fmt = StringUtils.translate("malilib.message.formatting_code.error");
					InfoUtils.showGuiOrInGameMessage(Message.MessageType.ERROR,"malilib.message.network_status", this.name(), fmt, status);
				}
			}
		}
	}

	public void reset()
	{
		this.states.clear();
		this.isLocked = false;
	}
}
