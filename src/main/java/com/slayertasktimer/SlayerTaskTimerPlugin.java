package com.slayertasktimer;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.inject.Provides;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Skill;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.StatChanged;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.DBTableID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.Notifier;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.InfoBoxMenuClicked;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SkillIconManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.infobox.InfoBoxManager;
import net.runelite.client.util.Text;

@Slf4j
@PluginDescriptor(
	name = "Slayer Task Timer",
	description = "Shows the time and Slayer XP left on your Slayer task,"
		+ " including the effect of slaughter and expeditious bracelets",
	tags = {"slayer", "task", "time", "timer", "eta", "xp", "bracelet", "slaughter", "expeditious"}
)
public class SlayerTaskTimerPlugin extends Plugin
{
	static final String MENU_TARGET = "Slayer timer";
	static final String MENU_RESET = "Reset rate";
	static final String MENU_PAUSE = "Pause/resume";

	private static final String KEY_SESSION = "session";
	/** Keys from the first release, now folded into the one above. */
	private static final String[] OLD_KEYS = {"sessionTarget", "sessionCount", "braceletKills"};

	/** Task id the game uses for "Bosses"; the real boss is in a separate varbit. */
	private static final int BOSS_TASK_ID = 98;
	/** Mortimer modifier id for "task quantity". */
	private static final int MODIFIER_TASK_QUANTITY = 2;

	/** A superior appears on roughly 1 in 200 task kills (1 in 150 with Elite combat achievements). */
	private static final double SUPERIOR_RATE = 200;

	/** Game ticks to wait after login for the slayer values to arrive. */
	private static final int HYDRATE_MAX_TICKS = 5;
	private static final int SAVE_EVERY_TICKS = 100;
	private static final long MAX_TICK_MS = 5_000;

	/** Magic is left out: teleports and alchemy give Magic XP too. Spell damage still shows as a hitsplat. */
	private static final Set<Skill> COMBAT_SKILLS = EnumSet.of(
		Skill.ATTACK, Skill.STRENGTH, Skill.DEFENCE, Skill.RANGED, Skill.HITPOINTS, Skill.SLAYER);

	private static final String SUPERIOR_MESSAGE = "A superior foe has appeared";
	private static final String TASK_COMPLETE_MESSAGE = "You have completed your task!";

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private SlayerTaskTimerConfig config;

	@Inject
	private ConfigManager configManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private InfoBoxManager infoBoxManager;

	@Inject
	private ItemManager itemManager;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private Notifier notifier;

	@Inject
	private SkillIconManager skillIconManager;

	@Inject
	private SlayerTaskTimerOverlay overlay;

	@Inject
	private Bracelets bracelets;

	@Inject
	private Gson gson;

	private final TaskSession session = new TaskSession();
	private final Map<Skill, Integer> lastXp = new EnumMap<>(Skill.class);

	@Getter
	private volatile TaskSnapshot snapshot = TaskSnapshot.NONE;

	private SlayerTaskTimerInfoBox infoBox;
	private int infoBoxIcon;
	private SlayerTaskTimerPanel panel;
	private NavigationButton navButton;

	private boolean hydrated;
	private int hydrateTicks;
	private int lastCount = -1;
	private int lastTarget = -1;
	private String taskName;
	/** Kills the bracelets have added (slaughter) or saved (expeditious) this task. */
	private int braceletKills;
	/** When the last task kill happened, or 0 if there has been none since the task or client started. */
	private long lastKillNanos;
	private long lastTickNanos;
	private int ticksSinceSave;
	private int savedKills;
	private long lastAccount = -1;

	@Provides
	SlayerTaskTimerConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(SlayerTaskTimerConfig.class);
	}

	@Override
	protected void startUp()
	{
		overlayManager.add(overlay);
		panel = new SlayerTaskTimerPanel(this);
		updateInfoBox();
		updateSidePanel();
		resetTransientState();
	}

	@Override
	protected void shutDown()
	{
		// Shutdown runs off the client thread; hand the save to it.
		if (hydrated)
		{
			clientThread.invoke(this::saveSession);
		}
		overlayManager.remove(overlay);
		removeInfoBox();
		removeSidePanel();
		panel = null;
		snapshot = TaskSnapshot.NONE;
	}

	private void resetTransientState()
	{
		hydrated = false;
		hydrateTicks = 0;
		lastCount = -1;
		lastTarget = -1;
		lastTickNanos = 0;
		lastXp.clear();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		final GameState state = event.getGameState();
		if (state == GameState.LOGIN_SCREEN || state == GameState.HOPPING)
		{
			// The slayer values and XP all stream in again after login or a hop.
			// Treat them as unknown until they settle so the jump from 0 is never
			// mistaken for a new task or for XP gained.
			resetTransientState();
			snapshot = TaskSnapshot.NONE;
			pushToPanel();
		}
	}

	@Subscribe
	public void onGameTick(GameTick tick)
	{
		final long now = System.nanoTime();
		final long deltaMs = lastTickNanos == 0 ? 0 : Math.min(MAX_TICK_MS, (now - lastTickNanos) / 1_000_000);
		lastTickNanos = now;

		if (!hydrated)
		{
			tryHydrate();
			return;
		}

		if (lastCount > 0)
		{
			session.tick(deltaMs, config.pauseAfter() * 1000L, config.resetAfter() * 60_000L);
		}

		// Save on every kill, so a hop or logout loses nothing that was counted.
		if (session.getKills() != savedKills || ++ticksSinceSave >= SAVE_EVERY_TICKS)
		{
			saveSession();
		}

		snapshot = buildSnapshot();
		pushToPanel();
	}

	/** Adopt the game's slayer values once they have arrived after login. */
	private void tryHydrate()
	{
		final int count = client.getVarpValue(VarPlayerID.SLAYER_COUNT);
		final int target = client.getVarpValue(VarPlayerID.SLAYER_TARGET);
		if (count == 0 && target == 0 && ++hydrateTicks < HYDRATE_MAX_TICKS)
		{
			return;
		}

		lastCount = count;
		lastTarget = target;
		hydrated = true;

		final long account = client.getAccountHash();
		if (account != lastAccount)
		{
			// A kill on another account says nothing about this one.
			lastAccount = account;
			lastKillNanos = 0;
		}

		for (Skill skill : Skill.values())
		{
			lastXp.put(skill, client.getSkillExperience(skill));
		}
		bracelets.load();
		for (String old : OLD_KEYS)
		{
			configManager.unsetRSProfileConfiguration(SlayerTaskTimerConfig.GROUP, old);
		}

		taskName = count > 0 ? lookupTaskName() : null;
		updateInfoBox();
		restoreSession(count, target);
		snapshot = buildSnapshot();
		pushToPanel();
	}

	/** Keep the saved pace only if it clearly belongs to the task still in progress. */
	private void restoreSession(int count, int target)
	{
		SavedTask saved = null;
		try
		{
			saved = gson.fromJson(
				configManager.getRSProfileConfiguration(SlayerTaskTimerConfig.GROUP, KEY_SESSION), SavedTask.class);
		}
		catch (JsonParseException e)
		{
			log.debug("Ignoring unreadable saved pace", e);
		}

		final boolean sameTask = saved != null && count > 0 && saved.target == target && count <= saved.count;
		if (sameTask && session.load(saved))
		{
			braceletKills = saved.braceletKills;
			session.away(System.currentTimeMillis() - saved.savedAt);
		}
		else
		{
			session.reset();
			braceletKills = 0;
		}
		savedKills = session.getKills();
	}

	private void saveSession()
	{
		ticksSinceSave = 0;
		savedKills = session.getKills();
		if (!hydrated || client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		final SavedTask saved = session.save();
		saved.target = lastTarget;
		saved.count = lastCount;
		saved.braceletKills = braceletKills;
		saved.savedAt = System.currentTimeMillis();
		configManager.setRSProfileConfiguration(SlayerTaskTimerConfig.GROUP, KEY_SESSION, gson.toJson(saved));
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged event)
	{
		final int varpId = event.getVarpId();
		if (!hydrated || (varpId != VarPlayerID.SLAYER_COUNT && varpId != VarPlayerID.SLAYER_TARGET))
		{
			return;
		}

		final int count = client.getVarpValue(VarPlayerID.SLAYER_COUNT);
		final int target = client.getVarpValue(VarPlayerID.SLAYER_TARGET);

		// Getting the same monster again leaves the target unchanged, so a count
		// that goes up also means a new (or extended) task.
		final boolean targetChanged = target != lastTarget && target > 0;
		final boolean taskStarted = count > 0 && (lastCount <= 0 || targetChanged || count > lastCount);
		final int previousCount = lastCount;
		lastCount = count;
		lastTarget = target;

		if (taskStarted)
		{
			log.debug("New slayer task: target={} count={}", target, count);
			session.reset();
			bracelets.newTask();
			braceletKills = 0;
			lastKillNanos = 0;
			taskName = lookupTaskName();
			updateInfoBox();
			saveSession();
		}
		else if (previousCount > 0 && count < previousCount)
		{
			session.recordCountDrop(previousCount - count);
			lastKillNanos = System.nanoTime();
		}
	}

	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		final Skill skill = event.getSkill();
		final int xp = event.getXp();
		final Integer previous = lastXp.put(skill, xp);
		if (!hydrated || previous == null || xp <= previous || lastCount <= 0)
		{
			return;
		}

		if (skill == Skill.SLAYER)
		{
			session.recordSlayerXp(xp - previous);
		}
		if (COMBAT_SKILLS.contains(skill))
		{
			session.activity();
		}
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		// "Mine" covers damage you deal and damage dealt to you.
		if (hydrated && lastCount > 0 && event.getHitsplat().isMine())
		{
			session.activity();
		}
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (event.getType() != ChatMessageType.GAMEMESSAGE && event.getType() != ChatMessageType.SPAM)
		{
			return;
		}

		final String msg = Text.removeTags(event.getMessage());
		if (msg.startsWith(SUPERIOR_MESSAGE))
		{
			session.superiorSpawned();
		}
		else if (msg.startsWith(TASK_COMPLETE_MESSAGE))
		{
			notifier.notify(config.taskCompleteNotification(),
				"Slayer task complete" + (taskName != null ? ": " + taskName : ""));
		}
		else if (msg.startsWith(BraceletType.SLAUGHTER.getProcMessage()))
		{
			session.recordSlaughterProc();
			braceletKills++;
			lastKillNanos = System.nanoTime();
		}
		else if (msg.startsWith(BraceletType.EXPEDITIOUS.getProcMessage()))
		{
			session.recordExpeditiousProc();
			braceletKills--;
		}
		bracelets.readMessage(msg);
	}

	private String lookupTaskName()
	{
		try
		{
			final int taskId = client.getVarpValue(VarPlayerID.SLAYER_TARGET);
			final int row;
			if (taskId == BOSS_TASK_ID)
			{
				final var bossRows = client.getDBRowsByValue(
					DBTableID.SlayerTaskSublist.ID,
					DBTableID.SlayerTaskSublist.COL_TASK_SUBTABLE_ID,
					0,
					client.getVarbitValue(VarbitID.SLAYER_TARGET_BOSSID));
				if (bossRows.isEmpty())
				{
					return null;
				}
				row = (Integer) client.getDBTableField(bossRows.get(0), DBTableID.SlayerTaskSublist.COL_TASK, 0)[0];
			}
			else
			{
				final var taskRows = client.getDBRowsByValue(
					DBTableID.SlayerTask.ID, DBTableID.SlayerTask.COL_ID, 0, taskId);
				if (taskRows.isEmpty())
				{
					return null;
				}
				row = taskRows.get(0);
			}
			return (String) client.getDBTableField(row, DBTableID.SlayerTask.COL_NAME_UPPERCASE, 0)[0];
		}
		catch (RuntimeException e)
		{
			log.debug("Could not look up slayer task name", e);
			return null;
		}
	}

	private int initialAmount()
	{
		int initial = client.getVarpValue(VarPlayerID.SLAYER_COUNT_ORIGINAL);
		if (client.getVarbitValue(VarbitID.SLAYER_MODIFIER_ID) == MODIFIER_TASK_QUANTITY)
		{
			final boolean negative = client.getVarbitValue(VarbitID.SLAYER_MODIFIER_NEGATIVE) == 1;
			final int value = client.getVarbitValue(VarbitID.SLAYER_MODIFIER_VALUE);
			initial += negative ? -value : value;
		}
		return initial;
	}

	private TaskSnapshot buildSnapshot()
	{
		final int remaining = lastCount;
		if (remaining <= 0)
		{
			return TaskSnapshot.NONE;
		}
		if (taskName == null)
		{
			taskName = lookupTaskName();
			if (taskName != null)
			{
				updateInfoBox();
			}
		}

		final boolean ready = session.isReady();
		final double killsPerHour = session.killsPerHour();
		final double killsLeft = bracelets.expectedKills(remaining);

		long secondsLeft = -1;
		long xpLeft = -1;
		if (ready && killsPerHour > 0)
		{
			secondsLeft = Math.round(killsLeft / killsPerHour * 3600);

			final double xpPerKill = session.averageXpPerKill();
			if (xpPerKill > 0)
			{
				final double superiors = killsLeft / SUPERIOR_RATE;
				xpLeft = Math.round(killsLeft * xpPerKill + superiors * session.averageSuperiorXp());
			}
		}

		return TaskSnapshot.builder()
			.hasTask(true)
			.visible(recentlyKilled())
			.taskName(taskName != null ? taskName : "Slayer task")
			.remaining(remaining)
			.initial(Math.max(remaining, initialAmount()))
			.ready(ready)
			.paused(session.isPaused())
			.manualPaused(session.isManualPaused())
			.killsPerHour(killsPerHour)
			.secondsLeft(secondsLeft)
			.xpLeft(xpLeft)
			.braceletKills(braceletKills)
			.build();
	}

	/** True if there has been a task kill within the "hide after" time. */
	private boolean recentlyKilled()
	{
		if (lastKillNanos == 0)
		{
			return false;
		}
		final long hideAfterMinutes = config.hideAfter();
		return hideAfterMinutes == 0
			|| System.nanoTime() - lastKillNanos < hideAfterMinutes * 60_000_000_000L;
	}

	/** Throw the pace away and measure afresh from the next kill. */
	void resetRate()
	{
		clientThread.invoke(() ->
		{
			session.reset();
			if (hydrated)
			{
				saveSession();
				snapshot = buildSnapshot();
				pushToPanel();
			}
		});
	}

	void togglePause()
	{
		clientThread.invoke(() ->
		{
			session.setManualPaused(!session.isManualPaused());
			if (hydrated)
			{
				saveSession();
				snapshot = buildSnapshot();
				pushToPanel();
			}
		});
	}

	@Subscribe
	public void onInfoBoxMenuClicked(InfoBoxMenuClicked event)
	{
		if (event.getInfoBox() != infoBox)
		{
			return;
		}
		final String option = event.getEntry().getOption();
		if (MENU_RESET.equals(option))
		{
			resetRate();
		}
		else if (MENU_PAUSE.equals(option))
		{
			togglePause();
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!SlayerTaskTimerConfig.GROUP.equals(event.getGroup()))
		{
			return;
		}
		clientThread.invoke(this::updateInfoBox);
		updateSidePanel();
	}

	/** Add, remove or re-make the info box so it matches the setting and shows the current task's icon. */
	private void updateInfoBox()
	{
		final int icon = TaskIcons.forTask(taskName);
		if (infoBox != null && (!config.showInfoBox() || icon != infoBoxIcon))
		{
			removeInfoBox();
		}
		if (config.showInfoBox() && infoBox == null)
		{
			infoBoxIcon = icon;
			infoBox = new SlayerTaskTimerInfoBox(itemManager.getImage(icon), this);
			infoBoxManager.addInfoBox(infoBox);
		}
	}

	private void removeInfoBox()
	{
		if (infoBox != null)
		{
			infoBoxManager.removeInfoBox(infoBox);
			infoBox = null;
		}
	}

	private void updateSidePanel()
	{
		if (config.showSidePanel() && navButton == null)
		{
			final BufferedImage icon = SidebarIcon.create(skillIconManager.getSkillImage(Skill.SLAYER));
			navButton = NavigationButton.builder()
				.tooltip("Slayer Task Timer")
				.icon(icon)
				.priority(6)
				.panel(panel)
				.build();
			clientToolbar.addNavigation(navButton);
		}
		else if (!config.showSidePanel())
		{
			removeSidePanel();
		}
	}

	private void removeSidePanel()
	{
		if (navButton != null)
		{
			clientToolbar.removeNavigation(navButton);
			navButton = null;
		}
	}

	private void pushToPanel()
	{
		final SlayerTaskTimerPanel p = panel;
		final TaskSnapshot s = snapshot;
		if (p != null && navButton != null)
		{
			SwingUtilities.invokeLater(() -> p.update(s));
		}
	}
}
