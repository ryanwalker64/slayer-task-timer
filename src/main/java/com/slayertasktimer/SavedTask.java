package com.slayertasktimer;

/** What is kept between sessions so a task in progress carries on where it left off. */
class SavedTask
{
	int target;
	int count;
	int braceletKills;
	long savedAt;

	long activeMs;
	int kills;
	long normalXp;
	long superiorXp;
	int superiorKills;
	long msSinceKill;
	boolean manualPaused;
}
