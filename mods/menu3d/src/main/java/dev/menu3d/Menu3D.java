package dev.menu3d;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.joml.Matrix3x2f;

public class Menu3D implements ClientModInitializer {
    private static final float SCALE = 1.06F;
    private static long lastMenuFrame;

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof AbstractContainerScreen<?>) return;
            ScreenEvents.beforeExtract(screen).register((s, g, mx, my, delta) -> {
                lastMenuFrame = System.nanoTime();
                push(g, 0F);
            });
            ScreenEvents.afterExtract(screen).register((s, g, mx, my, delta) -> g.pose().popMatrix());
        });
    }

    private static float[] tilt(float sway) {
        Minecraft mc = Minecraft.getInstance();
        var w = mc.getWindow();
        float nx = clamp((float) (mc.mouseHandler.xpos() / w.getScreenWidth() * 2 - 1) + sway);
        float ny = clamp((float) (mc.mouseHandler.ypos() / w.getScreenHeight() * 2 - 1));
        return new float[] {-6F * nx, -4F * ny, 0.03F * nx, 0.025F * ny};
    }

    private static float clamp(float v) {
        return Math.max(-1F, Math.min(1F, v));
    }

    public static void push(GuiGraphicsExtractor g, float sway) {
        float[] t = tilt(sway);
        float cx = g.guiWidth() / 2F, cy = g.guiHeight() / 2F;
        g.pose().pushMatrix();
        g.pose().translate(cx + t[0], cy + t[1]);
        g.pose().mul(new Matrix3x2f(1F, t[3], t[2], 1F, 0F, 0F));
        g.pose().scale(SCALE, SCALE);
        g.pose().translate(-cx, -cy);
    }

    public static double unproject(double value, boolean isX) {
        if (System.nanoTime() - lastMenuFrame > 200_000_000L) return value;
        Minecraft mc = Minecraft.getInstance();
        var w = mc.getWindow();
        double cx = w.getGuiScaledWidth() / 2.0, cy = w.getGuiScaledHeight() / 2.0;
        double x = mc.mouseHandler.xpos() * w.getGuiScaledWidth() / w.getScreenWidth();
        double y = mc.mouseHandler.ypos() * w.getGuiScaledHeight() / w.getScreenHeight();
        float[] t = tilt(0F);
        double a = (x - cx - t[0]) / SCALE, b = (y - cy - t[1]) / SCALE;
        double det = 1 - t[2] * t[3];
        return isX ? cx + (a - t[2] * b) / det : cy + (b - t[3] * a) / det;
    }
}
