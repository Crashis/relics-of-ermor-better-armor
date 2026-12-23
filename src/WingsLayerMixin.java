package cz.sturc.frostarmor.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import cz.sturc.frostarmor.Wings;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WingsLayer.class)
abstract class WingsLayerMixin extends RenderLayer<HumanoidRenderState, EntityModel<HumanoidRenderState>> {
    protected WingsLayerMixin(RenderLayerParent<HumanoidRenderState, EntityModel<HumanoidRenderState>> parent) {
        super(parent);
    }

    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V", at = @At("HEAD"), cancellable = true)
    private void frostarmor$dragonWings(PoseStack pose, SubmitNodeCollector nodes, int light, HumanoidRenderState state, float yRot, float xRot, CallbackInfo ci) {
        if (!state.isBaby && getParentModel() instanceof HumanoidModel<?> model && Wings.matches(state.chestEquipment)
                && Wings.render(state, model, pose, nodes, light)) ci.cancel();
    }
}
