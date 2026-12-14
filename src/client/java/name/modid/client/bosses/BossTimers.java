package name.modid.client.bosses;

import net.minecraft.client.Minecraft;

public class BossTimers {
    private static boolean enabled = false;
    private static int x = 10;
    private static int y = 200;
    private static float scale = 1.0f;
    private static int timerColor = 0xFFFFFF;
    private static boolean phaseSound = true;
    private static boolean autoReset = true;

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
    public static boolean isPhaseSound() { return phaseSound; }
    public static void setPhaseSound(boolean v) { phaseSound = v; }
    public static boolean isAutoReset() { return autoReset; }
    public static void setAutoReset(boolean v) { autoReset = v; }

    public static void render(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        if (!enabled) return;
        Minecraft mc = Minecraft.getInstance();
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        graphics.text(mc.font, "Boss Timers: Active", 0, 0, timerColor);
        graphics.pose().popMatrix();
    }
}
