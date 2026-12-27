package com.easybloods;

import java.util.Set;

/** Estimates the blood runes made while earning the experience left to a level. */
final class RuneEstimate
{
	/** 23.8 xp at the Blood Altar plus 0.625 (a quarter of a block's 2.5) at the Dark Altar. */
	private static final double XP_PER_FRAGMENT = 24.425;

	private static final int[][] RAIMENTS = {
		{26850, 26858, 26864, 26870}, // Hat of the eye
		{26852, 26860, 26866, 26872}, // Robe top of the eye
		{26854, 26862, 26868, 26874}, // Robe bottoms of the eye
		{26856}, // Boots of the eye
	};
	private static final int ACTIVE_BLOOD_ESSENCE = 26392;
	private static final int LANTERN_WILLOW = 26838;
	private static final int LANTERN_BLISTERWOOD = 26844;
	private static final int LANTERN_MAGIC = 26846;
	private static final int LANTERN_REDWOOD = 26848;

	private RuneEstimate()
	{
	}

	/** Extra runes per fragment, as a percentage. The boosts add together. */
	static int bonusPercent(Set<Integer> worn, Set<Integer> inventory, boolean eliteDiary)
	{
		int pieces = 0;
		for (int[] colours : RAIMENTS)
		{
			for (int id : colours)
			{
				if (worn.contains(id))
				{
					pieces++;
					break;
				}
			}
		}
		int bonus = pieces * 10 + (pieces == RAIMENTS.length ? 20 : 0);
		if (inventory.contains(ACTIVE_BLOOD_ESSENCE))
		{
			bonus += 50;
		}
		// The lantern works from the inventory or when equipped
		if (has(worn, inventory, LANTERN_BLISTERWOOD))
		{
			bonus += 20;
		}
		else if (has(worn, inventory, LANTERN_MAGIC))
		{
			bonus += 10;
		}
		else if (has(worn, inventory, LANTERN_WILLOW) || has(worn, inventory, LANTERN_REDWOOD))
		{
			bonus += 5;
		}
		if (eliteDiary)
		{
			bonus += 10;
		}
		return bonus;
	}

	private static boolean has(Set<Integer> worn, Set<Integer> inventory, int id)
	{
		return worn.contains(id) || inventory.contains(id);
	}

	static int runes(int xpLeft, int bonusPercent)
	{
		long fragments = (long) Math.ceil(xpLeft / XP_PER_FRAGMENT);
		return (int) Math.round(fragments * (100 + bonusPercent) / 100.0);
	}
}
