package name.modid.client.bosses;

import name.modid.client.GloamConfigScreen;
import name.modid.client.GloamSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.boss.wither.WitherBoss;

import java.util.Locale;

/** Starts a real fight timer whenever a wither boss is present. */
public final class BossTimers {
	private static long startedAt;
	private static boolean active;

	private BossTimers() {}

	public static void tick(Minecraft mc) {
		if (!GloamSettings.isEnabled("bosses.timers", false) || mc.player == null || mc.level == null) {
			active = false;
			return;
		}
		boolean boss = !mc.level.getEntitiesOfClass(WitherBoss.class, mc.player.getBoundingBox().inflate(48.0)).isEmpty();
		if (boss && !active) {
			active = true;
			startedAt = System.currentTimeMillis();
		} else if (!boss && active && GloamSettings.isEnabled("bosses.timers.auto_reset", true)) {
			active = false;
		}
	}

	public static void render(GuiGraphicsExtractor graphics) {
		if (!GloamSettings.isEnabled("bosses.timers", false) || !active) return;
		Minecraft mc = Minecraft.getInstance();
		int color = GloamConfigScreen.parseColor(GloamSettings.getString("bosses.timers.timer_color", "#FFFFFF"));
		long seconds = (System.currentTimeMillis() - startedAt) / 1000;
		graphics.pose().pushMatrix();
		graphics.pose().translate(10, 200);
		graphics.text(mc.font, String.format(Locale.ROOT, "Boss fight %02d:%02d", seconds / 60, seconds % 60), 0, 0, color);
		graphics.pose().popMatrix();
	}

	public static void reset() {
		active = false;
	}
}
