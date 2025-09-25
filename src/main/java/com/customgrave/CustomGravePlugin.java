package com.customgrave;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Animation;
import net.runelite.api.AnimationController;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.JagexColor;
import net.runelite.api.Model;
import net.runelite.api.ModelData;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.Renderable;
import net.runelite.api.RuneLiteObject;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.NpcID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.callback.Hooks;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

import java.util.HashSet;

@Slf4j
@PluginDescriptor(
	name = "Custom Grave"
)
public class CustomGravePlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private CustomGraveConfig config;

	@Inject
	private ClientThread clientThread;

	@Inject
	private Hooks hooks;

	private static final String MESSAGE_GRAVE_LOOTED = "You successfully retrieved everything from your gravestone.";
	private static final int LOOTBEAM_MODEL_ID = 43330;
	private final Hooks.RenderableDrawListener drawListener = this::shouldDraw;

	private RuneLiteObject grave;
	private RuneLiteObject lootbeam;
	private AnimationController lootbeamAnimController;
	private Animation lootbeamAnim;
	private ModelData graveMd;
	private ModelData lootbeamMd;

	@Override
	protected void startUp() throws Exception
	{
		//hooks.registerRenderableDrawListener(drawListener);
	}

	@Override
	protected void shutDown() throws Exception
	{
		//hooks.unregisterRenderableDrawListener(drawListener);
	}

/*	@Subscribe
	public void onGameStateChanged(GameStateChanged gameStateChanged)
	{
		if (gameStateChanged.getGameState() == GameState.LOGGED_IN)
		{
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", "Example says " + config.greeting(), null);
		}
	}*/

	@Subscribe
	public void onConfigChanged(ConfigChanged configChanged)
	{
		if (configChanged.getGroup().equals("customgrave"))
		{
			//if the grave is active and player changes grave type, create the new grave
			if (grave != null && configChanged.getKey().equals("graveType"))
			{
				clientThread.invokeLater(() ->
				{
					LocalPoint lp = grave.getLocation();
					int plane = grave.getLevel();
					int orientation = grave.getOrientation();
					removeCustomGrave();
					createCustomGrave(lp, plane, orientation, config.graveType().getModelIds());
					log.debug("Grave type changed!");
				});
			}
			//if the lootbeam is active and player toggles it or changes color, toggle/update accordingly
			if (lootbeam != null)
			{
				//Toggle lootbeam
				if (configChanged.getKey().equals("enableLootbeam"))
				{
					clientThread.invokeLater(() ->
					{
						removeCustomLootbeam();
						log.debug("Lootbeam removed!");
					});
				}

				//Change lootbeam color
				if (configChanged.getKey().equals("lootbeamColor"))
				{
					clientThread.invokeLater(() ->
					{
						LocalPoint lp = lootbeam.getLocation();
						int plane = lootbeam.getLevel();
						int orientation = lootbeam.getOrientation();
						removeCustomLootbeam();
						createCustomLootbeam(lp, plane, orientation);
						log.debug("Lootbeam color changed!");
					});
				}
			}
		}
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned npcSpawned)
	{
		int[] graveTypeIds = config.graveType().getModelIds();
		if (graveTypeIds[0] == -1)
		{
			return;
		}
		NPC npc = npcSpawned.getNpc();
		if (isNpcPlayerGrave(npc))
		{
			LocalPoint lp = npc.getLocalLocation();
			int plane = npc.getWorldLocation().getPlane();
			int orientation = npc.getOrientation();

			if (config.enableLootbeam())
			{
				createCustomLootbeam(lp, plane, orientation);
			}
			createCustomGrave(lp, plane, orientation, graveTypeIds);
		}
	}

/*	@Subscribe
	public void onNpcDespawned(NpcDespawned npcDespawned)
	{
		int[] graveTypeIds = config.graveType().getModelIds();
		if (graveTypeIds[0] == -1)
		{
			return;
		}
		NPC npc = npcDespawned.getNpc();
		NPCComposition npcComposition = npc.getComposition();
		int npcId = npc.getId();
		log.debug("\nid=" + npcId);
		if (npcComposition != null && npcComposition.getId() != npcId)
		{
			log.debug("\nmorph id=" + npcId);
		}

		if (isNpcPlayerGrave(npc))
		{
			removeRuneliteObjects();
		}
	}*/

	@Subscribe
	public void onChatMessage(ChatMessage chatMessage)
	{
		ChatMessageType type = chatMessage.getType();
		if (type != ChatMessageType.GAMEMESSAGE)
		{
			return;
		}

		if (chatMessage.getMessage().equals(MESSAGE_GRAVE_LOOTED))
		{
			log.debug("GRAVE LOOTED!!!!");
			removeCustomGrave();
			removeCustomLootbeam();
		}
	}

	private ModelData mergeModelIds(int[] modelIds)
	{
		HashSet<ModelData> mdSet = new HashSet<>();
		for (int modelId : modelIds)
		{
			mdSet.add(client.loadModelData(modelId));
		}
		ModelData[] modelDatas = new ModelData[mdSet.size()];
		mdSet.toArray(modelDatas);
		return client.mergeModels(modelDatas);
	}

	private void createCustomGrave(LocalPoint lp, int plane, int orientation, int... modelIds)
	{
		log.debug("\ncreating custom grave...");
		clientThread.invokeLater(() ->
			{
				graveMd = modelIds.length > 1 ? mergeModelIds(modelIds) : client.loadModelData(modelIds[0]);
				if (graveMd == null)
				{
					log.debug("\ngraveMd=null !!!");
					return;
				}
				log.debug("\ncreating model...");
				Model model = graveMd.cloneColors().light(ModelData.DEFAULT_AMBIENT, ModelData.DEFAULT_CONTRAST, ModelData.DEFAULT_X, ModelData.DEFAULT_Y, ModelData.DEFAULT_Z);
				grave = client.createRuneLiteObject();
				grave.setAnimation(null);
				grave.setModel(model);
				grave.setLocation(lp, plane);
				grave.setOrientation(orientation);
				grave.setActive(true);
				log.debug("\nmodel is active :D");
			});
	}

	private void createCustomLootbeam(LocalPoint lp, int plane, int orientation)
	{
		clientThread.invokeLater(() ->
		{
			lootbeamMd = client.loadModelData(LOOTBEAM_MODEL_ID);
			if (lootbeamMd == null)
			{
				log.debug("MD IS NULL");
				return;
			}

			int rgb = config.lootBeamColor().getRGB();
			short hsl = JagexColor.rgbToHSL(rgb, 1.0d);
			int hue = JagexColor.unpackHue(hsl);
			int sat = JagexColor.unpackSaturation(hsl);
			int lum = JagexColor.unpackLuminance(hsl);
			int satDelta = sat > 2 ? 1 : 0;
			Model model = lootbeamMd.cloneColors()
					.recolor((short) 26432, JagexColor.packHSL(hue, sat - satDelta, lum))
					.recolor((short) 26584, JagexColor.packHSL(hue, sat, Math.min(lum + 24, JagexColor.LUMINANCE_MAX)))
					.light(75 + ModelData.DEFAULT_AMBIENT, 1875 + ModelData.DEFAULT_CONTRAST,
							ModelData.DEFAULT_X, ModelData.DEFAULT_Y, ModelData.DEFAULT_Z);
			lootbeam = client.createRuneLiteObject();
			lootbeam.setModel(model);
			//lootbeamAnimController.setAnimation();
			//lootbeam.setAnimationController(lootbeamAnimController);
			//lootbeamAnim.setOnFinished(AnimationController::loop);
			//lootbeam.setAnimation(AnimationID.FX_BEAM_IDLE);
			lootbeam.setLocation(lp, plane);
			lootbeam.setOrientation(orientation);
			lootbeam.setActive(true);
		});
	}

	private void removeCustomGrave()
	{
		clientThread.invokeLater( () ->
		{
			if (grave != null && grave.isActive())
			{
				grave.setActive(false);
				grave = null;
			}
		});
	}

	private void removeCustomLootbeam()
	{
		clientThread.invokeLater(() ->
		{
			if (lootbeam != null && lootbeam.isActive())
			{
				lootbeam.setActive(false);
				lootbeam = null;
			}
		});
	}

	private boolean isNpcPlayerGrave(NPC npc)
	{
		NPCComposition npcComposition = npc.getComposition();
		if (npcComposition == null)
		{
			return false;
		}
		int npcId = npc.getId();
		int npcCompositionId = npcComposition.getId();

		//has morph id
		if (npcCompositionId != npcId)
		{
			return (npcId == NpcID.GRAVESTONE_DEFAULT || npcId == NpcID.GRAVESTONE_ANGEL);
		}
		return false;
	}

	private boolean shouldDraw(Renderable renderable, boolean ui)
	{
		if (renderable instanceof NPC)
		{
			NPC npc = (NPC) renderable;
			return !isNpcPlayerGrave(npc);
		}
		return true;
	}

	@Provides
	CustomGraveConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(CustomGraveConfig.class);
	}
}
