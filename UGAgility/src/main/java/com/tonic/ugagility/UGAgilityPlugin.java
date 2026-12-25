package com.tonic.ugagility;

import com.google.inject.Provides;
import com.tonic.Logger;
import com.tonic.Static;
import com.tonic.api.entities.TileItemAPI;
import com.tonic.api.entities.TileObjectAPI;
import com.tonic.api.game.CombatAPI;
import com.tonic.api.game.MovementAPI;
import com.tonic.api.widgets.InventoryAPI;
import com.tonic.api.widgets.MagicAPI;
import com.tonic.data.magic.spellbooks.Standard;
import com.tonic.data.wrappers.ItemEx;
import com.tonic.data.wrappers.PlayerEx;
import com.tonic.data.wrappers.TileItemEx;
import com.tonic.data.wrappers.TileObjectEx;
import com.tonic.services.GameManager;
import com.tonic.services.breakhandler.BreakHandler;
import com.tonic.util.ClickManagerUtil;
import com.tonic.util.VitaPlugin;
import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ImageUtil;
import net.runelite.client.util.Text;

@PluginDescriptor(
	name = "UG Agility",
	description = "One-click agility obstacles, optional full course runs, mark of grace pickup, and high alchemy between obstacles.",
	tags = {"agility", "rooftop", "marks", "alch", "vita"},
	enabledByDefault = false
)
public class UGAgilityPlugin extends VitaPlugin
{
	static final String[] ACTIONS = {
		"Climb", "Climb-up", "Climb-down", "Climb-over", "Climb-across", "Jump", "Jump-on", "Jump-off",
		"Jump-to", "Leap", "Cross", "Balance", "Walk-on", "Swing", "Squeeze-through", "Squeeze", "Enter",
		"Vault", "Hurdle", "Slide", "Tag", "Grapple", "Take", "Climb-on", "Jump-in", "Climb-into"
	};

	private static final WorldPoint POLL_DELAY = new WorldPoint(3363, 2998, 0);
	private static final WorldPoint RELLEKKA_DELAY = new WorldPoint(2653, 3676, 0);
	private static final int PRIF_PORTAL_ANIMATION = 8456;
	private static final int MARK_OF_GRACE = 11849;

	@Inject private UGAgilityConfig config;
	@Inject private Client client;
	@Inject private OverlayManager overlayManager;
	@Inject private UGAgilityOverlay overlay;
	@Inject private ClientToolbar clientToolbar;
	@Inject private SidePanel sidePanel;
	@Inject private BreakHandler breakHandler;

	private NavigationButton navButton;
	private volatile boolean running;
	private volatile int nextActionTick;
	private volatile int lastAlchTick = -10;
	private volatile boolean warnedNoFood;
	private volatile String status = "Idle";
	private volatile String courseLabel = "";
	private volatile boolean delayArmed;
	private volatile int skipMarksUntil;
	private volatile int alchNotBefore = Integer.MIN_VALUE;
	private boolean reactionRolled;
	private boolean skipAlchThisMove;
	private boolean wasMoving;
	private boolean wasOnDelayTile;

	@Provides
	UGAgilityConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(UGAgilityConfig.class);
	}

	@Override
	protected void startUp()
	{
		overlayManager.add(overlay);
		breakHandler.register(this);
		navButton = NavigationButton.builder()
			.tooltip("UG Agility")
			.icon(ImageUtil.loadImageResource(getClass(), "icon.png"))
			.priority(7)
			.panel(sidePanel)
			.build();
		clientToolbar.addNavigation(navButton);
		resetState();
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		clientToolbar.removeNavigation(navButton);
		breakHandler.unregister(this);
		breakHandler.stop(this);
		resetState();
	}

	UGAgilityConfig config()
	{
		return config;
	}

	boolean isRunning()
	{
		return running;
	}

	String status()
	{
		return status;
	}

	String courseLabel()
	{
		return courseLabel;
	}

	void setRunning(boolean value)
	{
		running = value;
		if (value && config.useBreaks())
		{
			breakHandler.start(this);
		}
		if (!value)
		{
			breakHandler.stop(this);
			status = "Stopped";
		}
	}

	@Override
	public void loop()
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		int now = GameManager.getTickCount();
		if (now < nextActionTick)
		{
			return;
		}

		PlayerEx local = PlayerEx.getLocal();
		if (local == null)
		{
			return;
		}
		WorldPoint here = local.getWorldPoint();
		CourseData course = CourseData.at(here);
		if (course == null)
		{
			course = courseNearObstacle();
		}
		courseLabel = course == null ? "" : course.label;

		boolean automate = running && config.fullAutomation();
		if (!automate)
		{
			if (!running)
			{
				status = config.oneClick() ? "One-click" : "Idle";
			}
			return;
		}
		if (course == null)
		{
			status = "No course";
			return;
		}
		if (config.useBreaks() && breakHandler.isBreaking(this))
		{
			status = "Break";
			return;
		}
		if (!MovementAPI.isRunEnabled() && MovementAPI.getRunEnergy() > 5)
		{
			MovementAPI.toggleRun();
		}

		boolean moving = MovementAPI.isMoving() || !local.isIdle();
		if (moving && !wasMoving)
		{
			skipAlchThisMove = config.varyTiming() && rollPercent() >= config.alchChance();
			alchNotBefore = now + roll(0, config.varyTiming() ? config.alchDelay() : 0);
		}
		wasMoving = moving;
		if (moving)
		{
			reactionRolled = false;
			if (tryAlch(now))
			{
				status = "High alch";
			}
			return;
		}

		if (!reactionRolled)
		{
			reactionRolled = true;
			int wait = rollReaction(CombatAPI.getHealth() <= config.eatAt());
			if (wait > 0)
			{
				nextActionTick = now + wait;
				status = "Waiting";
				return;
			}
		}

		if (config.autoEat() && tryEat())
		{
			reactionRolled = false;
			nextActionTick = now + 2 + roll(1, config.varyTiming() ? 3 : 1);
			status = "Eating";
			return;
		}
		if (config.drinkStamina() && tryStamina())
		{
			reactionRolled = false;
			nextActionTick = now + 1 + roll(1, config.varyTiming() ? 2 : 1);
			status = "Drinking";
			return;
		}
		if (holdForBasket(here))
		{
			return;
		}
		if (config.pickupMarks() && tryMark(course, here))
		{
			reactionRolled = false;
			nextActionTick = now + 1 + roll(1, config.varyTiming() ? 3 : 1);
			status = "Mark of grace";
			return;
		}

		TileObjectEx obstacle = nextObstacle(course, here);
		if (obstacle == null)
		{
			status = "No obstacle";
			return;
		}
		ClickManagerUtil.queueClickBox(obstacle);
		obstacle.interact(0);
		reactionRolled = false;
		nextActionTick = now + 1;
		status = course.label;
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			courseLabel = "";
			return;
		}
		PlayerEx local = PlayerEx.getLocal();
		if (local == null)
		{
			return;
		}
		CourseData course = CourseData.at(local.getWorldPoint());
		if (course == null)
		{
			course = courseNearObstacle();
		}
		courseLabel = course == null ? "" : course.label;
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() != GameState.LOGGED_IN)
		{
			courseLabel = "";
		}
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		if (event.getHitsplat() != null && event.getHitsplat().isMine() && event.getActor() == client.getLocalPlayer())
		{
			int now = GameManager.getTickCount();
			nextActionTick = now + 2 + roll(0, config.varyTiming() ? 2 : 0);
			skipMarksUntil = now + 6 + roll(0, config.varyTiming() ? 3 : 0);
			status = "Failed obstacle";
		}
	}

	@Subscribe
	public void onMenuEntryAdded(MenuEntryAdded event)
	{
		if (!config.oneClick() || client.isMenuOpen())
		{
			return;
		}
		MenuEntry entry = event.getMenuEntry();
		if (!isObstacleMenu(entry))
		{
			return;
		}
		int id = entry.getIdentifier();
		if (!CourseData.isKnownObstacle(id) && entry.getOption() != null && !isPortalEntry(entry))
		{
			return;
		}
		String option = Text.removeTags(entry.getOption());
		boolean action = isObstacleAction(option);
		PlayerEx local = PlayerEx.getLocal();
		CourseData course = local == null ? null : CourseData.at(local.getWorldPoint());
		ObstacleStep step = course == null || local == null ? null : course.stepAt(local.getWorldPoint());
		boolean preferred = step == null || contains(step.ids, id);
		if (action && preferred)
		{
			entry.setForceLeftClick(true);
			entry.setDeprioritized(false);
		}
		else
		{
			entry.setForceLeftClick(false);
			entry.setDeprioritized(true);
		}
	}

	private boolean tryAlch(int now)
	{
		if (!config.highAlch() || skipAlchThisMove || now < alchNotBefore || now - lastAlchTick < 5)
		{
			return false;
		}
		if (!Standard.HIGH_LEVEL_ALCHEMY.canCast())
		{
			return false;
		}
		ItemEx item = alchItem();
		if (item == null)
		{
			return false;
		}
		MagicAPI.cast(Standard.HIGH_LEVEL_ALCHEMY, item);
		lastAlchTick = now;
		nextActionTick = now + 1;
		return true;
	}

	private ItemEx alchItem()
	{
		for (String name : split(config.alchItems()))
		{
			ItemEx item = InventoryAPI.search().withName(name).first();
			if (item != null && item.getId() != MARK_OF_GRACE)
			{
				return item;
			}
		}
		return null;
	}

	private boolean tryMark(CourseData course, WorldPoint here)
	{
		TileItemEx mark = TileItemAPI.search().withName("Mark of grace").nearest();
		if (mark == null || InventoryAPI.isFull() || GameManager.getTickCount() < skipMarksUntil)
		{
			return false;
		}
		WorldPoint tile = mark.getWorldPoint();
		if (tile == null || tile.distanceTo(here) > 8)
		{
			return false;
		}
		ObstacleStep step = course.stepAt(here);
		if (step != null && !step.contains(tile))
		{
			return false;
		}
		ClickManagerUtil.queueClickBox(mark);
		mark.interact("Take");
		return true;
	}

	private boolean tryEat()
	{
		if (CombatAPI.getHealth() > config.eatAt())
		{
			return false;
		}
		for (String name : split(config.foods()))
		{
			ItemEx food = InventoryAPI.search().withName(name).first();
			if (food == null)
			{
				continue;
			}
			if (food.hasAction("Eat"))
			{
				food.interact("Eat");
				return true;
			}
			if (food.hasAction("Drink"))
			{
				food.interact("Drink");
				return true;
			}
		}
		if (!warnedNoFood)
		{
			warnedNoFood = true;
			Logger.warn("UG Agility: hitpoints are low and no food was found.");
		}
		return false;
	}

	private boolean tryStamina()
	{
		if (MovementAPI.staminaInEffect() || MovementAPI.getRunEnergy() > config.drinkAt())
		{
			return false;
		}
		String[] names = {"Stamina potion", "Super energy", "Energy potion"};
		for (String name : names)
		{
			for (ItemEx item : InventoryAPI.search().withNameContains(name).collect())
			{
				if (item.hasAction("Drink"))
				{
					item.interact("Drink");
					return true;
				}
			}
		}
		return false;
	}

	private TileObjectEx nextObstacle(CourseData course, WorldPoint here)
	{
		if (course == CourseData.PRIFDDINAS)
		{
			TileObjectEx portal = TileObjectAPI.search()
				.keepIf(object -> object.getAnimation() == PRIF_PORTAL_ANIMATION)
				.nearest();
			if (portal != null && portal.getWorldPoint() != null && portal.getWorldPoint().distanceTo(here) <= 15)
			{
				return portal;
			}
		}
		ObstacleStep step = course.stepAt(here);
		if (step != null)
		{
			return TileObjectAPI.search().withId(step.ids).nearest();
		}
		if (course.nearestIds.length == 0)
		{
			return null;
		}
		TileObjectEx nearest = TileObjectAPI.search().withId(course.nearestIds).nearest();
		if (nearest == null || nearest.getWorldPoint() == null || nearest.getWorldPoint().distanceTo(here) > 20)
		{
			return null;
		}
		return nearest;
	}

	private CourseData courseNearObstacle()
	{
		PlayerEx local = PlayerEx.getLocal();
		if (local == null || local.getWorldPoint() == null)
		{
			return null;
		}
		TileObjectEx nearest = null;
		int best = Integer.MAX_VALUE;
		for (TileObjectEx object : TileObjectAPI.search().collect())
		{
			if (!CourseData.isKnownObstacle(object.getId()) || object.getWorldPoint() == null)
			{
				continue;
			}
			int distance = object.getWorldPoint().distanceTo(local.getWorldPoint());
			if (distance < best && distance <= 12)
			{
				best = distance;
				nearest = object;
			}
		}
		if (nearest == null)
		{
			return null;
		}
		for (CourseData course : CourseData.values())
		{
			if (course.hasId(nearest.getId()))
			{
				return course;
			}
		}
		return null;
	}

	private boolean holdForBasket(WorldPoint here)
	{
		boolean onDelay = POLL_DELAY.equals(here) || RELLEKKA_DELAY.equals(here);
		if (!onDelay)
		{
			wasOnDelayTile = false;
			delayArmed = false;
			return false;
		}
		if (!wasOnDelayTile)
		{
			wasOnDelayTile = true;
			delayArmed = true;
			nextActionTick = GameManager.getTickCount() + 1;
			return true;
		}
		if (delayArmed)
		{
			delayArmed = false;
		}
		return false;
	}

	private static boolean isObstacleMenu(MenuEntry entry)
	{
		MenuAction type = entry.getType();
		return type == MenuAction.GAME_OBJECT_FIRST_OPTION
			|| type == MenuAction.GAME_OBJECT_SECOND_OPTION
			|| type == MenuAction.GAME_OBJECT_THIRD_OPTION
			|| type == MenuAction.GAME_OBJECT_FOURTH_OPTION
			|| type == MenuAction.GAME_OBJECT_FIFTH_OPTION;
	}

	private static boolean isPortalEntry(MenuEntry entry)
	{
		String option = entry.getOption() == null ? "" : entry.getOption();
		return option.equalsIgnoreCase("Teleport") || option.equalsIgnoreCase("Enter");
	}

	private static boolean isObstacleAction(String option)
	{
		if (option == null)
		{
			return false;
		}
		if (option.equalsIgnoreCase("Examine") || option.equalsIgnoreCase("Cancel") || option.equalsIgnoreCase("Walk here"))
		{
			return false;
		}
		for (String action : ACTIONS)
		{
			if (option.equalsIgnoreCase(action))
			{
				return true;
			}
		}
		return false;
	}

	private static boolean contains(int[] ids, int id)
	{
		return Arrays.binarySearch(ids, id) >= 0 || unsortedContains(ids, id);
	}

	private static boolean unsortedContains(int[] ids, int id)
	{
		for (int value : ids)
		{
			if (value == id)
			{
				return true;
			}
		}
		return false;
	}

	private static String[] split(String raw)
	{
		if (raw == null || raw.trim().isEmpty())
		{
			return new String[0];
		}
		String[] parts = raw.split(",");
		int count = 0;
		for (int i = 0; i < parts.length; i++)
		{
			parts[i] = parts[i].trim();
			if (!parts[i].isEmpty())
			{
				count++;
			}
		}
		String[] names = new String[count];
		int index = 0;
		for (String part : parts)
		{
			if (!part.isEmpty())
			{
				names[index++] = part;
			}
		}
		return names;
	}

	private void resetState()
	{
		running = false;
		nextActionTick = 0;
		status = "Idle";
		courseLabel = "";
		delayArmed = false;
		wasOnDelayTile = false;
		wasMoving = false;
		reactionRolled = false;
		skipAlchThisMove = false;
		skipMarksUntil = 0;
	}

	private int rollReaction(boolean urgent)
	{
		if (!config.varyTiming())
		{
			return 0;
		}
		if (urgent)
		{
			return roll(0, 1);
		}
		int wait = roll(config.reactMin(), config.reactMax());
		if (rollPercent() < config.longPause())
		{
			wait += roll(2, 4);
		}
		return wait;
	}

	private static int roll(int min, int max)
	{
		int low = Math.max(0, Math.min(min, max));
		int high = Math.max(low, Math.max(min, max));
		if (low == high)
		{
			return low;
		}
		return low + ThreadLocalRandom.current().nextInt(high - low + 1);
	}

	private static int rollPercent()
	{
		return ThreadLocalRandom.current().nextInt(100);
	}
}
