package de.nova.mixin;

import de.nova.Nova;
import de.nova.Xray;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class RenderShapeMixin {
    @Shadow public abstract Block getBlock();

    @Inject(method = "getRenderShape", at = @At("HEAD"), cancellable = true)
    private void nova$hide(CallbackInfoReturnable<RenderShape> cir) {
        if (Nova.xray && !Xray.visible(getBlock())) cir.setReturnValue(RenderShape.INVISIBLE);
    }
}
