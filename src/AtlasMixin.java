package cz.sturc.frostarmor.mixin;

import cz.sturc.frostarmor.Worn;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The atlases of the worn sets live by the clock of the game's own. */
@Mixin(AtlasManager.class)
abstract class AtlasMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void frostarmor$tick(CallbackInfo ci) { Worn.tick(); }

    @Inject(method = "updateSpriteMaps", at = @At("TAIL"))
    private void frostarmor$reload(CallbackInfo ci) { Worn.reload(); }
}
