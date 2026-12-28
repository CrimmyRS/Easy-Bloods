package com.easybloods;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.Stroke;
import net.runelite.api.TileObject;
import net.runelite.client.ui.overlay.outline.ModelOutlineRenderer;

final class Highlight
{
	private static final int FEATHER = 4;

	private Highlight()
	{
	}

	/** Highlights something in the game world in the chosen style. */
	static void object(Graphics2D graphics, ModelOutlineRenderer outlines, TileObject object, Color color,
		EasyBloodsConfig config)
	{
		if (config.highlightStyle() == HighlightStyle.GLOW)
		{
			outlines.drawOutline(object, config.borderWidth() + 2, color, FEATHER);
			return;
		}
		Shape clickbox = object.getClickbox();
		if (clickbox != null)
		{
			draw(graphics, clickbox, color, config);
		}
	}

	static void draw(Graphics2D graphics, Shape shape, Color color, EasyBloodsConfig config)
	{
		Stroke oldStroke = graphics.getStroke();
		graphics.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), config.fillOpacity()));
		graphics.fill(shape);
		graphics.setColor(color);
		graphics.setStroke(new BasicStroke(config.borderWidth()));
		graphics.draw(shape);
		graphics.setStroke(oldStroke);
	}
}
