package name.modid.client.dungeons;

import name.modid.client.GloamConfigScreen;
import name.modid.client.GloamSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Finds Livid entities in the world and marks the closest one as the target. */
public final class LividSolver {
	private LividSolver() {}

	public static void render(GuiGraphicsExtractor graphics) {
		if (!GloamSettings.isEnabled("dungeons.livid_solver", false)) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) return;
		int color = GloamConfigScreen.parseColor(GloamSettings.getString("dungeons.livid_solver.safe_zone_color", "#55FF55"));
		List<LivingEntity> livids = new ArrayList<>();
		for (Entity entity : mc.level.getEntitiesOfClass(Entity.class, mc.player.getBoundingBox().inflate(32.0))) {
			if (!(entity instanceof LivingEntity living)) continue;
			if (!entity.getName().getString().toLowerCase(Locale.ROOT).contains("livid")) continue;
			livids.add(living);
		}
		if (livids.isEmpty()) return;
		livids.sort((a, b) -> Double.compare(a.distanceToSqr(mc.player), b.distanceToSqr(mc.player)));
		int x = integer("dungeons.livid_solver.position_x", 10, 0, 2000);
		int y = integer("dungeons.livid_solver.position_y", 140, 0, 2000);
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.text(mc.font, "Livids: " + livids.size(), 0, 0, color);
		for (int i = 0; i < Math.min(4, livids.size()); i++) {
			LivingEntity livid = livids.get(i);
			int distance = (int) Math.round(mc.player.distanceTo(livid));
			String label = (i == 0 ? "> " : "  ") + "Livid " + distance + "m"
					+ (GloamSettings.isEnabled("dungeons.livid_solver.phase_indicator", true)
						? "  HP " + Math.round(livid.getHealth()) : "");
			graphics.text(mc.font, label, 0, (i + 1) * (mc.font.lineHeight + 2), i == 0 ? color : 0xFFB8B1BC);
		}
		graphics.pose().popMatrix();
	}

	private static int integer(String key, int fallback, int min, int max) {
		try { return Math.max(min, Math.min(max, Integer.parseInt(GloamSettings.getString(key, Integer.toString(fallback))))); }
		catch (NumberFormatException ignored) { return fallback; }
	}
}
