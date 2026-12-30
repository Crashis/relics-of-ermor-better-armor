package cz.sturc.frostarmor;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** One named piece of a set: the name that shows it, its inventory model in the pack and the parts it is worn as, which come with the mod. */
public record Look(Component name, Identifier model, List<Identifier> parts) {
    /** A set of the second collection: its namespace, the names of its pieces and what falls off its wings in flight. */
    record More(String space, String crown, String heart, String guard, String boots, String wings, String steed, SimpleParticleType trail) {}
    static final List<More> MORE = List.of(
        new More("bastionarmor", "Bastioncrown", "Bastionheart", "Bastionguard", "Bastionwalker", "Bastionwings", "Bastionsteed", ParticleTypes.CRIT),
        new More("inkarmor", "Inkcrown", "Inkheart", "Inkguard", "Inkwalker", "Inkwings", "Inksteed", ParticleTypes.SQUID_INK),
        new More("jesterarmor", "Jestercrown", "Jesterheart", "Jesterguard", "Jesterwalker", "Jesterwings", "Jestersteed", ParticleTypes.NOTE),
        new More("chitinarmor", "Chitincrown", "Chitinheart", "Chitinguard", "Chitinwalker", "Chitinwings", "Chitinsteed", ParticleTypes.WAX_ON),
        new More("paladinarmor", "Paladincrown", "Paladinheart", "Paladinguard", "Paladinwalker", "Paladinwings", "Paladinsteed", ParticleTypes.END_ROD),
        new More("legionarmor", "Legioncrown", "Legionheart", "Legionguard", "Legionwalker", "Legionwings", "Legionsteed", ParticleTypes.FIREWORK),
        new More("rajaharmor", "Rajahcrown", "Rajahheart", "Rajahguard", "Rajahwalker", "Rajahwings", "Rajahsteed", ParticleTypes.HAPPY_VILLAGER),
        new More("vikingarmor", "Vikingcrown", "Vikingheart", "Vikingguard", "Vikingwalker", "Vikingwings", "Vikingsteed", ParticleTypes.SNOWFLAKE),
        new More("sultanarmor", "Sultancrown", "Sultanheart", "Sultanguard", "Sultanwalker", "Sultanwings", "Sultansteed", ParticleTypes.ENCHANT),
        new More("cyberarmor", "Cybercrown", "Cyberheart", "Cyberguard", "Cyberwalker", "Cyberwings", "Cybersteed", ParticleTypes.ELECTRIC_SPARK),
        new More("nomadarmor", "Nomadcrown", "Nomadheart", "Nomadguard", "Nomadwalker", "Nomadwings", "Nomadsteed", ParticleTypes.WAX_OFF),
        new More("spartaarmor", "Spartacrown", "Spartaheart", "Spartaguard", "Spartawalker", "Spartawings", "Spartasteed", ParticleTypes.SMALL_FLAME),
        new More("samuraiarmor", "Samuraicrown", "Samuraiheart", "Samuraiguard", "Samuraiwalker", "Samuraiwings", "Samuraisteed", ParticleTypes.CHERRY_LEAVES),
        new More("athenaarmor", "Athenacrown", "Athenaheart", "Athenaguard", "Athenawalker", "Athenawings", "Athenasteed", ParticleTypes.ENCHANTED_HIT));

    static Look of(String mod, String name, String... parts) {
        String id = name.toLowerCase(java.util.Locale.ROOT).replace(" ", "");
        // A helmet is worn in one piece, and its inventory model is a smaller one.
        if (parts.length == 0) return new Look(Component.literal(name), Identifier.fromNamespaceAndPath(mod, "models/item/" + id + "_icon.json"), List.of(Identifier.fromNamespaceAndPath(mod, id)));
        return new Look(Component.literal(name), Identifier.fromNamespaceAndPath(mod, "models/item/" + id + ".json"),
            Stream.of(parts).map(part -> Identifier.fromNamespaceAndPath(mod, id + "_" + part)).toList());
    }

    /** The same piece in the ice, the fire, the venom, the void, the celestial, the solar, the lunar, the hell, the drake, the ocean, the crypt, the fallen, the crimson, the warlord, the pharaoh, the dwarf, the phoenix, the titan, the druid and the soulfire set, then in the sets of the second collection. */
    static List<Look> all(Function<More, String> piece, String frost, String ember, String venom, String abyss, String heaven, String sun, String moon, String hell, String drake, String ocean, String crypt, String fallen, String crimson, String warlord, String pharaoh, String dwarf, String phoenix, String titan, String druid, String soulfire, String... parts) {
        var first = List.of(of("frostarmor", frost, parts), of("emberarmor", ember, parts), of("venomarmor", venom, parts), of("voidarmor", abyss, parts), of("celestialarmor", heaven, parts), of("solararmor", sun, parts), of("lunararmor", moon, parts), of("hellarmor", hell, parts), of("drakearmor", drake, parts), of("oceanarmor", ocean, parts), of("cryptarmor", crypt, parts), of("fallenarmor", fallen, parts), of("crimsonarmor", crimson, parts), of("warlordarmor", warlord, parts), of("pharaoharmor", pharaoh, parts), of("dwarfarmor", dwarf, parts), of("phoenixarmor", phoenix, parts), of("titanarmor", titan, parts), of("druidarmor", druid, parts), of("soulfirearmor", soulfire, parts));
        return Stream.concat(first.stream(), MORE.stream().map(set -> of(set.space, piece.apply(set), parts))).toList();
    }

    /** The look an item asks for by its exact name, or null when it has none or the pack does not provide it. */
    static Look find(List<Look> looks, ItemStack stack) {
        var name = stack.getCustomName();
        if (name != null) for (var look : looks) if (look.name.equals(name)) return Crown.packOwns(stack, look.model) ? look : null;
        return null;
    }
}
