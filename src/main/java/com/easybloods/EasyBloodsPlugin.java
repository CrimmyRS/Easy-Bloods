package com.easybloods;

import com.google.inject.Provides;
import java.util.HashSet;
import java.util.Set;
import javax.inject.Inject;
import lombok.Getter;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.ObjectComposition;
import net.runelite.api.Tile;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.Notifier;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(name = "Easy Bloods", description = "Highlights your next click for Arceuus bloods")
public class EasyBloodsPlugin extends Plugin
{
	static final int DENSE_BLOCK = 13445;
	static final int DARK_BLOCK = 13446;
	static final int FRAGMENTS = 7938;
	static final int CHISEL = 1755;
	private static final int ARCEUUS_REGION_MIN_X = 1600;
	private static final int ARCEUUS_REGION_MAX_X = 1856;
	private static final int ARCEUUS_REGION_MIN_Y = 3776;
	private static final int ARCEUUS_REGION_MAX_Y = 3904;

	@Inject private Client client;
	@Inject private ClientThread clientThread;
	@Inject private Notifier notifier;
	@Inject private OverlayManager overlayManager;
	@Inject private EasyBloodsConfig config;
	@Inject private SceneOverlay sceneOverlay;
	@Inject private InventoryOverlay inventoryOverlay;
	@Inject private StepOverlay stepOverlay;

	@Getter private final Set<GameObject> objects = new HashSet<>();
	@Getter private Step step = Step.MINE;
	private final CycleTracker tracker = new CycleTracker();

	@Provides
	EasyBloodsConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(EasyBloodsConfig.class);
	}

	@Override
	protected void startUp()
	{
		overlayManager.add(sceneOverlay);
		overlayManager.add(inventoryOverlay);
		overlayManager.add(stepOverlay);
		clientThread.invoke(() ->
		{
			if (client.getGameState() == GameState.LOGGED_IN)
			{
				scanScene();
				updateStep(false);
			}
		});
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(sceneOverlay);
		overlayManager.remove(inventoryOverlay);
		overlayManager.remove(stepOverlay);
		objects.clear();
		tracker.reset();
		step = Step.MINE;
	}

	/** True when the player is around the Arceuus mine and altars. */
	boolean inArea()
	{
		if (client.getLocalPlayer() == null)
		{
			return false;
		}
		int x = client.getLocalPlayer().getWorldLocation().getX();
		int y = client.getLocalPlayer().getWorldLocation().getY();
		return x >= ARCEUUS_REGION_MIN_X && x < ARCEUUS_REGION_MAX_X
			&& y >= ARCEUUS_REGION_MIN_Y && y < ARCEUUS_REGION_MAX_Y;
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (event.getContainerId() == InventoryID.INV)
		{
			updateStep(true);
		}
	}

	@Subscribe
	public void onGameObjectSpawned(GameObjectSpawned event)
	{
		track(event.getGameObject());
	}

	@Subscribe
	public void onGameObjectDespawned(GameObjectDespawned event)
	{
		objects.remove(event.getGameObject());
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOADING)
		{
			objects.clear();
		}
	}

	private void updateStep(boolean mayNotify)
	{
		ItemContainer inv = client.getItemContainer(InventoryID.INV);
		if (inv == null)
		{
			return;
		}
		int dense = 0;
		int dark = 0;
		int used = 0;
		boolean fragments = false;
		for (Item item : inv.getItems())
		{
			int id = item.getId();
			if (id == -1)
			{
				continue;
			}
			used++;
			if (id == DENSE_BLOCK) dense++;
			if (id == DARK_BLOCK) dark++;
			if (id == FRAGMENTS) fragments = true;
		}

		Step next = tracker.update(dense, dark, fragments, used >= 28);
		if (next != step && mayNotify && config.notifyStep() && inArea())
		{
			notifier.notify(next.text);
		}
		step = next;
	}

	private void scanScene()
	{
		for (Tile[][] plane : client.getTopLevelWorldView().getScene().getTiles())
		{
			for (Tile[] column : plane)
			{
				for (Tile tile : column)
				{
					if (tile == null) continue;
					for (GameObject object : tile.getGameObjects())
					{
						if (object != null) track(object);
					}
				}
			}
		}
	}

	private void track(GameObject object)
	{
		ObjectComposition def = client.getObjectDefinition(object.getId());
		if (isTarget(def.getName()))
		{
			objects.add(object);
			return;
		}
		// Runestones change appearance when depleted, so check every variant
		if (def.getImpostorIds() != null)
		{
			for (int id : def.getImpostorIds())
			{
				if (id != -1 && isTarget(client.getObjectDefinition(id).getName()))
				{
					objects.add(object);
					return;
				}
			}
		}
	}

	private static boolean isTarget(String name)
	{
		for (Step s : Step.values())
		{
			if (s.objectName != null && s.objectName.equalsIgnoreCase(name))
			{
				return true;
			}
		}
		return false;
	}

	/** The name the object currently shows in game. */
	String currentName(GameObject object)
	{
		ObjectComposition def = client.getObjectDefinition(object.getId());
		if (def.getImpostorIds() != null)
		{
			def = def.getImpostor();
		}
		return def == null ? "" : def.getName();
	}
}
