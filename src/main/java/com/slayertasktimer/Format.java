package com.slayertasktimer;

import java.util.Locale;

final class Format
{
	private Format()
	{
	}

	/** "45s", "38 min", "1h 23m". */
	static String duration(long seconds)
	{
		if (seconds < 0)
		{
			return "?";
		}
		if (seconds < 60)
		{
			return "<1 min";
		}
		final long hours = seconds / 3600;
		final long minutes = (seconds % 3600) / 60;
		if (hours == 0)
		{
			return minutes + " min";
		}
		return hours + "h " + minutes + "m";
	}

	/** Short form for the info box: "38m", "1h23". */
	static String durationShort(long seconds)
	{
		if (seconds < 0)
		{
			return "?";
		}
		if (seconds < 60)
		{
			return "<1m";
		}
		final long hours = seconds / 3600;
		final long minutes = (seconds % 3600) / 60;
		if (hours == 0)
		{
			return minutes + "m";
		}
		return hours + "h" + String.format(Locale.ENGLISH, "%02d", minutes);
	}

	/** XP amounts: exact below 10,000, then shortened to "12.3K", "123K", "1.2M". */
	static String xp(long value)
	{
		if (value < 10_000)
		{
			return number(value);
		}
		if (value < 99_950)
		{
			return String.format(Locale.ENGLISH, "%.1fK", value / 1_000d);
		}
		if (value < 999_500)
		{
			return Math.round(value / 1_000d) + "K";
		}
		return String.format(Locale.ENGLISH, "%.1fM", value / 1_000_000d);
	}

	static String number(long value)
	{
		return String.format(Locale.ENGLISH, "%,d", value);
	}
}
