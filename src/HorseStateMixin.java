package cz.sturc.frostarmor.mixin;

import cz.sturc.frostarmor.Look;
import cz.sturc.frostarmor.SteedState;
import net.minecraft.client.renderer.entity.state.HorseRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(HorseRenderState.class)
abstract class HorseStateMixin implements SteedState {
    @Unique private Look frostarmor$shown;

    @Override public Look frostarmor$steed() { return frostarmor$shown; }
    @Override public void frostarmor$steed(Look look) { frostarmor$shown = look; }
}
