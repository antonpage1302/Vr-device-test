package dev.vrfound.mixin;

import dev.vrfound.VrFoundClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public class PlayerModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
    private void vrfound$levitate(AvatarRenderState state, CallbackInfo ci) {
        PlayerModel model = (PlayerModel) (Object) this;
        Minecraft mc = Minecraft.getInstance();
        Entity entity = mc.level == null ? null : mc.level.getEntity(state.id);
        boolean vr = entity != null && VrFoundClient.VR.contains(entity.getUUID());

        model.leftArm.visible = !vr;
        model.rightArm.visible = !vr;
        model.leftLeg.visible = !vr;
        model.rightLeg.visible = !vr;

        if (vr) model.root().y += (float) Math.sin(state.ageInTicks * 0.1F) * 1.5F;
    }
}
