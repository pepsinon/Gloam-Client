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
}
