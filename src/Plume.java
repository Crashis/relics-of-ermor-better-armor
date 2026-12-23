package cz.sturc.frostarmor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

/** A burning feather of Phoenixwings: it rocks as it sinks and burns down to an ember. It is no registered particle type, so a server never hears of it. */
public class Plume extends SingleQuadParticle {
    private static final Identifier PICTURE = Identifier.fromNamespaceAndPath("phoenixarmor", "plume");
    private static final int BRIGHT = 0xF000F0;
    private final float lean, phase, pace, heading;

    protected Plume(ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite) {
        super(level, x, y, z, sprite);
        lean = (random.nextFloat() - .5f) * 2;
        phase = random.nextFloat() * Mth.TWO_PI;
        pace = .13f + random.nextFloat() * .06f;
        heading = random.nextFloat() * Mth.TWO_PI;
        lifetime = 36 + random.nextInt(24);
        gravity = .05f;
        friction = .95f;
        hasPhysics = false;
        quadSize = .13f + random.nextFloat() * .07f;
        oRoll = roll = rock();
    }

    /** Lets a feather go; false when the pack brings no picture of it. */
    static boolean shed(Level level, double x, double y, double z) { return shed(level, x, y, z, PICTURE, Plume::new); }

    /** Makes a particle of one picture. */
    interface Maker { Plume make(ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite); }

    static boolean shed(Level level, double x, double y, double z, Identifier picture, Maker maker) {
        if (!(level instanceof ClientLevel client)) return false;
        var game = Minecraft.getInstance();
        var atlas = game.getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES);
        var sprite = atlas.getSprite(picture);
        if (sprite == atlas.missingSprite()) return false;
        game.particleEngine.add(maker.make(client, x, y, z, sprite));
        return true;
    }

    @Override public void tick() {
        // It slides towards the side it leans to, like a real feather.
        double slide = .006 * Mth.cos(phase + age * pace);
        xd += slide * Mth.cos(heading);
        zd += slide * Mth.sin(heading);
        super.tick();
        oRoll = roll;
        roll = rock();
        wither(Math.clamp((age / (float) lifetime - .5f) * 2, 0f, 1f));
    }

    /** What happens to it over the second half of its life, from 0 to 1. */
    protected void wither(float ember) {
        setColor(1 - .25f * ember, 1 - .65f * ember, 1 - .8f * ember);
        if (random.nextInt(14) == 0) spark();
    }

    private float rock() { return lean + .8f * Mth.sin(phase + age * pace); }

    protected void spark() { level.addParticle(ParticleTypes.SMALL_FLAME, x, y, z, 0, .01, 0); }

    /** Grows out of the wing within a few ticks and burns away over the last third. */
    @Override public float getQuadSize(float partial) {
        float t = age + partial;
        return quadSize * Math.clamp(t / 6, 0f, 1f) * Math.clamp((lifetime - t) / (lifetime * .35f), 0f, 1f);
    }

    protected boolean glows() { return true; }
    @Override protected int getLightCoords(float partial) { return glows() ? BRIGHT : super.getLightCoords(partial); }
    @Override protected Layer getLayer() { return Layer.OPAQUE; }
}
