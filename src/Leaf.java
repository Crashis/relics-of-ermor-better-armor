package cz.sturc.frostarmor;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

/** A leaf of Leafwings: it sinks like a feather, but turns golden instead of burning and takes the light of the place. */
public class Leaf extends Plume {
    private static final Identifier PICTURE = Identifier.fromNamespaceAndPath("druidarmor", "leaf");

    protected Leaf(ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite) { super(level, x, y, z, sprite); }

    static boolean shed(Level level, double x, double y, double z) { return shed(level, x, y, z, PICTURE, Leaf::new); }

    @Override protected void wither(float dry) { setColor(1, 1 - .18f * dry, 1 - .4f * dry); }
    @Override protected boolean glows() { return false; }
}
