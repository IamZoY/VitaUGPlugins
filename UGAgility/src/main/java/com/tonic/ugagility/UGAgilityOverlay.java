package com.tonic.ugagility;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

public class UGAgilityOverlay extends OverlayPanel
{
	private final UGAgilityPlugin plugin;

	@Inject
	UGAgilityOverlay(UGAgilityPlugin plugin)
	{
		this.plugin = plugin;
		setPosition(OverlayPosition.TOP_LEFT);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		panelComponent.getChildren().add(TitleComponent.builder().text("UG Agility").build());
		String course = plugin.courseLabel();
		panelComponent.getChildren().add(LineComponent.builder()
			.left("Course")
			.right(course.isEmpty() ? "None" : course)
			.build());
		panelComponent.getChildren().add(LineComponent.builder()
			.left("Status")
			.right(plugin.status())
			.rightColor(plugin.isRunning() ? Color.GREEN : Color.LIGHT_GRAY)
			.build());
		if (plugin.isRunning())
		{
			panelComponent.getChildren().add(LineComponent.builder()
				.left("Marks/hr")
				.right(Integer.toString(plugin.marksPerHour()))
				.build());
		}
		return super.render(graphics);
	}
}
