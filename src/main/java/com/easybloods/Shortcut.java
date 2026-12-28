package com.easybloods;

import net.runelite.api.gameval.ObjectID;

/** The Agility shortcuts that shorten a trip, and which one is worth using from where the player stands. */
enum Shortcut
{
	/** One-way, from the Blood Altar side into the mine. */
	WEST_ROCKS("West rocks", 73, ObjectID.ARCHEUUS_RUNESTONE_SHORTCUT_GREY_TOP),
	/** Between the mine and the Dark Altar. */
	NORTH_ROCKS("North rocks", 69, ObjectID.ARCHEUUS_RUNESTONE_SHORTCUT_GREY_SHORTCUT_NORTH),
	/** Also between the mine and the Dark Altar, saving less. */
	EAST_ROCKS("East rocks", 52, ObjectID.ARCHEUUS_RUNESTONE_SHORTCUT_MIDGREY_TOP,
		ObjectID.ARCHEUUS_RUNESTONE_SHORTCUT_MIDGREY_BOTTOM);

	final String text;
	private final int level;
	private final int[] objectIds;

	Shortcut(String text, int level, int... objectIds)
	{
		this.text = text;
		this.level = level;
		this.objectIds = objectIds;
	}

	boolean matches(int objectId)
	{
		for (int id : objectIds)
		{
			if (id == objectId)
			{
				return true;
			}
		}
		return false;
	}

	static boolean isShortcut(int objectId)
	{
		for (Shortcut shortcut : values())
		{
			if (shortcut.matches(objectId))
			{
				return true;
			}
		}
		return false;
	}

	/** The shortcut to highlight, or null. Nothing shortens the walk from the Dark Altar to the Blood Altar. */
	static Shortcut best(Step step, int agility, int x, int y)
	{
		if (step == Step.BLOOD_ALTAR)
		{
			return null;
		}
		boolean leaving = step == Step.DARK_ALTAR;
		// Shown on the way out of the mine or on the way back in, not once it is behind you
		if (inMine(x, y) != leaving)
		{
			return null;
		}
		// West of the mine and south of the Dark Altar is the walk back from the Blood Altar
		if (!leaving && x < 1752 && y < 3868)
		{
			// Still chiselling there means there are blocks left to craft
			if (step == Step.CHISEL)
			{
				return null;
			}
			if (agility >= WEST_ROCKS.level)
			{
				return WEST_ROCKS;
			}
		}
		if (agility >= NORTH_ROCKS.level)
		{
			return NORTH_ROCKS;
		}
		return agility >= EAST_ROCKS.level ? EAST_ROCKS : null;
	}

	private static boolean inMine(int x, int y)
	{
		return x >= 1752 && x <= 1771 && y >= 3842 && y <= 3872;
	}
}
