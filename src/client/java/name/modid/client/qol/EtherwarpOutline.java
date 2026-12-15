package name.modid.client.qol;

import name.modid.client.GloamConfigScreen;
import name.modid.client.GloamSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;

/** Shows when an Etherwarp item is actually held and ready. */
public final class EtherwarpOutline {
	private EtherwarpOutline() {}

	public static void render(GuiGraphicsExtractor graphics) {
		if (!GloamSettings.isEnabled("qol.etherwarp_outline", false)) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return;
		ItemStack held = mc.player.getMainHandItem();
		String name = held.getHoverName().getString().toLowerCase(Locale.ROOT);
		boolean etherwarp = name.contains("etherwarp") || name.contains("warp");
		if (GloamSettings.isEnabled("qol.etherwarp_outline.only_when_holding", true) && !etherwarp) return;
		int color = GloamConfigScreen.parseColor(GloamSettings.getString("qol.etherwarp_outline.outline_color", "#FFFFFF"));
		graphics.pose().pushMatrix();
		graphics.pose().translate(10, 80);
		graphics.text(mc.font, etherwarp ? "Etherwarp ready" : "Etherwarp item not held", 0, 0, color);
		graphics.pose().popMatrix();
	}
}
