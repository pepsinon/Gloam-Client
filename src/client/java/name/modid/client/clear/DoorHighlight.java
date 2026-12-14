package name.modid.client.clear;

import net.minecraft.client.Minecraft;

public class DoorHighlight {
    private static boolean enabled = false;
    private static int x = 10;
    private static int y = 110;
    private static float scale = 1.0f;
    private static int doorColor = 0xFFFF0000;
    private static boolean highlightLocked = true;

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; }
    public static int getX() { return x; }
    public static void setX(int v) { x = v; }
    public static int getY() { return y; }
    public static void setY(int v) { y = v; }
    public static float getScale() { return scale; }
    public static void setScale(float v) { scale = v; }
    public static int getDoorColor() { return doorColor; }
    public static void setDoorColor(int v) { doorColor = v; }
    public static boolean isHighlightLocked() { return highlightLocked; }
    public static void setHighlightLocked(boolean v) { highlightLocked = v; }

    public static void render(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        if (!enabled) return;
        Minecraft mc = Minecraft.getInstance();
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        graphics.text(mc.font, "Door Highlight: Active", 0, 0, doorColor);
        graphics.pose().popMatrix();
    }
}
