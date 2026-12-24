package handtweaks.mixin;

import handtweaks.Config;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Inject(method = "getHandSwingDuration", at = @At("HEAD"), cancellable = true)
    private void handtweaks$duration(CallbackInfoReturnable<Integer> cir) {
        if ((Object) this instanceof ClientPlayerEntity) {
            cir.setReturnValue(Math.round(Config.INSTANCE.duration));
        }
    }
}
