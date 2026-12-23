package cz.sturc.frostarmor.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import cz.sturc.frostarmor.Boots;
import cz.sturc.frostarmor.Greaves;
import cz.sturc.frostarmor.Guard;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
abstract class ArmorPieceMixin extends RenderLayer<HumanoidRenderState, HumanoidModel<HumanoidRenderState>> {
    protected ArmorPieceMixin(RenderLayerParent<HumanoidRenderState, HumanoidModel<HumanoidRenderState>> parent) {
        super(parent);
    }

    @Inject(method="renderArmorPiece", at=@At("HEAD"), cancellable=true)
    private void frostarmor$submitPlates(PoseStack pose, SubmitNodeCollector nodes, ItemStack stack,
                                      EquipmentSlot slot, int light, HumanoidRenderState state, CallbackInfo ci) {
        if (state.isBaby) return;
        if (slot == EquipmentSlot.CHEST && Guard.matches(stack)
                && Guard.render(stack, getParentModel(), pose, nodes, light, state.outlineColor)) ci.cancel();
        else if (slot == EquipmentSlot.LEGS && Greaves.matches(stack)
                && Greaves.render(stack, state.feetEquipment, getParentModel(), pose, nodes, light, state.outlineColor)) ci.cancel();
        else if (slot == EquipmentSlot.FEET && Boots.matches(stack)
                && Boots.render(stack, getParentModel(), pose, nodes, light, state.outlineColor)) ci.cancel();
    }
}
