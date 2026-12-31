package dev.adv3d.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.adv3d.Stereo;
import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "org.tastytrash.spatialGUI.render.WorldScreenRenderer", remap = false)
public class SpatialScreenMixin {
    @WrapMethod(method = "drawQuadPass")
    private void stereofix$bothEyes(Operation<Void> original) {
        if (!FabricLoader.getInstance().isModLoaded("stereoscopic")) {
            original.call();
            return;
        }
        Stereo.forEachEye(() -> original.call());
    }

    @WrapMethod(method = "renderInWorld")
    private void stereofix$depth(PoseStack matrices, Operation<Void> original) {
        if (!FabricLoader.getInstance().isModLoaded("stereoscopic")) {
            original.call(matrices);
            return;
        }
        matrices.pushPose();
        matrices.last().pose().translateLocal(-Stereo.eyeOffset(), 0F, 0F);
        try {
            original.call(matrices);
        } finally {
            matrices.popPose();
        }
    }
}
