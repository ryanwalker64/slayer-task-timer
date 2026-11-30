package com.slayertasktimer;

/**
 * Expected-value maths for how the slayer bracelets change the number of real
 * kills needed to finish a task.
 *
 * <p>Both bracelets trigger on 25% of kills and use one charge per trigger.
 * While charges last, four kills move the task count by three (slaughter) or
 * five (expeditious) on average. Once the charges run out every kill counts
 * as one again.
 */
final class BraceletForecast
{
	private BraceletForecast()
	{
	}

	/** Average task count removed by one bracelet trigger's worth of kills (four kills). */
	private static double countPerFourKills(BraceletType type)
	{
		return type == BraceletType.SLAUGHTER ? 3 : 5;
	}

	/**
	 * Expected real monster kills needed to clear {@code remaining} task count.
	 *
	 * @param remaining       task count left
	 * @param type            bracelet in use, or null for none
	 * @param chargesAvailable total triggers available across the worn bracelet and spares
	 */
	static double expectedKills(int remaining, BraceletType type, int chargesAvailable)
	{
		if (remaining <= 0)
		{
			return 0;
		}
		if (type == null || chargesAvailable <= 0)
		{
			return remaining;
		}

		final double used = Math.min(chargesAvailable, chargesNeeded(remaining, type));
		// Slaughter: every trigger is one extra kill. Expeditious: every trigger saves one.
		return type == BraceletType.SLAUGHTER ? remaining + used : remaining - used;
	}

	/** Expected bracelet triggers if the bracelet stayed on for all of {@code remaining}. */
	static double chargesNeeded(int remaining, BraceletType type)
	{
		if (remaining <= 0 || type == null)
		{
			return 0;
		}
		return remaining / countPerFourKills(type);
	}
}
