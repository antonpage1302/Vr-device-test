package dev.anton.handview.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The Minecraft 26.3 renderer is targeted by name to avoid compile-time
 * dependencies on internal renderer classes and signatures.
 */
@Mixin(targets = "net.minecraft.client.renderer.ItemInHandRenderer")
public abstract class ItemInHandRendererMixin {
    @Inject(method = "renderPlayerArm", at = @At("HEAD"), cancellable = true, remap = false)
    private void handview$hidePlayerArm(CallbackInfo ci) {
        ci.cancel();
    }
}
