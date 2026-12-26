package cz.sturc.frostarmor;

import java.util.List;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** One named piece of a set: the name that shows it, its inventory model and the parts it is worn as. */
public record Look(Component name, Identifier model, List<Identifier> parts, Identifier[] definitions) {
    static Look of(String mod, String name, String... parts) {
        String id = name.toLowerCase(java.util.Locale.ROOT).replace(" ", "");
        var worn = Stream.of(parts).map(part -> Identifier.fromNamespaceAndPath(mod, id + "_" + part)).toList();
        return new Look(Component.literal(name), Identifier.fromNamespaceAndPath(mod, "models/item/" + id + ".json"), worn,
            worn.stream().map(part -> part.withPath("items/" + part.getPath() + ".json")).toArray(Identifier[]::new));
    }

    /** The same piece in the ice, the fire, the venom, the void, the celestial, the solar, the lunar, the hell, the drake, the ocean, the crypt, the fallen, the crimson, the warlord, the pharaoh, the dwarf, the phoenix, the titan, the druid and the soulfire set. */
    static List<Look> all(String frost, String ember, String venom, String abyss, String heaven, String sun, String moon, String hell, String drake, String ocean, String crypt, String fallen, String crimson, String warlord, String pharaoh, String dwarf, String phoenix, String titan, String druid, String soulfire, String... parts) {
        return List.of(of("frostarmor", frost, parts), of("emberarmor", ember, parts), of("venomarmor", venom, parts), of("voidarmor", abyss, parts), of("celestialarmor", heaven, parts), of("solararmor", sun, parts), of("lunararmor", moon, parts), of("hellarmor", hell, parts), of("drakearmor", drake, parts), of("oceanarmor", ocean, parts), of("cryptarmor", crypt, parts), of("fallenarmor", fallen, parts), of("crimsonarmor", crimson, parts), of("warlordarmor", warlord, parts), of("pharaoharmor", pharaoh, parts), of("dwarfarmor", dwarf, parts), of("phoenixarmor", phoenix, parts), of("titanarmor", titan, parts), of("druidarmor", druid, parts), of("soulfirearmor", soulfire, parts));
    }

    /** The look an item asks for by its exact name, or null when it has none or the pack does not provide it. */
    static Look find(List<Look> looks, ItemStack stack) {
        var name = stack.getCustomName();
        if (name != null) for (var look : looks) if (look.name.equals(name)) return Crown.packOwns(stack, look.model, look.definitions) ? look : null;
        return null;
    }
}
