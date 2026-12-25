package com.tonic.vitablackjack;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup("vitablackjack")
public interface VitaBlackjackConfig extends Config
{
	@ConfigItem(
		keyName = "oneClick",
		name = "One-click blackjack",
		description = "Left click is Knock-out until the game message or the NPC's knockout animation says the hit landed, then it becomes Pickpocket.",
		position = 0
	)
	default boolean oneClick()
	{
		return true;
	}

	@ConfigItem(
		keyName = "target",
		name = "NPC",
		description = "Which NPC the one-click swap and the automation use.",
		position = 1
	)
	default BlackjackTarget target()
	{
		return BlackjackTarget.MENAPHITE_THUG;
	}

	@ConfigItem(
		keyName = "customName",
		name = "Custom NPC name",
		description = "Used when NPC is Custom name. Partial names match, for example Menaphite.",
		position = 2
	)
	default String customName()
	{
		return "Menaphite Thug";
	}

	@ConfigItem(
		keyName = "pickpocketOnAggro",
		name = "Keep pickpocket after a fail",
		description = "After a glancing blow, left click stays Pickpocket for the full window. Off: it stays Pickpocket for two ticks, long enough to cancel the second hit, then returns to Knock-out.",
		position = 3
	)
	default boolean pickpocketOnAggro()
	{
		return false;
	}

	@ConfigItem(
		keyName = "randomMiss",
		name = "Sometimes miss a pickpocket",
		description = "Shortens the pickpocket window by one tick about a third of the time.",
		position = 4
	)
	default boolean randomMiss()
	{
		return false;
	}

	@Range(min = 2, max = 6)
	@ConfigItem(
		keyName = "pickpocketTicks",
		name = "Pickpocket ticks",
		description = "How many ticks Pickpocket stays the left click after the knockout message. It also stays up while the NPC is still in the knockout animation. 4 covers both guaranteed pickpockets.",
		position = 5
	)
	default int pickpocketTicks()
	{
		return 4;
	}

	@ConfigItem(
		keyName = "autoEat",
		name = "Auto eat",
		description = "Eat or drink when hitpoints are at or below the threshold. Also used by full automation.",
		position = 10
	)
	default boolean autoEat()
	{
		return true;
	}

	@Range(min = 1, max = 99)
	@ConfigItem(
		keyName = "eatAt",
		name = "Eat from HP",
		description = "Lowest hitpoints that can trigger a sip or bite. The actual line is rolled between this and Eat up to.",
		position = 11
	)
	default int eatAt()
	{
		return 15;
	}

	@Range(min = 1, max = 99)
	@ConfigItem(
		keyName = "eatMax",
		name = "Eat up to HP",
		description = "Highest hitpoints that can trigger food. Each eat rolls a new line in this range.",
		position = 12
	)
	default int eatMax()
	{
		return 30;
	}

	@ConfigItem(
		keyName = "foods",
		name = "Foods",
		description = "Comma-separated food names, tried in order. Eat and Drink both work, so Jug of wine is fine. Leave empty to eat the first item with an Eat action.",
		position = 13
	)
	default String foods()
	{
		return "Jug of wine, Strawberry, Shark, Karambwan, Monkfish, Lobster, Swordfish, Tuna";
	}

	@ConfigItem(
		keyName = "fullAutomation",
		name = "Full automation",
		description = "When the side panel is started, knock out, pickpocket, eat, and open coin pouches.",
		position = 20
	)
	default boolean fullAutomation()
	{
		return false;
	}

	@ConfigItem(
		keyName = "openPouches",
		name = "Open coin pouches",
		description = "During full automation, open coin pouches at the stack size below.",
		position = 21
	)
	default boolean openPouches()
	{
		return true;
	}

	@Range(min = 1, max = 28)
	@ConfigItem(
		keyName = "openAt",
		name = "Open pouches at",
		description = "Open the coin pouch stack at this quantity. 28 is full.",
		position = 22
	)
	default int openAt()
	{
		return 28;
	}

	@Range(min = 1, max = 20)
	@ConfigItem(
		keyName = "maxDistance",
		name = "Max distance",
		description = "Full automation only clicks or walks to a blackjack NPC within this many tiles.",
		position = 23
	)
	default int maxDistance()
	{
		return 10;
	}

	@ConfigItem(
		keyName = "escapeCombat",
		name = "Climb out of combat",
		description = "If the bandit starts real combat, open the curtain and climb the Pollnivneach stairs or ladder, wait, then come back down.",
		position = 24
	)
	default boolean escapeCombat()
	{
		return true;
	}

	@ConfigItem(
		keyName = "buyWine",
		name = "Buy jugs of wine",
		description = "When you are out of wine, drop empty jugs and buy more from Ali the Barman. Hops if his stock is empty.",
		position = 25
	)
	default boolean buyWine()
	{
		return false;
	}

	@ConfigItem(
		keyName = "varyTiming",
		name = "Vary knockout timing",
		description = "Wait 0 or 1 extra tick, clustered on 1, before a new knock-out. The two pickpockets stay fast.",
		position = 26
	)
	default boolean varyTiming()
	{
		return true;
	}

	@ConfigItem(
		keyName = "useBreaks",
		name = "Use break handler",
		description = "While full automation is started, follow the built-in Break Handler schedule.",
		position = 27
	)
	default boolean useBreaks()
	{
		return true;
	}

	@ConfigItem(
		keyName = "highlight",
		name = "Highlight target",
		description = "Draw the current blackjack NPC. Green while the pickpocket window is open, orange otherwise.",
		position = 30
	)
	default boolean highlight()
	{
		return true;
	}
}
