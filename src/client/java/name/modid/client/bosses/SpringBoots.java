package name.modid.client.bosses;

import name.modid.client.GloamConfigScreen;
import name.modid.client.GloamSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads the real Spring Boots item and shows its charge from lore. */
public final class SpringBoots {
	private static final Pattern CHARGE = Pattern.compile("(\\d{1,3})\\s*%");
	private SpringBoots() {}

	public static void render(GuiGraphicsExtractor graphics) {
		if (!GloamSettings.isEnabled("bosses.spring_boots", false)) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return;
		ItemStack boots = null;
		for (int slot = 0; slot < mc.player.getInventory().getContainerSize(); slot++) {
			ItemStack stack = mc.player.getInventory().getItem(slot);
			if (stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains("spring boot")) {
				boots = stack;
				break;
			}
		}
		int charge = -1;
		if (boots != null) {
			ItemLore lore = boots.get(DataComponents.LORE);
			if (lore != null) for (Component line : lore.lines()) {
				Matcher matcher = CHARGE.matcher(line.getString());
				if (matcher.find()) charge = Integer.parseInt(matcher.group(1));
			}
		}
		if (charge < 0 && boots == null) return;
		int color = GloamConfigScreen.parseColor(GloamSettings.getString("bosses.spring_boots.charge_color", "#FFFFFF"));
		graphics.pose().pushMatrix();
		graphics.pose().translate(10, 170);
		if (GloamSettings.isEnabled("bosses.spring_boots.show_charge_percent", true)) {
			graphics.text(mc.font, "Spring Boots: " + (charge < 0 ? "?" : charge + "%"), 0, 0, color);
		}
		if (GloamSettings.isEnabled("bosses.spring_boots.show_jump_height", true)) {
			graphics.text(mc.font, "Jump boost active", 0, 12, color);
		}
		graphics.pose().popMatrix();
	}
}
