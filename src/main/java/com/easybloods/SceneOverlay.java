package com.easybloods;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Shape;
import javax.inject.Inject;
import net.runelite.api.GameObject;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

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
		Step step = plugin.getStep();
		if (step.objectName == null || !plugin.inArea())
		{
			return null;
		}
		for (GameObject object : plugin.getObjects())
		{
			if (step.objectName.equalsIgnoreCase(plugin.currentName(object)))
			{
				Shape clickbox = object.getClickbox();
				if (clickbox != null)
				{
					OverlayUtil.renderPolygon(graphics, clickbox, config.color());
				}
			}
		}
		return null;
	}
}
