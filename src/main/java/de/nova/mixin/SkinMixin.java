package de.nova.mixin;

import de.nova.Visuals;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public class SkinMixin {
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void nova$skin(CallbackInfoReturnable<PlayerSkin> cir) {
        if (Visuals.skin.isEmpty() || (Object) this != Minecraft.getInstance().player) return;
        PlayerSkin old = cir.getReturnValue();
        var body = new ClientAsset.ResourceTexture(
                Identifier.fromNamespaceAndPath("novaclient", "skin/" + Visuals.skin));
        cir.setReturnValue(new PlayerSkin(body, old.cape(), old.elytra(), PlayerModelType.WIDE, old.secure()));
    }
}
