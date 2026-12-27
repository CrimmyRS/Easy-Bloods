package com.easybloods;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.Stroke;

final class Highlight
{
	private Highlight()
	{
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
