package com.slayertasktimer;

import java.awt.Color;
import java.awt.image.BufferedImage;
import net.runelite.api.MenuAction;
import net.runelite.client.ui.overlay.OverlayMenuEntry;
import net.runelite.client.ui.overlay.infobox.InfoBox;

class SlayerTaskTimerInfoBox extends InfoBox
{
	private static final Color PAUSED = new Color(255, 170, 0);

	private final SlayerTaskTimerPlugin plugin;

	SlayerTaskTimerInfoBox(BufferedImage image, SlayerTaskTimerPlugin plugin)
	{
		super(image, plugin);
		this.plugin = plugin;
		getMenuEntries().add(new OverlayMenuEntry(MenuAction.RUNELITE_INFOBOX,
			SlayerTaskTimerPlugin.MENU_RESET, SlayerTaskTimerPlugin.MENU_TARGET));
		getMenuEntries().add(new OverlayMenuEntry(MenuAction.RUNELITE_INFOBOX,
			SlayerTaskTimerPlugin.MENU_PAUSE, SlayerTaskTimerPlugin.MENU_TARGET));
	}

	@Override
	public boolean render()
	{
		return plugin.getSnapshot().isVisible();
	}

	@Override
	public String getText()
	{
		final TaskSnapshot s = plugin.getSnapshot();
		return s.isReady() ? Format.durationShort(s.getSecondsLeft()) : "...";
	}

	@Override
	public Color getTextColor()
	{
		return plugin.getSnapshot().isPaused() ? PAUSED : Color.WHITE;
	}

	@Override
	public String getTooltip()
	{
		final TaskSnapshot s = plugin.getSnapshot();
		final StringBuilder sb = new StringBuilder();
		sb.append(s.getTaskName()).append("</br>");
		sb.append("Kills left: ").append(s.getRemaining()).append("</br>");
		if (s.isReady())
		{
			sb.append("Kills/hr: ").append(Format.number(Math.round(s.getKillsPerHour()))).append("</br>");
			sb.append("Time left: ").append(Format.duration(s.getSecondsLeft()));
			if (s.isPaused())
			{
				sb.append(" (paused)");
			}
		}
		else
		{
			sb.append("Time left: calculating...");
		}
		if (s.getXpLeft() >= 0)
		{
			sb.append("</br>XP left: ~").append(Format.xp(s.getXpLeft()));
		}
		return sb.toString();
	}
}
