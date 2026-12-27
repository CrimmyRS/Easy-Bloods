package com.easybloods;

import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.TitleComponent;

class StepOverlay extends OverlayPanel
{
	private final EasyBloodsPlugin plugin;

	@Inject
	StepOverlay(EasyBloodsPlugin plugin)
	{
		this.plugin = plugin;
		setPosition(OverlayPosition.TOP_LEFT);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!plugin.inArea())
		{
			return null;
		}
		panelComponent.setPreferredSize(new Dimension(190, 0));
		panelComponent.getChildren().add(TitleComponent.builder().text(plugin.getStep().text).build());
		return super.render(graphics);
	}
}
