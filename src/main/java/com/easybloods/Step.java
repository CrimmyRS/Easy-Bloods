package com.easybloods;

public enum Step
{
	MINE("Mine dense runestone", "Dense runestone"),
	DARK_ALTAR("Venerate at the Dark Altar", "Dark Altar"),
	CHISEL("Chisel your dark blocks", null),
	BLOOD_ALTAR("Craft at the Blood Altar", "Blood Altar");

	final String text;
	final String objectName;

	Step(String text, String objectName)
	{
		this.text = text;
		this.objectName = objectName;
	}
}
