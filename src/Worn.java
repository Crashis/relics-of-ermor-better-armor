package cz.sturc.frostarmor;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import com.mojang.logging.LogUtils;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.cuboid.CuboidModel;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.client.resources.model.sprite.MaterialBaker;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3fc;

/**
 * The worn parts and the large helmets of one set. They come with the mod, in sets/&lt;namespace&gt;, and have an atlas of their own,
 * so they take no room in the item atlas all packs share. A set is loaded when somebody first wears it and let go when nobody has for a while.
 * The files are read, stitched and baked by the game's own code, so a part looks the way it did as an item model.
 */
public final class Worn {
    private static final long KEEP = 5 * 60_000;
    /** Sets read at the same time, so that a crowd in many sets does not take all memory and threads at once. */
    private static final int AT_ONCE = 2;
    private static final Map<String, Worn> SETS = new HashMap<>();
    private static int loading;

    /** One baked model; a part without quads is a place its set leaves bare. */
    public record Part(ItemQuads quads, Supplier<Vector3fc[]> extents, ModelRenderProperties properties, boolean animated) {}
    /** What the background work brings: everything but the upload. */
    public record Baked(SpriteLoader.Preparations sprites, Map<String, Part> parts) {}

    private final String space;
    private TextureAtlas atlas;
    private CompletableFuture<Baked> work;
    private Map<String, Part> parts;
    private boolean failed;
    private long used;

    private Worn(String space) { this.space = space; }

    /** The set of this namespace, asked to load when it is not there yet; null when it cannot be had. */
    static Worn of(Identifier part) {
        var set = SETS.computeIfAbsent(part.getNamespace(), Worn::new);
        set.used = Util.getMillis();
        if (set.parts == null && set.work == null && !set.failed && loading < AT_ONCE) set.load();
        return set.failed ? null : set;
    }

    boolean ready() { return parts != null; }

    /** Fills in the part the way the item model of the same file would. */
    void fill(ItemStackRenderState state, Identifier part, ItemStack stack, ItemDisplayContext context) {
        var model = parts.get(part.getPath());
        if (model == null) return;
        state.appendModelIdentityElement(model);
        var layer = state.newLayer();
        if (stack.hasFoil()) {
            layer.setFoilType(ItemStackRenderState.FoilType.STANDARD);
            state.setAnimated();
            state.appendModelIdentityElement(ItemStackRenderState.FoilType.STANDARD);
        }
        layer.setExtents(model.extents);
        layer.setLocalTransform(new Matrix4f());
        model.properties.applyToLayer(layer, context);
        layer.setQuads(model.quads);
        if (model.animated) state.setAnimated();
    }

    ItemStackRenderState state(Identifier part, ItemStack stack) {
        var state = new ItemStackRenderState();
        fill(state, part, stack, ItemDisplayContext.NONE);
        return state;
    }

    private void load() {
        try {
            var files = files(space);
            atlas = new TextureAtlas(Minecraft.getInstance().getTextureManager(), Identifier.fromNamespaceAndPath("frostarmor", "worn/" + space));
            var types = Types.of(atlas.location());
            work = SpriteLoader.create(atlas).loadAndStitch(files, Identifier.fromNamespaceAndPath(space, "worn"), 0, Util.backgroundExecutor(), Set.of())
                .thenCompose(sprites -> sprites.readyForUpload().thenApply(nothing -> new Baked(sprites, bake(files, sprites, types))));
            loading++;
            // Finished between two frames, not by a tick: those stand still while the game is paused or frozen.
            work.whenCompleteAsync(this::finish, Minecraft.getInstance());
        } catch (RuntimeException e) {
            fail(e);
        }
    }

    private void finish(Baked baked, Throwable why) {
        loading--;
        work = null;
        if (why == null) try {
            atlas.upload(baked.sprites);
            parts = baked.parts;
        } catch (RuntimeException e) {
            why = e;
        }
        if (why != null) fail(why);
    }

    private void fail(Throwable why) {
        LogUtils.getLogger().error("Cannot load the armor of {}", space, why);
        failed = true;
        drop();
    }

    private void drop() {
        if (atlas != null) atlas.close();
        atlas = null;
        parts = null;
    }

    /** Runs with the ticks of the game's own atlases, on the render thread. */
    public static void tick() {
        long now = Util.getMillis();
        for (var set : SETS.values()) {
            if (set.parts == null) continue;
            if (now - set.used > KEEP) set.drop();
            else set.atlas.cycleAnimationFrames();
        }
    }

    /** After a reload of the resources, whose settings also shape these atlases, every set starts anew. */
    public static void reload() {
        for (var set : SETS.values()) {
            set.failed = false;
            if (set.work == null) set.drop();
        }
    }

    /** The files of one set, laid out like a resource pack of their own that the game never sees. */
    public static ResourceManager files(String space) {
        var root = FabricLoader.getInstance().getModContainer("frostarmor").flatMap(mod -> mod.findPath("sets/" + space))
            .orElseThrow(() -> new IllegalStateException("the mod brings no set " + space));
        var info = new PackLocationInfo("frostarmor/" + space, Component.literal(space), PackSource.BUILT_IN, Optional.empty());
        return new MultiPackResourceManager(PackType.CLIENT_RESOURCES, List.of(new PathPackResources(info, root)));
    }

    /** How the quads of one atlas are drawn: solid or translucent, each plain, with the glint and with the special glint. */
    public record Types(RenderType solid, RenderType solidGlint, RenderType solidSpecial, RenderType clear, RenderType clearGlint, RenderType clearSpecial) {
        public static Types of(Identifier atlas) {
            return new Types(RenderTypes.itemCutout(atlas), RenderTypes.itemCutoutGlint(atlas), RenderTypes.itemCutoutGlintSpecial(atlas),
                RenderTypes.itemTranslucent(atlas), RenderTypes.itemTranslucentGlint(atlas), RenderTypes.itemTranslucentGlintSpecial(atlas));
        }

        BakedQuad.MaterialInfo apply(BakedQuad.MaterialInfo info) {
            boolean blend = info.itemRenderType().hasBlending();
            return new BakedQuad.MaterialInfo(info.sprite(), info.layer(), blend ? clear : solid, blend ? clearGlint : solidGlint, blend ? clearSpecial : solidSpecial,
                info.tintIndex(), info.shadeDirectionOverride(), info.lightEmission());
        }
    }

    public static Map<String, Part> bake(ResourceManager files, SpriteLoader.Preparations sprites, Types types) {
        var baker = new Baker(new MaterialBaker(sprites, sprites), types);
        var parts = new HashMap<String, Part>();
        files.listResources("models/item", id -> id.getPath().endsWith(".json")).forEach((id, resource) -> {
            String name = id.getPath().substring("models/item/".length(), id.getPath().length() - ".json".length());
            CuboidModel model;
            try (var reader = resource.openAsReader()) {
                model = CuboidModel.fromStream(reader);
            } catch (IOException e) {
                throw new java.io.UncheckedIOException(id.toString(), e);
            }
            var slots = new TextureSlots.Resolver().addLast(model.textureSlots()).resolve(id::toString);
            var quads = model.geometry().bake(slots, baker, BlockModelRotation.IDENTITY, id::toString).getAll();
            var extents = CuboidItemModelWrapper.computeExtents(quads);
            var light = model.guiLight() == null ? ResolvedModel.DEFAULT_GUI_LIGHT : model.guiLight();
            var properties = new ModelRenderProperties(light.lightLikeBlock(), ResolvedModel.resolveParticleMaterial(slots, baker, id::toString),
                model.transforms() == null ? ItemTransforms.NO_TRANSFORMS : model.transforms());
            parts.put(name, new Part(ItemQuads.split(quads), () -> extents, properties, quads.stream().anyMatch(quad -> quad.materialInfo().sprite().isAnimated())));
        });
        return parts;
    }

    /** Bakes models without parents and gives their quads the render types of their own atlas. */
    private record Baker(MaterialBaker materials, Types types, Map<Object, Object> shared) implements ModelBaker, ModelBaker.Interner {
        Baker(MaterialBaker materials, Types types) { this(materials, types, new HashMap<>()); }

        @Override public Interner interner() { return this; }
        @Override public Vector3fc vector(Vector3fc vector) { return (Vector3fc) shared.computeIfAbsent(vector, same -> same); }
        @Override public BakedQuad.MaterialInfo materialInfo(BakedQuad.MaterialInfo info) { return (BakedQuad.MaterialInfo) shared.computeIfAbsent(types.apply(info), same -> same); }
        @Override public ResolvedModel getModel(Identifier id) { throw new UnsupportedOperationException("no parents here: " + id); }
        @Override public BlockStateModelPart missingBlockModelPart() { throw new UnsupportedOperationException(); }
        @Override public <T> T compute(SharedOperationKey<T> key) { return key.compute(this); }
    }
}
