package cz.sturc.frostarmor.mixin;

import cz.sturc.frostarmor.Crown;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HumanoidArmorLayer.class)
abstract class HelmetMixin {
    // The vanilla extractor routes non-armor headwear to CustomHeadLayer and skips the armor copy.
    @Inject(method="shouldRender(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlot;)Z",
            at=@At("RETURN"), cancellable=true)
    private static void frostarmor$useHeadModel(ItemStack stack, EquipmentSlot slot, CallbackInfoReturnable<Boolean> result) {
        if (slot == EquipmentSlot.HEAD && result.getReturnValueZ() && Crown.matches(stack))
            result.setReturnValue(false);
    }
}
