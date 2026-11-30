package com.slayertasktimer;

import lombok.Builder;
import lombok.Value;

/** Everything the overlay, info box and side panel show, worked out once per game tick. */
@Value
@Builder
class TaskSnapshot
{
	static final TaskSnapshot NONE = TaskSnapshot.builder().build();

	boolean hasTask;
	/** Whether the on-screen box and info box should show: there has been a recent task kill. */
	boolean visible;
	String taskName;
	int remaining;
	int initial;

	/** True once there is enough data for an estimate. */
	boolean ready;
	boolean paused;
	boolean manualPaused;

	double killsPerHour;
	/** Seconds until the task is done at the current pace, or -1 if unknown. */
	long secondsLeft;
	/** Approximate slayer XP left in the task, or -1 if unknown. */
	long xpLeft;
	/** Kills bracelets have added (positive) or saved (negative) so far this task. */
	int braceletKills;

	double progress()
	{
		if (initial <= 0)
		{
			return 0;
		}
		return Math.max(0, Math.min(1, (initial - remaining) / (double) initial));
	}
}
