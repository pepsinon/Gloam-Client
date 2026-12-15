package name.modid.client.bosses;

import name.modid.client.GloamConfigScreen;
import name.modid.client.GloamSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads the live terminal GUI, works out the next numbered click, and can click it. */
public final class Terminals {
	private static final Pattern NUMBER = Pattern.compile("(?<![0-9])([1-9])(?![0-9])");
	private static long lastAutoClick;

	private Terminals() {}

	public static void render(GuiGraphicsExtractor graphics) {
		if (!GloamSettings.isEnabled("bosses.terminals", false)) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.gui.screen() == null || mc.player.containerMenu == null) return;
		String title = mc.gui.screen().getTitle().getString().toLowerCase(Locale.ROOT);
		if (!title.contains("terminal") && !title.contains("device")) return;
		List<int[]> numbered = new ArrayList<>();
		for (int slot = 0; slot < Math.min(9, mc.player.containerMenu.slots.size()); slot++) {
			ItemStack stack = mc.player.containerMenu.slots.get(slot).getItem();
			if (stack.isEmpty()) continue;
			String text = stack.getHoverName().getString();
			ItemLore lore = stack.get(DataComponents.LORE);
			if (lore != null) for (Component line : lore.lines()) text += " " + line.getString();
			Matcher matcher = NUMBER.matcher(text);
			if (matcher.find()) numbered.add(new int[]{Integer.parseInt(matcher.group(1)), slot});
		}
		if (numbered.isEmpty()) return;
		numbered.sort((a, b) -> Integer.compare(a[0], b[0]));
		int[] next = numbered.get(0);
		int color = GloamConfigScreen.parseColor(GloamSettings.getString("bosses.terminals.next_terminal_color", "#00FF00"));
		graphics.pose().pushMatrix();
		graphics.pose().translate(10, 80);
		graphics.text(mc.font, "Next: " + next[0] + "  (slot " + next[1] + ")", 0, 0, color);
		graphics.pose().popMatrix();
		if (GloamSettings.isEnabled("bosses.terminals.auto_solve", false)
				&& System.currentTimeMillis() - lastAutoClick > 400) {
			lastAutoClick = System.currentTimeMillis();
			mc.gameMode.handleContainerInput(mc.player.containerMenu.containerId, next[1], 0,
					ContainerInput.PICKUP, mc.player);
		}
	}
}
