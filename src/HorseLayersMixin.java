package cz.sturc.frostarmor.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import cz.sturc.frostarmor.Steed;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.SimpleEquipmentLayer;
import net.minecraft.client.renderer.entity.state.HorseRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SimpleEquipmentLayer.class)
abstract class HorseLayersMixin {
    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;FF)V", at = @At("HEAD"), cancellable = true)
    private void frostarmor$hideEquipment(PoseStack pose, SubmitNodeCollector nodes, int light, LivingEntityRenderState state, float yRot, float xRot, CallbackInfo ci) {
        if (state instanceof HorseRenderState horse && Steed.shown(horse)) ci.cancel();
    }
}
