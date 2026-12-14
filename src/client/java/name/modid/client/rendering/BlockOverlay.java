package name.modid.client.rendering;

import net.minecraft.client.Minecraft;

public class BlockOverlay {
    private static boolean enabled = false;
    private static int x = 10;
    private static int y = 80;
    private static float scale = 1.0f;
    private static boolean ores = false;
    private static boolean chests = false;
    private static boolean spawners = false;
    private static int overlayColor = 0xFFFFFF;
    private static int outlineWidth = 2;
    private static boolean throughWalls = false;
    private static int maxDistance = 64;

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; }
    public static int getX() { return x; }
    public static void setX(int v) { x = v; }
    public static int getY() { return y; }
    public static void setY(int v) { y = v; }
    public static float getScale() { return scale; }
    public static void setScale(float v) { scale = v; }
    public static boolean isOres() { return ores; }
    public static void setOres(boolean v) { ores = v; }
    public static boolean isChests() { return chests; }
    public static void setChests(boolean v) { chests = v; }
    public static boolean isSpawners() { return spawners; }
    public static void setSpawners(boolean v) { spawners = v; }
    public static int getOverlayColor() { return overlayColor; }
    public static void setOverlayColor(int v) { overlayColor = v; }
    public static int getOutlineWidth() { return outlineWidth; }
    public static void setOutlineWidth(int v) { outlineWidth = v; }
    public static boolean isThroughWalls() { return throughWalls; }
    public static void setThroughWalls(boolean v) { throughWalls = v; }
    public static int getMaxDistance() { return maxDistance; }
    public static void setMaxDistance(int v) { maxDistance = v; }

    public static void render(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        if (!enabled) return;
        Minecraft mc = Minecraft.getInstance();
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        graphics.text(mc.font, "Block Overlay: Active", 0, 0, overlayColor);
        graphics.pose().popMatrix();
    }
}
