package com.easybloods;

import java.awt.Graphics2D;
import java.awt.Rectangle;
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
		if (plugin.getStep() != Step.CHISEL || !plugin.inArea()
			|| (itemId != EasyBloodsPlugin.CHISEL && itemId != EasyBloodsPlugin.DARK_BLOCK))
		{
			return;
		}
		Rectangle bounds = item.getCanvasBounds();
		graphics.setColor(config.color());
		graphics.draw(bounds);
	}
}
