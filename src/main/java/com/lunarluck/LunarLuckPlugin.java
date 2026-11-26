package com.lunarluck;

import com.google.inject.Provides;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.inject.Inject;
import lombok.Getter;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.WidgetLoaded;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.Text;

@PluginDescriptor(
	name = "Lunar Luck",
	description = "Shows how dry you are at the Moons of Peril",
	tags = {"moons", "peril", "lunar", "chest", "dry", "luck"}
)
public class LunarLuckPlugin extends Plugin
{
	static final String GROUP = "lunarluck";

	private static final Pattern UNIQUE = Pattern.compile(
		"(?i)^((blood|blue|eclipse) moon (helm|chestplate|tassets)|blue moon spear|dual macuahuitl|eclipse atlatl)$");
	private static final Pattern KC = Pattern.compile("(?i)lunar chest count is:? ?([0-9,]+)");

	@Inject
	private Client client;

	@Inject
	private ConfigManager configManager;

	@Inject
	private ItemManager itemManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private LunarLuckOverlay overlay;

	@Inject
	private LunarLuckConfig config;

	@Getter
	private LuckStats stats;

	private int lastKcTick = -100;
	private int lastChestTick = -100;

	@Override
	protected void startUp()
	{
		recompute();
		overlayManager.add(overlay);
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (GROUP.equals(event.getGroup()))
		{
			recompute();
		}
	}

	@Subscribe
	public void onWidgetLoaded(WidgetLoaded event)
	{
		if (event.getGroupId() != InterfaceID.PMOON_REWARD)
		{
			return;
		}

		final int tick = client.getTickCount();
		if (tick - lastChestTick < 10)
		{
			// Same chest, reward window loaded twice
			return;
		}

		final ItemContainer container = client.getItemContainer(InventoryID.PMOON_REWARDINV);
		if (container == null)
		{
			return;
		}
		lastChestTick = tick;

		int found = 0;
		for (Item item : container.getItems())
		{
			if (item.getId() <= 0)
			{
				continue;
			}

			final String name = itemManager.getItemComposition(item.getId()).getName();
			if (UNIQUE.matcher(name).matches())
			{
				found += Math.max(1, item.getQuantity());
			}
		}

		// If the game just reported the exact count in chat, trust that instead of adding one
		if (tick - lastKcTick > 5)
		{
			configManager.setConfiguration(GROUP, "chests", config.chests() + 1);
		}
		if (found > 0)
		{
			configManager.setConfiguration(GROUP, "uniques", config.uniques() + found);
		}
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (event.getType() != ChatMessageType.GAMEMESSAGE && event.getType() != ChatMessageType.SPAM)
		{
			return;
		}

		final Matcher matcher = KC.matcher(Text.removeTags(event.getMessage()));
		if (matcher.find())
		{
			final int kc = Integer.parseInt(matcher.group(1).replace(",", ""));
			lastKcTick = client.getTickCount();
			configManager.setConfiguration(GROUP, "chests", kc);
		}
	}

	private void recompute()
	{
		stats = LuckStats.of(config.chests(), config.uniques(), config.moons());
	}

	@Provides
	LunarLuckConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(LunarLuckConfig.class);
	}
}
