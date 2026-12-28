package cz.sturc.frostarmor;

import java.util.List;
import java.util.Set;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.item.*;

public final class Greaves {
    private static final Set<Item> LEGGINGS = Set.of(Items.LEATHER_LEGGINGS, Items.CHAINMAIL_LEGGINGS,
        Items.COPPER_LEGGINGS, Items.IRON_LEGGINGS, Items.GOLDEN_LEGGINGS, Items.DIAMOND_LEGGINGS,
        Items.NETHERITE_LEGGINGS);
    // The last two are shins cut off inside the cuff, used only while the boots of either set cover the rest.
    private static final List<Look> LOOKS = Look.all(Look.More::guard, "Frostgreaves", "Emberguard", "Venomguard", "Voidguard", "Skyguard", "Solarguard", "Moonguard", "Hellguard", "Emberscale", "Reefguard", "Boneguard", "Fallenguard", "Crimsonguard", "Shogunguard", "Pharaohguard", "Dwarfguard", "Phoenixguard", "Titanguard", "Barkguard", "Soulguard", "waist", "left", "right", "left_short", "right_short");

    public static boolean matches(ItemStack stack) {
        return LEGGINGS.contains(stack.getItem()) && Look.find(LOOKS, stack) != null;
    }

    public static boolean render(ItemStack source, ItemStack boots, HumanoidModel<?> model, PoseStack pose,
                                 SubmitNodeCollector nodes, int light, int outline) {
        var all = Look.find(LOOKS, source).parts();
        int shin = Boots.matches(boots) ? 3 : 1;
        // The negative-X leg is the wearer's right one.
        return Guard.render(source, List.of(all.get(0), all.get(shin), all.get(shin + 1)), new ModelPart[]{model.body, model.rightLeg, model.leftLeg}, pose, nodes, light, outline);
    }
}
