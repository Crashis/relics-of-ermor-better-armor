package cz.sturc.frostarmor.mixin;

import cz.sturc.frostarmor.Flight;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(HumanoidRenderState.class)
abstract class WingStateMixin implements Flight.Holder {
    @Unique private Flight frostarmor$flight = Flight.FOLDED;

    @Override public Flight frostarmor$flight() { return frostarmor$flight; }
    @Override public void frostarmor$flight(Flight flight) { frostarmor$flight = flight; }
}
