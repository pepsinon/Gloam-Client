package name.modid.client.dungeons;

import net.minecraft.client.Minecraft;

public class LividSolver {
    private static boolean enabled = false;
    private static int x = 10;
    private static int y = 80;
    private static float scale = 1.0f;
    private static int safeZoneColor = 0xFF00FF00;
    private static int phaseIndicatorColor = 0xFFFFFF;
    private static boolean arrowToggle = true;
    private static int nextPhaseWarning = 3;
    private static boolean soundOnPhaseChange = true;

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; }
    public static int getX() { return x; }
    public static void setX(int v) { x = v; }
    public static int getY() { return y; }
    public static void setY(int v) { y = v; }
    public static float getScale() { return scale; }
    public static void setScale(float v) { scale = v; }
    public static int getSafeZoneColor() { return safeZoneColor; }
    public static void setSafeZoneColor(int v) { safeZoneColor = v; }
    public static int getPhaseIndicatorColor() { return phaseIndicatorColor; }
    public static void setPhaseIndicatorColor(int v) { phaseIndicatorColor = v; }
    public static boolean isArrowToggle() { return arrowToggle; }
    public static void setArrowToggle(boolean v) { arrowToggle = v; }
    public static int getNextPhaseWarning() { return nextPhaseWarning; }
    public static void setNextPhaseWarning(int v) { nextPhaseWarning = v; }
    public static boolean isSoundOnPhaseChange() { return soundOnPhaseChange; }
    public static void setSoundOnPhaseChange(boolean v) { soundOnPhaseChange = v; }

    public static void render(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        if (!enabled) return;
        Minecraft mc = Minecraft.getInstance();
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        graphics.text(mc.font, "Livid Phase: 1", 0, 0, phaseIndicatorColor);
        graphics.text(mc.font, "Safe Zone: " + safeZoneColor, 0, 10, safeZoneColor);
        graphics.pose().popMatrix();
    }
}
