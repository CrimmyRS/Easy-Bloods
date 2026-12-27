package com.easybloods;

import java.awt.Color;
import java.awt.Graphics2D;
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
			Highlight.draw(graphics, item.getCanvasBounds(), color, config);
		}
	}
}
