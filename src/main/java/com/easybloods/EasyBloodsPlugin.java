package com.easybloods;

import com.google.inject.Provides;
import java.awt.Color;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.inject.Inject;
import lombok.Getter;
import net.runelite.api.Client;
import net.runelite.api.DecorativeObject;
import net.runelite.api.Experience;
import net.runelite.api.GameObject;
import net.runelite.api.GameState;
import net.runelite.api.GroundObject;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.ObjectComposition;
import net.runelite.api.Skill;
import net.runelite.api.Tile;
import net.runelite.api.TileObject;
import net.runelite.api.WallObject;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.DecorativeObjectDespawned;
import net.runelite.api.events.DecorativeObjectSpawned;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GroundObjectDespawned;
import net.runelite.api.events.GroundObjectSpawned;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.StatChanged;
import net.runelite.api.events.WallObjectDespawned;
import net.runelite.api.events.WallObjectSpawned;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.Notifier;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.RuneScapeProfileChanged;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.Text;

@PluginDescriptor(name = "Easy Bloods", description = "Highlights your next click for Arceuus bloods")
public class EasyBloodsPlugin extends Plugin
{
	static final int DENSE_BLOCK = 13445;
	static final int DARK_BLOCK = 13446;
	static final int FRAGMENTS = 7938;
	static final int CHISEL = 1755;
	private static final int BLOOD_RUNE = 565;
	private static final int KOUREND_ELITE_DIARY = VarbitID.KOUREND_DIARY_ELITE_COMPLETE;
	private static final String SAVED_RUNES = "craftedRunes";
	private static final int ARCEUUS_REGION_MIN_X = 1600;
	private static final int ARCEUUS_REGION_MAX_X = 1856;
	private static final int ARCEUUS_REGION_MIN_Y = 3776;
	private static final int ARCEUUS_REGION_MAX_Y = 3904;

	@Inject private Client client;
	@Inject private ConfigManager configManager;
	@Inject private ClientThread clientThread;
	@Inject private Notifier notifier;
	@Inject private OverlayManager overlayManager;
	@Inject private EasyBloodsConfig config;
	@Inject private SceneOverlay sceneOverlay;
	@Inject private InventoryOverlay inventoryOverlay;
	@Inject private StepOverlay stepOverlay;

	@Getter private final Set<GameObject> objects = new HashSet<>();
	@Getter private final Set<TileObject> shortcutObjects = new HashSet<>();
	@Getter private Step step = Step.MINE;
	private final CycleTracker tracker = new CycleTracker();
	@Getter private final RuneCounter runeCounter = new RuneCounter();
	private int lastXp = -1;
	private List<String> extraObjects = List.of();
	private List<String> extraItems = List.of();

	@Provides
	EasyBloodsConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(EasyBloodsConfig.class);
	}

	@Override
	protected void startUp()
	{
		loadCustomTargets();
		loadRunes();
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
		shortcutObjects.clear();
		tracker.reset();
		runeCounter.reset();
		lastXp = -1;
		step = Step.MINE;
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!"easybloods".equals(event.getGroup()) || SAVED_RUNES.equals(event.getKey()))
		{
			return;
		}
		if ("resetRunes".equals(event.getKey()))
		{
			if (config.resetRunes())
			{
				clientThread.invoke(() ->
				{
					runeCounter.clearTotal();
					saveRunes();
					// Untick it again, so that it is ready for next time
					configManager.setConfiguration("easybloods", "resetRunes", false);
				});
			}
			return;
		}
		clientThread.invoke(() ->
		{
			loadCustomTargets();
			objects.clear();
			shortcutObjects.clear();
			if (client.getGameState() == GameState.LOGGED_IN)
			{
				scanScene();
			}
		});
	}

	@Subscribe
	public void onRuneScapeProfileChanged(RuneScapeProfileChanged event)
	{
		loadRunes();
	}

	/** The count is saved separately for each account. */
	private void loadRunes()
	{
		Integer saved = configManager.getRSProfileConfiguration("easybloods", SAVED_RUNES, int.class);
		runeCounter.load(saved == null ? 0 : saved);
	}

	private void saveRunes()
	{
		configManager.setRSProfileConfiguration("easybloods", SAVED_RUNES, runeCounter.getCrafted());
	}

	private void loadCustomTargets()
	{
		extraObjects = Text.fromCSV(config.extraObjects());
		extraItems = Text.fromCSV(config.extraItems());
	}

	boolean isExtraObject(String name)
	{
		return extraObjects.stream().anyMatch(s -> s.equalsIgnoreCase(name));
	}

	boolean isExtraItem(int itemId)
	{
		if (extraItems.isEmpty())
		{
			return false;
		}
		String name = client.getItemDefinition(itemId).getName();
		return extraItems.stream().anyMatch(s -> s.equalsIgnoreCase(name));
	}

	/** Colour for the current step, or null if the player turned it off. */
	Color stepColor()
	{
		switch (step)
		{
			case MINE:
				return config.mineEnabled() ? config.mineColor() : null;
			case DARK_ALTAR:
				return config.darkAltarEnabled() ? config.darkAltarColor() : null;
			case CHISEL:
				return config.chiselEnabled() ? config.chiselColor() : null;
			case BLOOD_ALTAR:
				return config.bloodAltarEnabled() ? config.bloodAltarColor() : null;
			default:
				return null;
		}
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
	public void onStatChanged(StatChanged event)
	{
		if (event.getSkill() != Skill.RUNECRAFT)
		{
			return;
		}
		int level = config.levelTarget();
		if (level > 0 && lastXp >= 0
			&& lastXp < Experience.getXpForLevel(level) && event.getXp() >= Experience.getXpForLevel(level))
		{
			notifier.notify("Runecraft level " + level + " reached");
		}
		lastXp = event.getXp();
	}

	/** Experience still needed for the level target. */
	int xpLeft()
	{
		return Math.max(0, Experience.getXpForLevel(config.levelTarget()) - client.getSkillExperience(Skill.RUNECRAFT));
	}

	/** Which of the two inventories of essence this trip is on. */
	int load()
	{
		return tracker.load();
	}

	/** How far to the level target, from 0 to 1, counted from level 77 when blood runes unlock. */
	double levelProgress()
	{
		int target = config.levelTarget();
		int from = Experience.getXpForLevel(Math.max(1, Math.min(77, target - 1)));
		int to = Experience.getXpForLevel(Math.max(1, target));
		if (to <= from)
		{
			return 1;
		}
		double done = (client.getSkillExperience(Skill.RUNECRAFT) - from) / (double) (to - from);
		return Math.max(0, Math.min(1, done));
	}

	/** Rune bonus from what the player is wearing and carrying right now. */
	int runeBonus()
	{
		return RuneEstimate.bonusPercent(itemIds(InventoryID.WORN), itemIds(InventoryID.INV),
			client.getVarbitValue(KOUREND_ELITE_DIARY) == 1);
	}

	private Set<Integer> itemIds(int containerId)
	{
		Set<Integer> ids = new HashSet<>();
		ItemContainer container = client.getItemContainer(containerId);
		if (container != null)
		{
			for (Item item : container.getItems())
			{
				ids.add(item.getId());
			}
		}
		return ids;
	}

	@Subscribe
	public void onGameObjectSpawned(GameObjectSpawned event)
	{
		track(event.getGameObject());
		trackShortcut(event.getGameObject());
	}

	@Subscribe
	public void onGameObjectDespawned(GameObjectDespawned event)
	{
		objects.remove(event.getGameObject());
		shortcutObjects.remove(event.getGameObject());
	}

	@Subscribe
	public void onGroundObjectSpawned(GroundObjectSpawned event)
	{
		trackShortcut(event.getGroundObject());
	}

	@Subscribe
	public void onGroundObjectDespawned(GroundObjectDespawned event)
	{
		shortcutObjects.remove(event.getGroundObject());
	}

	@Subscribe
	public void onWallObjectSpawned(WallObjectSpawned event)
	{
		trackShortcut(event.getWallObject());
	}

	@Subscribe
	public void onWallObjectDespawned(WallObjectDespawned event)
	{
		shortcutObjects.remove(event.getWallObject());
	}

	@Subscribe
	public void onDecorativeObjectSpawned(DecorativeObjectSpawned event)
	{
		trackShortcut(event.getDecorativeObject());
	}

	@Subscribe
	public void onDecorativeObjectDespawned(DecorativeObjectDespawned event)
	{
		shortcutObjects.remove(event.getDecorativeObject());
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGIN_SCREEN || event.getGameState() == GameState.HOPPING)
		{
			lastXp = -1;
		}
		if (event.getGameState() == GameState.LOADING)
		{
			objects.clear();
			shortcutObjects.clear();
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
		int runes = 0;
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
			if (id == BLOOD_RUNE) runes += item.getQuantity();
		}

		int before = runeCounter.getCrafted();
		runeCounter.update(runes, fragments);
		if (runeCounter.getCrafted() != before)
		{
			saveRunes();
		}
		int target = config.runeTarget();
		if (target > 0 && before < target && runeCounter.getCrafted() >= target)
		{
			notifier.notify("Blood rune target reached");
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
						if (object != null)
						{
							track(object);
							trackShortcut(object);
						}
					}
					GroundObject ground = tile.getGroundObject();
					WallObject wall = tile.getWallObject();
					DecorativeObject decoration = tile.getDecorativeObject();
					trackShortcut(ground);
					trackShortcut(wall);
					trackShortcut(decoration);
				}
			}
		}
	}

	/** Matched by ID, as the shortcuts are all just called Rocks. They may be any kind of scene object. */
	private void trackShortcut(TileObject object)
	{
		if (object != null && Shortcut.isShortcut(object.getId()))
		{
			shortcutObjects.add(object);
		}
	}

	/** The shortcut worth using from where the player stands, or null. */
	Shortcut shortcut()
	{
		if (!config.shortcutsEnabled() || client.getLocalPlayer() == null)
		{
			return null;
		}
		WorldPoint at = client.getLocalPlayer().getWorldLocation();
		return Shortcut.best(step, client.getBoostedSkillLevel(Skill.AGILITY), at.getX(), at.getY());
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

	private boolean isTarget(String name)
	{
		if (isExtraObject(name))
		{
			return true;
		}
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
