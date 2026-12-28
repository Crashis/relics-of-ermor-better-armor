package cz.sturc.frostarmor.mixin;

import cz.sturc.frostarmor.Crown;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Everywhere but in the inventory a helmet of a set is its large model from the mod. Until that is loaded, the pack's inventory model stands in. */
@Mixin(ItemModelResolver.class)
abstract class HelmetModelMixin {
    @Inject(method = "appendItemLayers", at = @At("HEAD"), cancellable = true)
    private void frostarmor$largeHelmet(ItemStackRenderState state, ItemStack stack, ItemDisplayContext context, Level level, ItemOwner owner, int seed, CallbackInfo ci) {
        if (context != ItemDisplayContext.GUI && Crown.fill(state, stack, context)) ci.cancel();
    }
}
