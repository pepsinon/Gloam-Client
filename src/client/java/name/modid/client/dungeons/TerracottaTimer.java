package name.modid.client.dungeons;

import net.minecraft.client.Minecraft;

public class TerracottaTimer {
    private static boolean enabled = false;
    private static int x = 10;
    private static int y = 110;
    private static float scale = 1.0f;
    private static int timerColor = 0xFFFFFF;
    private static boolean soundAlert = true;
    private static boolean autoStart = true;
    private static int warningThreshold = 3;
    private static long endTime = 0;

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; }
    public static int getX() { return x; }
    public static void setX(int v) { x = v; }
    public static int getY() { return y; }
    public static void setY(int v) { y = v; }
    public static float getScale() { return scale; }
    public static void setScale(float v) { scale = v; }
    public static int getTimerColor() { return timerColor; }
    public static void setTimerColor(int v) { timerColor = v; }
    public static boolean isSoundAlert() { return soundAlert; }
    public static void setSoundAlert(boolean v) { soundAlert = v; }
    public static boolean isAutoStart() { return autoStart; }
    public static void setAutoStart(boolean v) { autoStart = v; }
    public static int getWarningThreshold() { return warningThreshold; }
    public static void setWarningThreshold(int v) { warningThreshold = v; }

    public static long getEndTime() { return endTime; }
    public static void setEndTime(long v) { endTime = v; }

    public static void render(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        if (!enabled) return;
        Minecraft mc = Minecraft.getInstance();
        long remaining = endTime - System.currentTimeMillis();
        if (remaining <= 0) {
            graphics.pose().pushMatrix();
            graphics.pose().translate(x, y);
            graphics.pose().scale(scale, scale);
            graphics.text(mc.font, "Terracotta Ready", 0, 0, timerColor);
            graphics.pose().popMatrix();
            return;
        }
        int seconds = (int)(remaining / 1000);
        int color = seconds <= warningThreshold ? 0xFFFF0000 : timerColor;
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        graphics.text(mc.font, "Terracotta: " + seconds + "s", 0, 0, color);
        graphics.pose().popMatrix();
    }
}
