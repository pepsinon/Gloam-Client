package name.modid.client.bosses;

import net.minecraft.client.Minecraft;

public class SpringBoots {
    private static boolean enabled = false;
    private static int x = 10;
    private static int y = 170;
    private static float scale = 1.0f;
    private static int chargeColor = 0xFFFFFF;
    private static boolean showChargePercent = true;
    private static boolean showJumpHeight = true;

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; }
    public static int getX() { return x; }
    public static void setX(int v) { x = v; }
    public static int getY() { return y; }
    public static void setY(int v) { y = v; }
    public static float getScale() { return scale; }
    public static void setScale(float v) { scale = v; }
    public static int getChargeColor() { return chargeColor; }
    public static void setChargeColor(int v) { chargeColor = v; }
    public static boolean isShowChargePercent() { return showChargePercent; }
    public static void setShowChargePercent(boolean v) { showChargePercent = v; }
    public static boolean isShowJumpHeight() { return showJumpHeight; }
    public static void setShowJumpHeight(boolean v) { showJumpHeight = v; }

    public static void render(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        if (!enabled) return;
        Minecraft mc = Minecraft.getInstance();
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        if (showChargePercent) {
            graphics.text(mc.font, "Spring Boots: 100%", 0, 0, chargeColor);
        }
        if (showJumpHeight) {
            graphics.text(mc.font, "Jump: +3.25 blocks", 0, 10, chargeColor);
        }
        graphics.pose().popMatrix();
    }
}
