package cz.sturc.frostarmor;

import java.util.List;
import java.util.Set;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.*;

public final class Guard {
    private static final Set<Item> CHESTPLATES = Set.of(Items.LEATHER_CHESTPLATE, Items.CHAINMAIL_CHESTPLATE,
        Items.COPPER_CHESTPLATE, Items.IRON_CHESTPLATE, Items.GOLDEN_CHESTPLATE, Items.DIAMOND_CHESTPLATE,
        Items.NETHERITE_CHESTPLATE);
    private static final List<Look> LOOKS = Look.all("Frostguard", "Emberheart", "Venomheart", "Voidheart", "Dawnheart", "Solarheart", "Lunarheart", "Furnaceheart", "Wyrmheart", "Oceanheart", "Soulcage", "Fallenheart", "Crimsonheart", "Shogunheart", "Pharaohheart", "Dwarfheart", "Phoenixheart", "Titanheart", "Oakheart", "Soulheart", "body", "left", "right");

    public static boolean matches(ItemStack stack) {
        return CHESTPLATES.contains(stack.getItem()) && Look.find(LOOKS, stack) != null;
    }

    public static boolean render(ItemStack source, HumanoidModel<?> model, PoseStack pose,
                                 SubmitNodeCollector nodes, int light, int outline) {
        // Model X follows the humanoid X axis, so the negative-X plate belongs on its right arm.
        return render(source, Look.find(LOOKS, source).parts(), new ModelPart[]{model.body, model.rightArm, model.leftArm}, pose, nodes, light, outline);
    }

    static boolean render(ItemStack source, List<Identifier> parts, ModelPart[] bones, PoseStack pose,
                          SubmitNodeCollector nodes, int light, int outline) {
        var client = Minecraft.getInstance();
        var copy = source.copy();
        var states = new ItemStackRenderState[parts.size()];
        for (int i = 0; i < parts.size(); i++) {
            copy.set(DataComponents.ITEM_MODEL, parts.get(i));
            states[i] = new ItemStackRenderState();
            client.getItemModelResolver().updateForTopItem(states[i], copy, ItemDisplayContext.NONE, client.level, null, 0);
            if (states[i].isEmpty()) return false;
        }
        for (int i = 0; i < parts.size(); i++) submit(states[i], bones[i], pose, nodes, light, outline);
        return true;
    }

    private static void submit(ItemStackRenderState item, ModelPart part, PoseStack pose,
                               SubmitNodeCollector nodes, int light, int outline) {
        pose.pushPose();
        try {
            position(part, pose);
            item.submit(pose, nodes, light, OverlayTexture.NO_OVERLAY, outline);
        } finally {
            pose.popPose();
        }
    }

    public static void position(ModelPart part, PoseStack pose) {
        part.translateAndRotate(pose);
        var rest = part.getInitialPose();
        pose.translate(-rest.x()/16f, (6-rest.y())/16f, -rest.z()/16f);
        pose.rotateDegrees(Axis.XP,180);
    }
}
