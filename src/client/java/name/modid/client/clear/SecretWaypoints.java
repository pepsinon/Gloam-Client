package name.modid.client.clear;

import name.modid.client.GloamConfigScreen;
import name.modid.client.GloamSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Tracks secret coordinates announced in chat and draws distance/direction markers. */
public final class SecretWaypoints {
	private static final Pattern COORDS = Pattern.compile("(?i)(-?\\d{1,3})\\s*[,;]\\s*(-?\\d{1,3})\\s*[,;]\\s*(-?\\d{1,3})");
	private static final List<Waypoint> WAYPOINTS = new ArrayList<>();

	private SecretWaypoints() {}

	private record Waypoint(int x, int y, int z, String type) {}

	public static void handleMessage(String text) {
		if (!GloamSettings.isEnabled("clear.secret_waypoints", false)) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null) return;
		String lower = text.toLowerCase(Locale.ROOT);
		if (!(lower.contains("secret") || lower.contains("explosion") || lower.contains("found a"))) return;
		Matcher matcher = COORDS.matcher(text);
		if (!matcher.find()) return;
		int x = Integer.parseInt(matcher.group(1));
		int y = Integer.parseInt(matcher.group(2));
		int z = Integer.parseInt(matcher.group(3));
		String type = "Secret";
		if (lower.contains("lever")) type = "Lever";
		else if (lower.contains("chest")) type = "Chest";
		else if (lower.contains("item")) type = "Item";
		else if (lower.contains("explosion")) type = "Explosion";
		WAYPOINTS.removeIf(w -> w.x == x && w.y == y && w.z == z);
		WAYPOINTS.add(new Waypoint(x, y, z, type));
	}

	public static void render(GuiGraphicsExtractor graphics) {
		if (!GloamSettings.isEnabled("clear.secret_waypoints", false)) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null || WAYPOINTS.isEmpty()) return;
		int maxDistance = integer("clear.secret_waypoints.max_distance", 64, 8, 128);
		int color = GloamConfigScreen.parseColor(GloamSettings.getString("clear.secret_waypoints.waypoint_color", "#FF00FF"));
		boolean hideVisited = GloamSettings.isEnabled("clear.secret_waypoints.hide_after_visiting", false);
		int x = integer("clear.secret_waypoints.position_x", 10, 0, 2000);
		int y = integer("clear.secret_waypoints.position_y", 80, 0, 2000);
		int row = 0;
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		for (Iterator<Waypoint> it = WAYPOINTS.iterator(); it.hasNext(); ) {
			Waypoint waypoint = it.next();
			double dx = waypoint.x - mc.player.getX();
			double dz = waypoint.z - mc.player.getZ();
			double distance = Math.sqrt(dx * dx + dz * dz);
			if (hideVisited && distance < 3.0) {
				it.remove();
				continue;
			}
			if (distance > maxDistance) continue;
			String direction = Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? "E" : "W") : (dz > 0 ? "S" : "N");
			String label = waypoint.type + " " + (int) Math.round(distance) + "m " + direction;
			graphics.text(mc.font, label, 0, row * (mc.font.lineHeight + 2), color);
			row++;
		}
		graphics.pose().popMatrix();
	}

	public static void clear() {
		WAYPOINTS.clear();
	}

	private static int integer(String key, int fallback, int min, int max) {
		try { return Math.max(min, Math.min(max, Integer.parseInt(GloamSettings.getString(key, Integer.toString(fallback))))); }
		catch (NumberFormatException ignored) { return fallback; }
	}
}
