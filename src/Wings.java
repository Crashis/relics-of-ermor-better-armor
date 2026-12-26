package cz.sturc.frostarmor;

import java.util.ArrayList;
import java.util.List;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;

/** Frostwings, Emberwings, Venomwings, Voidwings, Seraphwings, Solarwings, Lunarwings, Hellwings, Infernowings, Mantawings, Cryptwings, Fallenwings, Crimsonwings, Tenguwings, Horuswings, Forgewings, Phoenixwings, Crystalwings, Leafwings and Soulwings: an elytra with one of these names is drawn as jointed dragon wings on a harness. */
public final class Wings {
    private static final List<Look> LOOKS;
    private static final String[] PIECES = {"arm", "inner", "mid", "outer", "claw"};
    static {
        // Harness first, then the five pieces of the left and of the right wing.
        var parts = new ArrayList<>(List.of("harness"));
        for (var side : List.of("left", "right")) for (var piece : PIECES) parts.add(piece + "_" + side);
        LOOKS = Look.all("Frostwings", "Emberwings", "Venomwings", "Voidwings", "Seraphwings", "Solarwings", "Lunarwings", "Hellwings", "Infernowings", "Mantawings", "Cryptwings", "Fallenwings", "Crimsonwings", "Tenguwings", "Horuswings", "Forgewings", "Phoenixwings", "Crystalwings", "Leafwings", "Soulwings", parts.toArray(String[]::new));
    }

    public static boolean matches(ItemStack stack) {
        return stack.getItem() == Items.ELYTRA && Look.find(LOOKS, stack) != null;
    }

    public static boolean render(HumanoidRenderState state, HumanoidModel<?> model, PoseStack pose, SubmitNodeCollector nodes, int light) {
        var client = Minecraft.getInstance();
        var copy = state.chestEquipment.copy();
        var parts = Look.find(LOOKS, copy).parts();
        var states = new ItemStackRenderState[parts.size()];
        for (int i = 0; i < parts.size(); i++) {
            copy.set(DataComponents.ITEM_MODEL, parts.get(i));
            states[i] = new ItemStackRenderState();
            client.getItemModelResolver().updateForTopItem(states[i], copy, ItemDisplayContext.NONE, client.level, null, 0);
            if (states[i].isEmpty()) return false;
        }
        var flight = ((Flight.Holder) state).frostarmor$flight();
        // The chest rises a little with every breath, so folded wings are never frozen.
        float breath = .025f * (1 + (float) Math.sin(state.ageInTicks * .07f));
        pose.pushPose();
        try {
            toBack(model, pose);
            states[0].submit(pose, nodes, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
            for (int side = 1; side >= -1; side -= 2) {
                float open = side > 0 ? flight.left() : flight.right();
                var wing = new Pose(open + breath * (1 - Math.min(1, open)), flight.phase(), flight.power());
                for (int i = 0; i < PIECES.length; i++) {
                    pose.pushPose();
                    try {
                        wing.apply(pose, i, side);
                        states[1 + i + (side > 0 ? 0 : PIECES.length)].submit(pose, nodes, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
                    } finally {
                        pose.popPose();
                    }
                }
            }
        } finally {
            pose.popPose();
        }
        return true;
    }

    /** Wing space: the middle of the torso seen from behind, x right, y up, z away from the back. */
    public static void toBack(HumanoidModel<?> model, PoseStack pose) {
        model.body.translateAndRotate(pose);
        var rest = model.body.getInitialPose();
        pose.translate(-rest.x() / 16f, (6 - rest.y()) / 16f, -rest.z() / 16f);
        pose.rotateDegrees(Axis.ZP, 180);
    }

    /** Angles of one wing. Kept in step with wings/motion.mjs, which draws the previews; the build compares both. */
    public static final class Pose {
        private final float yaw, pitch, arm, inner, mid, outer, claw, bendMid, bendOuter, close;

        public Pose(float open, float phase, float power) {
            float beat = 40 * power * open, t = Math.max(0, open - .14f * power * Math.max(0, cos(phase)));
            yaw = mix(38, 10, t) + beat * (sin(phase) - .12f);
            pitch = mix(-9, 0, t) + 7 * power * cos(phase) * open;
            arm = mix(-27, 0, t); inner = mix(33, 0, t); mid = mix(47, 0, t); outer = mix(76, 0, t); claw = mix(52, 0, t);
            bendMid = open * (-9 + beat * .42f * sin(phase - .9f));
            bendOuter = open * (-6 + beat * .2f * sin(phase - 1.5f));
            float held = Math.min(1, t);
            close = 1 - held * held * held;
        }

        /** Moves to a piece of the left (side 1) or the right (side -1) wing. */
        public void apply(PoseStack pose, int piece, int side) {
            move(pose, side, -5.4f, 2.8f, 3.1f);
            pose.rotateDegrees(Axis.YP, side * yaw);
            pose.rotateDegrees(Axis.XP, pitch);
            pose.rotateDegrees(Axis.ZP, side * arm);
            if (piece == 0) return;
            if (piece == 1) {
                move(pose, side, -6.1f, 2.3f, .6f * close);
                pose.rotateDegrees(Axis.ZP, side * inner);
                return;
            }
            move(pose, side, -8.1f, 7.3f, 0);
            hinge(pose, side, -7.1f, bendMid);
            if (piece == 2) {
                move(pose, side, 0, 0, 1.7f * close);
                pose.rotateDegrees(Axis.ZP, side * mid);
                return;
            }
            hinge(pose, side, -31.8f, bendOuter);
            move(pose, side, 0, 0, 3.1f * close);
            pose.rotateDegrees(Axis.ZP, side * outer);
            if (piece == 3) return;
            move(pose, side, -12.6f, -.6f, .12f);
            pose.rotateDegrees(Axis.ZP, side * claw);
        }

        /** Bends around the line of a finger, so the skin stays closed there. */
        private static void hinge(PoseStack pose, int side, float line, float angle) {
            pose.rotateDegrees(Axis.ZP, side * line);
            pose.rotateDegrees(Axis.YP, side * angle);
            pose.rotateDegrees(Axis.ZP, -side * line);
        }
        private static void move(PoseStack pose, int side, float x, float y, float z) { pose.translate(side * x / 16, y / 16, z / 16); }
        private static float mix(float a, float b, float t) { return a + (b - a) * t; }
        private static float sin(float a) { return (float) Math.sin(a); }
        private static float cos(float a) { return (float) Math.cos(a); }
    }

    /** Frost, small flames, drops of venom, violet sparks of the void glints of light golden sparks of the sun, burning feathers of the phoenix or leaves of the forest fall off the tips of the wings in flight. */
    public static void trail(LivingEntity wearer, Flight flight) {
        double speed = wearer.getDeltaMovement().length();
        if (speed < .45 || flight.left() < .5f || wearer.isInvisible() ) return;
        var stack = wearer.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
        if (!matches(stack)) return;
        var particle = particle(stack);
        var set = Look.find(LOOKS, stack).model().getNamespace();
        var random = wearer.getRandom();
        if (random.nextBoolean()) return;
        for (int side = 1; side >= -1; side -= 2) {
            if (random.nextFloat() > Math.min(.9, speed * .7)) continue;
            var tip = tip(wearer.position(), wearer.getXRot(), wearer.getYRot(), side, side > 0 ? flight.left() : flight.right(), flight.phase(), flight.power());
            double x = tip.x + (random.nextDouble() - .5) * .3, y = tip.y + (random.nextDouble() - .5) * .3, z = tip.z + (random.nextDouble() - .5) * .3;
            boolean shed = set.equals("phoenixarmor") ? Plume.shed(wearer.level(), x, y, z) : set.equals("druidarmor") && Leaf.shed(wearer.level(), x, y, z);
            if (!shed) wearer.level().addParticle(particle, x, y, z, 0, -.01, 0);
        }
    }

    static SimpleParticleType particle(ItemStack stack) {
        return switch (LOOKS.indexOf(Look.find(LOOKS, stack))) { case 1 -> ParticleTypes.SMALL_FLAME; case 2 -> ParticleTypes.ITEM_SLIME; case 3 -> ParticleTypes.REVERSE_PORTAL; case 4 -> ParticleTypes.END_ROD; case 5 -> ParticleTypes.WAX_ON; case 6 -> ParticleTypes.ELECTRIC_SPARK; case 7 -> ParticleTypes.LAVA; case 8 -> ParticleTypes.FLAME; case 9 -> ParticleTypes.SPLASH; case 10 -> ParticleTypes.SOUL; case 11 -> ParticleTypes.END_ROD; case 12 -> ParticleTypes.CRIMSON_SPORE; case 13 -> ParticleTypes.CHERRY_LEAVES; case 14 -> ParticleTypes.WAX_ON; case 15 -> ParticleTypes.SMOKE; case 16 -> ParticleTypes.SMALL_FLAME; case 17 -> ParticleTypes.END_ROD; case 18 -> ParticleTypes.COMPOSTER; case 19 -> ParticleTypes.FLAME; default -> ParticleTypes.SNOWFLAKE; };
    }

    /** Roughly where the tip of a wing is: the flying body lies along the view, its shoulders 1.3 blocks from the feet. */
    public static Vec3 tip(Vec3 feet, float xRot, float yRot, int side, float open, float phase, float power) {
        double yaw = Math.toRadians(yRot), lift = Math.toRadians(4 + 40 * power * open * Math.sin(phase)), reach = .5 + 1.65 * open;
        var ahead = Vec3.directionFromRotation(xRot, yRot);
        var right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));
        return feet.add(ahead.scale(1.1)).add(right.scale(-side * reach * Math.cos(lift))).add(right.cross(ahead).scale(reach * Math.sin(lift)));
    }
}
