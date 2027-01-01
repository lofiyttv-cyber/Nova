package de.nova.mixin;

import de.nova.Visuals;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Nur die Schwung-Animation der Spitzhacke wird langsamer, nicht das Abbauen */
@Mixin(LivingEntity.class)
public class SwingMixin {
    @Inject(method = "getCurrentSwingDuration", at = @At("RETURN"), cancellable = true, require = 0)
    private void nova$slow(CallbackInfoReturnable<Integer> cir) {
        var p = Minecraft.getInstance().player;
        if (Visuals.slowMining && (Object) this == p && BuiltInRegistries.ITEM
                .getKey(p.getMainHandItem().getItem()).getPath().endsWith("_pickaxe"))
            cir.setReturnValue(cir.getReturnValue() * 3);
    }
}
