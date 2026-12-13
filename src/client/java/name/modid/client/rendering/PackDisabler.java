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
}
