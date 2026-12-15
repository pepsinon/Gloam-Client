package name.modid.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.platform.InputConstants;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class GloamConfigScreen extends Screen {
	private static final int CATEGORY_WIDTH = 92;
	private static final int CATEGORY_HEADER_HEIGHT = 14;
	private static final int FEATURE_ROW_HEIGHT = 12;
	private static final float MENU_TEXT_SCALE = 0.75f;
	private static final int COLOR_PICKER_HEIGHT = 56;
	private static final int COLOR_GRID_HEIGHT = 30;
	private static final int CORNER_TEXTURE_SIZE = 18;
	private static final int PURPLE = 0xFF51205E;
	private static final int PURPLE_HOVER = 0xFF642A72;
	private static final int DISABLED = 0xFF151418;
	private static final int DISABLED_HOVER = 0xFF211E24;
	private static final int TEXT = 0xFFF4EFF5;
	private static final int MUTED = 0xFFB8B1BC;
	private static final int PLANNED = 0xFF302D34;
	private static final Set<String> IMPLEMENTED_FEATURES = Set.of(
			"dungeons.dungeon_map", "dungeons.splits", "clear.dungeon_map", "clear.map_info", "clear.secret_display",
			"clear.blessing_display", "clear.score_alerts", "clear.secret_waypoints", "bosses.boss_dead",
			"inventory.item_binds", "performance.stats_hud", "performance.optimizations", "rendering.particles",
			"rendering.camera", "rendering.sounds", "dungeons.leap_menu", "dungeons.boss_bar",
			"dungeons.terracotta_timer", "dungeons.highlights", "dungeons.livid_solver",
			"clear.door_highlight", "clear.blood_camp", "bosses.terminals", "bosses.devices",
			"bosses.melody_message", "bosses.spring_boots", "bosses.timers",
			"qol.etherwarp_outline", "qol.gyro_outline", "rendering.block_overlay", "qol.auto_sprint");
	private static final List<Group> GROUPS = List.of(
			new Group("Dungeons", List.of(
				module("dungeons.dungeon_map", "Dungeon Map", "Top-down map of the current dungeon room.",
						slider("Scale", 0.5, 2.0, 0.1, 1.0), color("Player dot color"),
						slider("Opacity", 0, 100, 5, 100)),
				module("dungeons.leap_menu", "Leap Menu", "Route and floor choices while holding a Leap item.",
						choice("Sort order", "Completion", "Name", "Distance"), toggle("Auto-open on leap"),
						toggle("Show completed floors")),
				module("dungeons.splits", "Splits", "Tracks current and completed dungeon run time."),
				module("dungeons.highlights", "Highlights", "Highlights selected dungeon entities.",
						toggle("Mobs"), toggle("Chests"), toggle("Keys"), toggle("Doors"), toggle("Mimics"),
						color("Box color"), slider("Outline width", 1, 5, 1, 2), toggle("Through-walls"),
						slider("Max distance", 8, 128, 8, 64), toggle("Glow effect"), toggle("Name tags")),
				module("dungeons.boss_bar", "Boss Bar", "Custom health bar for Storm and Necron.",
						color("Bar color"), toggle("Hide default boss bar"), toggle("Show health percentage"),
						toggle("Show boss name")),
				module("dungeons.livid_solver", "Livid Solver", "Livid phase and safe-position indicators.",
						toggle("Phase indicator"), color("Safe zone color"), toggle("Arrow toggle"),
						slider("Next phase warning", 0, 10, 1, 3), toggle("Sound on phase change")),
				module("dungeons.terracotta_timer", "Terracotta Timer", "Countdown for terracotta mechanics.",
						color("Timer color"), toggle("Sound alert"), toggle("Auto-start"),
						slider("Warning threshold", 0, 10, 1, 3))
			)),
			new Group("Clear", List.of(
				module("clear.dungeon_map", "Dungeon Map", "Clear-specific map overlay.",
						color("Player marker color"), slider("Map opacity", 0, 100, 5, 75)),
				module("clear.map_info", "Map Info", "Shows the dungeon floor reported by the scoreboard.",
						color("Text color"), toggle("Show floor number", true)),
				module("clear.secret_waypoints", "Secret Waypoints", "Waypoints for known secret locations.",
						color("Waypoint color"), choice("Icon shape", "Square", "Circle", "Arrow", "Star"),
						toggle("Sound on discovery"), toggle("Hide after visiting"), slider("Max distance", 8, 128, 8, 64)),
				module("clear.puzzle_solvers", "Puzzle Solvers", "Solution hints for supported puzzle rooms.",
						toggle("Water Board"), color("Solution line color"), toggle("Auto-solve"), toggle("Show step numbers"),
						slider("Hint delay", 0, 10, 1, 2)),
				module("clear.door_highlight", "Door Highlight", "Highlights exits and locked doors.",
						color("Door color"), toggle("Highlight locked doors")),
				module("clear.blood_camp", "Blood Camp", "Blood Camp events, boss spawns, and timers.",
						color("Event color"), toggle("Alert sound"), toggle("Time remaining display"),
						toggle("Hide completed"), toggle("Show boss HP")),
				module("clear.score_alerts", "Score Alerts", "Alerts when the final dungeon score is received.",
					toggle("270 score alert", true), toggle("300 score alert", true), color("Text color")),
				module("clear.secrets", "Secrets", "Secret waypoints and secret type labels.",
						toggle("Show names"), color("Chest color"), color("Lever color"), color("Item color"), color("Other color")),
				module("clear.secret_display", "Secret Display", "Shows the secret count when it appears on the scoreboard.",
					color("Text color")),
				module("clear.blessing_display", "Blessing Display", "Shows the blessings collected during the run.",
					color("Text color"), choice("Display mode", "Compact", "Detailed"))
			)),
			new Group("Bosses", List.of(
				module("bosses.terminals", "Terminals", "Reads the live terminal GUI and highlights the next click.",
						color("Next terminal highlight"), toggle("Sound on complete"), toggle("Auto-solve")),
				module("bosses.devices", "Devices", "Device cooldowns and remaining uses.",
						toggle("Cooldown timer"), toggle("Show remaining uses")),
				module("bosses.melody_message", "Melody Message", "Chat and action bar melody cues.",
						color("Chat color"), toggle("Sound alert"), toggle("Show in action bar")),
				module("bosses.spring_boots", "Spring Boots", "Spring boot charge percentage and jump height display.",
						color("Charge color"), toggle("Show charge percent", true), toggle("Show jump height", true)),
				module("bosses.timers", "Timers", "Boss phase and mechanic countdowns.",
						color("Timer color"), toggle("Phase sound"), toggle("Auto-reset")),
				module("bosses.boss_dead", "Boss Dead", "Alerts when a dungeon boss is defeated.",
					color("Text color"), toggle("Include boss name", true)),
				module("bosses.party_finder_info", "Party Finder Info", "Shows joined players’ MP and armor details.",
					toggle("Show magical power", true), toggle("Show armor on hover", true))
			)),
			new Group("QoL", List.of(
				module("qol.auto_sprint", "Auto Sprint", "Sprints automatically while holding forward."),
				module("qol.etherwarp_outline", "Etherwarp Outline", "Outline while holding an Etherwarp item.",
					color("Outline color"), toggle("Only when holding")),
				module("qol.gyro_outline", "Gyro Outline", "Range indicator for gyro mechanics.",
					color("Range color"), toggle("Pulse effect"), toggle("Show center point")),
				module("qol.update_checker", "Update Checker", "Checks for newer Gloam releases.",
					choice("Check interval", "Daily", "Weekly"), choice("Notify method", "Chat", "Title screen", "Both"))
			)),
			new Group("Inventory", List.of(
				module("inventory.tooltip_scroll", "Tooltip Scroll", "Scroll and scale long item tooltips.",
					slider("Scroll speed", 1, 10, 1, 4), toggle("Show item ID")),
				module("inventory.item_locking", "Item Locking", "Protect selected items from accidental drops.",
					text("Locked item list"), choice("Lock sound", "Off", "Default"), color("Visual indicator color"), toggle("Confirm before drop")),
				module("inventory.item_binds", "Item Binds", "Bind items to keyboard keys.",
					keybind("Key assignment"), text("Item selection"), toggle("Only in inventory"))
			)),
			new Group("Performance", List.of(
				module("performance.stats_hud", "FPS/Ping HUD", "Displays FPS and Hypixel ping.",
					color("Text color"), slider("Background opacity", 0, 100, 5, 0),
					toggle("Show FPS", true), toggle("Show Ping", true), toggle("Show TPS", false),
					choice("Layout", "Separate lines", "Combined line")),
				module("performance.optimizations", "Performance Optimizations", "Client rendering and particle controls.",
					slider("Entity cull distance", 8, 256, 8, 64), choice("Particle level", "Decreased", "Minimal", "All"),
					slider("Chunk render distance", 2, 32, 1, 12), slider("FPS cap", 30, 360, 10, 120))
			)),
			new Group("Rendering", List.of(
				module("rendering.block_overlay", "Block Overlay", "Highlights selected block types.",
					toggle("Ores"), toggle("Chests"), toggle("Spawners"), color("Overlay color"), slider("Outline width", 1, 5, 1, 2),
					toggle("Through-walls"), slider("Max distance", 8, 128, 8, 64)),
				module("rendering.item_animations", "Item Animations", "Changes held item animations.",
					choice("Animation type", "Bob", "Swing", "Spin", "Breathe"), slider("Speed", 0.1, 3.0, 0.1, 1.0)),
				module("rendering.particles", "Particles", "Particle visibility and limits.",
					toggle("Use minimal particles"), choice("Particle level", "Decreased", "Minimal", "All")),
				module("rendering.sounds", "Sounds", "Sound volume and replacement controls.",
					slider("Volume slider", 0, 100, 5, 100), toggle("Enable subtitles")),
				module("rendering.camera", "Camera", "Camera FOV and motion settings.",
					slider("FOV override", 30, 110, 5, 70), toggle("Camera shake reduction"), toggle("Bobbing off")),
				module("rendering.pack_disabler", "Pack Disabler", "Manage resource packs that affect performance.",
					text("Pack list"), toggle("Auto-disable on load"))
			))
	);

	private static Feature module(String key, String name, String description, Setting... settings) {
		List<Setting> keyedSettings = new ArrayList<>();
		for (Setting setting : settings) {
			keyedSettings.add(new Setting(key + "." + slug(setting.name), setting.name, setting.type,
					setting.defaultValue, setting.min, setting.max, setting.step, setting.options));
		}
		return new Feature(key, name, description, false, keyedSettings);
	}
	private static String slug(String value) { return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", ""); }

	private static Setting color(String name) { return setting(name, SettingType.COLOR, "#FFFFFF", 0, 0, 0, List.of()); }
	private static Setting toggle(String name) { return setting(name, SettingType.TOGGLE, "false", 0, 1, 1, List.of()); }
	private static Setting toggle(String name, boolean initial) { return setting(name, SettingType.TOGGLE, Boolean.toString(initial), 0, 1, 1, List.of()); }
	private static Setting text(String name) { return setting(name, SettingType.TEXT, "", 0, 0, 0, List.of()); }
	private static Setting keybind(String name) { return setting(name, SettingType.KEYBIND, "Unbound", 0, 0, 0, List.of()); }
	private static Setting slider(String name, double min, double max, double step, double initial) {
		return setting(name, SettingType.SLIDER, Double.toString(initial), min, max, step, List.of());
	}
	private static Setting choice(String name, String... options) {
		return setting(name, SettingType.CHOICE, options[0], 0, options.length - 1, 1, List.of(options));
	}
	private static Setting setting(String name, SettingType type, String initial, double min, double max, double step, List<String> options) {
		return new Setting("", name, type, initial, min, max, step, options);
	}

	private final Screen parent;
	private final List<GroupControl> groupControls = new ArrayList<>();
	private final Set<String> expandedFeatures = new HashSet<>();
	private final Set<String> visibleFeatureDropdowns = new HashSet<>();
	private final Map<String, Float> featureProgress = new HashMap<>();
	private final Set<String> expandedColorSettings = new HashSet<>();
	private final Set<String> visibleColorDropdowns = new HashSet<>();
	private final Map<String, Float> colorProgress = new HashMap<>();
	private long lastAnimationNanos = System.nanoTime();
	private String searchQuery = "";
	private EditBox searchBox;
	private EditBox settingEditBox;
	private Setting editingSetting;
	private Setting pendingKeybind;
	private GroupControl draggingCategory;
	private int dragOriginX;
	private int dragOriginY;
	private double dragDistanceX;
	private double dragDistanceY;

	public GloamConfigScreen(Screen parent) {
		super(Component.literal("Gloam Client"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		groupControls.clear();
		int gap = 12;
		int margin = 7;
		int widestCategory = CATEGORY_WIDTH;
		int columns = Math.min(6, Math.max(1, (width - margin * 2 + gap) / (widestCategory + gap)));
		int cellWidth = (width - margin * 2 - gap * (columns - 1)) / columns;
		int cardTop = 6;
		int defaultY = cardTop;
		int rowHeight = 0;
		for (int i = 0; i < GROUPS.size(); i++) {
			Group group = GROUPS.get(i);
			int cardWidth = CATEGORY_WIDTH;
			int column = i % columns;
			if (i > 0 && column == 0) {
				defaultY += rowHeight + 14;
				if (columns == 6 && i >= 6) defaultY = Math.max(defaultY, height / 2);
				rowHeight = 0;
			}
			int x = margin + column * (cellWidth + gap) + (cellWidth - cardWidth) / 2;
			if (columns == 6 && i == 6) x = margin;
			if (columns == 6 && i == 7) x = width - margin - cardWidth;
			int y = defaultY;
			String key = categoryPositionKey(GROUPS.get(i));
			x = parseInt(GloamSettings.getString(key + ".x", Integer.toString(x)), x);
			y = parseInt(GloamSettings.getString(key + ".y", Integer.toString(y)), y);
			groupControls.add(addGroup(group, x, y, cardWidth));
			rowHeight = Math.max(rowHeight, groupHeight(group));
		}
		settingEditBox = new EditBox(font, 0, 0, CATEGORY_WIDTH - 4, FEATURE_ROW_HEIGHT,
				Component.literal("Edit setting"));
		settingEditBox.visible = false;
		addRenderableWidget(settingEditBox);

		int searchWidth = Math.min(80, width - 100);
		int footerGroupWidth = searchWidth + 6 + 42;
		int footerGroupX = (width - footerGroupWidth) / 2;
		searchBox = new EditBox(font, footerGroupX, height - 22, searchWidth, 14, Component.literal("Search features"));
		searchBox.setHint(Component.literal("Search..."));
		searchBox.setValue(searchQuery);
		searchBox.setResponder(this::filterFeatures);
		addRenderableWidget(searchBox);
		filterFeatures(searchQuery);

		addRenderableWidget(new MenuButton(footerGroupX + searchWidth + 6, height - 22, 42, 14, "Edit HUDs", DISABLED,
				() -> minecraft.gui.setScreen(new GloamHudEditorScreen(this)), true, false));
		layoutFeatureGroups();
	}

	private GroupControl addGroup(Group group, int x, int y, int cardWidth) {
		MenuButton heading = new MenuButton(x, y, cardWidth, CATEGORY_HEADER_HEIGHT, group.name, 0xFF111013, null, true, false,
				true, group.features.isEmpty());
		addRenderableWidget(heading);
		int rowY = y + CATEGORY_HEADER_HEIGHT;
		List<FeatureControl> controls = new ArrayList<>();
		for (int i = 0; i < group.features.size(); i++) {
			Feature feature = group.features.get(i);
			boolean lastFeature = i == group.features.size() - 1;
			boolean implemented = IMPLEMENTED_FEATURES.contains(feature.key);
			boolean hasSettings = implemented && !feature.settings.isEmpty();
			String featureLabel = implemented ? feature.name : feature.name + " (Soon)";
			MenuButton button = new MenuButton(x, rowY, cardWidth, FEATURE_ROW_HEIGHT, featureLabel,
					implemented ? featureColor(feature) : PLANNED, null, false, hasSettings, false, lastFeature);
			List<SettingControl> settingControls = new ArrayList<>();
			for (Setting setting : implemented ? feature.settings : List.<Setting>of()) {
				boolean isColor = setting.type == SettingType.COLOR;
				MenuButton settingButton = new MenuButton(x, rowY + FEATURE_ROW_HEIGHT, cardWidth, FEATURE_ROW_HEIGHT,
						displaySetting(setting), DISABLED_HOVER, null, false, isColor, false, false);
				ColorPickerWidget picker = isColor ? new ColorPickerWidget(x, rowY + FEATURE_ROW_HEIGHT * 2,
						cardWidth, COLOR_PICKER_HEIGHT, setting, () -> refreshSetting(setting)) : null;
				SettingControl settingControl = new SettingControl(setting, settingButton, picker);
				settingButton.setAction(() -> activateSetting(settingControl));
				if (isColor) {
					settingButton.setSwatchColor(parseColor(GloamSettings.getString(setting.key, setting.defaultValue)));
					settingButton.setRightAction(() -> setExpandedColorSetting(setting));
				} else if (setting.type == SettingType.CHOICE || setting.type == SettingType.SLIDER) {
					settingButton.setRightAction(() -> adjustSetting(settingControl, -1));
				}
				settingControls.add(settingControl);
				addRenderableWidget(settingButton);
				if (picker != null) addRenderableWidget(picker);
			}
			FeatureControl control = new FeatureControl(feature, button, settingControls, lastFeature);
			button.setAction(() -> {
				if (!IMPLEMENTED_FEATURES.contains(feature.key)) return;
				boolean next = !GloamSettings.isEnabled(feature.key, feature.defaultValue);
				GloamSettings.setEnabled(feature.key, next);
				if (!next) closeFeatureDropdown(feature.key);
				control.refresh();
			});
			if (hasSettings) button.setRightAction(() -> setExpandedFeature(feature));
			controls.add(control);
			addRenderableWidget(button);
			rowY += FEATURE_ROW_HEIGHT;
		}
		GroupControl control = new GroupControl(group, heading, controls);
		control.collapsed = GloamSettings.isEnabled(categoryPositionKey(group) + ".collapsed", false);
		heading.setRoundBottom(control.collapsed || group.features.isEmpty());
		return control;
	}

	private static String categoryPositionKey(Group group) {
		return "ui.category." + group.name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
	}

	private static int parseInt(String value, int fallback) {
		try {
			return Integer.parseInt(value);
		} catch (NumberFormatException ignored) {
			return fallback;
		}
	}

	private static int groupHeight(Group group) {
		return CATEGORY_HEADER_HEIGHT + group.features.size() * FEATURE_ROW_HEIGHT;
	}

	private int featureColor(Feature feature) {
		if (!IMPLEMENTED_FEATURES.contains(feature.key)) return PLANNED;
		return GloamSettings.isEnabled(feature.key, feature.defaultValue) ? PURPLE : DISABLED;
	}

	private String displaySetting(Setting setting) {
		String value = setting.type == SettingType.TOGGLE
				? (Boolean.parseBoolean(GloamSettings.getString(setting.key, setting.defaultValue)) ? "On" : "Off")
				: GloamSettings.getString(setting.key, setting.defaultValue);
		if (setting.type == SettingType.COLOR) return setting.name;
		if (setting.type == SettingType.TEXT && value.isBlank()) value = "Set...";
		if (setting.type == SettingType.KEYBIND && pendingKeybind != null && pendingKeybind.key.equals(setting.key)) value = "Press a key...";
		return setting.name + ": " + value;
	}

	private void activateSetting(SettingControl control) {
		Setting setting = control.setting;
		switch (setting.type) {
			case TOGGLE -> {
				boolean next = !Boolean.parseBoolean(GloamSettings.getString(setting.key, setting.defaultValue));
				GloamSettings.setString(setting.key, Boolean.toString(next));
				control.refresh();
			}
			case SLIDER -> adjustSetting(control, 1);
			case CHOICE -> adjustSetting(control, 1);
			case KEYBIND -> {
				pendingKeybind = setting;
				control.refresh();
			}
			case TEXT -> beginTextEdit(control);
			case COLOR -> { }
		}
	}

	private void adjustSetting(SettingControl control, int direction) {
		Setting setting = control.setting;
		if (setting.type == SettingType.CHOICE && !setting.options.isEmpty()) {
			String current = GloamSettings.getString(setting.key, setting.defaultValue);
			int index = setting.options.indexOf(current);
			index = (index + direction + setting.options.size()) % setting.options.size();
			GloamSettings.setString(setting.key, setting.options.get(index));
		} else if (setting.type == SettingType.SLIDER) {
			double current = parseDouble(GloamSettings.getString(setting.key, setting.defaultValue), parseDouble(setting.defaultValue, setting.min));
			double next = Math.max(setting.min, Math.min(setting.max, current + setting.step * direction));
			GloamSettings.setString(setting.key, Double.toString(next));
		}
		control.refresh();
	}

	private void beginTextEdit(SettingControl control) {
		if (settingEditBox == null) return;
		editingSetting = control.setting;
		settingEditBox.setX(control.button.getX() + 2);
		settingEditBox.setY(control.button.getY());
		settingEditBox.setSize(control.button.getWidth() - 4, control.button.getHeight());
		settingEditBox.setValue(GloamSettings.getString(editingSetting.key, editingSetting.defaultValue));
		settingEditBox.visible = true;
		setFocused(settingEditBox);
		settingEditBox.setFocused(true);
	}

	private void finishTextEdit(boolean save) {
		if (editingSetting == null) return;
		if (save) GloamSettings.setString(editingSetting.key, settingEditBox.getValue());
		Setting changed = editingSetting;
		editingSetting = null;
		settingEditBox.visible = false;
		for (GroupControl group : groupControls) for (FeatureControl feature : group.features)
			for (SettingControl setting : feature.settings) if (setting.setting.key.equals(changed.key)) setting.refresh();
		setFocused(searchBox);
	}

	private static double parseDouble(String value, double fallback) {
		try { return Double.parseDouble(value); } catch (NumberFormatException ignored) { return fallback; }
	}

	private void refreshSetting(Setting changed) {
		for (GroupControl group : groupControls) for (FeatureControl feature : group.features)
			for (SettingControl setting : feature.settings) if (setting.setting.key.equals(changed.key)) setting.refresh();
	}

	private void refreshFeatureButtons() {
		for (GroupControl group : groupControls) {
			for (FeatureControl feature : group.features) feature.refresh();
		}
	}

	private void setExpandedFeature(Feature feature) {
		if (expandedFeatures.remove(feature.key)) {
			visibleFeatureDropdowns.add(feature.key);
			for (String key : new ArrayList<>(expandedColorSettings)) {
				if (key.startsWith(feature.key + ".")) {
					expandedColorSettings.remove(key);
					visibleColorDropdowns.add(key);
				}
			}
		} else {
			expandedFeatures.add(feature.key);
			visibleFeatureDropdowns.add(feature.key);
			featureProgress.putIfAbsent(feature.key, 0.0f);
		}
		layoutFeatureGroups();
	}

	private void setExpandedColorSetting(Setting setting) {
		if (expandedColorSettings.remove(setting.key)) {
			visibleColorDropdowns.add(setting.key);
		} else {
			expandedColorSettings.add(setting.key);
			visibleColorDropdowns.add(setting.key);
			colorProgress.putIfAbsent(setting.key, 0.0f);
		}
	}

	private void closeFeatureDropdown(String featureKey) {
		expandedFeatures.remove(featureKey);
		visibleFeatureDropdowns.add(featureKey);
		for (String key : new ArrayList<>(expandedColorSettings)) {
			if (key.startsWith(featureKey + ".")) expandedColorSettings.remove(key);
		}
	}

	private void updateDropdownAnimation() {
		long now = System.nanoTime();
		float elapsed = Math.min(0.05f, (now - lastAnimationNanos) / 1_000_000_000.0f);
		lastAnimationNanos = now;
		float step = Math.min(1.0f, elapsed * 42.0f);
		advanceDropdownProgress(featureProgress, visibleFeatureDropdowns, expandedFeatures, step);
		advanceDropdownProgress(colorProgress, visibleColorDropdowns, expandedColorSettings, step);
		layoutFeatureGroups();
	}

	private static void advanceDropdownProgress(Map<String, Float> progress, Set<String> visible,
			Set<String> expanded, float step) {
		for (String key : new ArrayList<>(visible)) {
			float current = progress.getOrDefault(key, 0.0f);
			float target = expanded.contains(key) ? 1.0f : 0.0f;
			float next = current + (target - current) * step;
			if (Math.abs(target - next) < 0.01f) next = target;
			progress.put(key, next);
			if (next == 0.0f && target == 0.0f) {
				visible.remove(key);
				progress.remove(key);
			}
		}
	}

	private void layoutFeatureGroups() {
		for (GroupControl group : groupControls) {
			if (group.collapsed) {
				group.heading.setRoundBottom(true);
				for (FeatureControl control : group.features) {
					control.button.visible = false;
					for (SettingControl setting : control.settings) {
						setting.button.visible = false;
						if (setting.picker != null) setting.picker.visible = false;
					}
				}
				continue;
			}
			group.heading.setRoundBottom(group.group.features.isEmpty());
			int rowY = group.heading.getY() + group.heading.getHeight();
			for (FeatureControl control : group.features) {
				control.button.setX(group.heading.getX());
				control.button.setY(rowY);
				String featureKey = control.feature.key;
				boolean expanded = visibleFeatureDropdowns.contains(featureKey);
				float featureAmount = featureProgress.getOrDefault(featureKey, 0.0f);
				control.button.setExpanded(expandedFeatures.contains(featureKey));
				int optionHeight = expanded ? Math.round(FEATURE_ROW_HEIGHT * featureAmount) : 0;
				int totalSettingsHeight = 0;
				for (SettingControl settingControl : control.settings) {
					boolean colorExpanded = settingControl.setting.type == SettingType.COLOR
							&& visibleColorDropdowns.contains(settingControl.setting.key);
					int pickerHeight = expanded && colorExpanded
							? Math.round(COLOR_PICKER_HEIGHT * colorProgress.getOrDefault(settingControl.setting.key, 0.0f)) : 0;
					totalSettingsHeight += optionHeight + pickerHeight;
				}
				control.button.setRoundBottom(control.lastInGroup && totalSettingsHeight == 0);
				rowY += FEATURE_ROW_HEIGHT;
				for (SettingControl settingControl : control.settings) {
					settingControl.button.setX(group.heading.getX());
					boolean colorExpanded = expanded && settingControl.setting.type == SettingType.COLOR
							&& visibleColorDropdowns.contains(settingControl.setting.key);
					int pickerHeight = colorExpanded ? Math.round(COLOR_PICKER_HEIGHT * colorProgress
							.getOrDefault(settingControl.setting.key, 0.0f)) : 0;
					settingControl.button.setY(rowY);
					settingControl.button.setHeight(optionHeight);
					settingControl.button.setRoundBottom(false);
					settingControl.button.setExpanded(colorExpanded && expandedColorSettings.contains(settingControl.setting.key));
					settingControl.button.visible = control.button.visible && optionHeight > 0;
					rowY += optionHeight;
					if (settingControl.picker != null) {
						settingControl.picker.setX(group.heading.getX());
						settingControl.picker.setY(rowY);
						settingControl.picker.setHeight(pickerHeight);
						settingControl.picker.visible = control.button.visible && pickerHeight > 0;
						rowY += pickerHeight;
					}
				}
			}
		}
	}

	private static String colorKey(Setting setting) {
		return setting.key;
	}

	public static int parseColor(String hex) {
		try {
			return 0xFF000000 | Integer.parseInt(hex.replace("#", ""), 16);
		} catch (NumberFormatException ignored) {
			return PURPLE;
		}
	}

	private void filterFeatures(String query) {
		String normalized = query.toLowerCase(Locale.ROOT).trim();
		searchQuery = query;
		for (GroupControl group : groupControls) {
			for (FeatureControl control : group.features) {
				control.button.visible = normalized.isEmpty()
						|| control.feature.name.toLowerCase(Locale.ROOT).contains(normalized)
						|| control.feature.description.toLowerCase(Locale.ROOT).contains(normalized);
			}
		}
		layoutFeatureGroups();
	}

	@Override
	public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
		if (pendingKeybind != null) {
			if (event.keycode() == 256) {
				pendingKeybind = null;
			} else {
				GloamSettings.setString(pendingKeybind.key, Integer.toString(event.keycode()));
				pendingKeybind = null;
			}
			refreshFeatureSettings();
			return true;
		}
		if (editingSetting != null) {
			if (event.keycode() == 257) {
				finishTextEdit(true);
				return true;
			}
			if (event.keycode() == 256) {
				finishTextEdit(false);
				return true;
			}
		}
		return super.keyPressed(event);
	}

	private void refreshFeatureSettings() {
		for (GroupControl group : groupControls) for (FeatureControl feature : group.features)
			for (SettingControl setting : feature.settings) setting.refresh();
	}


	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		// Keep the game scene behind the menu and dim it, like the supplied reference.
		updateDropdownAnimation();
		graphics.fill(0, 0, width, height, 0x99000000);
		super.extractRenderState(graphics, mouseX, mouseY, delta);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() == 1) {
			for (GroupControl group : groupControls) {
				if (group.heading.isMouseOver(event.x(), event.y())) {
					draggingCategory = group;
					dragOriginX = group.heading.getX();
					dragOriginY = group.heading.getY();
					dragDistanceX = 0;
					dragDistanceY = 0;
					setDragging(true);
					setFocused(group.heading);
					return true;
				}
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (draggingCategory == null) return super.mouseDragged(event, dragX, dragY);
		dragDistanceX += dragX;
		dragDistanceY += dragY;
		int groupHeight = draggingCategory.collapsed ? CATEGORY_HEADER_HEIGHT : groupHeight(draggingCategory.group);
		int x = Math.max(0, Math.min(width - draggingCategory.heading.getWidth(),
				dragOriginX + (int) Math.round(dragDistanceX)));
		int y = Math.max(0, Math.min(height - 35 - groupHeight,
				dragOriginY + (int) Math.round(dragDistanceY)));
		draggingCategory.heading.setX(x);
		draggingCategory.heading.setY(y);
		String key = categoryPositionKey(draggingCategory.group);
		GloamSettings.setStringUnsaved(key + ".x", Integer.toString(x));
		GloamSettings.setStringUnsaved(key + ".y", Integer.toString(y));
		layoutFeatureGroups();
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (draggingCategory != null) {
			GroupControl released = draggingCategory;
			draggingCategory = null;
			setDragging(false);
			if (dragDistanceX * dragDistanceX + dragDistanceY * dragDistanceY < 9.0) {
				released.collapsed = !released.collapsed;
				GloamSettings.setEnabled(categoryPositionKey(released.group) + ".collapsed", released.collapsed);
				layoutFeatureGroups();
			}
			GloamSettings.save();
			return true;
		}
		return super.mouseReleased(event);
	}

	@Override
	public void onClose() {
		if (minecraft != null) minecraft.gui.setScreen(parent);
	}

	private record Feature(String key, String name, String description, boolean defaultValue, List<Setting> settings) {}
	private record Setting(String key, String name, SettingType type, String defaultValue,
			double min, double max, double step, List<String> options) {}
	private enum SettingType { COLOR, TOGGLE, SLIDER, CHOICE, TEXT, KEYBIND }
	private record Group(String name, List<Feature> features) {}
	private static final class GroupControl {
		private final Group group;
		private final MenuButton heading;
		private final List<FeatureControl> features;
		private boolean collapsed;

		private GroupControl(Group group, MenuButton heading, List<FeatureControl> features) {
			this.group = group;
			this.heading = heading;
			this.features = features;
		}
	}

	private static final class ColorPickerWidget extends AbstractWidget {
		private static final int COLUMNS = 24;
		private static final int ROWS = 12;
		private static final int GRID_HEIGHT = COLOR_GRID_HEIGHT;
		private final Setting setting;
		private final net.minecraft.client.gui.Font font;
		private final Runnable colorChanged;
		private float hue;
		private float saturation;
		private float brightness;
		private String currentHex;
		private long lastSaveNanos;

		private ColorPickerWidget(int x, int y, int width, int height, Setting setting, Runnable colorChanged) {
			super(x, y, width, height, Component.literal(setting.name + " color picker"));
			this.setting = setting;
			this.font = Minecraft.getInstance().font;
			this.colorChanged = colorChanged;
			this.currentHex = GloamSettings.getString(colorKey(setting), setting.defaultValue);
			int rgb = parseColor(currentHex);
			float[] hsb = Color.RGBtoHSB((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, null);
			this.hue = hsb[0];
			this.saturation = hsb[1];
			this.brightness = hsb[2];
		}

		@Override
		public void onClick(MouseButtonEvent event, boolean doubleClick) {
			if (event.button() == 1) updateColorAt(event.x(), event.y(), true);
		}

		@Override
		protected void onDrag(MouseButtonEvent event, double dragX, double dragY) {
			updateColorAt(event.x(), event.y(), false);
		}

		@Override
		public boolean mouseReleased(MouseButtonEvent event) {
			saveColor();
			return super.mouseReleased(event);
		}

		@Override
		public void updateWidgetNarration(NarrationElementOutput narration) {
			defaultButtonNarrationText(narration);
		}

		@Override
		protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
			if (getHeight() <= 0) return;
			graphics.enableScissor(getX(), getY(), getX() + getWidth(), getY() + getHeight());
			MenuButton.drawCardSegment(graphics, getX(), getY(), getWidth(), getHeight(), 7, 0xFF19171C, false, false);

			int gridX = getX() + 4;
			int gridY = getY() + 4;
			int gridWidth = getWidth() - 23;
			int hueX = getX() + getWidth() - 13;
			for (int row = 0; row < ROWS; row++) {
				int top = gridY + row * GRID_HEIGHT / ROWS;
				int bottom = gridY + (row + 1) * GRID_HEIGHT / ROWS;
				for (int column = 0; column < COLUMNS; column++) {
					int left = gridX + column * gridWidth / COLUMNS;
					int right = gridX + (column + 1) * gridWidth / COLUMNS;
					int color = Color.HSBtoRGB(hue, column / (float) (COLUMNS - 1), 1.0f - row / (float) (ROWS - 1));
					graphics.fill(left, top, right, bottom, color);
				}
			}
			graphics.outline(gridX - 1, gridY - 1, gridWidth + 2, GRID_HEIGHT + 2, 0xFF09090B);

			for (int row = 0; row < 32; row++) {
				int top = gridY + row * GRID_HEIGHT / 32;
				int bottom = gridY + (row + 1) * GRID_HEIGHT / 32;
				graphics.fill(hueX, top, hueX + 6, bottom, Color.HSBtoRGB(row / 32.0f, 1.0f, 1.0f));
			}
			graphics.outline(hueX, gridY, 6, GRID_HEIGHT, 0xFF09090B);

			int selectedX = gridX + Math.round(saturation * (gridWidth - 1));
			int selectedY = gridY + Math.round((1.0f - brightness) * (GRID_HEIGHT - 1));
			graphics.outline(selectedX - 3, selectedY - 3, 7, 7, 0xFF09090B);
			graphics.outline(selectedX - 2, selectedY - 2, 5, 5, 0xFFFFFFFF);

			graphics.text(font, currentHex, getX() + 4, getY() + 41, TEXT);
			graphics.fill(getX() + getWidth() - 16, getY() + 39, getX() + getWidth() - 7, getY() + 48, parseColor(currentHex));
			graphics.outline(getX() + getWidth() - 16, getY() + 39, 9, 9, 0xFFB8B1BC);
			graphics.disableScissor();
		}

		private void updateColorAt(double mouseX, double mouseY, boolean saveImmediately) {
			int gridX = getX() + 4;
			int gridY = getY() + 4;
			int gridWidth = getWidth() - 23;
			if (mouseY >= gridY && mouseY < gridY + GRID_HEIGHT && mouseX >= gridX && mouseX < gridX + gridWidth) {
				saturation = clamp01((float) ((mouseX - gridX) / gridWidth));
				brightness = 1.0f - clamp01((float) ((mouseY - gridY) / GRID_HEIGHT));
			} else if (mouseY >= gridY && mouseY < gridY + GRID_HEIGHT && mouseX >= getX() + getWidth() - 13) {
				hue = clamp01((float) ((mouseY - gridY) / GRID_HEIGHT));
			}
			int rgb = Color.HSBtoRGB(hue, saturation, brightness) & 0xFFFFFF;
			currentHex = String.format(Locale.ROOT, "#%06X", rgb);
			if (saveImmediately || System.nanoTime() - lastSaveNanos > 150_000_000L) saveColor();
		}

		private void saveColor() {
			GloamSettings.setString(colorKey(setting), currentHex);
			colorChanged.run();
			lastSaveNanos = System.nanoTime();
		}

		private static float clamp01(float value) {
			return Math.max(0.0f, Math.min(1.0f, value));
		}
	}

	private final class FeatureControl {
		private final Feature feature;
		private final MenuButton button;
		private final List<SettingControl> settings;
		private final boolean lastInGroup;

		private FeatureControl(Feature feature, MenuButton button, List<SettingControl> settings, boolean lastInGroup) {
			this.feature = feature;
			this.button = button;
			this.settings = settings;
			this.lastInGroup = lastInGroup;
		}

		private void refresh() {
			button.setBaseColor(featureColor(feature));
			for (SettingControl setting : settings) setting.refresh();
		}
	}

	private final class SettingControl {
		private final Setting setting;
		private final MenuButton button;
		private final ColorPickerWidget picker;

		private SettingControl(Setting setting, MenuButton button, ColorPickerWidget picker) {
			this.setting = setting;
			this.button = button;
			this.picker = picker;
		}

		private void refresh() {
			button.setMessage(Component.literal(displaySetting(setting)));
			if (setting.type == SettingType.COLOR) {
				button.setSwatchColor(parseColor(GloamSettings.getString(setting.key, setting.defaultValue)));
			}
		}
	}

	private static final class MenuButton extends AbstractButton {
		private final net.minecraft.client.gui.Font font;
		private final boolean centered;
		private final boolean showPlus;
		private final boolean roundTop;
		private boolean roundBottom;
		private boolean clipContent;
		private boolean expanded;
		private int baseColor;
		private int swatchColor;
		private Runnable action;
		private Runnable rightAction;

		private MenuButton(int x, int y, int width, int height, String label, int baseColor,
				Runnable action, boolean centered, boolean showPlus) {
			this(x, y, width, height, label, baseColor, action, centered, showPlus, true, true);
		}

		private MenuButton(int x, int y, int width, int height, String label, int baseColor,
				Runnable action, boolean centered, boolean showPlus, boolean roundTop, boolean roundBottom) {
			super(x, y, width, height, Component.literal(label));
			this.baseColor = baseColor;
			this.action = action;
			this.centered = centered;
			this.showPlus = showPlus;
			this.roundTop = roundTop;
			this.roundBottom = roundBottom;
			this.font = Minecraft.getInstance().font;
		}

		private void setAction(Runnable action) {
			this.action = action;
		}

		private void setRightAction(Runnable action) {
			this.rightAction = action;
		}

		private void setBaseColor(int baseColor) {
			this.baseColor = baseColor;
		}

		private void setSwatchColor(int swatchColor) {
			this.swatchColor = swatchColor;
		}

		private void setRoundBottom(boolean roundBottom) {
			this.roundBottom = roundBottom;
		}

		private void setClipContent(boolean clipContent) {
			this.clipContent = clipContent;
		}

		private void setExpanded(boolean expanded) {
			this.expanded = expanded;
		}

		@Override
		public void onPress(InputWithModifiers input) {
			if (action != null) action.run();
		}

		@Override
		protected boolean isValidClickButton(MouseButtonInfo info) {
			return info.button() == 1 || (rightAction != null && info.button() == 3);
		}

		@Override
		public void onClick(MouseButtonEvent event, boolean doubleClick) {
			if (event.button() == 3 && rightAction != null) rightAction.run();
			else if (event.button() == 1) super.onClick(event, doubleClick);
		}

		@Override
		public void updateWidgetNarration(NarrationElementOutput narration) {
			defaultButtonNarrationText(narration);
		}

		@Override
		protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
			if (getHeight() <= 0) return;
			boolean highlighted = isHoveredOrFocused();
			int fill = highlighted ? (baseColor == DISABLED ? DISABLED_HOVER : PURPLE_HOVER) : baseColor;
			drawCardSegment(graphics, getX(), getY(), getWidth(), getHeight(), 7, fill, roundTop, roundBottom);
			if (clipContent) graphics.enableScissor(getX(), getY(), getX() + getWidth(), getY() + getHeight());
		float textY = getY() + (getHeight() - font.lineHeight * MENU_TEXT_SCALE) / 2.0f;
			if (centered) {
				float textScale = fittedTextScale(getMessage().getString(), getWidth() - 10);
				graphics.pose().pushMatrix();
				graphics.pose().translate(getX() + getWidth() / 2.0f, textY);
				graphics.pose().scale(textScale, textScale);
				graphics.centeredText(font, getMessage(), 0, 0, TEXT);
				graphics.pose().popMatrix();
			} else {
				int rightPadding = showPlus ? (swatchColor != 0 ? 28 : 15) : (swatchColor != 0 ? 18 : 7);
				float textScale = fittedTextScale(getMessage().getString(), getWidth() - 7 - rightPadding);
				graphics.pose().pushMatrix();
				graphics.pose().translate(getX() + 7, textY);
				graphics.pose().scale(textScale, textScale);
				graphics.text(font, getMessage(), 0, 0, TEXT);
				graphics.pose().popMatrix();
				if (swatchColor != 0) {
					int swatchX = getX() + getWidth() - (showPlus ? 22 : 14);
					int swatchY = getY() + (getHeight() - 7) / 2;
					graphics.fill(swatchX, swatchY, swatchX + 7, swatchY + 7, swatchColor);
					graphics.outline(swatchX, swatchY, 7, 7, 0xFF17161A);
				}
				if (showPlus) {
					graphics.pose().pushMatrix();
					graphics.pose().translate(getX() + getWidth() - 9, textY);
					graphics.pose().scale(MENU_TEXT_SCALE, MENU_TEXT_SCALE);
					graphics.text(font, expanded ? "-" : "+", 0, 0, MUTED);
					graphics.pose().popMatrix();
				}
			}
			if (clipContent) graphics.disableScissor();
		}

		private float fittedTextScale(String label, int availableWidth) {
			int rawWidth = font.width(label);
			if (rawWidth <= 0) return MENU_TEXT_SCALE;
			return Math.min(MENU_TEXT_SCALE, Math.max(0.35f, availableWidth / (float) rawWidth));
		}

		private static void drawCardSegment(GuiGraphicsExtractor graphics, int x, int y, int width, int height,
				int radius, int color, boolean roundTop, boolean roundBottom) {
			radius = Math.min(height / 2, width / 2);
			if (radius == 0 || (!roundTop && !roundBottom)) {
				graphics.fill(x, y, x + width, y + height, color);
				return;
			}
			GloamRoundedRect.draw(graphics, x, y, width, height, color,
					roundTop ? radius : 0.0f, roundBottom ? radius : 0.0f);
		}
	}

	private static final class GloamHudEditorScreen extends Screen {
		private final Screen parent;
		private FpsPreview preview;
		private boolean draggingPreview;
		private int dragOriginX;
		private int dragOriginY;
		private double dragDistanceX;
		private double dragDistanceY;

		private GloamHudEditorScreen(Screen parent) {
			super(Component.literal("Edit HUDs"));
			this.parent = parent;
		}

		@Override
		protected void init() {
			preview = new FpsPreview();
			addRenderableWidget(preview);
			addRenderableWidget(new MenuButton(width / 2 - 37, height - 30, 74, 18, "Back", DISABLED,
					() -> minecraft.gui.setScreen(parent), true, false));
		}

		@Override
		public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
			graphics.fill(0, 0, width, height, 0x99000000);
			if (GloamSettings.isEnabled("hud.editor.grid", false)) {
				for (int x = 0; x < width; x += 20) graphics.fill(x, 0, x + 1, height, 0x335F5A66);
				for (int y = 0; y < height; y += 20) graphics.fill(0, y, width, y + 1, 0x335F5A66);
			}
			graphics.text(font, "Left-click and drag: move  |  Ctrl + scroll: scale", 12, height - 43, TEXT);
		graphics.text(font, "G: grid and snapping  |  Backspace: toggle this HUD", 12, height - 30, MUTED);
			super.extractRenderState(graphics, mouseX, mouseY, delta);
		}

		@Override
		public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
			if (event.key() == InputConstants.KEY_BACKSPACE || event.keycode() == InputConstants.KEYCODE_BACKSPACE) {
				GloamSettings.setEnabled("performance.stats_hud", !GloamSettings.isEnabled("performance.stats_hud", false));
				((GloamConfigScreen) parent).refreshFeatureButtons();
				if (preview != null) preview.updateSize();
				return true;
			}
			if (event.key() == InputConstants.KEY_G || event.keycode() == 71 || event.keycode() == 103) {
				GloamSettings.setEnabled("hud.editor.grid", !GloamSettings.isEnabled("hud.editor.grid", false));
				return true;
			}
			return super.keyPressed(event);
		}

		@Override
		public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
			if (preview != null && preview.isMouseOver(mouseX, mouseY)) {
				if (InputConstants.isKeyDown(InputConstants.KEY_LCONTROL)
						|| InputConstants.isKeyDown(InputConstants.KEY_RCONTROL)) {
					float scale = GloamHud.scale();
					GloamHud.setScale(Math.max(0.1f, Math.min(20.0f, scale * (verticalAmount > 0 ? 1.1f : 0.9f))));
					preview.updateSize();
					preview.setX(Math.min(preview.getX(), width - preview.getWidth()));
					preview.setY(Math.min(preview.getY(), height - 40 - preview.getHeight()));
					GloamHud.setPosition(preview.getX(), preview.getY());
					GloamHud.savePosition();
					return true;
				}
			}
			return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
		}

		@Override
		public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
			if (preview != null && event.button() == 1 && preview.isMouseOver(event.x(), event.y())) {
				draggingPreview = true;
				dragOriginX = preview.getX();
				dragOriginY = preview.getY();
				dragDistanceX = 0;
				dragDistanceY = 0;
				setDragging(true);
				setFocused(preview);
				return true;
			}
			return super.mouseClicked(event, doubleClick);
		}

		@Override
		public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
			if (!draggingPreview) return super.mouseDragged(event, dragX, dragY);
			dragDistanceX += dragX;
			dragDistanceY += dragY;
			int newX = dragOriginX + (int) Math.round(dragDistanceX);
			int newY = dragOriginY + (int) Math.round(dragDistanceY);
			if (GloamSettings.isEnabled("hud.editor.grid", false)) {
				newX = Math.round(newX / 20.0f) * 20;
				newY = Math.round(newY / 20.0f) * 20;
			}
			preview.setX(Math.max(0, Math.min(width - preview.getWidth(), newX)));
			preview.setY(Math.max(0, Math.min(height - 40 - preview.getHeight(), newY)));
			GloamHud.setPosition(preview.getX(), preview.getY());
			return true;
		}

		@Override
		public boolean mouseReleased(MouseButtonEvent event) {
			if (draggingPreview) {
				draggingPreview = false;
				setDragging(false);
				GloamHud.savePosition();
				return true;
			}
			return super.mouseReleased(event);
		}

		private final class FpsPreview extends AbstractWidget {
			private FpsPreview() {
				super(GloamHud.x(), GloamHud.y(), 72, 18, Component.literal("HUD preview"));
				updateSize();
			}

			private void updateSize() {
				float scale = GloamHud.scale();
				setSize(Math.max(12, Math.round(GloamHud.contentWidth(GloamHudEditorScreen.this.font) * scale)),
						Math.max(10, Math.round(GloamHud.contentHeight(GloamHudEditorScreen.this.font) * scale)));
			}

			@Override
			protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
				updateSize();
				GloamHud.render(graphics);
				graphics.outline(getX() - 3, getY() - 3, getWidth() + 6, getHeight() + 6, PURPLE);
			}

			@Override
			public void updateWidgetNarration(NarrationElementOutput narration) {
				defaultButtonNarrationText(narration);
			}
		}
	}
}
