package name.modid.client.clear;

import name.modid.client.GloamConfigScreen;
import name.modid.client.GloamSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.PlayerScoreEntry;

import java.util.Locale;

/** Tracks the blood room from the live scoreboard and shows an elapsed timer. */
public final class BloodCamp {
	private static long startedAt;
	private static boolean active;

	private BloodCamp() {}

	public static void tick(Minecraft mc) {
		if (!GloamSettings.isEnabled("clear.blood_camp", false) || mc.level == null) {
			active = false;
			return;
		}
		var objective = mc.level.getScoreboard().getDisplayObjective(DisplaySlot.SIDEBAR);
		if (objective == null) {
			active = false;
			return;
		}
		boolean blood = false;
		for (PlayerScoreEntry entry : mc.level.getScoreboard().listPlayerScores(objective)) {
			var team = mc.level.getScoreboard().getPlayersTeam(entry.owner());
			String line = (team == null ? entry.ownerName() : Component.literal(team.getFormattedName(Component.literal(entry.owner())).getString()))
					.getString().toLowerCase(Locale.ROOT);
			if (line.contains("blood")) {
				blood = true;
				break;
			}
		}
		if (blood && !active) {
			active = true;
			startedAt = System.currentTimeMillis();
		} else if (!blood) {
			active = false;
		}
	}

	public static void render(GuiGraphicsExtractor graphics) {
		if (!GloamSettings.isEnabled("clear.blood_camp", false) || !active) return;
		Minecraft mc = Minecraft.getInstance();
		int color = GloamConfigScreen.parseColor(GloamSettings.getString("clear.blood_camp.event_color", "#FF5555"));
		long seconds = (System.currentTimeMillis() - startedAt) / 1000;
		graphics.pose().pushMatrix();
		graphics.pose().translate(10, 230);
		graphics.text(mc.font, "Blood Room " + String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60), 0, 0, color);
		graphics.pose().popMatrix();
	}

	public static void reset() {
		active = false;
	}
}
