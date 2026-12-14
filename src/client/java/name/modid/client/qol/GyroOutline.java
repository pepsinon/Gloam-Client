package name.modid.client.qol;

import net.minecraft.client.Minecraft;

public class GyroOutline {
    private static boolean enabled = false;
    private static int x = 10;
    private static int y = 110;
    private static float scale = 1.0f;
    private static int rangeColor = 0xFFFFFF;
    private static boolean pulseEffect = false;
    private static boolean showCenterPoint = false;

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; }
    public static int getX() { return x; }
    public static void setX(int v) { x = v; }
    public static int getY() { return y; }
    public static void setY(int v) { y = v; }
    public static float getScale() { return scale; }
    public static void setScale(float v) { scale = v; }
    public static int getRangeColor() { return rangeColor; }
    public static void setRangeColor(int v) { rangeColor = v; }
    public static boolean isPulseEffect() { return pulseEffect; }
    public static void setPulseEffect(boolean v) { pulseEffect = v; }
    public static boolean isShowCenterPoint() { return showCenterPoint; }
    public static void setShowCenterPoint(boolean v) { showCenterPoint = v; }

    public static void render(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        if (!enabled) return;
        Minecraft mc = Minecraft.getInstance();
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        graphics.text(mc.font, "Gyro Outline: Active", 0, 0, rangeColor);
        graphics.pose().popMatrix();
    }
}
