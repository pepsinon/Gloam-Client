package name.modid.client.dungeons;

import net.minecraft.client.Minecraft;

public class BossBar {
    private static boolean enabled = false;
    private static int x = 100;
    private static int y = 50;
    private static float scale = 1.0f;
    private static int barColor = 0xFF51205E;
    private static int healthColor = 0xFF00FF00;
    private static boolean hideDefault = false;
    private static boolean showPercentage = true;
    private static boolean showName = true;

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; }
    public static int getX() { return x; }
    public static void setX(int v) { x = v; }
    public static int getY() { return y; }
    public static void setY(int v) { y = v; }
    public static float getScale() { return scale; }
    public static void setScale(float v) { scale = v; }
    public static int getBarColor() { return barColor; }
    public static void setBarColor(int v) { barColor = v; }
    public static int getHealthColor() { return healthColor; }
    public static void setHealthColor(int v) { healthColor = v; }
    public static boolean isHideDefault() { return hideDefault; }
    public static void setHideDefault(boolean v) { hideDefault = v; }
    public static boolean isShowPercentage() { return showPercentage; }
    public static void setShowPercentage(boolean v) { showPercentage = v; }
    public static boolean isShowName() { return showName; }
    public static void setShowName(boolean v) { showName = v; }

    public static void render(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        if (!enabled) return;
        Minecraft mc = Minecraft.getInstance();
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        graphics.text(mc.font, "Boss Bar", 0, 0, barColor);
        graphics.pose().popMatrix();
    }
}
