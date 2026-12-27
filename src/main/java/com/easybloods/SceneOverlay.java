package com.easybloods;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Shape;
import javax.inject.Inject;
import net.runelite.api.GameObject;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

class SceneOverlay extends Overlay
{
	private final EasyBloodsPlugin plugin;
	private final EasyBloodsConfig config;

	@Inject
	SceneOverlay(EasyBloodsPlugin plugin, EasyBloodsConfig config)
	{
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!plugin.inArea())
		{
			return null;
		}
		Step step = plugin.getStep();
		Color stepColor = plugin.stepColor();
		for (GameObject object : plugin.getObjects())
		{
			String name = plugin.currentName(object);
			Color color = null;
			if (stepColor != null && step.objectName != null && step.objectName.equalsIgnoreCase(name))
			{
				color = stepColor;
			}
			else if (plugin.isExtraObject(name))
			{
				color = config.extraColor();
			}
			Shape clickbox = color == null ? null : object.getClickbox();
			if (clickbox != null)
			{
				Highlight.draw(graphics, clickbox, color, config);
			}
		}
		return null;
	}
}
