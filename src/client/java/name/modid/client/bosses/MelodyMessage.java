package name.modid.client.bosses;

import name.modid.client.GloamConfigScreen;
import name.modid.client.GloamSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.Locale;

/** Keeps the latest real melody/chat cue from the game. */
public final class MelodyMessage {
	private static String lastCue;

	private MelodyMessage() {}

	public static void handleMessage(String text) {
		if (!GloamSettings.isEnabled("bosses.melody_message", false)) return;
		String lower = text.toLowerCase(Locale.ROOT);
		if (lower.contains("melody") || lower.contains("note") || lower.contains("piano") || lower.contains("sound")) {
			lastCue = text;
		}
	}

	public static void render(GuiGraphicsExtractor graphics) {
		if (!GloamSettings.isEnabled("bosses.melody_message", false) || lastCue == null) return;
		Minecraft mc = Minecraft.getInstance();
		int color = GloamConfigScreen.parseColor(GloamSettings.getString("bosses.melody_message.chat_color", "#FFFFFF"));
		String cue = lastCue.length() > 48 ? lastCue.substring(0, 45) + "..." : lastCue;
		graphics.pose().pushMatrix();
		graphics.pose().translate(10, 140);
		graphics.text(mc.font, "Melody: " + cue, 0, 0, color);
		graphics.pose().popMatrix();
	}

	public static void clear() {
		lastCue = null;
	}
}
