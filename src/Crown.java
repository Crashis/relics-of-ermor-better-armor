package cz.sturc.frostarmor;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.*;

public final class Crown {
    private static final Set<Item> HELMETS = Set.of(Items.LEATHER_HELMET, Items.CHAINMAIL_HELMET,
        Items.COPPER_HELMET, Items.IRON_HELMET, Items.GOLDEN_HELMET, Items.DIAMOND_HELMET,
        Items.NETHERITE_HELMET, Items.TURTLE_HELMET);
    private static final List<Look> LOOKS = Look.all(Look.More::crown, "Frostcrown", "Embercrown", "Venomcrown", "Voidcrown", "Seraphcrown", "Solarcrown", "Moonveil", "Hellcrown", "Dragonlord", "Abyssal Crown", "Cryptlord", "Fallencrown", "Crimsoncrown", "Onicrown", "Anubiscrown", "Dwarfcrown", "Phoenixcrown", "Titancrown", "Antlercrown", "Soulcrown");
    static Supplier<ResourceManager> resources = () -> Minecraft.getInstance().getResourceManager();

    public static boolean matches(ItemStack stack) {
        return HELMETS.contains(stack.getItem()) && Look.find(LOOKS, stack) != null;
    }

    /** Fills in the large model of a helmet; false when the stack is none or the model is not there yet. */
    public static boolean fill(ItemStackRenderState state, ItemStack stack, ItemDisplayContext context) {
        if (!HELMETS.contains(stack.getItem())) return false;
        var look = Look.find(LOOKS, stack);
        if (look == null) return false;
        var part = look.parts().getFirst();
        var set = Worn.of(part);
        if (set == null || !set.ready()) return false;
        set.fill(state, part, stack, context);
        return true;
    }

    static boolean packOwns(ItemStack stack, Identifier modelId) {
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!id.equals(stack.get(DataComponents.ITEM_MODEL))) return false;
        var manager = resources.get();
        var model = manager.getResource(modelId);
        if (model.isEmpty()) return false;
        var item = Identifier.withDefaultNamespace("items/" + id.getPath() + ".json");
        return manager.getResource(item).map(r -> r.source() == model.get().source()).orElse(false);
    }
}
