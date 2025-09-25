package com.customgrave;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import java.awt.Color;

@ConfigGroup("customgrave")
public interface CustomGraveConfig extends Config
{
	@ConfigItem(
		keyName = "graveType",
		name = "Type",
		description = "The type of grave to render."
	)
	default GraveType graveType()
	{
		return GraveType.NONE;
	}

	@ConfigItem(
			keyName = "enableLootbeam",
			name = "Enable Lootbeam",
			description = "Adds a lootbeam on top of the player's grave."
	)
	default boolean enableLootbeam()
	{
		return false;
	}

	@ConfigItem(
			keyName = "lootbeamColor",
			name = "Lootbeam Color",
			description = "The color of the death lootbeam."
	)
	default Color lootBeamColor()
	{
		return new Color(242,232,172, 160);
	}
}
