package com.easybloods;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.inject.Inject;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.client.ui.overlay.WidgetItemOverlay;

class InventoryOverlay extends WidgetItemOverlay
{
	private final EasyBloodsPlugin plugin;
	private final EasyBloodsConfig config;

	@Inject
	InventoryOverlay(EasyBloodsPlugin plugin, EasyBloodsConfig config)
	{
		this.plugin = plugin;
		this.config = config;
		showOnInventory();
	}

	@Override
	public void renderItemOverlay(Graphics2D graphics, int itemId, WidgetItem item)
	{
		if (!plugin.inArea())
		{
			return;
		}
		Color color = null;
		if (plugin.getStep() == Step.CHISEL
			&& (itemId == EasyBloodsPlugin.CHISEL || itemId == EasyBloodsPlugin.DARK_BLOCK))
		{
			color = plugin.stepColor();
		}
		if (color == null && plugin.isExtraItem(itemId))
		{
			color = config.extraColor();
		}
		if (color != null)
		{
			Rectangle slot = item.getCanvasBounds();
			graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			Highlight.draw(graphics, new RoundRectangle2D.Float(slot.x, slot.y, slot.width, slot.height, 10, 10),
				color, config);
		}
	}
}
