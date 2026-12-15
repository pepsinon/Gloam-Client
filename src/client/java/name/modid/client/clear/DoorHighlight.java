package name.modid.client.clear;

import name.modid.client.GloamHud;
import name.modid.client.GloamSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.Locale;

/** Chat-driven wither/blood key alerts and a live "last key seen" indicator. */
public final class DoorHighlight {
	private static String lastKey;
	private static long lastKeyAt;

	private DoorHighlight() {}

	public static void handleMessage(String text) {
		if (!GloamSettings.isEnabled("clear.door_highlight", false)) return;
		String lower = text.toLowerCase(Locale.ROOT);
		String key = null;
		int color = 0xFFFF5555;
		if (lower.contains("wither key")) {
			key = "Wither key";
			color = lower.contains("pick") ? 0xFF55FF55 : 0xFFFF5555;
		} else if (lower.contains("blood key")) {
			key = "Blood key";
			color = lower.contains("pick") ? 0xFF55FF55 : 0xFFFF5555;
		}
		if (key == null) return;
		lastKey = key;
		lastKeyAt = System.currentTimeMillis();
		if (lower.contains("spawn")) GloamHud.showAlert(key.toUpperCase(Locale.ROOT) + " SPAWNED", color);
	}

	public static void render(GuiGraphicsExtractor graphics) {
		if (!GloamSettings.isEnabled("clear.door_highlight", false)) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null || lastKey == null) return;
		long secondsAgo = (System.currentTimeMillis() - lastKeyAt) / 1000;
		int color = GloamSettings.isEnabled("clear.door_highlight.highlight_locked_doors", true) ? 0xFFFF5555 : 0xFF55FF55;
		graphics.pose().pushMatrix();
		graphics.pose().translate(10, 200);
		graphics.text(mc.font, lastKey + " seen " + secondsAgo + "s ago", 0, 0, color);
		graphics.pose().popMatrix();
	}

	public static void clear() {
		lastKey = null;
	}
}
