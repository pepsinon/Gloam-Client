package name.modid.client.performance;

public class PerformanceOptimizations {
    private static boolean enabled = false;
    private static int chunkRenderDistance = 12;
    private static int fpsCap = 120;
    private static int entityCullDistance = 64;
    private static String particleLevel = "Decreased";

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; }
    public static int getChunkRenderDistance() { return chunkRenderDistance; }
    public static void setChunkRenderDistance(int v) { chunkRenderDistance = v; }
    public static int getFpsCap() { return fpsCap; }
    public static void setFpsCap(int v) { fpsCap = v; }
    public static int getEntityCullDistance() { return entityCullDistance; }
    public static void setEntityCullDistance(int v) { entityCullDistance = v; }
    public static String getParticleLevel() { return particleLevel; }
    public static void setParticleLevel(String v) { particleLevel = v; }
}
