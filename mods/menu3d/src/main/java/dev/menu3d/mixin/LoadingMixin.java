package dev.menu3d.mixin;

import dev.menu3d.Menu3D;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LoadingOverlay.class)
public class LoadingMixin {
    @Unique private boolean menu3d$pushed;

    @Inject(method = "extractRenderState", at = @At("HEAD"), require = 0)
    private void menu3d$start(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        float progress = 1F;
        try {
            var field = LoadingOverlay.class.getDeclaredField("currentProgress");
            field.setAccessible(true);
            progress = field.getFloat(this);
        } catch (ReflectiveOperationException ignored) {
        }
        menu3d$pushed = progress >= 0.45F;
        if (menu3d$pushed) Menu3D.push(g, (float) Math.sin(System.nanoTime() / 6.0e8) * 0.6F);
    }

    @Inject(method = "extractRenderState", at = @At("RETURN"), require = 0)
    private void menu3d$end(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (menu3d$pushed) g.pose().popMatrix();
        menu3d$pushed = false;
    }
}
