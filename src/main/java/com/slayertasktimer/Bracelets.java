package com.slayertasktimer;

import java.util.EnumMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.config.ConfigManager;

/** Keeps track of the slayer bracelet in use and how many charges are left on it. */
@Singleton
class Bracelets
{
	private static final String CRUMBLES = "It then crumbles to dust";
	private static final Pattern PROC_CHARGES = Pattern.compile("It has (\\d+) charges? left");

	private final Client client;
	private final ConfigManager configManager;
	private final Map<BraceletType, Integer> charges = new EnumMap<>(BraceletType.class);
	/** The bracelet used on this task, so spares still count while it is taken off. */
	private BraceletType taskBracelet;

	@Inject
	Bracelets(Client client, ConfigManager configManager)
	{
		this.client = client;
		this.configManager = configManager;
	}

	/** Read the saved charges for the account that has just logged in. */
	void load()
	{
		taskBracelet = null;
		charges.clear();
		for (BraceletType type : BraceletType.values())
		{
			final Integer saved = configManager.getRSProfileConfiguration(
				SlayerTaskTimerConfig.GROUP, type.getChargesKey(), Integer.class);
			if (saved != null)
			{
				charges.put(type, saved);
			}
		}
	}

	void newTask()
	{
		taskBracelet = null;
	}

	/** Pick up the charges left from a bracelet's trigger, "Check" and "Break" messages. */
	void readMessage(String msg)
	{
		for (BraceletType type : BraceletType.values())
		{
			final boolean proc = msg.startsWith(type.getProcMessage());
			if (proc && msg.contains(CRUMBLES))
			{
				// The next bracelet starts full.
				setCharges(type, BraceletType.FULL_CHARGES);
				return;
			}
			final Matcher m = (proc ? PROC_CHARGES : type.getChargesPattern()).matcher(msg);
			if (m.find())
			{
				setCharges(type, Integer.parseInt(m.group(1)));
				return;
			}
		}
	}

	private void setCharges(BraceletType type, int value)
	{
		charges.put(type, value);
		configManager.setRSProfileConfiguration(SlayerTaskTimerConfig.GROUP, type.getChargesKey(), value);
	}

	/** Monsters you can expect to kill to clear {@code remaining} task count, allowing for bracelets. */
	double expectedKills(int remaining)
	{
		final BraceletType worn = worn();
		if (worn != null)
		{
			taskBracelet = worn;
		}
		if (taskBracelet == null)
		{
			return remaining;
		}

		final ItemContainer inventory = client.getItemContainer(InventoryID.INV);
		final int spares = inventory == null ? 0 : inventory.count(taskBracelet.getItemId());
		final int bracelets = spares + (worn == taskBracelet ? 1 : 0);
		if (bracelets == 0)
		{
			return remaining;
		}
		// Charges on a bracelet that has never been checked are taken as full.
		final int available = charges.getOrDefault(taskBracelet, BraceletType.FULL_CHARGES)
			+ (bracelets - 1) * BraceletType.FULL_CHARGES;
		return BraceletForecast.expectedKills(remaining, taskBracelet, available);
	}

	private BraceletType worn()
	{
		final ItemContainer equipment = client.getItemContainer(InventoryID.WORN);
		final Item gloves = equipment == null ? null : equipment.getItem(EquipmentInventorySlot.GLOVES.getSlotIdx());
		if (gloves != null)
		{
			for (BraceletType type : BraceletType.values())
			{
				if (type.getItemId() == gloves.getId())
				{
					return type;
				}
			}
		}
		return null;
	}
}
