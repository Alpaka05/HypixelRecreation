package net.swofty.type.skyblockgeneric.item.set.effects;

import net.minestom.server.entity.EntityType;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.Set;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.DEFENSE;

public final class ZombieHatEffect extends ArmorSetEffect {
    private static final Set<EntityType> ZOMBIES = Set.of(EntityType.ZOMBIE, EntityType.ZOMBIE_VILLAGER,
            EntityType.HUSK, EntityType.DROWNED, EntityType.ZOMBIFIED_PIGLIN);

    @Override
    public String getName() { return ""; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.PIECE; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Gives <sbstat:defense:+10> for each",
                "Zombie within <a>8 <7>blocks.");
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        SkyBlockPlayer player = context.player();
        if (player.getInstance() == null) return ItemStatistics.empty();
        long zombies = AbilityDamage.mobsWithin(player.getInstance(), player.getPosition(), 8).stream()
                .filter(mob -> ZOMBIES.contains(mob.getEntityType())).count();
        return baseStatistic(DEFENSE, 10 * zombies);
    }
}
