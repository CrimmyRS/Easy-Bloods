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

	void reset()
	{
		hadDense = hadFragments = secondLoad = finalCraft = false;
	}
}
