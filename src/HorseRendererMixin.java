package cz.sturc.frostarmor.mixin;

import cz.sturc.frostarmor.Steed;
import cz.sturc.frostarmor.SteedState;
import net.minecraft.client.model.animal.equine.HorseModel;
import net.minecraft.client.renderer.entity.AbstractHorseRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HorseRenderer;
import net.minecraft.client.renderer.entity.state.HorseRenderState;
import net.minecraft.world.entity.animal.equine.Horse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HorseRenderer.class)
abstract class HorseRendererMixin extends AbstractHorseRenderer<Horse, HorseRenderState, HorseModel> {
    protected HorseRendererMixin(EntityRendererProvider.Context context, HorseModel adult, HorseModel baby) {
        super(context, adult, baby);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void frostarmor$addSteed(EntityRendererProvider.Context context, CallbackInfo ci) {
        addLayer(new Steed(this));
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/animal/equine/Horse;Lnet/minecraft/client/renderer/entity/state/HorseRenderState;F)V", at = @At("TAIL"))
    private void frostarmor$recognise(Horse horse, HorseRenderState state, float partialTick, CallbackInfo ci) {
        ((SteedState) state).frostarmor$steed(Steed.look(horse.getCustomName(), state));
    }
}
