package name.modid.client.qol;

import net.minecraft.client.Minecraft;

public class EtherwarpOutline {
    private static boolean enabled = false;
    private static int x = 10;
    private static int y = 80;
    private static float scale = 1.0f;
    private static int outlineColor = 0xFFFFFF;
    private static boolean onlyWhenHolding = true;

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; }
    public static int getX() { return x; }
    public static void setX(int v) { x = v; }
    public static int getY() { return y; }
    public static void setY(int v) { y = v; }
    public static float getScale() { return scale; }
    public static void setScale(float v) { scale = v; }
    public static int getOutlineColor() { return outlineColor; }
    public static void setOutlineColor(int v) { outlineColor = v; }
    public static boolean isOnlyWhenHolding() { return onlyWhenHolding; }
    public static void setOnlyWhenHolding(boolean v) { onlyWhenHolding = v; }

    public static void render(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        if (!enabled) return;
        Minecraft mc = Minecraft.getInstance();
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        graphics.text(mc.font, "Etherwarp Outline: Active", 0, 0, outlineColor);
        graphics.pose().popMatrix();
    }
}
