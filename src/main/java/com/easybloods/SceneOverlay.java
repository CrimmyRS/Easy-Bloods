package com.easybloods;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.api.GameObject;
import net.runelite.api.TileObject;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.outline.ModelOutlineRenderer;

class SceneOverlay extends Overlay
{
	private final EasyBloodsPlugin plugin;
	private final EasyBloodsConfig config;
	private final ModelOutlineRenderer outlines;

	@Inject
	SceneOverlay(EasyBloodsPlugin plugin, EasyBloodsConfig config, ModelOutlineRenderer outlines)
	{
		this.plugin = plugin;
		this.config = config;
		this.outlines = outlines;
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
			if (color != null)
			{
				Highlight.object(graphics, outlines, object, color, config);
			}
		}
		Shortcut shortcut = plugin.shortcut();
		if (shortcut != null)
		{
			for (TileObject object : plugin.getShortcutObjects())
			{
				if (shortcut.matches(object.getId()))
				{
					Highlight.object(graphics, outlines, object, config.shortcutColor(), config);
				}
			}
		}
		return null;
	}
}
