package dev.anton.handview.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Best-effort first-person arm suppression.
 * Keep remapping enabled so Loom can translate the named Minecraft target
 * to the runtime namespace used by Fabric.
 */
@Mixin(targets = "net.minecraft.client.renderer.ItemInHandRenderer")
public abstract class ItemInHandRendererMixin {
    @Inject(method = "renderPlayerArm", at = @At("HEAD"), cancellable = true)
    private void handview$hidePlayerArm(CallbackInfo ci) {
        ci.cancel();
    }
}
