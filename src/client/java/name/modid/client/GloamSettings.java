package name.modid.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Local feature preferences, stored separately from the Minecraft options file. */
public final class GloamSettings {
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("gloam-client.properties");
	private static final Properties VALUES = new Properties();

	private GloamSettings() {}

	public static boolean isEnabled(String key, boolean defaultValue) {
		return Boolean.parseBoolean(VALUES.getProperty(key, Boolean.toString(defaultValue)));
	}

	public static void setEnabled(String key, boolean enabled) {
		VALUES.setProperty(key, Boolean.toString(enabled));
		save();
	}

	public static String getString(String key, String defaultValue) {
		return VALUES.getProperty(key, defaultValue);
	}

	public static void setString(String key, String value) {
		setStringUnsaved(key, value);
		save();
	}

	static void setStringUnsaved(String key, String value) {
		VALUES.setProperty(key, value);
	}

	public static void load() {
		if (!Files.exists(FILE)) return;
		try (Reader reader = Files.newBufferedReader(FILE)) {
			VALUES.load(reader);
		} catch (IOException exception) {
			System.err.println("Gloam Client could not read its settings: " + exception.getMessage());
		}
	}

	public static void reset() {
		VALUES.clear();
		save();
	}

	static void save() {
		try {
			Files.createDirectories(FILE.getParent());
			try (Writer writer = Files.newBufferedWriter(FILE)) {
				VALUES.store(writer, "Gloam Client settings");
			}
		} catch (IOException exception) {
			System.err.println("Gloam Client could not save its settings: " + exception.getMessage());
		}
	}
}
