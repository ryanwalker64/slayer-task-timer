package com.slayertasktimer;

import lombok.Getter;

/**
 * The time side of the pace: how long you have really been fighting.
 *
 * <p>The clock runs while there has been recent combat activity. When activity
 * stops for longer than the pause threshold, the idle stretch is removed
 * again, so banking and breaks never count but a long boss kill (where you
 * are fighting the whole time) always does.
 */
class PaceClock
{
	@Getter
	private long activeMs;
	private long msSinceActivity;
	private long msSinceKill;
	private boolean started;
	@Getter
	private boolean idlePaused;
	@Getter
	private boolean manualPaused;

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
	}

	/** A task monster died. */
	void kill()
	{
		if (!manualPaused)
		{
			activity();
			msSinceKill = 0;
		}
	}

	/**
	 * Advance the clock by {@code deltaMs} of real time.
	 *
	 * @param pauseAfterMs idle time before the clock pauses
	 * @param resetAfterMs time without a task kill before the pace is stale, 0 to disable
	 * @return true if the pace is stale and should be thrown away
	 */
	boolean advance(long deltaMs, long pauseAfterMs, long resetAfterMs)
	{
		if (!started || manualPaused)
		{
			return false;
		}

		msSinceKill += deltaMs;
		if (resetAfterMs > 0 && msSinceKill >= resetAfterMs)
		{
			return true;
		}

		if (idlePaused)
		{
			return false;
		}

		activeMs += deltaMs;
		msSinceActivity += deltaMs;
		if (msSinceActivity >= pauseAfterMs)
		{
			dropTimeSinceActivity();
			idlePaused = true;
		}
		return false;
	}

	/** Time spent logged out or with the client closed. It counts towards the pace going stale. */
	void away(long ms)
	{
		if (started && !manualPaused && ms > 0)
		{
			msSinceKill += ms;
		}
	}

	void setManualPaused(boolean paused)
	{
		manualPaused = paused;
		if (paused)
		{
			dropTimeSinceActivity();
		}
		else
		{
			// Wait for the next sign of combat, with a full window before the pace goes stale.
			idlePaused = true;
			msSinceKill = 0;
		}
	}

	/** Forget the time on the clock, keeping its paused state. */
	void discardTime()
	{
		activeMs = 0;
		msSinceActivity = 0;
	}

	boolean isPaused()
	{
		return manualPaused || idlePaused;
	}

	/** Time up to the last activity: the part that is safe to keep between sessions. */
	long savedMs()
	{
		return idlePaused ? activeMs : Math.max(0, activeMs - msSinceActivity);
	}

	long savedMsSinceKill()
	{
		return msSinceKill;
	}

	void restore(long activeMs, long msSinceKill, boolean manualPaused, boolean started)
	{
		this.activeMs = activeMs;
		this.msSinceKill = msSinceKill;
		this.manualPaused = manualPaused;
		this.started = started;
		this.idlePaused = started;
		this.msSinceActivity = 0;
	}

	private void dropTimeSinceActivity()
	{
		activeMs = Math.max(0, activeMs - msSinceActivity);
		msSinceActivity = 0;
	}
}
