package cz.sturc.frostarmor;

import java.util.List;
import java.util.Set;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.item.*;

public final class Boots {
    private static final Set<Item> BOOTS = Set.of(Items.LEATHER_BOOTS, Items.CHAINMAIL_BOOTS, Items.COPPER_BOOTS,
        Items.IRON_BOOTS, Items.GOLDEN_BOOTS, Items.DIAMOND_BOOTS, Items.NETHERITE_BOOTS);
    private static final List<Look> LOOKS = Look.all(Look.More::boots, "Frostboots", "Emberwalker", "Venomwalker", "Voidwalker", "Skywalker", "Sunwalker", "Moonwalker", "Ashwalker", "Flameclaw", "Seaborn", "Gravewalker", "Fallenwalker", "Crimsonwalker", "Roninwalker", "Sandwalker", "Forgewalker", "Dawnwalker", "Titanwalker", "Mosswalker", "Soulwalker", "left", "right");

    public static boolean matches(ItemStack stack) {
        return BOOTS.contains(stack.getItem()) && Look.find(LOOKS, stack) != null;
    }

    public static boolean render(ItemStack source, HumanoidModel<?> model, PoseStack pose,
                                 SubmitNodeCollector nodes, int light, int outline) {
        // The negative-X boot is the wearer's right one.
        return Guard.render(source, Look.find(LOOKS, source).parts(), new ModelPart[]{model.rightLeg, model.leftLeg}, pose, nodes, light, outline);
    }
}
