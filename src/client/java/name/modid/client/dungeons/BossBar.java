package name.modid.client.dungeons;

import name.modid.client.GloamConfigScreen;
import name.modid.client.GloamSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.boss.wither.WitherBoss;

/** Reads the actual wither boss entity and draws a custom health bar. */
public final class BossBar {
	private BossBar() {}

	public static void render(GuiGraphicsExtractor graphics) {
		if (!GloamSettings.isEnabled("dungeons.boss_bar", false)) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) return;
		var bosses = mc.level.getEntitiesOfClass(WitherBoss.class, mc.player.getBoundingBox().inflate(48.0));
		if (bosses.isEmpty()) return;
		WitherBoss boss = bosses.get(0);
		float max = Math.max(1.0f, boss.getMaxHealth());
		float health = Math.max(0.0f, boss.getHealth());
		float fraction = Math.min(1.0f, health / max);
		int color = GloamConfigScreen.parseColor(GloamSettings.getString("dungeons.boss_bar.bar_color", "#51205E"));
		int healthColor = GloamConfigScreen.parseColor(GloamSettings.getString("dungeons.boss_bar.health_color", "#00FF00"));
		boolean showName = GloamSettings.isEnabled("dungeons.boss_bar.show_name", true);
		boolean showPercent = GloamSettings.isEnabled("dungeons.boss_bar.show_percentage", true);
		int x = integer("dungeons.boss_bar.position_x", 100, 0, 2000);
		int y = integer("dungeons.boss_bar.position_y", 50, 0, 2000);
		int width = 180;
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		if (showName) graphics.text(mc.font, "Wither Boss", 0, -12, color);
		graphics.fill(0, 0, width, 10, 0x99000000);
		graphics.fill(0, 0, (int) (width * fraction), 10, healthColor);
		if (showPercent) graphics.text(mc.font, (int) (fraction * 100) + "%", width + 6, 0, color);
		graphics.pose().popMatrix();
	}

	private static int integer(String key, int fallback, int min, int max) {
		try { return Math.max(min, Math.min(max, Integer.parseInt(GloamSettings.getString(key, Integer.toString(fallback))))); }
		catch (NumberFormatException ignored) { return fallback; }
	}
}
