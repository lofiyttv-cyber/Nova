package de.nova.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import de.nova.Visuals;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public class HidePlayerMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void nova$hide(CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) Entity entity) {
        if (!Visuals.skin.isEmpty() && entity == Minecraft.getInstance().player) cir.setReturnValue(false);
    }
}
