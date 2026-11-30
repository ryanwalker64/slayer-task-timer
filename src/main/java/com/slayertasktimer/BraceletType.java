package com.slayertasktimer;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.ItemID;

@Getter
@RequiredArgsConstructor
public enum BraceletType
{
	/** 25% chance per kill that the task count does not go down. */
	SLAUGHTER(ItemID.BRACELET_OF_SLAUGHTER, "slaughterCharges"),
	/** 25% chance per kill that the task count goes down by two. */
	EXPEDITIOUS(ItemID.EXPEDITIOUS_BRACELET, "expeditiousCharges");

	static final int FULL_CHARGES = 30;
	static final double PROC_CHANCE = 0.25;

	private final int itemId;
	private final String chargesKey;
}
