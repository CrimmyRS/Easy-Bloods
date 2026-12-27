package com.easybloods;

import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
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
		int runeTarget = config.runeTarget();
		if (runeTarget > 0)
		{
			int crafted = plugin.getRuneCounter().getCrafted();
			addLine("Runes", crafted >= runeTarget ? "Done" : String.format("%,d / %,d", crafted, runeTarget));
		}
		if (config.levelTarget() > 0)
		{
			int left = plugin.xpLeft();
			addLine("Level " + config.levelTarget(), left == 0 ? "Done" : String.format("%,d xp left", left));
			if (left > 0)
			{
				int bonus = plugin.runeBonus();
				addLine("Runes to craft", String.format("~%,d", RuneEstimate.runes(left, bonus)));
				addLine("Rune boost", "+" + bonus + "%");
			}
		}
		return super.render(graphics);
	}

	private void addLine(String left, String right)
	{
		panelComponent.getChildren().add(LineComponent.builder().left(left).right(right).build());
	}
}
