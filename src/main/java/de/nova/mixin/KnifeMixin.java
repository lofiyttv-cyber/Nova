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
        if (p < 0 || !Visuals.holdingSword() || hand != InteractionHand.MAIN_HAND) return;
        // 3 Phasen: Ausholen, schnelle Drehungen, Auffangen
        float open = smooth(p / 0.2f), spin = smooth((p - 0.15f) / 0.6f), catchIt = smooth((p - 0.75f) / 0.25f);
        float lift = (float) Math.sin(p * Math.PI);
        float wobble = (float) Math.sin(catchIt * Math.PI * 3) * (1 - catchIt) * 25f;
        pose.translate(0.56f - lift * 0.18f, -0.52f + lift * 0.22f, -0.72f);
        pose.mulPose(Axis.YP.rotationDegrees(lift * 45f));
        pose.mulPose(Axis.ZP.rotationDegrees(-40f * open * (1 - spin) + spin * 1080f + wobble));
        pose.mulPose(Axis.XP.rotationDegrees((float) Math.sin(spin * Math.PI * 2) * 35f));
        pose.translate(-0.56f, 0.52f, 0.72f);
    }

    private static float smooth(float t) {
        t = Math.max(0f, Math.min(1f, t));
        return t * t * (3 - 2 * t);
    }
}
