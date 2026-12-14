package name.modid.client.rendering;

public class PackDisabler {
    private static boolean enabled = false;
    private static boolean autoDisableOnLoad = false;
    private static String packList = "";

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; }
    public static boolean isAutoDisableOnLoad() { return autoDisableOnLoad; }
    public static void setAutoDisableOnLoad(boolean v) { autoDisableOnLoad = v; }
    public static String getPackList() { return packList; }
    public static void setPackList(String v) { packList = v; }

    public static void render(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        if (!enabled) return;
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        graphics.pose().pushMatrix();
        graphics.pose().translate(10, 10);
        graphics.text(mc.font, "Pack Disabler", 0, 0, 0xFFFFFF);
        graphics.pose().popMatrix();
    }
}
