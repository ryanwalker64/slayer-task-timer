package com.slayertasktimer;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class BraceletForecastTest
{
	private static final double EPS = 1e-9;

	@Test
	public void noBraceletIsOneKillPerCount()
	{
		assertEquals(100, BraceletForecast.expectedKills(100, null, 0), EPS);
		assertEquals(100, BraceletForecast.expectedKills(100, BraceletType.SLAUGHTER, 0), EPS);
		assertEquals(0, BraceletForecast.expectedKills(0, BraceletType.SLAUGHTER, 30), EPS);
	}

	@Test
	public void slaughterFullyCoveredAddsAThird()
	{
		// 90 count needs 30 triggers; 60 available covers it: 120 kills.
		assertEquals(120, BraceletForecast.expectedKills(90, BraceletType.SLAUGHTER, 60), EPS);
	}

	@Test
	public void slaughterRunningOutAddsOnlyTheChargesLeft()
	{
		// 300 count would want 100 triggers, only 30 available: 330 kills.
		assertEquals(330, BraceletForecast.expectedKills(300, BraceletType.SLAUGHTER, 30), EPS);
	}

	@Test
	public void expeditiousFullyCoveredSavesAFifth()
	{
		assertEquals(80, BraceletForecast.expectedKills(100, BraceletType.EXPEDITIOUS, 30), EPS);
	}

	@Test
	public void expeditiousRunningOutSavesOnlyTheChargesLeft()
	{
		// 200 count would want 40 triggers, only 10 available: 190 kills.
		assertEquals(190, BraceletForecast.expectedKills(200, BraceletType.EXPEDITIOUS, 10), EPS);
	}
}
