package com.slayertasktimer;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.components.ProgressBar;

class SlayerTaskTimerPanel extends PluginPanel
{
	private static final Color PAUSED = new Color(255, 170, 0);

	private final JLabel title = new JLabel("No Slayer task");
	private final JLabel status = new JLabel(" ");
	private final JLabel remaining = value();
	private final JLabel pace = value();
	private final JLabel timeLeft = value();
	private final JLabel xpLeft = value();
	private final JLabel bracelet = value();
	private final ProgressBar progress = new ProgressBar();
	private final JButton pauseButton = new JButton("Pause");

	SlayerTaskTimerPanel(SlayerTaskTimerPlugin plugin)
	{
		setLayout(new BorderLayout(0, 8));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		setBackground(ColorScheme.DARK_GRAY_COLOR);

		final JPanel header = new JPanel(new GridLayout(0, 1, 0, 2));
		header.setBackground(ColorScheme.DARK_GRAY_COLOR);
		title.setFont(FontManager.getRunescapeBoldFont());
		title.setForeground(Color.WHITE);
		status.setFont(FontManager.getRunescapeSmallFont());
		status.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		header.add(title);
		header.add(status);

		final JPanel rows = new JPanel(new GridLayout(0, 2, 6, 6));
		rows.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		rows.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		row(rows, "Kills left", remaining);
		row(rows, "Kills/hr", pace);
		row(rows, "Time left", timeLeft);
		row(rows, "XP left", xpLeft);
		row(rows, "Bracelet", bracelet);

		progress.setMaximumValue(100);
		progress.setValue(0);
		progress.setCenterLabel("0%");
		progress.setBackground(ColorScheme.DARKER_GRAY_COLOR.darker());
		progress.setForeground(ColorScheme.PROGRESS_COMPLETE_COLOR.darker());

		final JPanel body = new JPanel(new BorderLayout(0, 8));
		body.setBackground(ColorScheme.DARK_GRAY_COLOR);
		body.add(rows, BorderLayout.CENTER);
		body.add(progress, BorderLayout.SOUTH);

		final JPanel buttons = new JPanel(new GridLayout(1, 2, 6, 0));
		buttons.setBackground(ColorScheme.DARK_GRAY_COLOR);
		final JButton resetButton = new JButton("Reset rate");
		resetButton.setToolTipText("Forget the pace so far and measure afresh from your next kill");
		resetButton.addActionListener(e -> plugin.resetRate());
		pauseButton.setToolTipText("Stop the clock until you resume");
		pauseButton.addActionListener(e -> plugin.togglePause());
		buttons.add(resetButton);
		buttons.add(pauseButton);

		add(header, BorderLayout.NORTH);
		add(body, BorderLayout.CENTER);
		add(buttons, BorderLayout.SOUTH);
	}

	private static JLabel value()
	{
		final JLabel label = new JLabel("-", SwingConstants.RIGHT);
		label.setFont(FontManager.getRunescapeSmallFont());
		label.setForeground(Color.WHITE);
		return label;
	}

	private static void row(JPanel rows, String name, JLabel value)
	{
		final JLabel label = new JLabel(name);
		label.setFont(FontManager.getRunescapeSmallFont());
		label.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		rows.add(label);
		rows.add(value);
	}

	/** Must be called on the Swing thread. */
	void update(TaskSnapshot s)
	{
		if (!s.isHasTask())
		{
			title.setText("No Slayer task");
			status.setText("Get a task to start the timer");
			for (JLabel label : new JLabel[]{remaining, pace, timeLeft, xpLeft, bracelet})
			{
				label.setText("-");
			}
			progress.setValue(0);
			progress.setCenterLabel("0%");
			pauseButton.setText("Pause");
			return;
		}

		title.setText(s.getTaskName());
		if (s.isManualPaused())
		{
			status.setText("Paused by you");
			status.setForeground(PAUSED);
		}
		else if (s.isPaused())
		{
			status.setText("Paused: out of combat");
			status.setForeground(PAUSED);
		}
		else if (!s.isReady())
		{
			status.setText("Calculating: needs a few kills");
			status.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		}
		else
		{
			status.setText("Tracking");
			status.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		}

		remaining.setText(s.getRemaining() + " / " + s.getInitial());
		pace.setText(s.isReady() ? Format.number(Math.round(s.getKillsPerHour())) : "-");
		timeLeft.setText(s.isReady() ? Format.duration(s.getSecondsLeft()) : "-");
		xpLeft.setText(s.getXpLeft() >= 0 ? "~" + Format.xp(s.getXpLeft()) : "-");
		final int extra = s.getBraceletKills();
		bracelet.setText(extra == 0 ? "-" : (extra > 0 ? "+" : "") + extra + (Math.abs(extra) == 1 ? " kill" : " kills"));
		bracelet.setToolTipText("Kills your bracelets have added (slaughter) or saved (expeditious) so far this task");

		final int percent = (int) Math.round(s.progress() * 100);
		progress.setValue(percent);
		progress.setCenterLabel(percent + "%");
		pauseButton.setText(s.isManualPaused() ? "Resume" : "Pause");
	}
}
