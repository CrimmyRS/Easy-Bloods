package com.easybloods;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;

@ConfigGroup("easybloods")
public interface EasyBloodsConfig extends Config
{
	@ConfigSection(name = "Steps", description = "Steps settings", position = 0)
	String steps = "steps";

	@ConfigSection(name = "Custom targets", description = "Custom targets settings", position = 1)
	String custom = "custom";

	@ConfigSection(name = "Style", description = "Style settings", position = 2)
	String style = "style";

	@ConfigSection(name = "Goals", description = "Goal settings", position = 3)
	String goals = "goals";

	@Range(max = 10_000_000)
	@ConfigItem(keyName = "runeTarget", name = "Blood rune target", description = "Total runes to craft (0 is off)", section = goals, position = 0)
	default int runeTarget()
	{
		return 0;
	}

	@Range(max = 99)
	@ConfigItem(keyName = "levelTarget", name = "Runecraft level target", description = "Level to reach (0 is off)", section = goals, position = 1)
	default int levelTarget()
	{
		return 0;
	}

	@ConfigItem(keyName = "resetRunes", name = "Reset rune count", description = "Tick to set the saved count to 0", section = goals, position = 2)
	default boolean resetRunes()
	{
		return false;
	}

	@ConfigItem(keyName = "mineEnabled", name = "Highlight Runestone", description = "Highlight the Runestone step", section = steps, position = 0)
	default boolean mineEnabled()
	{
		return true;
	}

	@Alpha
	@ConfigItem(keyName = "mineColor", name = "Runestone colour", description = "Colour for the Runestone step", section = steps, position = 1)
	default Color mineColor()
	{
		return new Color(0, 255, 0, 180);
	}

	@ConfigItem(keyName = "darkAltarEnabled", name = "Highlight Dark Altar", description = "Highlight the Dark Altar step", section = steps, position = 2)
	default boolean darkAltarEnabled()
	{
		return true;
	}

	@Alpha
	@ConfigItem(keyName = "darkAltarColor", name = "Dark Altar colour", description = "Colour for the Dark Altar step", section = steps, position = 3)
	default Color darkAltarColor()
	{
		return new Color(0, 200, 255, 180);
	}

	@ConfigItem(keyName = "chiselEnabled", name = "Highlight Chisel", description = "Highlight the Chisel step", section = steps, position = 4)
	default boolean chiselEnabled()
	{
		return true;
	}

	@Alpha
	@ConfigItem(keyName = "chiselColor", name = "Chisel colour", description = "Colour for the Chisel step", section = steps, position = 5)
	default Color chiselColor()
	{
		return new Color(255, 255, 0, 180);
	}

	@ConfigItem(keyName = "bloodAltarEnabled", name = "Highlight Blood Altar", description = "Highlight the Blood Altar step", section = steps, position = 6)
	default boolean bloodAltarEnabled()
	{
		return true;
	}

	@Alpha
	@ConfigItem(keyName = "bloodAltarColor", name = "Blood Altar colour", description = "Colour for the Blood Altar step", section = steps, position = 7)
	default Color bloodAltarColor()
	{
		return new Color(255, 0, 0, 180);
	}

	@ConfigItem(keyName = "extraObjects", name = "Extra objects", description = "Object names to always highlight, separated by commas", section = custom, position = 0)
	default String extraObjects()
	{
		return "";
	}

	@ConfigItem(keyName = "extraItems", name = "Extra items", description = "Inventory item names to always highlight, separated by commas", section = custom, position = 1)
	default String extraItems()
	{
		return "";
	}

	@Alpha
	@ConfigItem(keyName = "extraColor", name = "Custom colour", description = "Colour for your own targets", section = custom, position = 2)
	default Color extraColor()
	{
		return new Color(255, 0, 255, 180);
	}

	@Range(min = 1, max = 8)
	@ConfigItem(keyName = "borderWidth", name = "Outline width", description = "Thickness of highlight outlines", section = style, position = 0)
	default int borderWidth()
	{
		return 2;
	}

	@Range(min = 0, max = 255)
	@ConfigItem(keyName = "fillOpacity", name = "Fill opacity", description = "How solid the inside of a highlight is (0 is empty)", section = style, position = 1)
	default int fillOpacity()
	{
		return 40;
	}

	@ConfigItem(keyName = "showPanel", name = "Show step panel", description = "Show the current step on screen", section = style, position = 2)
	default boolean showPanel()
	{
		return true;
	}

	@ConfigItem(keyName = "notify", name = "Notify on new step", description = "Send a notification when the step changes", section = style, position = 3)
	default boolean notifyStep()
	{
		return true;
	}
}
