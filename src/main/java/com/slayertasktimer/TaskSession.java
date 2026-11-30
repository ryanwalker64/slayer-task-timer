package com.slayertasktimer;

import lombok.Getter;

/**
 * Pace tracking for the current slayer task. Holds no game references so it
 * can be unit tested.
 *
 * <p>The clock only runs while there has been recent combat activity. When
 * activity stops for longer than the pause threshold, the idle stretch is
 * removed from the clock again, so banking and breaks never count but a long
 * boss kill (where you are fighting the whole time) always does.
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

	@Getter
	private long activeMs;
	/** Real monsters killed, after bracelet corrections. */
	@Getter
	private int kills;
	@Getter
	private long normalXp;
	@Getter
	private long superiorXp;
	@Getter
	private int superiorKills;

	private long msSinceActivity;
	private long idleMs;
	private boolean started;
	@Getter
	private boolean idlePaused;
	@Getter
	private boolean manualPaused;
	private boolean superiorPending;

	private int tickKills;
	private long tickXp;

	/** Any sign of combat: damage dealt or taken, or combat XP gained. */
	void activity()
	{
		if (manualPaused)
		{
			return;
		}
		started = true;
		idlePaused = false;
		msSinceActivity = 0;
		idleMs = 0;
	}

	/** The game's task count went down by {@code amount}. */
	void recordCountDrop(int amount)
	{
		if (manualPaused || amount <= 0)
		{
			return;
		}
		tickKills += amount;
		activity();
	}

	/** Slaughter triggered: a monster died without the count moving. */
	void recordSlaughterProc()
	{
		if (!manualPaused)
		{
			tickKills++;
			activity();
		}
	}

	/** Expeditious triggered: one monster moved the count by two. */
	void recordExpeditiousProc()
	{
		if (!manualPaused)
		{
			tickKills--;
		}
	}

	void recordSlayerXp(int xp)
	{
		if (!manualPaused && xp > 0)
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
	 * @param resetAfterMs idle time before the pace is thrown away, 0 to disable
	 */
	void tick(long deltaMs, long pauseAfterMs, long resetAfterMs)
	{
		commitTick();

		if (!started || manualPaused)
		{
			return;
		}

		idleMs += deltaMs;
		if (resetAfterMs > 0 && idleMs >= resetAfterMs)
		{
			reset();
			return;
		}

		if (idlePaused)
		{
			return;
		}

		activeMs += deltaMs;
		msSinceActivity += deltaMs;
		if (msSinceActivity >= pauseAfterMs)
		{
			// Take the idle stretch back off the clock.
			activeMs = Math.max(0, activeMs - msSinceActivity);
			msSinceActivity = 0;
			idlePaused = true;
			if (kills == 0)
			{
				// Combat that never led to a task kill was not part of this task.
				activeMs = 0;
			}
		}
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
		return kills >= MIN_KILLS || (kills >= 1 && activeMs >= MIN_MS_FOR_SLOW_KILLS);
	}

	double killsPerHour()
	{
		if (kills <= 0)
		{
			return 0;
		}
		return kills / (Math.max(RATE_FLOOR_MS, activeMs) / 3_600_000d);
	}

	boolean isPaused()
	{
		return manualPaused || idlePaused;
	}

	void setManualPaused(boolean paused)
	{
		commitTick();
		manualPaused = paused;
		if (paused)
		{
			// Don't count the stretch since the last activity.
			activeMs = Math.max(0, activeMs - msSinceActivity);
			msSinceActivity = 0;
		}
		else
		{
			idlePaused = true;
			idleMs = 0;
		}
	}

	/** Forget the pace. The task count itself lives in the game and is untouched. */
	void reset()
	{
		activeMs = 0;
		kills = 0;
		normalXp = 0;
		superiorXp = 0;
		superiorKills = 0;
		msSinceActivity = 0;
		idleMs = 0;
		started = false;
		idlePaused = false;
		manualPaused = false;
		superiorPending = false;
		tickKills = 0;
		tickXp = 0;
	}

	/** Compact text form for saving between client restarts. */
	String save()
	{
		// Only time up to the last activity is safe to keep.
		final long safeMs = idlePaused ? activeMs : Math.max(0, activeMs - msSinceActivity);
		return safeMs + "," + kills + "," + normalXp + "," + superiorXp + "," + superiorKills;
	}

	/** Restore from {@link #save()}. Returns false and leaves the session empty if unreadable. */
	boolean load(String saved)
	{
		reset();
		if (saved == null || saved.isEmpty())
		{
			return false;
		}
		final String[] parts = saved.split(",");
		if (parts.length != 5)
		{
			return false;
		}
		try
		{
			activeMs = Long.parseLong(parts[0]);
			kills = Integer.parseInt(parts[1]);
			normalXp = Long.parseLong(parts[2]);
			superiorXp = Long.parseLong(parts[3]);
			superiorKills = Integer.parseInt(parts[4]);
		}
		catch (NumberFormatException e)
		{
			reset();
			return false;
		}
		if (activeMs < 0 || kills < 0 || normalXp < 0 || superiorXp < 0 || superiorKills < 0 || superiorKills > kills)
		{
			reset();
			return false;
		}
		started = kills > 0;
		idlePaused = started;
		return true;
	}
}
