package cz.sturc.frostarmor;

import java.util.List;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import cz.sturc.frostarmor.mixin.EquineBones;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.animal.equine.HorseModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HorseRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.*;

/** Froststeed, Embersteed, Venomsteed, Voidsteed, Skywarden, Solarsteed, Lunarsteed, Hellsteed, Flamesteed, Seaforge, Bonesteed, Fallensteed, Crimsonsteed, Shogunsteed, Pharaohsteed, Dwarfsteed, Phoenixsteed, Titansteed, Grovesteed and Soulsteed: a horse with such a name, or one wearing horse armor with such a name, wears the pack's own armor over the vanilla horse. */
public final class Steed extends RenderLayer<HorseRenderState, HorseModel> {
    /** The head armor is carved along the resting bone, so it needs no turn. */
    static final float HEAD_TURN = 0;
    private static final String[] PARTS = {"body", "tail", "head", "hind_left", "hind_right", "fore_left", "fore_right", "saddle"};
    private static final List<Look> LOOKS = Look.all("Froststeed", "Embersteed", "Venomsteed", "Voidsteed", "Skywarden", "Solarsteed", "Lunarsteed", "Hellsteed", "Flamesteed", "Seaforge", "Bonesteed", "Fallensteed", "Crimsonsteed", "Shogunsteed", "Pharaohsteed", "Dwarfsteed", "Phoenixsteed", "Titansteed", "Grovesteed", "Soulsteed", PARTS);

    public Steed(RenderLayerParent<HorseRenderState, HorseModel> renderer) {
        super(renderer);
    }

    public static boolean shown(HorseRenderState state) {
        return ((SteedState) state).frostarmor$steed() != null;
    }

    /** The look this horse shows, or null for a vanilla horse. The name of the armor goes before the name of the horse. */
    public static Look look(Component horseName, HorseRenderState state) {
        if (state.isBaby || state.isInvisible) return null;
        var look = named(state.bodyArmorItem.getCustomName());
        if (look == null) look = named(horseName);
        return look != null && packActive(look) ? look : null;
    }

    private static Look named(Component name) {
        if (name != null) for (var look : LOOKS) if (look.name().getString().equals(name.getString())) return look;
        return null;
    }

    private static boolean packActive(Look look) {
        var manager = Crown.resources.get();
        for (var part : look.parts())
            for (var file : new String[]{"items/", "models/item/"})
                if (manager.getResource(part.withPath(file + part.getPath() + ".json")).isEmpty()) return false;
        return true;
    }

    @Override public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, HorseRenderState state, float yRot, float xRot) {
        if (!shown(state)) return;
        var bones = (EquineBones) getParentModel();
        var body = bones.frostarmor$body();
        int overlay = LivingEntityRenderer.getOverlayCoords(state, 0);
        var parts = ((SteedState) state).frostarmor$steed().parts();
        int count = state.saddle.isEmpty() ? PARTS.length - 1 : PARTS.length;
        for (int i = 0; i < count; i++) {
            pose.pushPose();
            try {
                // The root carries the 1.1 scale of the vanilla horse.
                getParentModel().root().translateAndRotate(pose);
                switch (PARTS[i]) {
                    case "body", "saddle" -> body.translateAndRotate(pose);
                    case "tail" -> { body.translateAndRotate(pose); bones.frostarmor$tail().translateAndRotate(pose); }
                    case "head" -> { bones.frostarmor$head().translateAndRotate(pose); pose.rotateDegrees(Axis.XP, HEAD_TURN); }
                    default -> leg(bones, PARTS[i]).translateAndRotate(pose);
                }
                pose.rotateDegrees(Axis.XP, 180);
                item(parts.get(i)).submit(pose, nodes, light, overlay, state.outlineColor);
            } finally {
                pose.popPose();
            }
        }
    }

    private static ModelPart leg(EquineBones bones, String part) {
        return switch (part) {
            case "hind_left" -> bones.frostarmor$leftHindLeg();
            case "hind_right" -> bones.frostarmor$rightHindLeg();
            case "fore_left" -> bones.frostarmor$leftFrontLeg();
            default -> bones.frostarmor$rightFrontLeg();
        };
    }

    private static ItemStackRenderState item(Identifier part) {
        var client = Minecraft.getInstance();
        var stack = new ItemStack(Items.SADDLE);
        stack.set(DataComponents.ITEM_MODEL, part);
        var state = new ItemStackRenderState();
        client.getItemModelResolver().updateForTopItem(state, stack, ItemDisplayContext.NONE, client.level, null, 0);
        return state;
    }
}
