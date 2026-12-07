package dev.obey.mixin;

import dev.obey.Obeyer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Marks the render state that belongs to your own player while you are sitting, so the model mixin can pose it. */
@Mixin(LivingEntityRenderer.class)
public abstract class RenderStateMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("HEAD"))
    private void obey$mark(LivingEntity entity, LivingEntityRenderState state, float partialTick, CallbackInfo ci) {
        if (Obeyer.sitHold && entity == Minecraft.getInstance().player) {
            Obeyer.SELF.add(state);
        }
    }
}
