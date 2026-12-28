package com.easybloods;

/**
 * Works out the next step from inventory contents.
 * A trip is: mine, venerate, chisel, mine, venerate, craft, chisel, craft.
 */
class CycleTracker
{
	private boolean hadDense;
	private boolean hadFragments;
	private boolean secondLoad;
	private boolean finalCraft;
	private boolean firstDone;

	Step update(int dense, int dark, boolean fragments, boolean full)
	{
		// Just venerated while already holding fragments: the second load is ready
		if (hadDense && dense == 0 && dark > 0)
		{
			secondLoad = fragments;
		}
		// Just used up the fragments at the Blood Altar
		if (hadFragments && !fragments)
		{
			finalCraft = dark > 0;
			secondLoad = false;
		}
		// The first load is done once it is all chiselled, until the fragments are all crafted
		if (fragments && dark == 0)
		{
			firstDone = true;
		}
		else if (!fragments && !finalCraft)
		{
			firstDone = false;
		}
		hadDense = dense > 0;
		hadFragments = fragments;

		if (dense > 0)
		{
			return full ? Step.DARK_ALTAR : Step.MINE;
		}
		if (dark > 0)
		{
			return secondLoad && fragments ? Step.BLOOD_ALTAR : Step.CHISEL;
		}
		return fragments && finalCraft ? Step.BLOOD_ALTAR : Step.MINE;
	}

	/** 1 or 2: which inventory of essence this trip is on. */
	int load()
	{
		return firstDone || finalCraft ? 2 : 1;
	}

	void reset()
	{
		hadDense = hadFragments = secondLoad = finalCraft = firstDone = false;
	}
}
