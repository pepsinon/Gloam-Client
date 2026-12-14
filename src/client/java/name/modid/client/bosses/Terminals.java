package name.modid.client.bosses;

import net.minecraft.client.Minecraft;

public class Terminals {
    private static boolean enabled = false;
    private static int x = 10;
    private static int y = 80;
    private static float scale = 1.0f;
    private static int nextTerminalColor = 0xFF00FF00;
    private static boolean soundOnComplete = true;

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; }
    public static int getX() { return x; }
    public static void setX(int v) { x = v; }
    public static int getY() { return y; }
    public static void setY(int v) { y = v; }
    public static float getScale() { return scale; }
    public static void setScale(float v) { scale = v; }
    public static int getNextTerminalColor() { return nextTerminalColor; }
    public static void setNextTerminalColor(int v) { nextTerminalColor = v; }
    public static boolean isSoundOnComplete() { return soundOnComplete; }
    public static void setSoundOnComplete(boolean v) { soundOnComplete = v; }

    public static void render(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        if (!enabled) return;
        Minecraft mc = Minecraft.getInstance();
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        graphics.text(mc.font, "Terminals: Active", 0, 0, nextTerminalColor);
        graphics.pose().popMatrix();
    }
}
