package name.modid.client.inventory;

public class TooltipScroll {
    private static boolean enabled = false;
    private static double scrollSpeed = 4.0;
    private static boolean showItemID = false;

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; }
    public static double getScrollSpeed() { return scrollSpeed; }
    public static void setScrollSpeed(double v) { scrollSpeed = v; }
    public static boolean isShowItemID() { return showItemID; }
    public static void setShowItemID(boolean v) { showItemID = v; }
}
