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
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class GloamConfigScreen extends Screen {
	private static final int PURPLE = 0xFF51205E;
	private static final int PURPLE_HOVER = 0xFF642A72;
	private static final int DISABLED = 0xFF151418;
	private static final int DISABLED_HOVER = 0xFF211E24;
	private static final int TEXT = 0xFFF4EFF5;
	private static final int MUTED = 0xFFB8B1BC;
	private static final Map<Integer, int[][]> CORNER_COVERAGE = new HashMap<>();
	private static final List<Group> GROUPS = List.of(
			new Group("Dungeons", List.of()),
			new Group("Clear", List.of()),
			new Group("F7/M7 Boss", List.of()),
			new Group("Skyblock", List.of()),
			new Group("Inventory", List.of()),
			new Group("Render", List.of()),
			new Group("M4", List.of()),
			new Group("Performance", List.of(
					new Feature("performance.show_fps", "Show FPS", false, List.of(
							new ColorSetting("performance.show_fps.text_color", "Text color")
					))
			))
	);

	private final Screen parent;
	private final List<GroupControl> groupControls = new ArrayList<>();
	private Feature expandedFeature;
	private Feature dropdownFeature;
	private ColorSetting expandedColorSetting;
	private ColorSetting dropdownColorSetting;
	private float featureProgress;
	private float colorProgress;
	private long lastAnimationNanos = System.nanoTime();
	private String searchQuery = "";
	private EditBox searchBox;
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
		int gap = 8;
		int margin = 16;
		int widestCategory = GROUPS.stream().mapToInt(this::categoryWidth).max().orElse(80);
		int columns = Math.min(6, Math.max(1, (width - margin * 2 + gap) / (widestCategory + gap)));
		int cellWidth = (width - margin * 2 - gap * (columns - 1)) / columns;
		int cardTop = 13;
		int defaultY = cardTop;
		int rowHeight = 0;
		for (int i = 0; i < GROUPS.size(); i++) {
			Group group = GROUPS.get(i);
			int cardWidth = categoryWidth(group);
			int column = i % columns;
			if (i > 0 && column == 0) {
				defaultY += rowHeight + 14;
				rowHeight = 0;
			}
			int x = margin + column * (cellWidth + gap) + (cellWidth - cardWidth) / 2;
			int y = defaultY;
			String key = categoryPositionKey(GROUPS.get(i));
			x = parseInt(GloamSettings.getString(key + ".x", Integer.toString(x)), x);
			y = parseInt(GloamSettings.getString(key + ".y", Integer.toString(y)), y);
			groupControls.add(addGroup(group, x, y, cardWidth));
			rowHeight = Math.max(rowHeight, 20 + group.features.size() * 20);
		}

		int searchWidth = Math.min(130, width - 170);
		int footerGroupWidth = searchWidth + 6 + 74;
		int footerGroupX = (width - footerGroupWidth) / 2;
		searchBox = new EditBox(font, footerGroupX, height - 29, searchWidth, 18, Component.literal("Search features"));
		searchBox.setHint(Component.literal("Search..."));
		searchBox.setValue(searchQuery);
		searchBox.setResponder(this::filterFeatures);
		addRenderableWidget(searchBox);
		filterFeatures(searchQuery);

		addRenderableWidget(new MenuButton(footerGroupX + searchWidth + 6, height - 29, 74, 18, "Edit HUDs", DISABLED,
				() -> minecraft.gui.setScreen(new GloamHudEditorScreen(this)), true, false));
		layoutFeatureGroups();
	}

	private GroupControl addGroup(Group group, int x, int y, int cardWidth) {
		MenuButton heading = new MenuButton(x, y, cardWidth, 20, group.name, 0xFF111013, null, true, false,
				true, group.features.isEmpty());
		addRenderableWidget(heading);
		int rowY = y + 20;
		List<FeatureControl> controls = new ArrayList<>();
		for (int i = 0; i < group.features.size(); i++) {
			Feature feature = group.features.get(i);
			boolean lastFeature = i == group.features.size() - 1;
			boolean hasSettings = !feature.colorSettings.isEmpty();
			MenuButton button = new MenuButton(x, rowY, cardWidth, 20, feature.name,
					featureColor(feature), null, false, hasSettings, false, lastFeature);
			List<ColorControl> colorControls = new ArrayList<>();
			for (int j = 0; j < feature.colorSettings.size(); j++) {
				ColorSetting setting = feature.colorSettings.get(j);
				boolean lastSetting = j == feature.colorSettings.size() - 1;
				MenuButton settingButton = new MenuButton(x, rowY + 20, cardWidth, 18, setting.name,
						DISABLED_HOVER, null, false, true, false, false);
				settingButton.setSwatchColor(parseColor(GloamSettings.getString(setting.key, "#71327C")));
				ColorPickerWidget picker = new ColorPickerWidget(x, rowY + 38, cardWidth, 72, setting,
						() -> settingButton.setSwatchColor(parseColor(GloamSettings.getString(setting.key, "#71327C"))));
				ColorControl colorControl = new ColorControl(setting, settingButton, picker, lastSetting);
				settingButton.setRightAction(() -> setExpandedColorSetting(setting));
				colorControls.add(colorControl);
				addRenderableWidget(settingButton);
				addRenderableWidget(picker);
			}
			FeatureControl control = new FeatureControl(feature, button, colorControls, lastFeature);
			button.setAction(() -> {
				boolean next = !GloamSettings.isEnabled(feature.key, feature.defaultValue);
				GloamSettings.setEnabled(feature.key, next);
				control.refresh();
			});
			if (hasSettings) button.setRightAction(() -> setExpandedFeature(feature));
			controls.add(control);
			addRenderableWidget(button);
			rowY += 20;
		}
		return new GroupControl(group, heading, controls);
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

	private int categoryWidth(Group group) {
		int needed = Math.max(58, font.width(group.name) + 20);
		for (Feature feature : group.features) {
			needed = Math.max(needed, font.width(feature.name) + (feature.colorSettings.isEmpty() ? 20 : 38));
			for (ColorSetting setting : feature.colorSettings) {
				needed = Math.max(needed, font.width(setting.name) + 40);
			}
		}
		return Math.min(138, needed);
	}

	private int featureColor(Feature feature) {
		return GloamSettings.isEnabled(feature.key, feature.defaultValue) ? PURPLE : DISABLED;
	}

	private void refreshFeatureButtons() {
		for (GroupControl group : groupControls) {
			for (FeatureControl feature : group.features) feature.refresh();
		}
	}

	private void setExpandedFeature(Feature feature) {
		if (expandedFeature != null && expandedFeature.key.equals(feature.key)) {
			expandedFeature = null;
			expandedColorSetting = null;
		} else {
			expandedFeature = feature;
			dropdownFeature = feature;
			expandedColorSetting = null;
			dropdownColorSetting = null;
		}
		rebuildWidgets();
	}

	private void setExpandedColorSetting(ColorSetting setting) {
		if (expandedColorSetting != null && expandedColorSetting.key.equals(setting.key)) {
			expandedColorSetting = null;
		} else {
			expandedColorSetting = setting;
			dropdownColorSetting = setting;
		}
	}

	private void updateDropdownAnimation() {
		long now = System.nanoTime();
		float elapsed = Math.min(0.05f, (now - lastAnimationNanos) / 1_000_000_000.0f);
		lastAnimationNanos = now;
		float featureTarget = expandedFeature == null ? 0.0f : 1.0f;
		float colorTarget = expandedColorSetting == null || expandedFeature == null ? 0.0f : 1.0f;
		float step = Math.min(1.0f, elapsed * 14.0f);
		featureProgress += (featureTarget - featureProgress) * step;
		colorProgress += (colorTarget - colorProgress) * step;
		if (Math.abs(featureTarget - featureProgress) < 0.01f) featureProgress = featureTarget;
		if (Math.abs(colorTarget - colorProgress) < 0.01f) colorProgress = colorTarget;
		layoutFeatureGroups();
		if (featureProgress == 0.0f && expandedFeature == null) dropdownFeature = null;
		if (colorProgress == 0.0f && expandedColorSetting == null) dropdownColorSetting = null;
	}

	private void layoutFeatureGroups() {
		for (GroupControl group : groupControls) {
			int rowY = group.heading.getY() + group.heading.getHeight();
			for (FeatureControl control : group.features) {
				control.button.setX(group.heading.getX());
				control.button.setY(rowY);
				boolean expanded = dropdownFeature != null && control.feature.key.equals(dropdownFeature.key);
				control.button.setExpanded(expanded && expandedFeature != null);
				int optionHeight = expanded ? Math.round(18 * featureProgress) : 0;
				int totalSettingsHeight = 0;
				for (ColorControl colorControl : control.colorSettings) {
					boolean colorExpanded = dropdownColorSetting != null && colorControl.setting.key.equals(dropdownColorSetting.key);
					int pickerHeight = expanded && colorExpanded ? Math.round(72 * colorProgress) : 0;
					totalSettingsHeight += optionHeight + pickerHeight;
				}
				control.button.setRoundBottom(control.lastInGroup && totalSettingsHeight == 0);
				rowY += 20;
				for (ColorControl colorControl : control.colorSettings) {
					colorControl.button.setX(group.heading.getX());
					boolean colorExpanded = expanded && dropdownColorSetting != null && colorControl.setting.key.equals(dropdownColorSetting.key);
					int pickerHeight = colorExpanded ? Math.round(72 * colorProgress) : 0;
					colorControl.button.setY(rowY);
					colorControl.button.setHeight(optionHeight);
					colorControl.button.setRoundBottom(false);
					colorControl.button.setExpanded(colorExpanded && expandedColorSetting != null);
					colorControl.button.visible = control.button.visible && optionHeight > 0;
					rowY += optionHeight;
					colorControl.picker.setX(group.heading.getX());
					colorControl.picker.setY(rowY);
					colorControl.picker.setHeight(pickerHeight);
					colorControl.picker.visible = control.button.visible && pickerHeight > 0;
					rowY += pickerHeight;
				}
			}
		}
	}

	private static String colorKey(ColorSetting setting) {
		return setting.key;
	}

	static int parseColor(String hex) {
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
				control.button.visible = normalized.isEmpty() || control.feature.name.toLowerCase(Locale.ROOT).contains(normalized);
			}
		}
		layoutFeatureGroups();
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
		int groupHeight = 20 + draggingCategory.features.size() * 20;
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
			draggingCategory = null;
			setDragging(false);
			GloamSettings.save();
			return true;
		}
		return super.mouseReleased(event);
	}

	@Override
	public void onClose() {
		if (minecraft != null) minecraft.gui.setScreen(parent);
	}

	private record Feature(String key, String name, boolean defaultValue, List<ColorSetting> colorSettings) {
		private Feature(String key, String name, boolean defaultValue) {
			this(key, name, defaultValue, List.of());
		}
	}
	private record ColorSetting(String key, String name) {}
	private record Group(String name, List<Feature> features) {}
	private record GroupControl(Group group, MenuButton heading, List<FeatureControl> features) {}

	private static final class ColorPickerWidget extends AbstractWidget {
		private static final int COLUMNS = 24;
		private static final int ROWS = 12;
		private static final int GRID_HEIGHT = 42;
		private final ColorSetting setting;
		private final net.minecraft.client.gui.Font font;
		private final Runnable colorChanged;
		private float hue;
		private float saturation;
		private float brightness;
		private String currentHex;
		private long lastSaveNanos;

		private ColorPickerWidget(int x, int y, int width, int height, ColorSetting setting, Runnable colorChanged) {
			super(x, y, width, height, Component.literal(setting.name + " color picker"));
			this.setting = setting;
			this.font = Minecraft.getInstance().font;
			this.colorChanged = colorChanged;
			this.currentHex = GloamSettings.getString(colorKey(setting), "#71327C");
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

			int gridX = getX() + 6;
			int gridY = getY() + 5;
			int gridWidth = getWidth() - 29;
			int hueX = getX() + getWidth() - 17;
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
				graphics.fill(hueX, top, hueX + 10, bottom, Color.HSBtoRGB(row / 32.0f, 1.0f, 1.0f));
			}
			graphics.outline(hueX, gridY, 10, GRID_HEIGHT, 0xFF09090B);

			int selectedX = gridX + Math.round(saturation * (gridWidth - 1));
			int selectedY = gridY + Math.round((1.0f - brightness) * (GRID_HEIGHT - 1));
			graphics.outline(selectedX - 3, selectedY - 3, 7, 7, 0xFF09090B);
			graphics.outline(selectedX - 2, selectedY - 2, 5, 5, 0xFFFFFFFF);

			graphics.text(font, currentHex, getX() + 7, getY() + 52, TEXT);
			graphics.fill(getX() + getWidth() - 21, getY() + 50, getX() + getWidth() - 8, getY() + 63, parseColor(currentHex));
			graphics.outline(getX() + getWidth() - 21, getY() + 50, 13, 13, 0xFFB8B1BC);
			graphics.disableScissor();
		}

		private void updateColorAt(double mouseX, double mouseY, boolean saveImmediately) {
			int gridX = getX() + 6;
			int gridY = getY() + 5;
			int gridWidth = getWidth() - 29;
			if (mouseY >= gridY && mouseY < gridY + GRID_HEIGHT && mouseX >= gridX && mouseX < gridX + gridWidth) {
				saturation = clamp01((float) ((mouseX - gridX) / gridWidth));
				brightness = 1.0f - clamp01((float) ((mouseY - gridY) / GRID_HEIGHT));
			} else if (mouseY >= gridY && mouseY < gridY + GRID_HEIGHT && mouseX >= getX() + getWidth() - 17) {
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
		private final List<ColorControl> colorSettings;
		private final boolean lastInGroup;

		private FeatureControl(Feature feature, MenuButton button, List<ColorControl> colorSettings, boolean lastInGroup) {
			this.feature = feature;
			this.button = button;
			this.colorSettings = colorSettings;
			this.lastInGroup = lastInGroup;
		}

		private void refresh() {
			button.setBaseColor(featureColor(feature));
		}
	}

	private record ColorControl(ColorSetting setting, MenuButton button, ColorPickerWidget picker, boolean lastInFeature) {}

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
			int textY = getY() + (getHeight() - 9) / 2;
			if (centered) {
				graphics.centeredText(font, getMessage(), getX() + getWidth() / 2, textY, TEXT);
			} else {
				graphics.text(font, getMessage(), getX() + 7, textY, TEXT);
				if (swatchColor != 0) {
					int swatchX = getX() + getWidth() - (showPlus ? 31 : 18);
					graphics.fill(swatchX, textY - 1, swatchX + 11, textY + 10, swatchColor);
					graphics.outline(swatchX, textY - 1, 11, 11, 0xFF17161A);
				}
				if (showPlus) graphics.text(font, expanded ? "-" : "+", getX() + getWidth() - 11, textY, MUTED);
			}
			if (clipContent) graphics.disableScissor();
		}

		private static void drawCardSegment(GuiGraphicsExtractor graphics, int x, int y, int width, int height,
				int radius, int color, boolean roundTop, boolean roundBottom) {
			radius = Math.min(height / 3, width / 2);
			int topInset = roundTop ? radius : 0;
			int bottomInset = roundBottom ? radius : 0;
			graphics.fill(x, y + topInset, x + width, y + height - bottomInset, color);
			if (radius == 0) return;
			if (roundTop) {
				for (int row = 0; row < radius; row++) {
					graphics.fill(x + radius, y + row, x + width - radius, y + row + 1, color);
				}
				drawRoundedCorner(graphics, x, y, radius, color, false, false);
				drawRoundedCorner(graphics, x + width - radius, y, radius, color, true, false);
			}
			if (roundBottom) {
				for (int row = 0; row < radius; row++) {
					graphics.fill(x + radius, y + height - row - 1, x + width - radius, y + height - row, color);
				}
				drawRoundedCorner(graphics, x, y + height - radius, radius, color, false, true);
				drawRoundedCorner(graphics, x + width - radius, y + height - radius, radius, color, true, true);
			}
		}

		private static void drawRoundedCorner(GuiGraphicsExtractor graphics, int x, int y, int radius, int color,
				boolean flipX, boolean flipY) {
			int[][] coverage = CORNER_COVERAGE.computeIfAbsent(radius, MenuButton::createCornerCoverage);
			for (int pixelY = 0; pixelY < radius; pixelY++) {
				for (int pixelX = 0; pixelX < radius; pixelX++) {
					int pixelCoverage = coverage[pixelY][pixelX];
					if (pixelCoverage < 128) continue;
					int px = flipX ? x + radius - pixelX - 1 : x + pixelX;
					int py = flipY ? y + radius - pixelY - 1 : y + pixelY;
					graphics.fill(px, py, px + 1, py + 1, color);
				}
			}
		}

		private static int[][] createCornerCoverage(int radius) {
			final int samples = 8;
			int[][] coverage = new int[radius][radius];
			for (int pixelY = 0; pixelY < radius; pixelY++) {
				for (int pixelX = 0; pixelX < radius; pixelX++) {
					int covered = 0;
					for (int sampleY = 0; sampleY < samples; sampleY++) {
						double dy = pixelY + (sampleY + 0.5) / samples - radius;
						for (int sampleX = 0; sampleX < samples; sampleX++) {
							double dx = pixelX + (sampleX + 0.5) / samples - radius;
							if (dx * dx + dy * dy <= radius * radius) covered++;
						}
					}
					coverage[pixelY][pixelX] = covered * 255 / (samples * samples);
				}
			}
			return coverage;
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
			graphics.text(font, "G: toggle grid and snapping  |  Backspace: hide/show", 12, height - 30, MUTED);
			super.extractRenderState(graphics, mouseX, mouseY, delta);
		}

		@Override
		public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
			if (event.key() == InputConstants.KEY_BACKSPACE || event.keycode() == InputConstants.KEYCODE_BACKSPACE) {
				GloamSettings.setEnabled("performance.show_fps", !GloamSettings.isEnabled("performance.show_fps", false));
				((GloamConfigScreen) parent).refreshFeatureButtons();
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
				String label = "FPS: " + Minecraft.getInstance().getFps();
				setSize(Math.max(12, Math.round((GloamHudEditorScreen.this.font.width(label) + 2) * scale)),
						Math.max(10, Math.round((GloamHudEditorScreen.this.font.lineHeight + 2) * scale)));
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
