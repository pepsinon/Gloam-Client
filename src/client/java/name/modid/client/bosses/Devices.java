package name.modid.client.bosses;

import name.modid.client.GloamConfigScreen;
import name.modid.client.GloamSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.Locale;

/** Reports the open device container and how many slots remain active. */
public final class Devices {
	private Devices() {}

	public static void render(GuiGraphicsExtractor graphics) {
		if (!GloamSettings.isEnabled("bosses.devices", false)) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.gui.screen() == null || mc.player.containerMenu == null) return;
		String title = mc.gui.screen().getTitle().getString();
		if (!title.toLowerCase(Locale.ROOT).contains("device")) return;
		int active = 0;
		for (var slot : mc.player.containerMenu.slots) if (!slot.getItem().isEmpty()) active++;
		int color = GloamConfigScreen.parseColor(GloamSettings.getString("bosses.devices.range_color", "#FFFFFF"));
		graphics.pose().pushMatrix();
		graphics.pose().translate(10, 110);
		graphics.text(mc.font, title + " - " + active + " active slots", 0, 0, color);
		graphics.pose().popMatrix();
	}
}
