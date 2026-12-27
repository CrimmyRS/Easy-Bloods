package com.easybloods;

/** Counts blood runes gained at the moment fragments are used up, so banked runes are ignored. */
class RuneCounter
{
	private boolean hadFragments;
	private int lastRunes;
	private int crafted;

	void update(int runes, boolean fragments)
	{
		if (hadFragments && !fragments && runes > lastRunes)
		{
			crafted += runes - lastRunes;
		}
		hadFragments = fragments;
		lastRunes = runes;
	}

	/** Starts again from a saved total. */
	void load(int saved)
	{
		reset();
		crafted = saved;
	}

	void clearTotal()
	{
		crafted = 0;
	}

	int getCrafted()
	{
		return crafted;
	}

	void reset()
	{
		hadFragments = false;
		lastRunes = 0;
		crafted = 0;
	}
}
