package name.modid.client.bosses;

import net.minecraft.client.Minecraft;

public class MelodyMessage {
    private static boolean enabled = false;
    private static int x = 10;
    private static int y = 140;
    private static float scale = 1.0f;
    private static int chatColor = 0xFFFFFF;
    private static boolean soundAlert = true;
    private static boolean showInActionBar = false;

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; }
    public static int getX() { return x; }
    public static void setX(int v) { x = v; }
    public static int getY() { return y; }
    public static void setY(int v) { y = v; }
    public static float getScale() { return scale; }
    public static void setScale(float v) { scale = v; }
    public static int getChatColor() { return chatColor; }
    public static void setChatColor(int v) { chatColor = v; }
    public static boolean isSoundAlert() { return soundAlert; }
    public static void setSoundAlert(boolean v) { soundAlert = v; }
    public static boolean isShowInActionBar() { return showInActionBar; }
    public static void setShowInActionBar(boolean v) { showInActionBar = v; }

    public static void render(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        if (!enabled) return;
        Minecraft mc = Minecraft.getInstance();
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        graphics.text(mc.font, "Melody: Active", 0, 0, chatColor);
        graphics.pose().popMatrix();
    }
}
