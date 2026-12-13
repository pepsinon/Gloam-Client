package name.modid.client.inventory;

public class ItemBinds {
    private static boolean enabled = false;
    private static int keyAssignment = 0;
    private static boolean onlyInInventory = false;
    private static String itemSelection = "";

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; }
    public static int getKeyAssignment() { return keyAssignment; }
    public static void setKeyAssignment(int v) { keyAssignment = v; }
    public static boolean isOnlyInInventory() { return onlyInInventory; }
    public static void setOnlyInInventory(boolean v) { onlyInInventory = v; }
    public static String getItemSelection() { return itemSelection; }
    public static void setItemSelection(String v) { itemSelection = v; }
}
