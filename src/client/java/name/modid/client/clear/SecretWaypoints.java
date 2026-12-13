package name.modid.client.clear;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

public class SecretWaypoints {
    private static boolean enabled = false;
    private static int x = 10;
    private static int y = 80;
    private static float scale = 1.0f;
    private static int waypointColor = 0xFFFF00FF;
    private static boolean soundOnDiscovery = true;
    private static boolean hideAfterVisiting = true;
    private static int maxDistance = 64;

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; }
    public static int getX() { return x; }
    public static void setX(int v) { x = v; }
    public static int getY() { return y; }
    public static void setY(int v) { y = v; }
    public static float getScale() { return scale; }
    public static void setScale(float v) { scale = v; }
    public static int getWaypointColor() { return waypointColor; }
    public static void setWaypointColor(int v) { waypointColor = v; }
    public static boolean isSoundOnDiscovery() { return soundOnDiscovery; }
    public static void setSoundOnDiscovery(boolean v) { soundOnDiscovery = v; }
    public static boolean isHideAfterVisiting() { return hideAfterVisiting; }
    public static void setHideAfterVisiting(boolean v) { hideAfterVisiting = v; }
    public static int getMaxDistance() { return maxDistance; }
    public static void setMaxDistance(int v) { maxDistance = v; }

    public static void render(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        if (!enabled) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        graphics.text(mc.font, "Secret Waypoints: Active", 0, 0, waypointColor);
        graphics.pose().popMatrix();
    }
}
