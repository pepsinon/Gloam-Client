package name.modid.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class GloamClientClient implements ClientModInitializer {
	private static KeyMapping openMenuKey;

	@Override
	public void onInitializeClient() {
		GloamSettings.load();
		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("gloam-client", "fps"), (graphics, deltaTracker) -> {
			if (GloamSettings.isEnabled("performance.show_fps", false)) GloamHud.render(graphics);
		});
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("gloam-client", "main"));
		openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.gloam-client.open_menu",
				InputConstants.Type.KEYBOARD,
				344,
				category
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openMenuKey.consumeClick()) {
				client.gui.setScreen(new GloamConfigScreen(client.gui.screen()));
			}
		});
	}
}
