package de.nova.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.nova.Visuals;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class KnifeMixin {
    @Inject(method = "submitArmWithItem", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", ordinal = 0, shift = At.Shift.AFTER))
    private void nova$flip(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose,
                           @Local(argsOnly = true) InteractionHand hand) {
        float p = Visuals.progress();
        if (p < 0 || hand != InteractionHand.MAIN_HAND) return;
        float ease = p * p * (3 - 2 * p);
        float lift = (float) Math.sin(p * Math.PI);
        // um den Griffpunkt drehen (Rechtshänder-Position)
        pose.translate(0.56f, -0.52f + lift * 0.15f, -0.72f);
        pose.mulPose(Axis.ZP.rotationDegrees(ease * 720f));
        pose.mulPose(Axis.YP.rotationDegrees(lift * 60f));
        pose.translate(-0.56f, 0.52f, 0.72f);
    }
}
