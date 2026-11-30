package com.slayertasktimer;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.api.MenuAction;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;

class SlayerTaskTimerOverlay extends OverlayPanel
{
	private static final Color PAUSED = new Color(255, 170, 0);
	/** Wide enough that "Time left" and "calculating..." fit on one line. */
	private static final int WIDTH = 160;

	private final SlayerTaskTimerPlugin plugin;
	private final SlayerTaskTimerConfig config;

	@Inject
	SlayerTaskTimerOverlay(SlayerTaskTimerPlugin plugin, SlayerTaskTimerConfig config)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.TOP_LEFT);
		panelComponent.setPreferredSize(new Dimension(WIDTH, 0));
		addMenuEntry(MenuAction.RUNELITE_OVERLAY, SlayerTaskTimerPlugin.MENU_RESET,
			SlayerTaskTimerPlugin.MENU_TARGET, e -> plugin.resetRate());
		addMenuEntry(MenuAction.RUNELITE_OVERLAY, SlayerTaskTimerPlugin.MENU_PAUSE,
			SlayerTaskTimerPlugin.MENU_TARGET, e -> plugin.togglePause());
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		final TaskSnapshot s = plugin.getSnapshot();
		if (!config.showOverlay() || !s.isVisible())
		{
			return null;
		}

		line("Kills left", Integer.toString(s.getRemaining()), Color.WHITE);
		// Orange means the clock is paused.
		line("Time left", s.isReady() ? Format.duration(s.getSecondsLeft()) : "calculating...",
			s.isPaused() ? PAUSED : Color.WHITE);
		if (config.showXpLeft() && s.getXpLeft() >= 0)
		{
			line("XP left", "~" + Format.xp(s.getXpLeft()), Color.WHITE);
		}

		return super.render(graphics);
	}

	private void line(String left, String right, Color rightColor)
	{
		panelComponent.getChildren().add(LineComponent.builder()
			.left(left)
			.right(right)
			.rightColor(rightColor)
			.build());
	}
}
