package de.nova.mixin;

import de.nova.Visuals;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import net.minecraft.world.attribute.EnvironmentAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnvironmentAttributeProbe.class)
public class SkyMixin {
    @Inject(method = "getValue", at = @At("HEAD"), cancellable = true)
    private void nova$sky(EnvironmentAttribute<?> attribute, float partialTick, CallbackInfoReturnable<Object> cir) {
        if (Visuals.sky < 0) return;
        int[] s = Visuals.SKIES[Visuals.sky];
        if (attribute == EnvironmentAttributes.SKY_COLOR) cir.setReturnValue(0xFF000000 | s[0]);
        else if (attribute == EnvironmentAttributes.FOG_COLOR) cir.setReturnValue(0xFF000000 | s[1]);
        else if (attribute == EnvironmentAttributes.STAR_BRIGHTNESS) cir.setReturnValue(s[2] / 100f);
    }
}
