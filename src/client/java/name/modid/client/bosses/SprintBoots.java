package name.modid.client.bosses;

public class SprintBoots {
    private static boolean enabled = false;
    private static int x = 10;
    private static int y = 170;
    private static float scale = 1.0f;
    private static int cooldownColor = 0xFFFFFF;
    private static boolean soundOnReady = true;
    private static boolean showDurationBar = true;

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; }
    public static int getX() { return x; }
    public static void setX(int v) { x = v; }
    public static int getY() { return y; }
    public static void setY(int v) { y = v; }
    public static float getScale() { return scale; }
    public static void setScale(float v) { scale = v; }
    public static int getCooldownColor() { return cooldownColor; }
    public static void setCooldownColor(int v) { cooldownColor = v; }
    public static boolean isSoundOnReady() { return soundOnReady; }
    public static void setSoundOnReady(boolean v) { soundOnReady = v; }
    public static boolean isShowDurationBar() { return showDurationBar; }
    public static void setShowDurationBar(boolean v) { showDurationBar = v; }

    public static void render(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        if (!enabled) return;
        Minecraft mc = Minecraft.getInstance();
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        graphics.text(mc.font, "Sprint Boots: Ready", 0, 0, cooldownColor);
        graphics.pose().popMatrix();
    }
}
