package cz.sturc.frostarmor.mixin;

import cz.sturc.frostarmor.Steed;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.HorseRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
abstract class VanillaHorseMixin {
    // Without a render type the vanilla body is not submitted. The layers and the pose of the bones stay.
    @Inject(method = "getRenderType", at = @At("HEAD"), cancellable = true)
    private void frostarmor$hideHorse(LivingEntityRenderState state, boolean visible, boolean translucent, boolean outline, CallbackInfoReturnable<RenderType> result) {
        if (state instanceof HorseRenderState horse && Steed.shown(horse)) result.setReturnValue(null);
    }
}
