package com.slayertasktimer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class TaskSessionTest
{
	private static final long TICK = 600;
	private static final long PAUSE = 60_000;
	private static final long RESET = 15 * 60_000;

	private static void run(TaskSession s, long ms)
	{
		for (long t = 0; t < ms; t += TICK)
		{
			s.tick(TICK, PAUSE, RESET);
		}
	}

	/** Fight for {@code ms}, with activity every tick, then one kill worth {@code xp}. */
	private static void kill(TaskSession s, long ms, int count, int xp)
	{
		for (long t = 0; t < ms; t += TICK)
		{
			s.activity();
			s.tick(TICK, PAUSE, RESET);
		}
		s.recordCountDrop(count);
		s.recordSlayerXp(xp);
		s.tick(TICK, PAUSE, RESET);
	}

	@Test
	public void steadyKillsGiveTheRightRate()
	{
		final TaskSession s = new TaskSession();
		for (int i = 0; i < 20; i++)
		{
			kill(s, 29_400, 1, 100);
		}
		assertTrue(s.isReady());
		assertEquals(20, s.getKills());
		// One kill every 30 seconds is 120 an hour.
		assertEquals(120, s.killsPerHour(), 1);
		assertEquals(100, s.averageXpPerKill(), 1e-9);
	}

	@Test
	public void bankTripIsTakenOffTheClock()
	{
		final TaskSession s = new TaskSession();
		for (int i = 0; i < 10; i++)
		{
			kill(s, 29_400, 1, 100);
		}
		final long before = s.getActiveMs();
		run(s, 5 * 60_000);
		assertTrue(s.isIdlePaused());
		// The tick after the last kill is part of the idle stretch.
		assertEquals(before, s.getActiveMs(), TICK);
		for (int i = 0; i < 10; i++)
		{
			kill(s, 29_400, 1, 100);
		}
		assertFalse(s.isIdlePaused());
		assertEquals(120, s.killsPerHour(), 1);
	}

	@Test
	public void longBossKillNeverPauses()
	{
		final TaskSession s = new TaskSession();
		kill(s, 6 * 60_000, 1, 500);
		assertFalse(s.isIdlePaused());
		assertTrue(s.isReady());
		assertEquals(10, s.killsPerHour(), 0.1);
	}

	@Test
	public void burstKillsInOneTickAllCount()
	{
		final TaskSession s = new TaskSession();
		kill(s, 120_000, 9, 900);
		assertEquals(9, s.getKills());
		assertEquals(100, s.averageXpPerKill(), 1e-9);
	}

	@Test
	public void slaughterAddsAKillAndExpeditiousRemovesOne()
	{
		final TaskSession s = new TaskSession();
		kill(s, 10_000, 1, 100);
		// Slaughter: monster dies, count does not move.
		s.recordSlaughterProc();
		s.recordSlayerXp(100);
		s.tick(TICK, PAUSE, RESET);
		assertEquals(2, s.getKills());
		// Expeditious: one monster moves the count by two.
		s.recordCountDrop(2);
		s.recordExpeditiousProc();
		s.recordSlayerXp(100);
		s.tick(TICK, PAUSE, RESET);
		assertEquals(3, s.getKills());
		assertEquals(100, s.averageXpPerKill(), 1e-9);
	}

	@Test
	public void superiorXpIsKeptOutOfTheAverage()
	{
		final TaskSession s = new TaskSession();
		for (int i = 0; i < 10; i++)
		{
			kill(s, 10_000, 1, 150);
		}
		s.superiorSpawned();
		kill(s, 60_000, 1, 4200);
		assertEquals(11, s.getKills());
		assertEquals(1, s.getSuperiorKills());
		assertEquals(150, s.averageXpPerKill(), 1e-9);
		assertEquals(4200, s.averageSuperiorXp(), 1e-9);
	}

	@Test
	public void longIdleResetsThePace()
	{
		final TaskSession s = new TaskSession();
		for (int i = 0; i < 5; i++)
		{
			kill(s, 10_000, 1, 100);
		}
		run(s, RESET + 60_000);
		assertEquals(0, s.getKills());
		assertFalse(s.isReady());
	}

	@Test
	public void manualPauseStopsEverythingUntilResumed()
	{
		final TaskSession s = new TaskSession();
		for (int i = 0; i < 5; i++)
		{
			kill(s, 10_000, 1, 100);
		}
		final long before = s.getActiveMs();
		s.setManualPaused(true);
		kill(s, 30 * 60_000, 1, 100);
		assertEquals(5, s.getKills());
		assertTrue(s.getActiveMs() <= before);
		s.setManualPaused(false);
		kill(s, 10_000, 1, 100);
		assertEquals(6, s.getKills());
	}

	@Test
	public void earlierUnrelatedCombatIsDropped()
	{
		final TaskSession s = new TaskSession();
		// Ten minutes fighting something else, then a break.
		for (long t = 0; t < 10 * 60_000; t += TICK)
		{
			s.activity();
			s.tick(TICK, PAUSE, RESET);
		}
		run(s, 2 * 60_000);
		assertEquals(0, s.getActiveMs());
	}

	@Test
	public void saveAndLoadRoundTrip()
	{
		final TaskSession s = new TaskSession();
		for (int i = 0; i < 8; i++)
		{
			kill(s, 20_000, 1, 120);
		}
		final TaskSession loaded = new TaskSession();
		assertTrue(loaded.load(s.save()));
		assertEquals(s.getKills(), loaded.getKills());
		assertEquals(s.getNormalXp(), loaded.getNormalXp());
		assertTrue(loaded.isIdlePaused());
		final SavedTask nonsense = s.save();
		nonsense.kills = -1;
		assertFalse(new TaskSession().load(nonsense));
		assertFalse(new TaskSession().load(null));
	}

	@Test
	public void fightingSomethingElseForAgesResetsThePace()
	{
		final TaskSession s = new TaskSession();
		for (int i = 0; i < 5; i++)
		{
			kill(s, 10_000, 1, 100);
		}
		// In combat the whole time, but never a task kill.
		for (long t = 0; t < RESET + 60_000; t += TICK)
		{
			s.activity();
			s.tick(TICK, PAUSE, RESET);
		}
		assertEquals(0, s.getKills());
		// Only the fighting since the reset is on the clock, and it goes too after a break.
		assertTrue(s.getActiveMs() <= 61_000);
		run(s, 2 * 60_000);
		assertEquals(0, s.getActiveMs());
	}

	@Test
	public void timeLoggedOutCountsTowardsTheReset()
	{
		final TaskSession s = new TaskSession();
		for (int i = 0; i < 5; i++)
		{
			kill(s, 10_000, 1, 100);
		}
		final TaskSession shortBreak = new TaskSession();
		assertTrue(shortBreak.load(s.save()));
		shortBreak.away(5 * 60_000);
		shortBreak.tick(TICK, PAUSE, RESET);
		assertEquals(5, shortBreak.getKills());

		final TaskSession longBreak = new TaskSession();
		assertTrue(longBreak.load(s.save()));
		longBreak.away(3 * 60 * 60_000);
		longBreak.tick(TICK, PAUSE, RESET);
		assertEquals(0, longBreak.getKills());
	}

	@Test
	public void manualPauseSurvivesSaveAndLoad()
	{
		final TaskSession s = new TaskSession();
		for (int i = 0; i < 5; i++)
		{
			kill(s, 10_000, 1, 100);
		}
		s.setManualPaused(true);
		final TaskSession loaded = new TaskSession();
		assertTrue(loaded.load(s.save()));
		assertTrue(loaded.isManualPaused());
		// A manual pause holds the pace however long you are away.
		loaded.away(3 * 60 * 60_000);
		loaded.tick(TICK, PAUSE, RESET);
		assertEquals(5, loaded.getKills());
	}
}
