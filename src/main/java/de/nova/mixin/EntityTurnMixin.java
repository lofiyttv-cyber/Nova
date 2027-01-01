package de.nova.mixin;

import de.nova.Freecam;
import de.nova.Nova;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityTurnMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void nova$turnCamera(double x, double y, CallbackInfo ci) {
        if (Nova.freecam && (Object) this == Minecraft.getInstance().player) {
            Freecam.turn(x, y);
            ci.cancel();
        }
    }
}
