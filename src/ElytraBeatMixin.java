package cz.sturc.frostarmor.mixin;

import cz.sturc.frostarmor.Beat;
import cz.sturc.frostarmor.Flight;
import cz.sturc.frostarmor.Wings;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ElytraAnimationState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ElytraAnimationState.class)
abstract class ElytraBeatMixin implements Flight.Source {
    @Shadow @Final private LivingEntity entity;
    /** Only wearers of an elytra on the client have one. */
    @Unique private Beat frostarmor$beat;

    @Inject(method = "tick", at = @At("TAIL"))
    private void frostarmor$beat(CallbackInfo ci) {
        if (!entity.level().isClientSide()) return;
        if (entity.getItemBySlot(EquipmentSlot.CHEST).getItem() != Items.ELYTRA) { frostarmor$beat = null; return; }
        if (frostarmor$beat == null) frostarmor$beat = new Beat();
        var move = entity.getDeltaMovement();
        boolean flying = entity.isFallFlying();
        frostarmor$beat.tick(flying, entity.isCrouching(), move.x, move.y, move.z, Mth.wrapDegrees(entity.getYRot() - entity.yRotO));
        if (flying) Wings.trail(entity, frostarmor$beat.at(1));
    }

    @Override public Flight frostarmor$flight(float partialTick) {
        return frostarmor$beat == null ? Flight.FOLDED : frostarmor$beat.at(partialTick);
    }
}
