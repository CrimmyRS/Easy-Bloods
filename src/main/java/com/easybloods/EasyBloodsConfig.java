package com.easybloods;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("easybloods")
public interface EasyBloodsConfig extends Config
{
	@Alpha
	@ConfigItem(keyName = "color", name = "Highlight colour", description = "Colour of the next click")
	default Color color()
	{
		return new Color(0, 255, 0, 180);
	}

	@ConfigItem(keyName = "notify", name = "Notify on new step", description = "Send a notification when the step changes")
	default boolean notifyStep()
	{
		return true;
	}
}
