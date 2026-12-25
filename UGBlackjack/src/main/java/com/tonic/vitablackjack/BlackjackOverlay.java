package com.tonic.vitablackjack;

import com.tonic.data.wrappers.NpcEx;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Shape;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.PanelComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

public class BlackjackOverlay extends Overlay
{
	private final VitaBlackjackPlugin plugin;
	private final VitaBlackjackConfig config;
	private final PanelComponent panel = new PanelComponent();

	@Inject
	BlackjackOverlay(VitaBlackjackPlugin plugin, VitaBlackjackConfig config)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.TOP_LEFT);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (config.highlight())
		{
			NpcEx target = plugin.getCurrentTarget();
			if (target != null)
			{
				Shape hull = target.getShape();
				if (hull != null)
				{
					Color color = plugin.isPickpocketWindow() ? Color.GREEN : Color.ORANGE;
					OverlayUtil.renderPolygon(graphics, hull, color);
				}
			}
		}

		panel.getChildren().clear();
		panel.getChildren().add(TitleComponent.builder().text("UG Blackjack").build());
		panel.getChildren().add(LineComponent.builder()
			.left("Status")
			.right(plugin.getStatus())
			.build());
		panel.getChildren().add(LineComponent.builder()
			.left("Left click")
			.right(plugin.isPickpocketWindow() ? "Pickpocket" : "Knock-out")
			.build());
		panel.getChildren().add(LineComponent.builder()
			.left("Pouches")
			.right(Integer.toString(plugin.getPouchCount()))
			.build());
		panel.getChildren().add(LineComponent.builder()
			.left("Knockouts")
			.right(Integer.toString(plugin.getKnockouts()))
			.build());
		if (plugin.isRunning())
		{
			panel.getChildren().add(LineComponent.builder()
				.left("Coins/hr")
				.right(Integer.toString(plugin.getCoinsPerHour()))
				.build());
		}
		return panel.render(graphics);
	}
}
