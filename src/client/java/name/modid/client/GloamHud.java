package name.modid.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Shared saved layout and rendering for the first HUD element. */
final class GloamHud {
	private static final long POSITION_SAVE_INTERVAL_NANOS = 250_000_000L;
	private static final String X_KEY = "hud.fps.x";
	private static final String Y_KEY = "hud.fps.y";
	private static final String SCALE_KEY = "hud.fps.scale";
	private static long lastPositionSave;

	private GloamHud() {}

	static int x() {
		return integer(X_KEY, 6);
	}

	static int y() {
		return integer(Y_KEY, 6);
	}

	static float scale() {
		try {
			return Math.max(0.1f, Math.min(20.0f, Float.parseFloat(GloamSettings.getString(SCALE_KEY, "1.0"))));
		} catch (NumberFormatException ignored) {
			return 1.0f;
		}
	}

	static void setPosition(int x, int y) {
		GloamSettings.setStringUnsaved(X_KEY, Integer.toString(x));
		GloamSettings.setStringUnsaved(Y_KEY, Integer.toString(y));
		long now = System.nanoTime();
		if (now - lastPositionSave >= POSITION_SAVE_INTERVAL_NANOS) {
			lastPositionSave = now;
			GloamSettings.save();
		}
	}

	static void savePosition() {
		GloamSettings.save();
	}

	static void setScale(float scale) {
		GloamSettings.setString(SCALE_KEY, Float.toString(scale));
	}

	static void render(GuiGraphicsExtractor graphics) {
		int color = GloamConfigScreen.parseColor(GloamSettings.getString("performance.show_fps.text_color", "#71327C"));
		graphics.pose().pushMatrix();
		graphics.pose().translate(x(), y());
		graphics.pose().scale(scale(), scale());
		graphics.text(Minecraft.getInstance().font, "FPS: " + Minecraft.getInstance().getFps(), 0, 0, color);
		graphics.pose().popMatrix();
	}

	private static int integer(String key, int fallback) {
		try {
			return Integer.parseInt(GloamSettings.getString(key, Integer.toString(fallback)));
		} catch (NumberFormatException ignored) {
			return fallback;
		}
	}
}
