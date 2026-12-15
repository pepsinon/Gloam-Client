package name.modid.client.dungeons;

import name.modid.client.GloamConfigScreen;
import name.modid.client.GloamSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Monster;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** On-screen markers for nearby dungeon entities, driven by live world data. */
public final class DungeonHighlights {
	private DungeonHighlights() {}

	public static void render(GuiGraphicsExtractor graphics) {
		if (!GloamSettings.isEnabled("dungeons.highlights", false)) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) return;
		int maxDistance = integer("dungeons.highlights.max_distance", 64, 8, 128);
		int color = GloamConfigScreen.parseColor(GloamSettings.getString("dungeons.highlights.box_color", "#FF55FF"));
		List<String> markers = new ArrayList<>();
		for (Entity entity : mc.level.getEntitiesOfClass(Entity.class, mc.player.getBoundingBox().inflate(maxDistance))) {
			if (entity == mc.player || entity.isSpectator()) continue;
			String name = entity.getName().getString().toLowerCase(Locale.ROOT);
			boolean show = false;
			String kind = "Mob";
			if (GloamSettings.isEnabled("dungeons.highlights.mobs", true) && entity instanceof Monster) {
				show = true;
			} else if (GloamSettings.isEnabled("dungeons.highlights.keys", true) && name.contains("key")) {
				show = true; kind = "Key";
			} else if (GloamSettings.isEnabled("dungeons.highlights.mimics", true) && name.contains("mimic")) {
				show = true; kind = "Mimic";
			} else if (GloamSettings.isEnabled("dungeons.highlights.chests", true) && name.contains("chest")) {
				show = true; kind = "Chest";
			}
			if (!show) continue;
			double dx = entity.getX() - mc.player.getX();
			double dz = entity.getZ() - mc.player.getZ();
			int distance = (int) Math.round(Math.sqrt(dx * dx + dz * dz));
			markers.add(kind + " " + distance + "m");
			if (markers.size() >= 8) break;
		}
		int x = integer("dungeons.highlights.position_x", 10, 0, 2000);
		int y = integer("dungeons.highlights.position_y", 170, 0, 2000);
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		for (int i = 0; i < markers.size(); i++) {
			graphics.text(mc.font, markers.get(i), 0, i * (mc.font.lineHeight + 2), color);
		}
		graphics.pose().popMatrix();
	}

	private static int integer(String key, int fallback, int min, int max) {
		try { return Math.max(min, Math.min(max, Integer.parseInt(GloamSettings.getString(key, Integer.toString(fallback))))); }
		catch (NumberFormatException ignored) { return fallback; }
	}
}
