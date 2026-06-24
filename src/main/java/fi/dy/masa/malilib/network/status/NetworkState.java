package fi.dy.masa.malilib.network.status;

import fi.dy.masa.malilib.util.StringUtils;

public enum NetworkState
{
	CONNECTED           ("connected"),
	DISCONNECTED        ("disconnected"),
	VERSION_MISMATCH    ("version_mismatch"),
	GENERAL_ERROR       ("general_error"),
	;

	public static final String KEY = "malilib.label.network_state";
	private final String name;
	private final String translationKey;
	private final String stateWithCount;

	NetworkState(String name)
	{
		this.name = name;
		this.translationKey = KEY + "." + name;
		this.stateWithCount = this.translationKey + ".count";
	}

	public String getName()
	{
		return this.name;
	}

	public String getDisplayName()
	{
		return StringUtils.translate(this.translationKey);
	}
	public String getStateWithCount(final int count)
	{
		return StringUtils.translate(this.stateWithCount, count);
	}
}
