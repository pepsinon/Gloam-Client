package name.modid.client.dungeons;

import name.modid.client.GloamConfigScreen;
import name.modid.client.GloamSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;

/** Detects when the player is standing on terracotta and runs a real countdown. */
public final class TerracottaTimer {
	private static boolean active;
	private static long endTime;

	private TerracottaTimer() {}

	public static void tick(Minecraft mc) {
		if (!GloamSettings.isEnabled("dungeons.terracotta_timer", false) || mc.player == null || mc.level == null) {
			active = false;
			return;
		}
		BlockState below = mc.level.getBlockState(mc.player.blockPosition().below());
		String block = BuiltInRegistries.BLOCK.getKey(below.getBlock()).getPath();
		boolean onTerracotta = block.contains("terracotta");
		if (onTerracotta && !active) {
			active = true;
			endTime = System.currentTimeMillis() + 8000L;
		} else if (!onTerracotta && active) {
			active = false;
		}
	}

	public static void render(GuiGraphicsExtractor graphics) {
		if (!GloamSettings.isEnabled("dungeons.terracotta_timer", false)) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) return;
		long remaining = active ? endTime - System.currentTimeMillis() : 0;
		int color = GloamConfigScreen.parseColor(GloamSettings.getString("dungeons.terracotta_timer.timer_color", "#FFFFFF"));
		int warning = integer("dungeons.terracotta_timer.warning_threshold", 3, 0, 10);
		String label = active && remaining > 0
				? "Terracotta: " + (remaining / 1000 + 1) + "s"
				: "Terracotta Ready";
		if (active && remaining > 0 && remaining / 1000 <= warning) color = 0xFFFF5555;
		int x = integer("dungeons.terracotta_timer.position_x", 10, 0, 2000);
		int y = integer("dungeons.terracotta_timer.position_y", 110, 0, 2000);
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.text(mc.font, label, 0, 0, color);
		graphics.pose().popMatrix();
	}

	private static int integer(String key, int fallback, int min, int max) {
		try { return Math.max(min, Math.min(max, Integer.parseInt(GloamSettings.getString(key, Integer.toString(fallback))))); }
		catch (NumberFormatException ignored) { return fallback; }
	}
}
