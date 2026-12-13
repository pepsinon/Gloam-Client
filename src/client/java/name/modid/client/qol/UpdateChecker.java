package name.modid.client.qol;

public class UpdateChecker {
    private static boolean enabled = false;
    private static String checkInterval = "Daily";
    private static String notifyMethod = "Chat";
    private static String latestVersion = "";
    private static boolean updateAvailable = false;

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; }
    public static String getCheckInterval() { return checkInterval; }
    public static void setCheckInterval(String v) { checkInterval = v; }
    public static String getNotifyMethod() { return notifyMethod; }
    public static void setNotifyMethod(String v) { notifyMethod = v; }
    public static String getLatestVersion() { return latestVersion; }
    public static void setLatestVersion(String v) { latestVersion = v; }
    public static boolean isUpdateAvailable() { return updateAvailable; }
    public static void setUpdateAvailable(boolean v) { updateAvailable = v; }

    public static void checkForUpdates() {
        // Placeholder - actual update check would happen here via HTTP
    }
}
