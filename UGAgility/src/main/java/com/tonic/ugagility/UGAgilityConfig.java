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
		keyName = "useBreaks",
		name = "Use break handler",
		description = "Follow VitaLite's Break Handler while a course is running.",
		position = 10
	)
	default boolean useBreaks()
	{
		return true;
	}
}
