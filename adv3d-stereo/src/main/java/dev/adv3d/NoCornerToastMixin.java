package dev.adv3d.mixin;

import net.minecraft.client.gui.components.toasts.AdvancementToast;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// убираем обычную плоскую ачивку в углу
@Mixin(ToastManager.class)
public class NoCornerToastMixin {
    @Inject(method = "addToast", at = @At("HEAD"), cancellable = true)
    private void adv3d$hide(Toast toast, CallbackInfo ci) {
        if (toast instanceof AdvancementToast) ci.cancel();
    }
}
