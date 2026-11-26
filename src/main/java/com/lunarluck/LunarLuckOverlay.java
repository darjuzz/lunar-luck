package com.lunarluck;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.Locale;
import javax.inject.Inject;
import static net.runelite.api.MenuAction.RUNELITE_OVERLAY_CONFIG;
import static net.runelite.client.ui.overlay.OverlayManager.OPTION_CONFIGURE;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

class LunarLuckOverlay extends OverlayPanel
{
	private final LunarLuckPlugin plugin;

	@Inject
	private LunarLuckOverlay(LunarLuckPlugin plugin)
	{
		super(plugin);
		this.plugin = plugin;
		setPosition(OverlayPosition.TOP_LEFT);
		addMenuEntry(RUNELITE_OVERLAY_CONFIG, OPTION_CONFIGURE, "Lunar Luck overlay");
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		final LuckStats stats = plugin.getStats();
		if (stats == null)
		{
			return null;
		}

		panelComponent.getChildren().add(TitleComponent.builder()
			.text("Lunar Luck")
			.color(stats.getColor())
			.build());
		panelComponent.getChildren().add(LineComponent.builder()
			.left("Chests")
			.right(String.valueOf(stats.getChests()))
			.build());
		panelComponent.getChildren().add(LineComponent.builder()
			.left("Uniques")
			.right(String.valueOf(stats.getUniques()))
			.build());
		panelComponent.getChildren().add(LineComponent.builder()
			.left("Average")
			.right(String.format(Locale.US, "%.1f", stats.getAverage()))
			.build());

		if (stats.getChests() > 0)
		{
			panelComponent.getChildren().add(LineComponent.builder()
				.left(stats.isDry() ? "Drier than" : "Luckier than")
				.right(String.format(Locale.US, "%.1f%%", stats.getPercent()))
				.rightColor(stats.getColor())
				.build());
			panelComponent.getChildren().add(LineComponent.builder()
				.left("Verdict")
				.right(stats.getVerdict())
				.rightColor(stats.getColor())
				.build());
		}

		return super.render(graphics);
	}
}
