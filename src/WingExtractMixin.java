package cz.sturc.frostarmor.mixin;

import cz.sturc.frostarmor.Flight;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidMobRenderer.class)
abstract class WingExtractMixin {
    @Inject(method = "extractHumanoidRenderState", at = @At("TAIL"))
    private static void frostarmor$flight(LivingEntity entity, HumanoidRenderState state, float partialTick, ItemModelResolver items, CallbackInfo ci) {
        ((Flight.Holder) state).frostarmor$flight(((Flight.Source) entity.elytraAnimationState).frostarmor$flight(partialTick));
    }
}
