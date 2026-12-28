package net.swofty.type.skyblockgeneric.utility;

import net.minestom.server.entity.damage.Damage;
import net.minestom.server.tag.Tag;
import net.minestom.server.entity.damage.EntityDamage;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import org.tinylog.Logger;

public record DeathMessageCreator(Damage type) {
    /** What happened to the victim for deaths no damage type describes, e.g. {@code digested by The Matriarch}. */
    public static final Tag<String> FATE = Tag.String("skyblock_death_fate");

    public String createPersonal() {
        if (type.hasTag(FATE)) return "were " + type.getTag(FATE) + ".";
        return switch (type.getType().name()) {
            case "minecraft:mob_attack":
                yield "were slain by " + ((SkyBlockMob) ((EntityDamage) type).getSource()).getDisplayName() + ".";
            case "minecraft:out_of_world":
                yield "fell out of the world.";
            case "minecraft:on_fire":
                yield "burned to death.";
            case "minecraft:fall":
                yield "fell from a high place.";
            default:
                Logger.warn("Unknown death type: " + type.getType().name());
                yield "died.";
        };
    }

    public String createOther() {
        if (type.hasTag(FATE)) return "was " + type.getTag(FATE) + ".";
        return switch (type.getType().name()) {
            case "minecraft:mob_attack":
                yield "was slain by " + ((SkyBlockMob) ((EntityDamage) type).getSource()).getDisplayName() + ".";
            case "minecraft:out_of_world":
                yield "fell out of the world.";
            case "minecraft:on_fire":
                yield "burned to death.";
            case "minecraft:fall":
                yield "fell from a high place.";
            default:
                Logger.warn("Unknown death type: " + type.getType().name());
                yield "died.";
        };
    }
}
