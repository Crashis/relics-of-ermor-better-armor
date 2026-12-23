package cz.sturc.frostarmor.mixin;

import net.minecraft.client.model.animal.equine.AbstractEquineModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractEquineModel.class)
public interface EquineBones {
    @Accessor("body") ModelPart frostarmor$body();
    @Accessor("tail") ModelPart frostarmor$tail();
    @Accessor("headParts") ModelPart frostarmor$head();
    @Accessor("leftHindLeg") ModelPart frostarmor$leftHindLeg();
    @Accessor("rightHindLeg") ModelPart frostarmor$rightHindLeg();
    @Accessor("leftFrontLeg") ModelPart frostarmor$leftFrontLeg();
    @Accessor("rightFrontLeg") ModelPart frostarmor$rightFrontLeg();
}
