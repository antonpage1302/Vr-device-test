package dev.vrcontrollers.mixin;

import dev.vrfound.VrFoundClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.renderer.ItemInHandRenderer")
public class HandMixin {
    @Inject(method = "renderPlayerArm", at = @At("HEAD"), cancellable = true, require = 0)
    private void vrc$hideArm(CallbackInfo ci) {
        var player = Minecraft.getInstance().player;
        if (player != null && VrFoundClient.VR.contains(player.getUUID())) ci.cancel();
    }
}
