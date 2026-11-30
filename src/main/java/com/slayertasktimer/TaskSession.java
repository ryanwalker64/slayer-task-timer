package com.slayertasktimer;

import lombok.Getter;

/**
 * Pace tracking for the current slayer task: the kills and Slayer XP counted
 * so far, measured against a {@link PaceClock}. Holds no game references so
 * it can be unit tested.
 */
class TaskSession
{
	/** Kills needed before an estimate is shown. */
	static final int MIN_KILLS = 3;
	/** A single slow kill (bosses) is enough once this much time is on the clock. */
	static final long MIN_MS_FOR_SLOW_KILLS = 120_000;
	/** Elapsed time is never treated as shorter than this, to avoid silly early rates. */
	static final long RATE_FLOOR_MS = 60_000;
	/** A tick's slayer XP must exceed this many average kills to be treated as a superior. */
	static final int SUPERIOR_XP_FACTOR = 5;

	private final PaceClock clock = new PaceClock();

	/** Real monsters killed, after bracelet corrections. */
	@Getter
	private int kills;
	@Getter
	private long normalXp;
	@Getter
	private long superiorXp;
	@Getter
	private int superiorKills;
	private boolean superiorPending;

	private int tickKills;
	private long tickXp;

	/** Any sign of combat: damage dealt or taken, or combat XP gained. */
	void activity()
	{
		clock.activity();
	}

	/** The game's task count went down by {@code amount}. */
	void recordCountDrop(int amount)
	{
		if (!clock.isManualPaused() && amount > 0)
		{
			tickKills += amount;
			clock.kill();
		}
	}

	/** Slaughter triggered: a monster died without the count moving. */
	void recordSlaughterProc()
	{
		if (!clock.isManualPaused())
		{
			tickKills++;
			clock.kill();
		}
	}

	/** Expeditious triggered: one monster moved the count by two. */
	void recordExpeditiousProc()
	{
		if (!clock.isManualPaused())
		{
			tickKills--;
		}
	}

	void recordSlayerXp(int xp)
	{
		if (!clock.isManualPaused() && xp > 0)
		{
			tickXp += xp;
		}
	}

	void superiorSpawned()
	{
		superiorPending = true;
	}

	/**
	 * Advance the clock. Call once per game tick.
	 *
	 * @param deltaMs      real time since the previous call
	 * @param pauseAfterMs idle time before the clock pauses
	 * @param resetAfterMs time without a task kill before the pace is thrown away, 0 to disable
	 */
	void tick(long deltaMs, long pauseAfterMs, long resetAfterMs)
	{
		commitTick();

		if (clock.advance(deltaMs, pauseAfterMs, resetAfterMs))
		{
			reset();
		}
		else if (kills == 0 && clock.isIdlePaused())
		{
			// Combat that never led to a task kill was not part of this task.
			clock.discardTime();
		}
	}

	/** Time spent logged out or with the client closed. */
	void away(long ms)
	{
		clock.away(ms);
	}

	private void commitTick()
	{
		if (tickKills == 0 && tickXp == 0)
		{
			return;
		}

		final int newKills = Math.max(0, tickKills);
		final double avg = averageXpPerKill();
		if (superiorPending && newKills >= 1 && avg > 0
			&& tickXp > (newKills - 1 + SUPERIOR_XP_FACTOR) * avg)
		{
			final long others = Math.round((newKills - 1) * avg);
			superiorXp += tickXp - others;
			normalXp += others;
			superiorKills++;
			superiorPending = false;
		}
		else
		{
			normalXp += tickXp;
		}

		kills = Math.max(0, kills + tickKills);
		tickKills = 0;
		tickXp = 0;
	}

	/** Average slayer XP for one ordinary (non-superior) kill, or 0 if unknown. */
	double averageXpPerKill()
	{
		final int normalKills = kills - superiorKills;
		return normalKills > 0 ? normalXp / (double) normalKills : 0;
	}

	/** Average slayer XP of the superiors seen this task, or 0 if none. */
	double averageSuperiorXp()
	{
		return superiorKills > 0 ? superiorXp / (double) superiorKills : 0;
	}

	boolean isReady()
	{
		return kills >= MIN_KILLS || (kills >= 1 && clock.getActiveMs() >= MIN_MS_FOR_SLOW_KILLS);
	}

	double killsPerHour()
	{
		if (kills <= 0)
		{
			return 0;
		}
		return kills / (Math.max(RATE_FLOOR_MS, clock.getActiveMs()) / 3_600_000d);
	}

	long getActiveMs()
	{
		return clock.getActiveMs();
	}

	boolean isIdlePaused()
	{
		return clock.isIdlePaused();
	}

	boolean isManualPaused()
	{
		return clock.isManualPaused();
	}

	boolean isPaused()
	{
		return clock.isPaused();
	}

	void setManualPaused(boolean paused)
	{
		commitTick();
		clock.setManualPaused(paused);
	}

	/** Forget the pace. The task count itself lives in the game and is untouched. */
	void reset()
	{
		clock.restore(0, 0, false, false);
		kills = 0;
		normalXp = 0;
		superiorXp = 0;
		superiorKills = 0;
		superiorPending = false;
		tickKills = 0;
		tickXp = 0;
	}

	/** The pace so far, for keeping between sessions. The caller fills in the task details. */
	SavedTask save()
	{
		final SavedTask saved = new SavedTask();
		saved.activeMs = clock.savedMs();
		saved.kills = kills;
		saved.normalXp = normalXp;
		saved.superiorXp = superiorXp;
		saved.superiorKills = superiorKills;
		saved.msSinceKill = clock.savedMsSinceKill();
		saved.manualPaused = clock.isManualPaused();
		return saved;
	}

	/** Restore from {@link #save()}. Returns false and leaves the session empty if it makes no sense. */
	boolean load(SavedTask saved)
	{
		reset();
		if (saved == null || saved.activeMs < 0 || saved.kills < 0 || saved.normalXp < 0 || saved.superiorXp < 0
			|| saved.superiorKills < 0 || saved.superiorKills > saved.kills || saved.msSinceKill < 0)
		{
			return false;
		}
		kills = saved.kills;
		normalXp = saved.normalXp;
		superiorXp = saved.superiorXp;
		superiorKills = saved.superiorKills;
		clock.restore(saved.activeMs, saved.msSinceKill, saved.manualPaused, kills > 0);
		return true;
	}
}
