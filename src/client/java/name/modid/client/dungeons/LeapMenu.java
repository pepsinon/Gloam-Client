package name.modid.client.dungeons;

import name.modid.client.GloamConfigScreen;
import name.modid.client.GloamSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Replaces Hypixel's leap GUI with a compact menu; 1-4 clicks the matching leap slot. */
public final class LeapMenu {
	private LeapMenu() {}

	public static void tick(Minecraft mc) {
		if (!GloamSettings.isEnabled("dungeons.leap_menu", false)) return;
		if (mc.gui.screen() instanceof LeapScreen) return;
		Screen screen = mc.gui.screen();
		if (screen == null) return;
		if (!screen.getTitle().getString().toLowerCase(Locale.ROOT).contains("leap")) return;
		if (mc.player == null || mc.player.containerMenu == null) return;
		mc.gui.setScreen(new LeapScreen(mc.player.containerMenu.containerId));
	}

	private static final class LeapScreen extends Screen {
		private static final int PURPLE = 0xFF51205E;
		private static final int TEXT = 0xFFF4EFF5;
		private static final int GLFW_KEY_ESCAPE = 256;
		private static final int GLFW_KEY_1 = 49;
		private static final int GLFW_KEY_4 = 52;
		private final int containerId;
		private final List<String> names = new ArrayList<>();

		private LeapScreen(int containerId) {
			super(Component.literal("Leap Menu"));
			this.containerId = containerId;
			Minecraft mc = Minecraft.getInstance();
			if (mc.level != null) {
				for (Player player : mc.level.players()) names.add(player.getScoreboardName());
			}
			if (names.isEmpty()) names.add("No teammates found");
		}

		@Override
		public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
			Minecraft mc = Minecraft.getInstance();
			int centerX = mc.getWindow().getGuiScaledWidth() / 2;
			int centerY = mc.getWindow().getGuiScaledHeight() / 2;
			graphics.fill(centerX - 140, centerY - 100, centerX + 140, centerY + 100, 0xEE15131A);
			graphics.centeredText(mc.font, Component.literal("Leap Menu"), centerX, centerY - 80, PURPLE);
			int shown = Math.min(4, names.size());
			for (int i = 0; i < shown; i++) {
				graphics.text(mc.font, (i + 1) + ". " + names.get(i), centerX - 120,
						centerY - 50 + i * 24, i == 0 ? PURPLE : TEXT);
			}
			graphics.centeredText(mc.font, Component.literal("Press 1-4 to leap  /  Esc to close"),
					centerX, centerY + 70, TEXT);
		}

		@Override
		public boolean keyPressed(KeyEvent event) {
			int key = event.key();
			if (key == GLFW_KEY_ESCAPE) {
				Minecraft.getInstance().gui.setScreen(null);
				return true;
			}
			if (key >= GLFW_KEY_1 && key <= GLFW_KEY_4) {
				select(key - GLFW_KEY_1);
				return true;
			}
			return super.keyPressed(event);
		}

		private void select(int index) {
			if (index >= names.size()) return;
			Minecraft mc = Minecraft.getInstance();
			if (mc.gameMode != null && mc.player != null) {
				mc.gameMode.handleContainerInput(containerId, 10 + index, 0, ContainerInput.PICKUP, mc.player);
			}
			mc.gui.setScreen(null);
		}

		@Override
		public void onClose() {
			Minecraft.getInstance().gui.setScreen(null);
		}
	}
}
