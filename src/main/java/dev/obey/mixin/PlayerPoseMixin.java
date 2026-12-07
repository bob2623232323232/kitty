package dev.obey.mixin;

import dev.obey.Obeyer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lay down: your own player lies flat (client side only), like sleeping without a bed. */
@Mixin(Player.class)
public abstract class PlayerPoseMixin {
    @Inject(method = "updatePlayerPose", at = @At("TAIL"))
    private void obey$lay(CallbackInfo ci) {
        Player self = (Player) (Object) this;
        if (Obeyer.layHold && self == Minecraft.getInstance().player) {
            self.setPose(Pose.SLEEPING);
        }
    }
}
