package com.slayertasktimer;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Notification;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup(SlayerTaskTimerConfig.GROUP)
public interface SlayerTaskTimerConfig extends Config
{
	String GROUP = "slayertasktimer";

	@ConfigSection(
		name = "Display",
		description = "Where the estimate is shown",
		position = 0
	)
	String displaySection = "display";

	@ConfigSection(
		name = "Pausing",
		description = "When the clock stops and when the pace starts again",
		position = 1
	)
	String pausingSection = "pausing";

	@ConfigItem(
		keyName = "showOverlay",
		name = "On-screen box",
		description = "Show the draggable box with kills left, time left and XP left",
		position = 0,
		section = displaySection
	)
	default boolean showOverlay()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showInfoBox",
		name = "Info box",
		description = "Show a small info box with the time left; hover it for the rest",
		position = 1,
		section = displaySection
	)
	default boolean showInfoBox()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showSidePanel",
		name = "Side panel",
		description = "Add a side panel with the full numbers and reset and pause buttons",
		position = 2,
		section = displaySection
	)
	default boolean showSidePanel()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showXpLeft",
		name = "Show XP left",
		description = "Show the approximate Slayer XP left in the task",
		position = 3,
		section = displaySection
	)
	default boolean showXpLeft()
	{
		return true;
	}

	@Range(max = 120)
	@Units(Units.MINUTES)
	@ConfigItem(
		keyName = "hideAfter",
		name = "Hide after no kills for",
		description = "The on-screen box and info box appear when you get a task kill and hide again after this long"
			+ " without one. 0 keeps them showing whenever you have a task. Raise it for slow boss tasks.",
		position = 4,
		section = displaySection
	)
	default int hideAfter()
	{
		return 5;
	}

	@ConfigItem(
		keyName = "taskCompleteNotification",
		name = "Task complete notification",
		description = "Send a RuneLite notification when you finish your Slayer task",
		position = 2
	)
	default Notification taskCompleteNotification()
	{
		return Notification.OFF;
	}

	@Range(min = 10, max = 600)
	@Units(Units.SECONDS)
	@ConfigItem(
		keyName = "pauseAfter",
		name = "Pause when out of combat for",
		description = "The clock stops after this long with no damage dealt or taken."
			+ " The idle stretch is taken back off the clock, so banking does not slow your pace."
			+ " Long boss kills are never paused, because you are in combat the whole time.",
		position = 0,
		section = pausingSection
	)
	default int pauseAfter()
	{
		return 60;
	}

	@Range(max = 240)
	@Units(Units.MINUTES)
	@ConfigItem(
		keyName = "resetAfter",
		name = "Start pace again after no kills for",
		description = "After this long without a task kill the pace is thrown away and measured afresh."
			+ " Time logged out counts. 0 never resets.",
		position = 1,
		section = pausingSection
	)
	default int resetAfter()
	{
		return 15;
	}
}
