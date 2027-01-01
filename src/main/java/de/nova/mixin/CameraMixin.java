package de.nova.mixin;

import de.nova.Freecam;
import de.nova.Nova;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow private boolean detached;
    @Shadow protected abstract void setPosition(Vec3 pos);
    @Shadow protected abstract void setRotation(float yRot, float xRot);

    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void nova$freecam(float partialTick, CallbackInfo ci) {
        if (!Nova.freecam) return;
        detached = true; // eigener Spielerkörper bleibt sichtbar
        setRotation(Freecam.yaw, Freecam.pitch);
        setPosition(Freecam.lastPos.lerp(Freecam.pos, partialTick));
    }
}
