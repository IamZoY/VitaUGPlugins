package com.tonic.ugagility;

import com.tonic.Logger;
import com.tonic.Static;
import com.tonic.model.ui.components.FancyButton;
import com.tonic.model.ui.components.FancyCard;
import com.tonic.services.breakhandler.BreakHandler;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.inject.Inject;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;

public class SidePanel extends PluginPanel
{
	private final UGAgilityPlugin plugin;
	private final BreakHandler breakHandler;
	private final JLabel timerLabel;
	private final JLabel statusLabel;
	private final FancyButton startStopButton;
	private final Timer timer;
	private long startTime;
	private boolean running;

	@Inject
	public SidePanel(UGAgilityPlugin plugin, BreakHandler breakHandler)
	{
		this.plugin = plugin;
		this.breakHandler = breakHandler;
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		setBackground(ColorScheme.DARK_GRAY_COLOR);
		setLayout(new GridBagLayout());

		GridBagConstraints c = new GridBagConstraints();
		c.fill = GridBagConstraints.HORIZONTAL;
		c.gridx = 0;
		c.gridy = 0;
		c.weightx = 1;
		c.insets = new Insets(0, 0, 10, 0);
		add(new FancyCard("UG Agility", "One-click obstacles, or a full rooftop run with marks and high alch."), c);
		c.gridy++;

		JPanel timerPanel = new JPanel(new BorderLayout());
		timerPanel.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		timerPanel.setBorder(new EmptyBorder(15, 10, 15, 10));
		timerLabel = new JLabel("00:00:00", SwingConstants.CENTER);
		timerLabel.setForeground(new Color(0, 255, 0));
		timerLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 24));
		timerPanel.add(timerLabel, BorderLayout.CENTER);
		add(timerPanel, c);
		c.gridy++;

		statusLabel = new JLabel("Stopped", SwingConstants.CENTER);
		statusLabel.setForeground(Color.LIGHT_GRAY);
		add(statusLabel, c);
		c.gridy++;

		startStopButton = new FancyButton("Start");
		startStopButton.setFocusable(false);
		startStopButton.addActionListener(e -> toggle());
		add(startStopButton, c);

		timer = new Timer(200, e -> refresh());
		timer.start();
	}

	private void toggle()
	{
		if (running)
		{
			stop();
			return;
		}
		Client client = Static.getClient();
		GameState state = client.getGameState();
		if (state != GameState.LOGGED_IN && state != GameState.LOADING)
		{
			Logger.warn("UG Agility: log in before starting.");
			return;
		}
		if (!plugin.config().fullAutomation())
		{
			Logger.warn("UG Agility: turn on Full automation in the plugin settings, then press Start.");
			return;
		}
		running = true;
		startTime = System.currentTimeMillis();
		plugin.setRunning(true);
		if (plugin.config().useBreaks())
		{
			breakHandler.start(plugin);
		}
		startStopButton.setText("Stop");
	}

	private void stop()
	{
		running = false;
		plugin.setRunning(false);
		breakHandler.stop(plugin);
		startStopButton.setText("Start");
		timerLabel.setText("00:00:00");
		statusLabel.setText("Stopped");
	}

	private void refresh()
	{
		if (running && !plugin.isRunning())
		{
			SwingUtilities.invokeLater(this::stop);
			return;
		}
		if (!running)
		{
			return;
		}
		Client client = Static.getClient();
		GameState state = client.getGameState();
		if (state != GameState.LOGGED_IN && state != GameState.LOADING)
		{
			SwingUtilities.invokeLater(this::stop);
			return;
		}
		long elapsed = System.currentTimeMillis() - startTime;
		long seconds = elapsed / 1000;
		timerLabel.setText(String.format("%02d:%02d:%02d", seconds / 3600, (seconds % 3600) / 60, seconds % 60));
		String course = plugin.courseLabel();
		statusLabel.setText(course.isEmpty() ? plugin.status() : plugin.status() + " · " + course);
	}
}
