package name.modid.client.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class GloamTitleScreenMixin {
	@Inject(method = "init", at = @At("TAIL"))
	private void gloam$addHypixelButton(CallbackInfo ci) {
		Minecraft client = Minecraft.getInstance();
		int width = client.getWindow().getGuiScaledWidth();
		int height = client.getWindow().getGuiScaledHeight();
		int y = height / 4 + 96;
		Button widget = Button.builder(Component.literal("Join Hypixel"), button -> {
			Screen parent = client.gui.screen();
			ServerData server = new ServerData("Hypixel", "mc.hypixel.net", ServerData.Type.OTHER);
			ConnectScreen.startConnecting(parent, client, ServerAddress.parseString(server.ip), server, false, null);
		}).bounds(width / 2 - 100, y, 200, 20).build();
		((GloamScreenAccessor) (Object) client.gui.screen()).gloam$addRenderableWidget(widget);
	}
}
