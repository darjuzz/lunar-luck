package com.lunarluck;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup(LunarLuckPlugin.GROUP)
public interface LunarLuckConfig extends Config
{
	@ConfigItem(
		keyName = "chests",
		name = "Chests opened",
		description = "Lunar Chests opened so far. Updates on its own.",
		position = 1
	)
	default int chests()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "uniques",
		name = "Uniques",
		description = "Moon uniques received so far. Updates on its own.",
		position = 2
	)
	default int uniques()
	{
		return 0;
	}

	@Range(min = 1, max = 3)
	@ConfigItem(
		keyName = "moons",
		name = "Moons per chest",
		description = "How many moons you kill before opening the chest",
		position = 3
	)
	default int moons()
	{
		return 3;
	}
}
