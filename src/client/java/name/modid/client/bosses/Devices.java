package name.modid.client.bosses;

import net.minecraft.client.Minecraft;

public class Devices {
    private static boolean enabled = false;
    private static int x = 10;
    private static int y = 110;
    private static float scale = 1.0f;
    private static boolean cooldownTimer = true;
    private static boolean showRemainingUses = true;

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; }
    public static int getX() { return x; }
    public static void setX(int v) { x = v; }
    public static int getY() { return y; }
    public static void setY(int v) { y = v; }
    public static float getScale() { return scale; }
    public static void setScale(float v) { scale = v; }
    public static boolean isCooldownTimer() { return cooldownTimer; }
    public static void setCooldownTimer(boolean v) { cooldownTimer = v; }
    public static boolean isShowRemainingUses() { return showRemainingUses; }
    public static void setShowRemainingUses(boolean v) { showRemainingUses = v; }

    public static void render(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        if (!enabled) return;
        Minecraft mc = Minecraft.getInstance();
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        graphics.text(mc.font, "Devices: Active", 0, 0, 0xFFFFFF);
        graphics.pose().popMatrix();
    }
}
