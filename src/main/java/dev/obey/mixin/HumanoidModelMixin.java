package dev.obey.mixin;

import dev.obey.Obeyer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Sit: bends your legs forward and lowers the model (client side only). */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void obey$sit(HumanoidRenderState state, CallbackInfo ci) {
        if (!Obeyer.SELF.contains(state)) return;
        HumanoidModel<?> m = (HumanoidModel<?>) (Object) this;
        m.rightArm.xRot += -0.62831855f;
        m.leftArm.xRot += -0.62831855f;
        m.rightLeg.xRot = -1.4137167f;
        m.rightLeg.yRot = 0.31415927f;
        m.rightLeg.zRot = 0.07853982f;
        m.leftLeg.xRot = -1.4137167f;
        m.leftLeg.yRot = -0.31415927f;
        m.leftLeg.zRot = -0.07853982f;
        m.root().y += 10.0f;
    }
}
