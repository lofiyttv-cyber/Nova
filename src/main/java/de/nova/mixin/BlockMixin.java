package de.nova.mixin;

import de.nova.Nova;
import de.nova.Xray;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public class BlockMixin {
    @Inject(method = "shouldRenderFace", at = @At("HEAD"), cancellable = true)
    private static void nova$xray(BlockState state, BlockState neighbor, Direction dir,
                                  CallbackInfoReturnable<Boolean> cir) {
        if (Nova.xray) cir.setReturnValue(Xray.visible(state.getBlock()));
    }
}
