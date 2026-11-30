package com.slayertasktimer;

import java.util.regex.Pattern;
import lombok.Getter;
import net.runelite.api.gameval.ItemID;

@Getter
public enum BraceletType
{
	/** 25% chance per kill that the task count does not go down. */
	SLAUGHTER(ItemID.BRACELET_OF_SLAUGHTER, "slaughterCharges",
		"Your bracelet of slaughter prevents your slayer", "bracelet of slaughter"),
	/** 25% chance per kill that the task count goes down by two. */
	EXPEDITIOUS(ItemID.EXPEDITIOUS_BRACELET, "expeditiousCharges",
		"Your expeditious bracelet helps you progress your", "expeditious bracelet");

	static final int FULL_CHARGES = 30;
	static final double PROC_CHANCE = 0.25;

	private final int itemId;
	private final String chargesKey;
	/** Start of the chat message shown when the bracelet triggers. */
	private final String procMessage;
	/** Matches the "Check" and "Break" messages. */
	private final Pattern chargesPattern;

	BraceletType(int itemId, String chargesKey, String procMessage, String itemName)
	{
		this.itemId = itemId;
		this.chargesKey = chargesKey;
		this.procMessage = procMessage;
		this.chargesPattern = Pattern.compile(itemName + " (?:has|will start afresh from) (\\d+) charges?");
	}
}
