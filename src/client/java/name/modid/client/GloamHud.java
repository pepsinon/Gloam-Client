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
import name.modid.client.dungeons.DungeonHighlights;
import name.modid.client.dungeons.LividSolver;
import name.modid.client.dungeons.TerracottaTimer;
import name.modid.client.qol.EtherwarpOutline;
import name.modid.client.qol.GyroOutline;
import name.modid.client.rendering.BlockOverlay;
import name.modid.client.rendering.ItemAnimations;
import name.modid.client.rendering.PackDisabler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.PlayerScoreEntry;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.network.chat.Component;

/** Shared saved layout and rendering for the first HUD element. */
public final class GloamHud {
	private static final long POSITION_SAVE_INTERVAL_NANOS = 250_000_000L;
	private static final String X_KEY = "hud.fps.x";
	private static final String Y_KEY = "hud.fps.y";
	private static final String SCALE_KEY = "hud.fps.scale";
	private static long lastPositionSave;
	private static String alertText;
	private static int alertColor;
	private static long alertUntilNanos;
	private static long dungeonRunStarted;
	private static long lastDungeonSeen;
	private static long previousRunMillis;
	private static long tpsWindowStart;
	private static int tpsTicks;
	private static double tps = 20.0;
	private static final List<String> splitLabels = new ArrayList<>();
	private static final Set<String> collectedBlessings = new LinkedHashSet<>();

	private GloamHud() {}

	static void tick(Minecraft minecraft) {
		if (minecraft.level == null) return;
		long nanos = System.nanoTime();
		tpsTicks++;
		if (tpsWindowStart == 0) tpsWindowStart = nanos;
		else if (nanos - tpsWindowStart >= 1_000_000_000L) {
			tps = tpsTicks * 1_000_000_000.0 / (nanos - tpsWindowStart);
			tpsTicks = 0;
			tpsWindowStart = nanos;
		}
		TerracottaTimer.tick(minecraft);
		long now = System.currentTimeMillis();
		boolean inDungeon = false;
		var scoreboard = minecraft.level.getScoreboard();
		var objective = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
		if (objective != null) {
			String title = objective.getDisplayName().getString().toLowerCase(java.util.Locale.ROOT);
			inDungeon = title.contains("catacombs") || title.contains("dungeon");
			for (PlayerScoreEntry entry : scoreboard.listPlayerScores(objective)) {
				String line = sidebarLine(scoreboard, entry).toLowerCase(java.util.Locale.ROOT);
				if (line.contains("catacombs") || line.matches(".*\\bfloor\\s+(?:[ivxlcdm]+|[0-9]+)\\b.*")) {
					inDungeon = true;
					break;
				}
			}
		}
		if (inDungeon) {
			if (dungeonRunStarted == 0) dungeonRunStarted = now;
			lastDungeonSeen = now;
		} else if (dungeonRunStarted != 0 && now - lastDungeonSeen > 5000) {
			previousRunMillis = now - dungeonRunStarted;
			dungeonRunStarted = 0;
		}
	}

	static int x() {
		return integer("performance.stats_hud.position_x", integer(X_KEY, 6));
	}

	static int y() {
		return integer("performance.stats_hud.position_y", integer(Y_KEY, 6));
	}

	static float scale() {
		try {
			return Math.max(0.1f, Math.min(20.0f, Float.parseFloat(GloamSettings.getString(SCALE_KEY, "1.0"))));
		} catch (NumberFormatException ignored) {
			return 1.0f;
		}
	}

	static void setPosition(int x, int y) {
		GloamSettings.setStringUnsaved(X_KEY, Integer.toString(x));
		GloamSettings.setStringUnsaved(Y_KEY, Integer.toString(y));
		GloamSettings.setStringUnsaved("performance.stats_hud.position_x", Integer.toString(x));
		GloamSettings.setStringUnsaved("performance.stats_hud.position_y", Integer.toString(y));
		long now = System.nanoTime();
		if (now - lastPositionSave >= POSITION_SAVE_INTERVAL_NANOS) {
			lastPositionSave = now;
			GloamSettings.save();
		}
	}

	static void savePosition() {
		GloamSettings.save();
	}

	static void setScale(float scale) {
		GloamSettings.setString(SCALE_KEY, Float.toString(scale));
	}

	static void render(GuiGraphicsExtractor graphics) {
		Minecraft minecraft = Minecraft.getInstance();
		List<String> labels = new ArrayList<>();
		List<Integer> colors = new ArrayList<>();
		boolean newHud = GloamSettings.isEnabled("performance.stats_hud", false);
		boolean showFps = newHud
				? GloamSettings.isEnabled("performance.stats_hud.show_fps", true)
				: GloamSettings.isEnabled("performance.show_fps", false);
		boolean showPing = newHud
				? GloamSettings.isEnabled("performance.stats_hud.show_ping", true)
				: GloamSettings.isEnabled("performance.show_ping", false);
		int textColor = newHud
				? color("performance.stats_hud.text_color")
				: color("performance.show_fps.text_color");
		if (showFps) {
			labels.add("FPS: " + minecraft.getFps());
			colors.add(textColor);
		}
		if (showPing) {
			labels.add("Ping: " + ping(minecraft) + " ms");
			colors.add(newHud ? textColor : color("performance.show_ping.text_color"));
		}
		if (showTps()) {
			labels.add("TPS: " + String.format(java.util.Locale.ROOT, "%.1f", tps));
			colors.add(textColor);
		}
		if (newHud && GloamSettings.getString("performance.stats_hud.layout", "Separate lines").equals("Combined line")
				&& labels.size() > 1) {
			String combined = String.join("  ", labels);
			labels.clear();
			labels.add(combined);
			colors.clear();
			colors.add(textColor);
		}
		if (!labels.isEmpty()) {
			graphics.pose().pushMatrix();
			graphics.pose().translate(x(), y());
			graphics.pose().scale(scale(), scale());
			int opacity = newHud ? integer("performance.stats_hud.background_opacity", 0) : 0;
			int background = (Math.max(0, Math.min(100, opacity)) * 255 / 100) << 24 | 0x00100D13;
			if (opacity > 0) {
				GloamRoundedRect.draw(graphics, -3, -2, contentWidth(minecraft.font) + 4,
						contentHeight(minecraft.font) + 2, background, 4.0f, 4.0f);
			}
			for (int i = 0; i < labels.size(); i++) {
				graphics.text(minecraft.font, labels.get(i), 0, i * (minecraft.font.lineHeight + 2), colors.get(i));
			}
			graphics.pose().popMatrix();
		}
		if (alertText != null) {
			if (System.nanoTime() >= alertUntilNanos) {
				alertText = null;
			} else {
				int screenWidth = minecraft.getWindow().getGuiScaledWidth();
				int screenHeight = minecraft.getWindow().getGuiScaledHeight();
				graphics.centeredText(minecraft.font, Component.literal(alertText), screenWidth / 2,
						screenHeight / 3, alertColor);
			}
		}
		if ((GloamSettings.isEnabled("dungeons.dungeon_map", false)
				|| GloamSettings.isEnabled("clear.dungeon_map", false)) && minecraft.level != null && minecraft.player != null) {
			drawDungeonMap(graphics, minecraft);
		}
		if (minecraft.level != null && minecraft.player != null) drawScoreboardInfo(graphics, minecraft);
		if (GloamSettings.isEnabled("dungeons.splits", false)) drawSplits(graphics, minecraft);
		if (GloamSettings.isEnabled("dungeons.highlights", false)) DungeonHighlights.render(graphics);
		if (GloamSettings.isEnabled("clear.blessing_display", false)) drawBlessings(graphics, minecraft);
		if (GloamSettings.isEnabled("dungeons.boss_bar", false)) BossBar.render(graphics);
		if (GloamSettings.isEnabled("dungeons.livid_solver", false)) LividSolver.render(graphics);
		if (GloamSettings.isEnabled("dungeons.terracotta_timer", false)) TerracottaTimer.render(graphics);
		if (GloamSettings.isEnabled("clear.secret_waypoints", false)) SecretWaypoints.render(graphics);
		if (GloamSettings.isEnabled("clear.door_highlight", false)) DoorHighlight.render(graphics);
		if (GloamSettings.isEnabled("clear.blood_camp", false)) BloodCamp.render(graphics);
		if (GloamSettings.isEnabled("bosses.terminals", false)) Terminals.render(graphics);
		if (GloamSettings.isEnabled("bosses.devices", false)) Devices.render(graphics);
		if (GloamSettings.isEnabled("bosses.melody_message", false)) MelodyMessage.render(graphics);
		if (GloamSettings.isEnabled("bosses.spring_boots", false)) SpringBoots.render(graphics);
		if (GloamSettings.isEnabled("bosses.timers", false)) BossTimers.render(graphics);
		if (GloamSettings.isEnabled("qol.etherwarp_outline", false)) EtherwarpOutline.render(graphics);
		if (GloamSettings.isEnabled("qol.gyro_outline", false)) GyroOutline.render(graphics);
		if (GloamSettings.isEnabled("rendering.block_overlay", false)) BlockOverlay.render(graphics);
		if (GloamSettings.isEnabled("rendering.item_animations", false)) ItemAnimations.render(graphics);
		if (GloamSettings.isEnabled("rendering.pack_disabler", false)) PackDisabler.render(graphics);
	}

	static void handleGameMessage(String text) {
		String lower = text.toLowerCase(java.util.Locale.ROOT);
		if (lower.contains("team score:")) {
			collectedBlessings.clear();
			splitLabels.clear();
			return;
		}
		java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(?i)blessing of ([a-z][a-z -]{1,24})").matcher(text);
		if (matcher.find()) collectedBlessings.add(matcher.group(1).replaceAll("[.!].*$", "").trim());
		if (!GloamSettings.isEnabled("dungeons.splits", false) || dungeonRunStarted == 0) return;
		String split = null;
		if (lower.contains("room completed")) split = "Room";
		else if (lower.contains("blood room")) split = "Blood";
		else if (lower.contains("entering boss") || lower.contains("boss room")) split = "Boss";
		else if (lower.contains("puzzle") && (lower.contains("completed") || lower.contains("solved"))) split = "Puzzle";
		if (split != null) splitLabels.add(split + " " + formatRunTime(System.currentTimeMillis() - dungeonRunStarted));
	}

	private static void drawBlessings(GuiGraphicsExtractor graphics, Minecraft minecraft) {
		if (collectedBlessings.isEmpty()) return;
		String names = String.join(", ", collectedBlessings);
		if (GloamSettings.getString("clear.blessing_display.display_mode", "Compact").equals("Compact")) {
			graphics.text(minecraft.font, "Blessings: " + names, 8, minecraft.getWindow().getGuiScaledHeight() - 26,
					color("clear.blessing_display.text_color"));
		} else {
			graphics.text(minecraft.font, "Blessings", 8, minecraft.getWindow().getGuiScaledHeight() - 48,
					color("clear.blessing_display.text_color"));
			int row = 1;
			for (String blessing : collectedBlessings) {
				graphics.text(minecraft.font, blessing, 8, minecraft.getWindow().getGuiScaledHeight() - 48 + row * (minecraft.font.lineHeight + 1),
						color("clear.blessing_display.text_color"));
				row++;
			}
		}
	}

	private static void drawScoreboardInfo(GuiGraphicsExtractor graphics, Minecraft minecraft) {
		var scoreboard = minecraft.level.getScoreboard();
		var objective = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
		if (objective == null) return;
		List<String> lines = new ArrayList<>();
		for (PlayerScoreEntry entry : scoreboard.listPlayerScores(objective)) {
			if (entry.isHidden()) continue;
			String line = sidebarLine(scoreboard, entry);
			line = line.replaceAll("§.", "").trim();
			if (!line.isEmpty()) lines.add(line);
		}
		int y = minecraft.getWindow().getGuiScaledHeight() - 34;
		if (GloamSettings.isEnabled("clear.secret_display", false)) {
			for (String line : lines) {
				if (line.toLowerCase(java.util.Locale.ROOT).contains("secret")) {
					graphics.text(minecraft.font, line, 8, y, color("clear.secret_display.text_color"));
					y -= minecraft.font.lineHeight + 2;
					break;
				}
			}
		}
		if (GloamSettings.isEnabled("clear.map_info", false)
				&& GloamSettings.isEnabled("clear.map_info.show_floor_number", true)) {
			for (String line : lines) {
				if (line.toLowerCase(java.util.Locale.ROOT).contains("floor")) {
					graphics.text(minecraft.font, line, 8, y, color("clear.map_info.text_color"));
					break;
				}
			}
		}
	}

	private static String sidebarLine(net.minecraft.world.scores.Scoreboard scoreboard, PlayerScoreEntry entry) {
		var team = scoreboard.getPlayersTeam(entry.owner());
		String line = team == null ? entry.ownerName().getString()
				: team.getFormattedName(Component.literal(entry.owner())).getString();
		StringBuilder clean = new StringBuilder(line.length());
		for (int i = 0; i < line.length(); i++) {
			if (line.charAt(i) == 0x00A7 && i + 1 < line.length()) i++;
			else clean.append(line.charAt(i));
		}
		return clean.toString().trim();
	}

	private static void drawSplits(GuiGraphicsExtractor graphics, Minecraft minecraft) {
		long elapsed = dungeonRunStarted != 0 ? System.currentTimeMillis() - dungeonRunStarted : previousRunMillis;
		if (elapsed <= 0) return;
		int screenHeight = minecraft.getWindow().getGuiScaledHeight();
		int row = 0;
		for (String split : splitLabels) {
			graphics.text(minecraft.font, split, 8, screenHeight - 14 - row * (minecraft.font.lineHeight + 2), 0xFFB8B1BC);
			row++;
		}
		graphics.text(minecraft.font, "Run " + formatRunTime(elapsed), 8, screenHeight - 14 - row * (minecraft.font.lineHeight + 2), 0xFFF4EFF5);
	}

	private static String formatRunTime(long millis) {
		long seconds = millis / 1000;
		return String.format(java.util.Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60);
	}

	private static boolean showTps() {
		return GloamSettings.isEnabled("performance.stats_hud", false)
				&& GloamSettings.isEnabled("performance.stats_hud.show_tps", false);
	}

	private static void drawDungeonMap(GuiGraphicsExtractor graphics, Minecraft minecraft) {
		boolean dungeonsStyle = GloamSettings.isEnabled("dungeons.dungeon_map", false);
		String settingsPrefix = dungeonsStyle ? "dungeons.dungeon_map" : "clear.dungeon_map";
		MapItemSavedData mapData = null;
		for (int slot = 0; slot < minecraft.player.getInventory().getContainerSize(); slot++) {
			ItemStack stack = minecraft.player.getInventory().getItem(slot);
			if (stack.getItem() instanceof MapItem) {
				mapData = MapItem.getSavedData(stack, minecraft.level);
				if (mapData != null) break;
			}
		}
		if (mapData == null || mapData.colors.length < 128 * 128) return;
		float scale = decimal(settingsPrefix + ".scale", 1.0f, 0.5f, 2.0f);
		int cellSize = Math.max(1, Math.round(2.0f * scale));
		int mapSize = 32 * cellSize;
		int screenWidth = minecraft.getWindow().getGuiScaledWidth();
		int x = screenWidth - mapSize - 12;
		int y = 12;
		int opacity = integer(settingsPrefix + (dungeonsStyle ? ".opacity" : ".map_opacity"), 100);
		int mapBackground = Math.max(0, Math.min(100, opacity)) * 255 / 100 << 24 | 0x000B0A0D;
		GloamRoundedRect.draw(graphics, x - 3, y - 3, mapSize + 6, mapSize + 6, mapBackground, 5.0f, 5.0f);
		graphics.enableScissor(x, y, x + mapSize, y + mapSize);
		for (int row = 0; row < 32; row++) {
			int sourceY = row * 4 + 2;
			int runStart = 0;
			int runColor = mapPixel(mapData, runStart * 4 + 2, sourceY, opacity);
			for (int column = 1; column <= 32; column++) {
				int color = column == 32 ? Integer.MIN_VALUE : mapPixel(mapData, column * 4 + 2, sourceY, opacity);
				if (color != runColor) {
					if ((runColor >>> 24) != 0) graphics.fill(x + runStart * cellSize, y + row * cellSize,
							x + column * cellSize, y + (row + 1) * cellSize, runColor);
					runStart = column;
					runColor = color;
				}
			}
		}
		graphics.disableScissor();
		graphics.enableScissor(x, y, x + mapSize, y + mapSize);
		for (var decoration : mapData.getDecorations()) {
			int markerX = x + Math.round((decoration.x() / 2.0f + 64) * mapSize / 128.0f);
			int markerY = y + Math.round((decoration.y() / 2.0f + 64) * mapSize / 128.0f);
			graphics.fill(markerX - 1, markerY - 1, markerX + 2, markerY + 2, 0xFFE6DCEB);
		}
		double mapScale = Math.pow(2.0, mapData.scale);
		int playerX = (int) Math.round((minecraft.player.getX() - mapData.centerX) / mapScale + 64);
		int playerY = (int) Math.round((minecraft.player.getZ() - mapData.centerZ) / mapScale + 64);
		int dotX = x + playerX * mapSize / 128;
		int dotY = y + playerY * mapSize / 128;
		int dotColor = color(dungeonsStyle ? "dungeons.dungeon_map.player_dot_color" : "clear.dungeon_map.player_marker_color");
		graphics.fill(dotX - 2, dotY - 2, dotX + 3, dotY + 3, dotColor);
		graphics.disableScissor();
	}

	private static int mapPixel(MapItemSavedData data, int px, int py, int opacity) {
		int packed = Byte.toUnsignedInt(data.colors[py * 128 + px]);
		int color = MapColor.getColorFromPackedId(packed);
		int alpha = color >>> 24;
		alpha = alpha * Math.max(0, Math.min(100, opacity)) / 100;
		return alpha << 24 | color & 0x00FFFFFF;
	}

	public static void showAlert(String text, int color) {
		alertText = text;
		alertColor = color;
		alertUntilNanos = System.nanoTime() + 1_000_000_000L;
	}

	static int contentWidth(net.minecraft.client.gui.Font font) {
		Minecraft minecraft = Minecraft.getInstance();
		int width = 0;
		boolean newHud = GloamSettings.isEnabled("performance.stats_hud", false);
		boolean showFps = newHud ? GloamSettings.isEnabled("performance.stats_hud.show_fps", true)
				: GloamSettings.isEnabled("performance.show_fps", false);
		boolean showPing = newHud ? GloamSettings.isEnabled("performance.stats_hud.show_ping", true)
				: GloamSettings.isEnabled("performance.show_ping", false);
		if (showFps) {
			width = Math.max(width, font.width("FPS: " + minecraft.getFps()));
		}
		if (showPing) {
			width = Math.max(width, font.width("Ping: " + ping(minecraft) + " ms"));
		}
		if (showTps()) {
			width = Math.max(width, font.width("TPS: " + String.format(java.util.Locale.ROOT, "%.1f", tps)));
		}
		if (newHud && GloamSettings.getString("performance.stats_hud.layout", "Separate lines").equals("Combined line")
				&& showFps && showPing) width = font.width("FPS: " + minecraft.getFps() + "  Ping: " + ping(minecraft) + " ms"
					+ (showTps() ? "  TPS: " + String.format(java.util.Locale.ROOT, "%.1f", tps) : ""));
		return width + 2;
	}

	static int contentHeight(net.minecraft.client.gui.Font font) {
		boolean newHud = GloamSettings.isEnabled("performance.stats_hud", false);
		int lines = ((newHud ? GloamSettings.isEnabled("performance.stats_hud.show_fps", true)
				: GloamSettings.isEnabled("performance.show_fps", false)) ? 1 : 0)
				+ ((newHud ? GloamSettings.isEnabled("performance.stats_hud.show_ping", true)
				: GloamSettings.isEnabled("performance.show_ping", false)) ? 1 : 0)
				+ (showTps() ? 1 : 0);
		if (newHud && GloamSettings.getString("performance.stats_hud.layout", "Separate lines").equals("Combined line") && lines > 0) lines = 1;
		return Math.max(1, lines) * (font.lineHeight + 2);
	}

	private static int color(String key) {
		return GloamConfigScreen.parseColor(GloamSettings.getString(key, "#51205E"));
	}

	private static float decimal(String key, float fallback, float minimum, float maximum) {
		try { return Math.max(minimum, Math.min(maximum, Float.parseFloat(GloamSettings.getString(key, Float.toString(fallback))))); }
		catch (NumberFormatException ignored) { return fallback; }
	}

	private static String ping(Minecraft minecraft) {
		if (minecraft.player == null || minecraft.getConnection() == null) return "--";
		var playerInfo = minecraft.getConnection().getPlayerInfo(minecraft.player.getUUID());
		return playerInfo == null ? "--" : Integer.toString(playerInfo.getLatency());
	}

	private static int integer(String key, int fallback) {
		try {
			return Integer.parseInt(GloamSettings.getString(key, Integer.toString(fallback)));
		} catch (NumberFormatException ignored) {
			return fallback;
		}
	}
}
