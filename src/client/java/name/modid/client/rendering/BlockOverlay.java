package name.modid.client.rendering;

import name.modid.client.GloamConfigScreen;
import name.modid.client.GloamSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.Locale;

/** Scans nearby blocks and reports the first matching ore/chest/spawner. */
public final class BlockOverlay {
	private BlockOverlay() {}

	public static void render(GuiGraphicsExtractor graphics) {
		if (!GloamSettings.isEnabled("rendering.block_overlay", false)) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) return;
		String match = null;
		BlockPos base = mc.player.blockPosition();
		for (int dx = -4; dx <= 4 && match == null; dx++) {
			for (int dy = -2; dy <= 2 && match == null; dy++) {
				for (int dz = -4; dz <= 4 && match == null; dz++) {
					String block = BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(base.offset(dx, dy, dz)).getBlock()).getPath();
					String lower = block.toLowerCase(Locale.ROOT);
					if (GloamSettings.isEnabled("rendering.block_overlay.ores", false) && lower.contains("ore")) match = "Ore";
					else if (GloamSettings.isEnabled("rendering.block_overlay.chests", false) && lower.contains("chest")) match = "Chest";
					else if (GloamSettings.isEnabled("rendering.block_overlay.spawners", false) && lower.contains("spawner")) match = "Spawner";
				}
			}
		}
		if (match == null) return;
		int color = GloamConfigScreen.parseColor(GloamSettings.getString("rendering.block_overlay.overlay_color", "#FFFFFF"));
		graphics.pose().pushMatrix();
		graphics.pose().translate(10, 80);
		graphics.text(mc.font, match + " nearby", 0, 0, color);
		graphics.pose().popMatrix();
	}
}
