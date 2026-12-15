package name.modid.client;

import name.modid.client.bosses.BossTimers;
import name.modid.client.bosses.Devices;
import name.modid.client.bosses.MelodyMessage;
import name.modid.client.bosses.SpringBoots;
import name.modid.client.bosses.Terminals;
import name.modid.client.clear.BloodCamp;
import name.modid.client.clear.DoorHighlight;
import name.modid.client.clear.SecretWaypoints;
import name.modid.client.dungeons.BossBar;
import name.modid.client.dungeons.LeapMenu;
import name.modid.client.dungeons.LividSolver;
import name.modid.client.dungeons.TerracottaTimer;
import name.modid.client.inventory.ItemBinds;
import name.modid.client.inventory.ItemLocking;
import name.modid.client.inventory.TooltipScroll;
import name.modid.client.performance.PerformanceOptimizations;
import name.modid.client.qol.EtherwarpOutline;
import name.modid.client.qol.GyroOutline;
import name.modid.client.qol.UpdateChecker;
import name.modid.client.rendering.BlockOverlay;
import name.modid.client.rendering.ItemAnimations;
import name.modid.client.rendering.PackDisabler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.sounds.SoundSource;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GloamClientClient implements ClientModInitializer {
	// GLFW key codes (LWJGL's GLFW class is not on Loom's compile classpath here).
	private static final int GLFW_KEY_RIGHT_SHIFT = 344;
	private static final int GLFW_KEY_LEFT_SHIFT = 340;
	private static final InputConstants.Key SPRINT_KEY = InputConstants.Type.KEYBOARD.getOrCreate(GLFW_KEY_LEFT_SHIFT);
	private static KeyMapping openMenuKey;
	private static boolean optimizationSnapshot;
	private static int oldRenderDistance;
	private static int oldFramerateLimit;
	private static double oldEntityDistance;
	private static boolean particleSnapshot;
	private static ParticleStatus oldParticleStatus;
	private static boolean cameraSnapshot;
	private static int oldFov;
	private static double oldDamageTilt;
	private static boolean oldCameraBobbing;
	private static boolean soundSnapshot;
	private static double oldMasterVolume;
	private static boolean oldSubtitles;
	private static boolean itemBindWasDown;
	private static boolean autoSprintActive;
	private static final Pattern DUNGEON_SCORE = Pattern.compile("(?i)Team\\s+Score\\s*:\\s*(\\d+)");
	private static final Pattern BOSS_DEATH = Pattern.compile("(?i)\\b(Maxor|Storm|Goldor|Necron)\\b.*\\b(defeated|killed|slain|dead)\\b|\\b(defeated|killed|slain|dead)\\b.*\\b(Maxor|Storm|Goldor|Necron)\\b");

	@Override
	public void onInitializeClient() {
		GloamSettings.load();
		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("gloam-client", "overlay"), (graphics, deltaTracker) -> GloamHud.render(graphics));
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> handleGameMessage(message.getString()));
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("gloam-client", "main"));
		openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.gloam-client.open_menu",
				InputConstants.Type.KEYBOARD,
				GLFW_KEY_RIGHT_SHIFT,
				category
		));
		// Right Shift is the intended default; restore it if a stale options.txt bound something else.
		openMenuKey.setKey(InputConstants.Type.KEYBOARD.getOrCreate(GLFW_KEY_RIGHT_SHIFT));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			GloamHud.tick(client);
			LeapMenu.tick(client);
			BloodCamp.tick(client);
			BossTimers.tick(client);
			updateAutoSprint(client);
			updatePerformanceOptimizations(client);
			updateParticleOptions(client);
			updateCameraTweaks(client);
			updateSoundTweaks(client);
			updateItemBind(client);
			while (openMenuKey.consumeClick()) {
				client.gui.setScreen(new GloamConfigScreen(client.gui.screen()));
			}
		});
	}

	private static void updateAutoSprint(net.minecraft.client.Minecraft client) {
		boolean enabled = GloamSettings.isEnabled("qol.auto_sprint", false);
		if (!enabled) {
			if (autoSprintActive) {
				KeyMapping.set(SPRINT_KEY, false);
				autoSprintActive = false;
			}
			return;
		}
		if (client.player == null) return;
		boolean moving = client.player.input.keyPresses.forward();
		KeyMapping.set(SPRINT_KEY, moving);
		autoSprintActive = moving;
	}

	private static void updatePerformanceOptimizations(net.minecraft.client.Minecraft client) {
		var options = client.options;
		boolean enabled = GloamSettings.isEnabled("performance.optimizations", false);
		if (enabled && !optimizationSnapshot) {
			oldRenderDistance = options.renderDistance().get();
			oldFramerateLimit = options.framerateLimit().get();
			oldEntityDistance = options.entityDistanceScaling().get();
			optimizationSnapshot = true;
		}
		if (!enabled && optimizationSnapshot) {
			options.renderDistance().set(oldRenderDistance);
			options.framerateLimit().set(oldFramerateLimit);
			options.entityDistanceScaling().set(oldEntityDistance);
			optimizationSnapshot = false;
			return;
		}
		if (!enabled) return;

		int renderDistance = integerSetting("performance.optimizations.chunk_render_distance", 12, 2, 32);
		int frameCap = integerSetting("performance.optimizations.fps_cap", 120, 30, 360);
		int entityDistance = integerSetting("performance.optimizations.entity_cull_distance", 64, 8, 256);
		int cappedRenderDistance = Math.min(options.renderDistance().get(), renderDistance);
		if (options.renderDistance().get() != cappedRenderDistance) options.renderDistance().set(cappedRenderDistance);
		int cappedFrameRate = Math.min(options.framerateLimit().get(), frameCap);
		if (options.framerateLimit().get() != cappedFrameRate) options.framerateLimit().set(cappedFrameRate);
		double entityScale = Math.max(0.1, Math.min(1.0, entityDistance / (double) Math.max(16, renderDistance * 16)));
		double cappedEntityScale = Math.min(options.entityDistanceScaling().get(), entityScale);
		if (Double.compare(options.entityDistanceScaling().get(), cappedEntityScale) != 0) {
			options.entityDistanceScaling().set(cappedEntityScale);
		}
	}

	private static void updateParticleOptions(net.minecraft.client.Minecraft client) {
		var options = client.options;
		boolean performanceActive = GloamSettings.isEnabled("performance.optimizations", false);
		boolean particlesActive = GloamSettings.isEnabled("rendering.particles", false);
		if ((performanceActive || particlesActive) && !particleSnapshot) {
			oldParticleStatus = options.particles().get();
			particleSnapshot = true;
		}
		if (!performanceActive && !particlesActive && particleSnapshot) {
			options.particles().set(oldParticleStatus);
			particleSnapshot = false;
			return;
		}
		if (!particleSnapshot) return;
		ParticleStatus target = oldParticleStatus;
		if (performanceActive) {
			ParticleStatus cap = particleLevel("performance.optimizations.particle_level", "Decreased");
			target = restrictParticles(target, cap);
		}
		if (particlesActive) {
			if (GloamSettings.isEnabled("rendering.particles.use_minimal_particles", false)) target = ParticleStatus.MINIMAL;
			else {
				ParticleStatus cap = particleLevel("rendering.particles.particle_level", "Decreased");
				target = restrictParticles(target, cap);
			}
		}
		if (options.particles().get() != target) options.particles().set(target);
	}

	private static ParticleStatus particleLevel(String key, String fallback) {
		return switch (GloamSettings.getString(key, fallback)) {
			case "Minimal" -> ParticleStatus.MINIMAL;
			case "All" -> ParticleStatus.ALL;
			default -> ParticleStatus.DECREASED;
		};
	}

	private static ParticleStatus restrictParticles(ParticleStatus current, ParticleStatus cap) {
		return particleRank(current) > particleRank(cap) ? current : cap;
	}

	private static int integerSetting(String key, int fallback, int minimum, int maximum) {
		try { return Math.max(minimum, Math.min(maximum, Integer.parseInt(GloamSettings.getString(key, Integer.toString(fallback))))); }
		catch (NumberFormatException ignored) { return fallback; }
	}

	private static int particleRank(ParticleStatus status) {
		return switch (status) { case ALL -> 0; case DECREASED -> 1; case MINIMAL -> 2; };
	}

	private static void updateCameraTweaks(net.minecraft.client.Minecraft client) {
		var options = client.options;
		boolean enabled = GloamSettings.isEnabled("rendering.camera", false);
		if (enabled && !cameraSnapshot) {
			oldFov = options.fov().get();
			oldDamageTilt = options.damageTiltStrength().get();
			oldCameraBobbing = options.bobView().get();
			cameraSnapshot = true;
		}
		if (!enabled && cameraSnapshot) {
			options.fov().set(oldFov);
			options.damageTiltStrength().set(oldDamageTilt);
			options.bobView().set(oldCameraBobbing);
			cameraSnapshot = false;
			return;
		}
		if (!enabled) return;
		int fov = integerSetting("rendering.camera.fov_override", 90, 30, 110);
		if (options.fov().get() != fov) options.fov().set(fov);
		if (GloamSettings.isEnabled("rendering.camera.camera_shake_reduction", false)
				&& options.damageTiltStrength().get() != 0.0) options.damageTiltStrength().set(0.0);
		if (GloamSettings.isEnabled("rendering.camera.bobbing_off", false) && options.bobView().get()) {
			options.bobView().set(false);
		}
	}

	private static void updateSoundTweaks(net.minecraft.client.Minecraft client) {
		var options = client.options;
		boolean enabled = GloamSettings.isEnabled("rendering.sounds", false);
		var master = options.getSoundSourceOptionInstance(SoundSource.MASTER);
		if (enabled && !soundSnapshot) {
			oldMasterVolume = master.get();
			oldSubtitles = options.showSubtitles().get();
			soundSnapshot = true;
		}
		if (!enabled && soundSnapshot) {
			master.set(oldMasterVolume);
			options.showSubtitles().set(oldSubtitles);
			soundSnapshot = false;
			return;
		}
		if (!enabled) return;
		double volume = integerSetting("rendering.sounds.volume_slider", 100, 0, 100) / 100.0;
		if (Double.compare(master.get(), volume) != 0) master.set(volume);
		boolean subtitles = oldSubtitles || GloamSettings.isEnabled("rendering.sounds.enable_subtitles", false);
		if (options.showSubtitles().get() != subtitles) options.showSubtitles().set(subtitles);
	}

	private static void handleGameMessage(String text) {
		GloamHud.handleGameMessage(text);
		SecretWaypoints.handleMessage(text);
		DoorHighlight.handleMessage(text);
		MelodyMessage.handleMessage(text);
		if (text.toLowerCase(java.util.Locale.ROOT).contains("team score:")) {
			SecretWaypoints.clear();
			DoorHighlight.clear();
			BloodCamp.reset();
			MelodyMessage.clear();
			BossTimers.reset();
		}
		if (GloamSettings.isEnabled("clear.score_alerts", false)) {
			Matcher scoreMatch = DUNGEON_SCORE.matcher(text);
			if (scoreMatch.find()) {
				int score;
				try { score = Integer.parseInt(scoreMatch.group(1)); }
				catch (NumberFormatException ignored) { score = -1; }
				if (score >= 300 && GloamSettings.isEnabled("clear.score_alerts.300_score_alert", true)) {
					GloamHud.showAlert("300 SCORE (S+)", settingColor("clear.score_alerts.text_color"));
				} else if (score >= 270 && GloamSettings.isEnabled("clear.score_alerts.270_score_alert", true)) {
					GloamHud.showAlert("270 SCORE (S)", settingColor("clear.score_alerts.text_color"));
				}
			}
		}
		Matcher bossDeath = BOSS_DEATH.matcher(text);
		if (GloamSettings.isEnabled("bosses.boss_dead", false) && bossDeath.find()) {
			String bossName = bossDeath.group(1) != null ? bossDeath.group(1) : bossDeath.group(3);
			String alert = GloamSettings.isEnabled("bosses.boss_dead.include_boss_name", true)
					? bossName.toUpperCase(java.util.Locale.ROOT) + " DEFEATED" : "BOSS DEFEATED";
			GloamHud.showAlert(alert, settingColor("bosses.boss_dead.text_color"));
		}
	}

	private static int settingColor(String key) {
		return GloamConfigScreen.parseColor(GloamSettings.getString(key, "#51205E"));
	}

	private static void updateItemBind(net.minecraft.client.Minecraft client) {
		String assignedKey = GloamSettings.getString("inventory.item_binds.key_assignment", "Unbound");
		int keyCode;
		try { keyCode = Integer.parseInt(assignedKey); }
		catch (NumberFormatException ignored) { itemBindWasDown = false; return; }
		boolean down = InputConstants.isKeyDown(keyCode);
		boolean pressed = down && !itemBindWasDown;
		itemBindWasDown = down;
		if (!pressed || client.player == null || !GloamSettings.isEnabled("inventory.item_binds", false)) return;
		boolean inventoryOpen = client.gui.screen() instanceof InventoryScreen;
		if (GloamSettings.isEnabled("inventory.item_binds.only_in_inventory", false) && !inventoryOpen) return;
		String query = GloamSettings.getString("inventory.item_binds.item_selection", "").trim().toLowerCase(java.util.Locale.ROOT);
		if (query.isEmpty()) return;
		var inventory = client.player.getInventory();
		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);
			if (stack.isEmpty() || !matchesItem(stack, query)) continue;
			if (slot < 9) {
				inventory.setSelectedSlot(slot);
				if (client.getConnection() != null) client.getConnection().send(new ServerboundSetCarriedItemPacket(slot));
			} else if (inventoryOpen && client.gameMode != null) {
				int menuSlot = slot < 36 ? slot : slot + 36;
				client.gameMode.handleContainerInput(client.player.containerMenu.containerId,
						menuSlot, inventory.getSelectedSlot(), ContainerInput.SWAP, client.player);
			}
			return;
		}
	}

	private static boolean matchesItem(ItemStack stack, String query) {
		String itemId = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().toLowerCase(java.util.Locale.ROOT);
		String itemName = stack.getHoverName().getString().toLowerCase(java.util.Locale.ROOT);
		return itemId.equals(query) || itemName.equals(query) || itemId.endsWith(":" + query);
	}

}
