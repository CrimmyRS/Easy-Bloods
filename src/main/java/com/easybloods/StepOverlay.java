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
	private final EasyBloodsConfig config;

	@Inject
	StepOverlay(EasyBloodsPlugin plugin, EasyBloodsConfig config)
	{
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.TOP_LEFT);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.showPanel() || !plugin.inArea())
		{
			return null;
		}
		panelComponent.setPreferredSize(new Dimension(190, 0));
		panelComponent.getChildren().add(TitleComponent.builder().text(plugin.getStep().text).build());
		return super.render(graphics);
	}
}
