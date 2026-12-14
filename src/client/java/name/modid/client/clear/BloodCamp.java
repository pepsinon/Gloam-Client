package name.modid.client.clear;

import net.minecraft.client.Minecraft;

public class BloodCamp {
    private static boolean enabled = false;
    private static int x = 10;
    private static int y = 140;
    private static float scale = 1.0f;
    private static int eventColor = 0xFFFF5500;
    private static boolean alertSound = true;
    private static boolean timeRemaining = true;
    private static boolean hideCompleted = true;
    private static boolean showBossHP = true;

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; }
    public static int getX() { return x; }
    public static void setX(int v) { x = v; }
    public static int getY() { return y; }
    public static void setY(int v) { y = v; }
    public static float getScale() { return scale; }
    public static void setScale(float v) { scale = v; }
    public static int getEventColor() { return eventColor; }
    public static void setEventColor(int v) { eventColor = v; }
    public static boolean isAlertSound() { return alertSound; }
    public static void setAlertSound(boolean v) { alertSound = v; }
    public static boolean isTimeRemaining() { return timeRemaining; }
    public static void setTimeRemaining(boolean v) { timeRemaining = v; }
    public static boolean isHideCompleted() { return hideCompleted; }
    public static void setHideCompleted(boolean v) { hideCompleted = v; }
    public static boolean isShowBossHP() { return showBossHP; }
    public static void setShowBossHP(boolean v) { showBossHP = v; }

    public static void render(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        if (!enabled) return;
        Minecraft mc = Minecraft.getInstance();
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        graphics.text(mc.font, "Blood Camp: Active", 0, 0, eventColor);
        graphics.pose().popMatrix();
    }
}
