package com.easybloods;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.ProgressBarComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

class StepOverlay extends OverlayPanel
{
	private static final Color TITLE = new Color(255, 80, 80);
	private static final Color LABEL = new Color(190, 190, 190);
	private static final Color BLOOD = new Color(165, 25, 35);
	private static final Color DONE = new Color(80, 220, 100);
	private static final Color BAR_DONE = new Color(50, 140, 65);
	private static final Color BAR_BACK = new Color(0, 0, 0, 120);

	private final EasyBloodsPlugin plugin;
	private final EasyBloodsConfig config;

	@Inject
	StepOverlay(EasyBloodsPlugin plugin, EasyBloodsConfig config)
	{
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.TOP_LEFT);
		panelComponent.setGap(new Point(0, 2));
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.showPanel() || !plugin.inArea())
		{
			return null;
		}
		panelComponent.setPreferredSize(new Dimension(190, 0));
		addTitle("Easy Bloods", TITLE);
		// The step is written in the same colour as its highlight
		addTitle(plugin.getStep().text, solid(plugin.stepColor()));
		addLine("This trip", "Load " + plugin.load() + " of 2", Color.WHITE);
		Shortcut shortcut = plugin.shortcut();
		if (shortcut != null)
		{
			addLine("Shortcut", shortcut.text, solid(config.shortcutColor()));
		}

		int runeTarget = config.runeTarget();
		if (runeTarget > 0)
		{
			int crafted = plugin.getRuneCounter().getCrafted();
			boolean done = crafted >= runeTarget;
			addLine("Blood runes", done ? "Done" : String.format("%,d / %,d", crafted, runeTarget),
				done ? DONE : Color.WHITE);
			addBar(crafted / (double) runeTarget);
		}
		if (config.levelTarget() > 0)
		{
			int left = plugin.xpLeft();
			addLine("Level " + config.levelTarget(), left == 0 ? "Done" : String.format("%,d xp left", left),
				left == 0 ? DONE : Color.WHITE);
			addBar(plugin.levelProgress());
			if (left > 0)
			{
				int bonus = plugin.runeBonus();
				addLine("Runes to craft", String.format("~%,d", RuneEstimate.runes(left, bonus)), Color.WHITE);
				addLine("Rune boost", "+" + bonus + "%", Color.WHITE);
			}
		}
		return super.render(graphics);
	}

	/** Highlight colours are see-through; text is not. A step switched off has no colour. */
	private static Color solid(Color color)
	{
		return color == null ? Color.WHITE : new Color(color.getRed(), color.getGreen(), color.getBlue());
	}

	private void addTitle(String text, Color color)
	{
		panelComponent.getChildren().add(TitleComponent.builder().text(text).color(color).build());
	}

	private void addLine(String left, String right, Color rightColor)
	{
		panelComponent.getChildren().add(LineComponent.builder()
			.left(left).leftColor(LABEL).right(right).rightColor(rightColor).build());
	}

	private void addBar(double done)
	{
		ProgressBarComponent bar = new ProgressBarComponent();
		bar.setValue(Math.min(1, done) * 100);
		bar.setForegroundColor(done >= 1 ? BAR_DONE : BLOOD);
		bar.setBackgroundColor(BAR_BACK);
		panelComponent.getChildren().add(bar);
	}
}
