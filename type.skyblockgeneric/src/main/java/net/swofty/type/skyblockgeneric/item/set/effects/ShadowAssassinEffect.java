package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.dungeon.DungeonRun;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.STRENGTH;

public final class ShadowAssassinEffect extends ArmorSetEffect {
    private final Map<UUID, Kills> kills = new ConcurrentHashMap<>();

    @Override
    public String getName() { return "Shadow Assassin"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Grants <sbstat:strength:+1> for every mob",
                "you kill in <c>The Catacombs<7>.",
                "<8>(Strength resets after each run)");
    }

    @Override
    public void onMobKill(ArmorSetContext context, SkyBlockMob mob) {
        DungeonRun run = context.player().getDungeonRun();
        if (run == null) return;
        kills.compute(context.player().getUuid(), (_, previous) ->
                new Kills(run.id(), previous != null && previous.run().equals(run.id()) ? previous.amount() + 1 : 1));
    }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        DungeonRun run = context.player().getDungeonRun();
        Kills current = kills.get(context.player().getUuid());
        return run != null && current != null && current.run().equals(run.id())
                ? baseStatistic(STRENGTH, current.amount()) : ItemStatistics.empty();
    }

    private record Kills(UUID run, int amount) {
    }
}
