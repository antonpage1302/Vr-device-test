package dev.kubodol.hotbar;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class FloatingHotbar implements ClientModInitializer {
    private static final double DISTANCE = 1.3;
    private static final double BELOW_EYES = 0.55;
    private static final float PIXEL = 0.65f / 128f;
    private static final float FREE_ANGLE = 40f;

    private static final int[] DIGITS = {
            0b111101101101111, 0b010110010010111, 0b111001111100111, 0b111001111001111, 0b101101111001001,
            0b111100111001111, 0b111100111101111, 0b111001001001001, 0b111101111101111, 0b111101111001111
    };

    private float yaw;
    private float previousYaw;
    private boolean following;
    private boolean placed;

    @Override
    public void onInitializeClient() {
        HudElementRegistry.replaceElement(VanillaHudElements.HOTBAR, original -> (graphics, delta) -> {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.isSpectator()) {
                original.extractRenderState(graphics, delta);
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        LevelRenderEvents.COLLECT_SUBMITS.register(this::render);
    }

    private void tick(Minecraft mc) {
        if (mc.player == null) {
            placed = false;
            return;
        }
        float look = mc.player.getYRot();
        if (!placed) {
            yaw = look;
            placed = true;
        }
        previousYaw = yaw;
        float difference = Mth.wrapDegrees(look - yaw);
        if (Math.abs(difference) > FREE_ANGLE) {
            following = true;
        }
        if (following) {
            yaw += difference * 0.2f;
            following = Math.abs(difference) > 3f;
        }
    }

    private void render(LevelRenderContext context) {
        Minecraft mc = Minecraft.getInstance();
        if (!placed || mc.player == null || mc.player.isSpectator()) {
            return;
        }
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float angle = Mth.rotLerp(partial, previousYaw, yaw);
        double radians = Math.toRadians(angle);

        Vec3 center = mc.gameRenderer.mainCamera().position()
                .add(-Math.sin(radians) * DISTANCE, -BELOW_EYES, Math.cos(radians) * DISTANCE);
        Vec3 eye = context.levelState().cameraRenderState.pos;

        PoseStack pose = context.poseStack();
        pose.pushPose();
        pose.translate(center.x - eye.x, center.y - eye.y, center.z - eye.z);
        pose.mulPose(new org.joml.Quaternionf()
                .rotateY((float) Math.toRadians(180 - angle))
                .rotateX((float) -Math.atan2(BELOW_EYES, DISTANCE)));
        pose.scale(PIXEL, PIXEL, PIXEL);

        int selected = mc.player.getInventory().getSelectedSlot();
        for (int i = 0; i < 9; i++) {
            float x = (i - 4) * 20f;
            if (i == selected) {
                quad(context, x - 11, -11, x + 11, 11, 0f, 0xFFFFFFFF);
            }
            quad(context, x - 9, -9, x + 9, 9, 0.5f, 0xD0404048);
            item(context, mc.player.getInventory().getItem(i), x);
        }
        pose.popPose();
    }

    private void item(LevelRenderContext context, ItemStack stack, float x) {
        if (stack.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ItemStackRenderState state = new ItemStackRenderState();
        mc.getItemModelResolver().updateForTopItem(state, stack, ItemDisplayContext.GUI, mc.level, null, 0);

        PoseStack pose = context.poseStack();
        pose.pushPose();
        pose.translate(x, 0, 5);
        pose.scale(16f, 16f, 4f);
        state.submit(pose, context.submitNodeCollector(), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();

        if (stack.isBarVisible()) {
            quad(context, x - 6, -7, x + 7, -5, 10f, 0xFF000000);
            quad(context, x - 6, -6, x - 6 + stack.getBarWidth(), -5, 10.2f, 0xFF000000 | stack.getBarColor());
        }
        if (stack.getCount() > 1) {
            float left = x + 5;
            for (int rest = stack.getCount(); rest > 0; rest /= 10, left -= 4) {
                int bits = DIGITS[rest % 10];
                for (int i = 0; i < 15; i++) {
                    if ((bits & (1 << (14 - i))) != 0) {
                        float px = left + i % 3;
                        float py = -4 - i / 3;
                        quad(context, px, py, px + 1, py + 1, 11f, 0xFFFFFFFF);
                    }
                }
            }
        }
    }

    private void quad(LevelRenderContext context, float x0, float y0, float x1, float y1, float z, int argb) {
        context.submitNodeCollector().submitCustomGeometry(context.poseStack(), RenderTypes.debugFilledBox(), (p, buffer) -> {
            buffer.addVertex(p, x0, y0, z).setColor(argb);
            buffer.addVertex(p, x1, y0, z).setColor(argb);
            buffer.addVertex(p, x1, y1, z).setColor(argb);
            buffer.addVertex(p, x0, y1, z).setColor(argb);
        });
    }
}
