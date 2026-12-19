package name.modid.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Mixin(net.minecraft.client.gui.screens.TitleScreen.class)
public abstract class GloamTitleScreenMixin {
	@Inject(method = "init", at = @At("TAIL"))
	private void gloam$replaceRealmsWithHypixel(CallbackInfo ci) {
		Minecraft client = Minecraft.getInstance();
		Screen screen = (Screen) (Object) this;
		List<GuiEventListener> children = new ArrayList<>(screen.children());
		for (GuiEventListener child : children) {
			if (child instanceof Button button && button.getMessage().getString().equalsIgnoreCase("Join Hypixel")) return;
		}
		for (GuiEventListener child : children) {
			if (!(child instanceof AbstractWidget widget)) continue;
			boolean realms = widget.getMessage().getContents() instanceof TranslatableContents contents
					&& "menu.online".equals(contents.getKey());
			if (!realms && !widget.getMessage().getString().toLowerCase(Locale.ROOT).contains("realm")) continue;
			int x = widget.getX();
			int y = widget.getY();
			int width = widget.getWidth();
			int height = widget.getHeight();
			((GloamScreenAccessor) screen).gloam$removeWidget(child);
			ServerData server = new ServerData("Hypixel", "hypixel.net", ServerData.Type.OTHER);
			Button button = Button.builder(Component.literal("Join Hypixel"), pressed ->
					ConnectScreen.startConnecting(screen, client, ServerAddress.parseString(server.ip), server, false, null))
					.bounds(x, y, width, height)
					.build();
			button.active = true;
			((GloamScreenAccessor) screen).gloam$addRenderableWidget(button);
			return;
		}
	}
}
