package com.tonic.vitablackjack;

import com.google.inject.Provides;
import com.tonic.Logger;
import com.tonic.Static;
import com.tonic.api.entities.NpcAPI;
import com.tonic.api.entities.TileObjectAPI;
import com.tonic.api.game.CombatAPI;
import com.tonic.api.game.MovementAPI;
import com.tonic.api.game.WorldsAPI;
import com.tonic.api.widgets.InventoryAPI;
import com.tonic.api.widgets.ShopAPI;
import com.tonic.data.wrappers.ItemEx;
import com.tonic.data.wrappers.NpcEx;
import com.tonic.data.wrappers.PlayerEx;
import com.tonic.data.wrappers.TileObjectEx;
import com.tonic.util.handler.StepHandler;
import com.tonic.queries.NpcQuery;
import com.tonic.services.GameManager;
import com.tonic.services.breakhandler.BreakHandler;
import com.tonic.util.ClickManagerUtil;
import com.tonic.util.VitaPlugin;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import javax.inject.Inject;
import net.runelite.api.ChatLineBuffer;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.MenuEntry;
import net.runelite.api.MessageNode;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ImageUtil;
import net.runelite.client.util.Text;

@PluginDescriptor(
	name = "UG Blackjack",
	description = "One-click blackjack, auto eat, and optional full knockout automation for Menaphite Thugs, Bandits and other blackjack NPCs.",
	tags = {"vita", "blackjack", "thieving", "menaphite", "thug", "bandit"},
	enabledByDefault = false
)
public class VitaBlackjackPlugin extends VitaPlugin
{
	static final String KNOCK_OUT = "Knock-out";
	static final String PICKPOCKET = "Pickpocket";
	/** Game filter line for a landed knockout. Bandits and Menaphite Thugs both say "bandit". */
	static final String SUCCESS_MESSAGE = "you smack the bandit over the head and render them unconscious.";
	static final String FAIL_MESSAGE = "your blow only glances off the bandit's head.";
	/** OpenOSRS AnimationID.BLACKJACK_KO. The NPC falls and stays down. */
	static final int NPC_KNOCKOUT_ANIM = 838;

	@Inject
	private Client client;

	@Inject
	private VitaBlackjackConfig config;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private BlackjackOverlay overlay;

	@Inject
	private BreakHandler breakHandler;

	private SidePanel panel;
	private NavigationButton navButton;

	private enum Phase
	{
		KNOCK,
		INTERRUPT,
		SECOND
	}

	private enum Outcome
	{
		SUCCESS,
		FAIL,
		POUCH,
		COMBAT,
		SEEN,
		STUCK
	}

	private volatile boolean running;
	private volatile int pickpocketUntilTick;
	private volatile int nextActionTick;
	private volatile int lockedIndex = -1;
	private volatile boolean forceOpen;
	private volatile boolean warnedNoFood;
	private volatile boolean knockoutFailed;
	private volatile boolean knockoutConfirmed;
	private volatile boolean npcWasDown;
	private volatile boolean npcDown;
	private volatile int confirmUntilTick;
	private volatile int lastChatId = -1;
	private volatile int appliedMessageId = -1;
	private volatile boolean combatPaused;
	private volatile boolean skipSecond;
	private volatile Phase phase = Phase.KNOCK;
	private volatile String status = "Idle";
	private volatile NpcEx currentTarget;
	private volatile int knockouts;
	private volatile int nextEatAt;
	private volatile boolean combatEscape;
	private volatile int reachFails;
	private volatile int startCoins;
	private volatile long runStartedAt;
	private StepHandler hopHandler;

	private final Set<String> knockoutTargets = Collections.newSetFromMap(new ConcurrentHashMap<>());

	@Provides
	VitaBlackjackConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(VitaBlackjackConfig.class);
	}

	@Override
	protected void startUp()
	{
		panel = injector.getInstance(SidePanel.class);
		navButton = NavigationButton.builder()
			.tooltip("UG Blackjack")
			.icon(ImageUtil.loadImageResource(getClass(), "icon.png"))
			.priority(5)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);
		overlayManager.add(overlay);
		breakHandler.register(this);
		resetCycle();
		seekChat();
	}

	@Override
	protected void shutDown()
	{
		clientToolbar.removeNavigation(navButton);
		overlayManager.remove(overlay);
		if (panel != null)
		{
			panel.shutdown();
		}
		breakHandler.unregister(this);
		running = false;
		currentTarget = null;
		resetCycle();
	}

	void setRunning(boolean running)
	{
		this.running = running;
		if (!running)
		{
			status = "Stopped";
			resetCycle();
		}
		else
		{
			status = "Starting";
			warnedNoFood = false;
			nextEatAt = rollEat();
			runStartedAt = System.currentTimeMillis();
			startCoins = coinCount();
			combatEscape = false;
			reachFails = 0;
			hopHandler = null;
		}
	}

	int getCoinsPerHour()
	{
		if (!running || runStartedAt <= 0)
		{
			return 0;
		}
		long elapsed = System.currentTimeMillis() - runStartedAt;
		if (elapsed < 1000)
		{
			return 0;
		}
		return (int) ((coinCount() - startCoins) * 3600000L / elapsed);
	}

	boolean isRunning()
	{
		return running;
	}

	VitaBlackjackConfig config()
	{
		return config;
	}

	String getStatus()
	{
		return status;
	}

	boolean isPickpocketWindow()
	{
		return npcDown || GameManager.getTickCount() < pickpocketUntilTick;
	}

	NpcEx getCurrentTarget()
	{
		return currentTarget;
	}

	int getPouchCount()
	{
		return InventoryAPI.search().withNameContains("coin pouch").getQuantity();
	}

	int getKnockouts()
	{
		return knockouts;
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

		boolean automate = running && config.fullAutomation();
		if (!automate)
		{
			if (config.autoEat() && tryEat())
			{
				nextActionTick = now + 3;
				status = "Eating";
				return;
			}
			if (!running)
			{
				status = config.oneClick() ? "One-click" : "Idle";
			}
			return;
		}

		if (config.useBreaks() && breakHandler.isBreaking(this))
		{
			status = "Break";
			phase = Phase.KNOCK;
			return;
		}

		PlayerEx local = PlayerEx.getLocal();
		if (local == null)
		{
			return;
		}

		NpcEx target = findTarget();
		currentTarget = target;

		// Knock-out, then Pickpocket on the next two ticks, without waiting to go idle.
		// The two guaranteed steals only land if they are sent immediately, and the first
		// one is what cancels the bandit's second hit when the knockout fails.
		if (phase == Phase.INTERRUPT || phase == Phase.SECOND)
		{
			if (target == null)
			{
				status = "No target";
				phase = Phase.KNOCK;
				return;
			}
			if (phase == Phase.INTERRUPT)
			{
				// One pickpocket either way: it is the second-hit interrupt when the blow glances.
				clickNpc(target, PICKPOCKET);
				phase = Phase.SECOND;
				nextActionTick = now + 1;
				status = "Pickpocket";
				return;
			}
			boolean down = knockoutConfirmed || npcDown;
			if (down && !skipSecond)
			{
				clickNpc(target, PICKPOCKET);
				status = "Pickpocket";
				phase = Phase.KNOCK;
				nextActionTick = now + 1;
				return;
			}
			if (knockoutFailed || now >= confirmUntilTick)
			{
				phase = Phase.KNOCK;
				nextActionTick = now + 1;
				if (knockoutFailed)
				{
					status = "Glanced";
				}
				return;
			}
			status = "Watching";
			return;
		}

		if (!local.isIdle() || MovementAPI.isMoving())
		{
			return;
		}

		WorldPoint here = local.getWorldPoint();
		if (here != null && here.getPlane() > 0)
		{
			climb(false);
			nextActionTick = now + 2;
			status = "Climbing down";
			combatEscape = false;
			return;
		}
		if (combatEscape || (config.escapeCombat() && target != null && inCombatWith(target) && knockoutFailed))
		{
			if (tryEscape(here))
			{
				nextActionTick = now + 2;
				return;
			}
		}
		if (config.buyWine() && !hasWine())
		{
			if (tryWine(here))
			{
				nextActionTick = now + 2;
				return;
			}
		}

		if (tryEat())
		{
			nextActionTick = now + 3;
			status = "Eating";
			return;
		}

		if (config.openPouches() && tryOpenPouches())
		{
			nextActionTick = now + 2;
			status = "Opening pouches";
			forceOpen = false;
			return;
		}

		if (target == null)
		{
			status = "No target";
			return;
		}

		if (!target.isReachable())
		{
			WorldPoint tile = target.getInteractionPoint();
			if (tile != null)
			{
				MovementAPI.walkToWorldPoint(tile);
				nextActionTick = now + 2;
				status = "Walking";
			}
			return;
		}

		if (knockoutFailed && !combatPaused && inCombatWith(target))
		{
			combatPaused = true;
			nextActionTick = now + 3;
			status = "Waiting out combat";
			return;
		}

		clickNpc(target, KNOCK_OUT);
		beginSwing(now);
		skipSecond = config.randomMiss() && ThreadLocalRandom.current().nextInt(100) < 35;
		phase = Phase.INTERRUPT;
		int extra = config.varyTiming() && ThreadLocalRandom.current().nextInt(100) < 65 ? 1 : 0;
		nextActionTick = now + 1 + extra;
		status = "Knock-out";
	}

	@Subscribe(priority = 100)
	public void onGameTick(GameTick event)
	{
		// Once per game tick (600ms). Menu rebuilds run every client frame and only read this result.
		knockoutTargets.clear();
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			currentTarget = null;
			npcDown = false;
			return;
		}
		currentTarget = findTarget();
		readSignals();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGGED_IN)
		{
			seekChat();
			return;
		}
		resetCycle();
		currentTarget = null;
	}

	@Subscribe
	public void onMenuEntryAdded(MenuEntryAdded event)
	{
		if (!config.oneClick() || client.isMenuOpen())
		{
			return;
		}

		String option = event.getOption();
		String target = normalizeTarget(event.getTarget());
		if (target.isEmpty())
		{
			return;
		}

		if (!nameMatches(target))
		{
			return;
		}

		// A stunned NPC drops Knock-out from the menu. Pickpocket alone still identifies it.
		if (KNOCK_OUT.equalsIgnoreCase(option) || (isPickpocketWindow() && PICKPOCKET.equalsIgnoreCase(option)))
		{
			knockoutTargets.add(target.toLowerCase());
		}

		if (!knockoutTargets.contains(target.toLowerCase()))
		{
			return;
		}

		String wanted = isPickpocketWindow() ? PICKPOCKET : KNOCK_OUT;
		boolean match = option.equalsIgnoreCase(wanted);
		event.getMenuEntry().setForceLeftClick(match);
		event.getMenuEntry().setDeprioritized(!match);

		MenuEntry[] entries = client.getMenu().getMenuEntries();
		for (MenuEntry entry : entries)
		{
			String entryTarget = normalizeTarget(entry.getTarget());
			if (!target.equalsIgnoreCase(entryTarget))
			{
				continue;
			}
			boolean entryMatch = entry.getOption().equalsIgnoreCase(wanted);
			entry.setForceLeftClick(entryMatch);
			entry.setDeprioritized(!entryMatch);
		}
		client.getMenu().setMenuEntries(entries);
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked event)
	{
		if (!config.oneClick() || event.getMenuOption() == null)
		{
			return;
		}

		String target = normalizeTarget(event.getMenuTarget());
		if (KNOCK_OUT.equalsIgnoreCase(event.getMenuOption()) && nameMatches(target))
		{
			beginSwing(GameManager.getTickCount());
		}
	}

	NpcEx findTarget()
	{
		PlayerEx local = PlayerEx.getLocal();
		if (local == null || local.getWorldPoint() == null)
		{
			return null;
		}

		String name = exactName();
		int distance = Math.max(1, config.maxDistance());
		if (lockedIndex != -1)
		{
			NpcEx locked = NpcAPI.search().withIndex(lockedIndex).first();
			if (locked != null && locked.getWorldPoint() != null
				&& local.getWorldPoint().distanceTo(locked.getWorldPoint()) <= distance
				&& (name == null || name.equalsIgnoreCase(locked.getName())))
			{
				return locked;
			}
			lockedIndex = -1;
		}

		NpcQuery query = NpcAPI.search().withAction(KNOCK_OUT).alive().within(distance);
		if (name != null)
		{
			query = query.withName(name);
		}
		else if (config.target() == BlackjackTarget.CUSTOM)
		{
			String custom = config.customName() == null ? "" : config.customName().trim();
			if (!custom.isEmpty())
			{
				query = query.withNameContains(custom);
			}
		}
		return query.nearest();
	}

	private boolean tryEat()
	{
		int health = CombatAPI.getHealth();
		if (nextEatAt <= 0)
		{
			nextEatAt = rollEat();
		}
		if (health <= 0 || health > nextEatAt)
		{
			return false;
		}

		ItemEx food = findFood();
		if (food == null)
		{
			if (!warnedNoFood)
			{
				Logger.warn("UG Blackjack: hitpoints are low and no food was found.");
				warnedNoFood = true;
			}
			status = "No food";
			return false;
		}

		warnedNoFood = false;
		nextEatAt = rollEat();
		ClickManagerUtil.queueClickBox(food);
		if (food.hasAction("Eat"))
		{
			food.interact("Eat");
		}
		else
		{
			food.interact("Drink");
		}
		return true;
	}

	private ItemEx findFood()
	{
		String foods = config.foods();
		if (foods != null)
		{
			for (String part : foods.split(","))
			{
				String name = part.trim();
				if (name.isEmpty())
				{
					continue;
				}
				ItemEx item = InventoryAPI.search().withNameContains(name).first();
				if (item != null && (item.hasAction("Eat") || item.hasAction("Drink")))
				{
					return item;
				}
			}
		}

		ItemEx eatable = InventoryAPI.search().withAction("Eat").first();
		if (eatable != null)
		{
			return eatable;
		}
		return InventoryAPI.search().withNameContains("jug of wine").first();
	}

	private boolean tryOpenPouches()
	{
		ItemEx pouch = null;
		for (ItemEx item : InventoryAPI.search().withNameContains("coin pouch").collect())
		{
			if (forceOpen || item.getQuantity() >= config.openAt())
			{
				pouch = item;
				break;
			}
		}
		if (pouch == null)
		{
			forceOpen = false;
			return false;
		}

		ClickManagerUtil.queueClickBox(pouch);
		pouch.interact("Open", "Open-all");
		return true;
	}

	private String exactName()
	{
		switch (config.target())
		{
			case MENAPHITE_THUG:
				return "Menaphite Thug";
			case BANDIT:
				return "Bandit";
			default:
				return null;
		}
	}

	private boolean nameMatches(String menuTarget)
	{
		switch (config.target())
		{
			case MENAPHITE_THUG:
				return "Menaphite Thug".equalsIgnoreCase(menuTarget);
			case BANDIT:
				return "Bandit".equalsIgnoreCase(menuTarget);
			case CUSTOM:
				String custom = config.customName() == null ? "" : config.customName().trim();
				return !custom.isEmpty() && menuTarget.toLowerCase().contains(custom.toLowerCase());
			default:
				return true;
		}
	}

	private static String normalizeTarget(String target)
	{
		if (target == null)
		{
			return "";
		}
		return Text.removeTags(target).replace('\u00A0', ' ').trim();
	}

	private void clickNpc(NpcEx target, String action)
	{
		ClickManagerUtil.queueClickBox(target);
		target.interact(action);
		lockedIndex = target.getIndex();
	}

	private boolean inCombatWith(NpcEx npc)
	{
		if (npc.getInteracting() == null)
		{
			return false;
		}
		PlayerEx local = PlayerEx.getLocal();
		return local != null && npc.getInteracting().getIndex() == local.getIndex();
	}

	private void openPickpocketWindow(int now)
	{
		int ticks = config.pickpocketTicks();
		if (config.randomMiss() && ThreadLocalRandom.current().nextInt(100) < 35)
		{
			ticks = Math.max(2, ticks - 1);
		}
		pickpocketUntilTick = now + ticks;
	}

	private void beginSwing(int now)
	{
		knockoutFailed = false;
		knockoutConfirmed = false;
		combatPaused = false;
		pickpocketUntilTick = now;
		confirmUntilTick = now + 4;
		npcWasDown = npcDown;
	}

	private void readSignals()
	{
		int now = GameManager.getTickCount();
		consumeChat(now);
		boolean down = npcIsKnockedOut(currentTarget);
		npcDown = down;
		if (down && !npcWasDown)
		{
			noteSuccess(now);
		}
		else if (down && knockoutConfirmed && pickpocketUntilTick < now + 1)
		{
			pickpocketUntilTick = now + 1;
		}
		npcWasDown = down;
	}

	private void consumeChat(int now)
	{
		Map<Integer, ChatLineBuffer> map = client.getChatLineMap();
		if (map == null)
		{
			return;
		}

		int[] ids = new int[24];
		Outcome[] outcomes = new Outcome[24];
		int found = 0;
		int maxId = lastChatId;
		for (ChatLineBuffer buffer : map.values())
		{
			MessageNode[] lines = buffer.getLines();
			if (lines == null)
			{
				continue;
			}
			int count = Math.min(buffer.getLength(), lines.length);
			for (int i = 0; i < count; i++)
			{
				MessageNode node = lines[i];
				if (node == null)
				{
					continue;
				}
				int id = node.getId();
				if (id > maxId)
				{
					maxId = id;
				}
				if (id <= lastChatId || found == ids.length)
				{
					continue;
				}
				Outcome outcome = classify(node.getValue(), node.getType());
				if (outcome == null)
				{
					continue;
				}
				ids[found] = id;
				outcomes[found] = outcome;
				found++;
			}
		}
		lastChatId = maxId;

		for (int i = 1; i < found; i++)
		{
			int id = ids[i];
			Outcome outcome = outcomes[i];
			int j = i - 1;
			while (j >= 0 && ids[j] > id)
			{
				ids[j + 1] = ids[j];
				outcomes[j + 1] = outcomes[j];
				j--;
			}
			ids[j + 1] = id;
			outcomes[j + 1] = outcome;
		}

		for (int i = 0; i < found; i++)
		{
			accept(outcomes[i], ids[i], now);
		}
	}

	private synchronized void accept(Outcome outcome, int messageId, int now)
	{
		if (messageId != -1)
		{
			if (messageId <= appliedMessageId)
			{
				return;
			}
			appliedMessageId = messageId;
			if (messageId > lastChatId)
			{
				lastChatId = messageId;
			}
		}
		if (outcome == Outcome.SUCCESS)
		{
			noteSuccess(now);
		}
		else if (outcome == Outcome.FAIL)
		{
			noteFail(now);
			reachFails = 0;
		}
		else if (outcome == Outcome.COMBAT)
		{
			combatEscape = true;
			phase = Phase.KNOCK;
			status = "In combat";
		}
		else if (outcome == Outcome.SEEN)
		{
			lockedIndex = -1;
			status = "Seen";
		}
		else if (outcome == Outcome.STUCK)
		{
			reachFails++;
			if (reachFails >= 3)
			{
				lockedIndex = -1;
				reachFails = 0;
				status = "Can't reach";
			}
		}
		else if (outcome == Outcome.POUCH)
		{
			forceOpen = true;
		}
	}

	private void noteSuccess(int now)
	{
		knockoutFailed = false;
		if (!knockoutConfirmed)
		{
			knockoutConfirmed = true;
			knockouts++;
			openPickpocketWindow(now);
		}
		status = "Knocked out";
	}

	private void noteFail(int now)
	{
		knockoutConfirmed = false;
		knockoutFailed = true;
		status = "Glanced";
		if (config.pickpocketOnAggro())
		{
			openPickpocketWindow(now);
		}
		else
		{
			int interruptUntil = now + 2;
			if (pickpocketUntilTick <= now || pickpocketUntilTick > interruptUntil)
			{
				pickpocketUntilTick = interruptUntil;
			}
		}
	}

	private Outcome classify(String raw, ChatMessageType type)
	{
		if (raw == null)
		{
			return null;
		}
		String message = Text.removeTags(raw).replace('\u00A0', ' ').trim().toLowerCase();
		if (message.contains(SUCCESS_MESSAGE) || message.contains("render them unconscious"))
		{
			return Outcome.SUCCESS;
		}
		if (message.contains(FAIL_MESSAGE) || message.contains("glances off"))
		{
			return Outcome.FAIL;
		}
		if (!isPlayerChat(type) && message.contains("coin pouch") && (message.contains("empty") || message.contains("full")))
		{
			return Outcome.POUCH;
		}
		if (!isPlayerChat(type) && message.contains("during combat"))
		{
			return Outcome.COMBAT;
		}
		if (!isPlayerChat(type) && message.contains("shouldn't do this here"))
		{
			return Outcome.SEEN;
		}
		if (!isPlayerChat(type) && message.contains("can't reach"))
		{
			return Outcome.STUCK;
		}
		return null;
	}

	private static boolean isPlayerChat(ChatMessageType type)
	{
		if (type == null)
		{
			return false;
		}
		switch (type)
		{
			case PUBLICCHAT:
			case MODCHAT:
			case PRIVATECHAT:
			case PRIVATECHATOUT:
			case MODPRIVATECHAT:
			case FRIENDSCHAT:
				return true;
			default:
				return false;
		}
	}

	private boolean npcIsKnockedOut(NpcEx npc)
	{
		if (npc == null || npc.getActor() == null)
		{
			return false;
		}
		return Boolean.TRUE.equals(Static.invoke(() ->
		{
			int animation = npc.getActor().getAnimation();
			int pose = npc.getActor().getPoseAnimation();
			return animation == NPC_KNOCKOUT_ANIM || pose == NPC_KNOCKOUT_ANIM;
		}));
	}

	private void seekChat()
	{
		Integer max = Static.invoke(() ->
		{
			Map<Integer, ChatLineBuffer> map = client.getChatLineMap();
			if (map == null)
			{
				return -1;
			}
			int maxId = -1;
			for (ChatLineBuffer buffer : map.values())
			{
				MessageNode[] lines = buffer.getLines();
				if (lines == null)
				{
					continue;
				}
				int count = Math.min(buffer.getLength(), lines.length);
				for (int i = 0; i < count; i++)
				{
					if (lines[i] != null)
					{
						maxId = Math.max(maxId, lines[i].getId());
					}
				}
			}
			return maxId;
		});
		if (max != null && max > lastChatId)
		{
			lastChatId = max;
			appliedMessageId = max;
		}
	}

	private boolean tryEscape(WorldPoint here)
	{
		BlackjackHouse house = BlackjackHouse.roomAt(here);
		if (house != null)
		{
			TileObjectEx curtain = TileObjectAPI.search().withId(BlackjackHouse.CLOSED_CURTAIN).nearest();
			if (curtain != null && curtain.getWorldPoint() != null && curtain.getWorldPoint().distanceTo(house.curtain) <= 2)
			{
				ClickManagerUtil.queueClickBox(curtain);
				curtain.interact("Open");
				status = "Opening curtain";
				return true;
			}
		}
		if (climb(true))
		{
			status = "Climbing out";
			return true;
		}
		WorldPoint escape = here.distanceTo(BlackjackHouse.THUG_ESCAPE) < here.distanceTo(BlackjackHouse.BANDIT_ESCAPE)
			? BlackjackHouse.THUG_ESCAPE : BlackjackHouse.BANDIT_ESCAPE;
		MovementAPI.walkToWorldPoint(escape);
		status = "Leaving combat";
		return true;
	}

	private boolean climb(boolean up)
	{
		TileObjectEx stairs = TileObjectAPI.search().withId(BlackjackHouse.THUG_STAIRS, BlackjackHouse.BANDIT_LADDER).nearest();
		if (stairs == null || stairs.getWorldPoint() == null || stairs.getWorldPoint().distanceTo(PlayerEx.getLocal().getWorldPoint()) > 20)
		{
			return false;
		}
		ClickManagerUtil.queueClickBox(stairs);
		stairs.interact(up ? "Climb-up" : "Climb-down", "Climb");
		return true;
	}

	private boolean tryWine(WorldPoint here)
	{
		ItemEx jug = InventoryAPI.search().withName("Jug").first();
		if (jug != null && jug.hasAction("Drop"))
		{
			jug.interact("Drop");
			status = "Dropping jug";
			return true;
		}
		if (hopHandler != null)
		{
			if (hopHandler.step())
			{
				status = "Hopping";
				return true;
			}
			hopHandler = null;
		}
		if (ShopAPI.isOpen())
		{
			if (ShopAPI.getStockQuantity("Jug of wine") <= 0)
			{
				ShopAPI.close();
				hopHandler = WorldsAPI.hopNextMembers();
				status = "Shop empty";
				return hopHandler != null;
			}
			ShopAPI.buy10("Jug of wine");
			status = "Buying wine";
			return true;
		}
		if (InventoryAPI.search().withName("Coins").getQuantity() <= 0)
		{
			return false;
		}
		NpcEx barman = NpcAPI.search().withName("Ali the Barman").nearest();
		if (barman != null && barman.getWorldPoint() != null && barman.getWorldPoint().distanceTo(here) <= 8)
		{
			ClickManagerUtil.queueClickBox(barman);
			barman.interact("Trade");
			status = "Opening bar";
			return true;
		}
		if (barman != null && barman.getInteractionPoint() != null)
		{
			MovementAPI.walkToWorldPoint(barman.getInteractionPoint());
		}
		else
		{
			MovementAPI.walkToWorldPoint(BlackjackHouse.BAR);
		}
		status = "Walking to bar";
		return true;
	}

	private boolean hasWine()
	{
		return InventoryAPI.search().withName("Jug of wine").count() > 0;
	}

	private int coinCount()
	{
		return InventoryAPI.search().withName("Coins").getQuantity();
	}

	private int rollEat()
	{
		int low = Math.min(config.eatAt(), config.eatMax());
		int high = Math.max(config.eatAt(), config.eatMax());
		if (low == high)
		{
			return low;
		}
		return low + ThreadLocalRandom.current().nextInt(high - low + 1);
	}

	private void resetCycle()
	{
		pickpocketUntilTick = 0;
		nextActionTick = 0;
		lockedIndex = -1;
		forceOpen = false;
		knockoutFailed = false;
		knockoutConfirmed = false;
		npcWasDown = false;
		npcDown = false;
		confirmUntilTick = 0;
		combatPaused = false;
		skipSecond = false;
		phase = Phase.KNOCK;
		combatEscape = false;
		hopHandler = null;
		knockoutTargets.clear();
	}
}
