package name.modid.client.dungeons;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.boss.WitherBoss;
import net.minecraft.world.entity.LivingEntity;

public class BossBar {
    private static boolean enabled = false;
    private static int x = 100;
    private static int y = 50;
    private static float scale = 1.0f;
    private static int barColor = 0xFF51205E;
    private static int healthColor = 0xFF00FF00;
    private static boolean hideDefault = false;
    private static boolean showPercentage = true;
    private static boolean showName = true;

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean v) { enabled = v; }
    public static int getX() { return x; }
    public static void setX(int v) { x = v; }
    public static int getY() { return y; }
    public static void setY(int v) { y = v; }
    public static float getScale() { return scale; }
    public static void setScale(float v) { scale = v; }
    public static int getBarColor() { return barColor; }
    public static void setBarColor(int v) { barColor = v; }
    public static int getHealthColor() { return healthColor; }
    public static void setHealthColor(int v) { healthColor = v; }
    public static boolean isHideDefault() { return hideDefault; }
    public static void setHideDefault(boolean v) { hideDefault = v; }
    public static boolean isShowPercentage() { return showPercentage; }
    public static void setShowPercentage(boolean v) { showPercentage = v; }
    public static boolean isShowName() { return showName; }
    public static void setShowName(boolean v) { showName = v; }

    public static void render(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        if (!enabled) return;
        Minecraft mc = Minecraft.getInstance();
        LivingEntity boss = null;
        for (var entity : mc.level.getEntitiesOfClass(WitherBoss.class, mc.player.getBoundingBox().inflate(64))) {
            if (entity.isAlive()) { boss = entity; break; }
        }
        if (boss == null) return;

        int barW = 200;
        int barH = 12;
        float hp = boss.getHealth() / boss.getMaxHealth();
        int healthW = (int)(barW * Math.max(0, Math.min(1, hp)));

        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);

        // Background
        graphics.fill(0, 0, barW + 4, barH + 4, 0x80000000);
        // Outline
        graphics.fill(0, 0, barW + 4, 1, 0xFFFFFFFF);
        graphics.fill(0, barH + 3, barW + 4, barH + 4, 0xFFFFFFFF);
        graphics.fill(0, 0, 1, barH + 4, 0xFFFFFFFF);
        graphics.fill(barW + 3, 0, barW + 4, barH + 4, 0xFFFFFFFF);
        // Health fill
        if (healthW > 0) graphics.fill(2, 2, 2 + healthW, barH + 2, healthColor);
        // Name
        if (showName) graphics.text(mc.font, boss.getName().getString(), 2, -8, 0xFFFFFF);
        // Percentage
        if (showPercentage) graphics.text(mc.font, (int)(hp * 100) + "%", barW + 6, 2, 0xFFFFFF);

        graphics.pose().popMatrix();
    }
}
