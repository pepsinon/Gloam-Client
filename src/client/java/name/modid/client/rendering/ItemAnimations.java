package name.modid.client.rendering;

public class ItemAnimations {
    private static boolean enabled = false;
    private static String animationType = "Bob";
    private static double speed = 1.0;

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; }
    public static String getAnimationType() { return animationType; }
    public static void setAnimationType(String v) { animationType = v; }
    public static double getSpeed() { return speed; }
    public static void setSpeed(double v) { speed = v; }

    public static void render(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        if (!enabled) return;
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        graphics.pose().pushMatrix();
        graphics.pose().translate(10, 10);
        graphics.text(mc.font, "Item Animations: " + animationType, 0, 0, 0xFFFFFF);
        graphics.pose().popMatrix();
    }
}
