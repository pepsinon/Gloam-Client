package name.modid.client.qol;

import name.modid.client.GloamConfigScreen;
import name.modid.client.GloamSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;

/** Detects a held gyroscopic wand and reports its range state. */
public final class GyroOutline {
	private GyroOutline() {}

	public static void render(GuiGraphicsExtractor graphics) {
		if (!GloamSettings.isEnabled("qol.gyro_outline", false)) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return;
		ItemStack held = mc.player.getMainHandItem();
		String name = held.getHoverName().getString().toLowerCase(Locale.ROOT);
		boolean gyro = name.contains("gyro") || name.contains("wand");
		if (!gyro) return;
		int color = GloamConfigScreen.parseColor(GloamSettings.getString("qol.gyro_outline.range_color", "#55FFFF"));
		graphics.pose().pushMatrix();
		graphics.pose().translate(10, 110);
		graphics.text(mc.font, "Gyro wand ready", 0, 0, color);
		if (GloamSettings.isEnabled("qol.gyro_outline.show_center_point", false)) {
			graphics.text(mc.font, "Center: crosshair", 0, 12, color);
		}
		graphics.pose().popMatrix();
	}
}
