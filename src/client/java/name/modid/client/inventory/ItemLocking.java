package name.modid.client.inventory;

public class ItemLocking {
    private static boolean enabled = false;
    private static boolean confirmBeforeDrop = false;
    private static int visualIndicatorColor = 0xFFFFFF;
    private static String lockSound = "Default";

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; }
    public static boolean isConfirmBeforeDrop() { return confirmBeforeDrop; }
    public static void setConfirmBeforeDrop(boolean v) { confirmBeforeDrop = v; }
    public static int getVisualIndicatorColor() { return visualIndicatorColor; }
    public static void setVisualIndicatorColor(int v) { visualIndicatorColor = v; }
    public static String getLockSound() { return lockSound; }
    public static void setLockSound(String v) { lockSound = v; }
}
