package com.tonic.ugagility;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup("ugagility")
public interface UGAgilityConfig extends Config
{
	@ConfigItem(
		keyName = "oneClick",
		name = "One-click obstacles",
		description = "Left click is the obstacle action. The obstacle you are standing at is preferred.",
		position = 0
	)
	default boolean oneClick()
	{
		return true;
	}

	@ConfigItem(
		keyName = "fullAutomation",
		name = "Full automation",
		description = "After you press Start, the plugin runs the course, picks up marks, eats, and can high alch.",
		position = 1
	)
	default boolean fullAutomation()
	{
		return false;
	}

	@ConfigItem(
		keyName = "pickupMarks",
		name = "Pick up marks",
		description = "Pick up a mark of grace when it is on the obstacle you are standing at.",
		position = 2
	)
	default boolean pickupMarks()
	{
		return true;
	}

	@ConfigItem(
		keyName = "highAlch",
		name = "High alch",
		description = "Cast High Level Alchemy while moving between obstacles. Needs the normal spellbook, nature runes, and fire runes.",
		position = 3
	)
	default boolean highAlch()
	{
		return false;
	}

	@ConfigItem(
		keyName = "alchItems",
		name = "Alch items",
		description = "Item names to alch, in order. Example: Rune platebody, Rune platelegs",
		position = 4
	)
	default String alchItems()
	{
		return "";
	}

	@ConfigItem(
		keyName = "autoEat",
		name = "Auto eat",
		description = "Eat or drink when hitpoints are at or below the threshold.",
		position = 5
	)
	default boolean autoEat()
	{
		return true;
	}

	@Range(min = 1, max = 99)
	@ConfigItem(
		keyName = "eatAt",
		name = "Eat at",
		description = "Hitpoints at or below this value.",
		position = 6
	)
	default int eatAt()
	{
		return 15;
	}

	@ConfigItem(
		keyName = "foods",
		name = "Food",
		description = "Food and drink names, in order.",
		position = 7
	)
	default String foods()
	{
		return "Jug of wine, Shark, Karambwan, Monkfish, Lobster, Swordfish";
	}

	@ConfigItem(
		keyName = "drinkStamina",
		name = "Drink stamina",
		description = "Drink a stamina or energy potion when run energy is low.",
		position = 8
	)
	default boolean drinkStamina()
	{
		return true;
	}

	@Range(min = 1, max = 100)
	@ConfigItem(
		keyName = "drinkAt",
		name = "Drink at",
		description = "Run energy percent.",
		position = 9
	)
	default int drinkAt()
	{
		return 40;
	}

	@ConfigItem(
		keyName = "varyTiming",
		name = "Vary timing",
		description = "Wait a freshly rolled number of ticks before each click, mark, and alch. The wait is not the same every obstacle.",
		position = 10
	)
	default boolean varyTiming()
	{
		return true;
	}

	@Range(min = 0, max = 5)
	@ConfigItem(
		keyName = "reactMin",
		name = "Min reaction ticks",
		description = "Shortest extra wait after you stop moving.",
		position = 11
	)
	default int reactMin()
	{
		return 0;
	}

	@Range(min = 0, max = 8)
	@ConfigItem(
		keyName = "reactMax",
		name = "Max reaction ticks",
		description = "Longest normal extra wait after you stop moving.",
		position = 12
	)
	default int reactMax()
	{
		return 2;
	}

	@Range(min = 0, max = 50)
	@ConfigItem(
		keyName = "longPause",
		name = "Long pause chance",
		description = "Percent chance to add a longer pause on top of the normal wait.",
		position = 13
	)
	default int longPause()
	{
		return 8;
	}

	@Range(min = 0, max = 100)
	@ConfigItem(
		keyName = "alchChance",
		name = "Alch chance",
		description = "Percent chance to alch on a given obstacle. 100 alchs every time the cooldown allows.",
		position = 14
	)
	default int alchChance()
	{
		return 70;
	}

	@Range(min = 0, max = 4)
	@ConfigItem(
		keyName = "alchDelay",
		name = "Alch delay",
		description = "Extra ticks, rolled from 0 to this number, after you start moving before the alch goes out.",
		position = 15
	)
	default int alchDelay()
	{
		return 2;
	}

	@ConfigItem(
		keyName = "weightedTiming",
		name = "Weighted timing",
		description = "Cluster the random wait around the middle of the min and max, instead of a flat spread.",
		position = 16
	)
	default boolean weightedTiming()
	{
		return true;
	}

	@ConfigItem(
		keyName = "bankRestock",
		name = "Bank for alch items",
		description = "On Draynor, Varrock, Canifis, Falador, Seers, and Ardougne, bank for nature runes and the alch items when you run out.",
		position = 17
	)
	default boolean bankRestock()
	{
		return false;
	}

	@ConfigItem(
		keyName = "camelotTeleport",
		name = "Seers teleport",
		description = "On the Seers course, cast the Seers Camelot teleport when you are on the ground and away from the wall. Needs the Kandarin hard diary.",
		position = 18
	)
	default boolean camelotTeleport()
	{
		return false;
	}

	@ConfigItem(
		keyName = "summerPie",
		name = "Summer pies",
		description = "Eat a summer pie when your Agility boost is below the level.",
		position = 19
	)
	default boolean summerPie()
	{
		return false;
	}

	@Range(min = 1, max = 99)
	@ConfigItem(
		keyName = "pieLevel",
		name = "Pie below",
		description = "Eat when boosted Agility is below this.",
		position = 20
	)
	default int pieLevel()
	{
		return 80;
	}

	@ConfigItem(
		keyName = "stopWithoutPies",
		name = "Stop without pies",
		description = "Stop the run when summer pies are on and you have none left.",
		position = 21
	)
	default boolean stopWithoutPies()
	{
		return true;
	}

	@Range(min = 1, max = 28)
	@ConfigItem(
		keyName = "markStack",
		name = "Ardougne mark stack",
		description = "At Ardougne, leave the mark until the pile reaches this many. 1 picks up every mark.",
		position = 22
	)
	default int markStack()
	{
		return 1;
	}

	@ConfigItem(
		keyName = "pickupCoins",
		name = "Pick up coins",
		description = "Pick up coins on the obstacle you are standing on.",
		position = 23
	)
	default boolean pickupCoins()
	{
		return false;
	}

	@Range(min = 0, max = 99)
	@ConfigItem(
		keyName = "stopAt",
		name = "Stop at hitpoints",
		description = "Stop the run at or below this many hitpoints. 0 never stops for hitpoints.",
		position = 24
	)
	default int stopAt()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "useBreaks",
		name = "Use break handler",
		description = "Follow VitaLite's Break Handler while a course is running.",
		position = 25
	)
	default boolean useBreaks()
	{
		return true;
	}
}
