package dev.menu3d.mixin;

import dev.menu3d.Menu3D;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MouseHandler.class)
public class MouseMixin {
    @Inject(method = "getScaledXPos(Lcom/mojang/blaze3d/platform/Window;D)D", at = @At("RETURN"), cancellable = true, require = 0)
    private static void menu3d$x(CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(Menu3D.unproject(cir.getReturnValueD(), true));
    }

    @Inject(method = "getScaledYPos(Lcom/mojang/blaze3d/platform/Window;D)D", at = @At("RETURN"), cancellable = true, require = 0)
    private static void menu3d$y(CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(Menu3D.unproject(cir.getReturnValueD(), false));
    }
}
