package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.DEFENSE;

public final class WerewolfRegenerativeHowlEffect extends ArmorSetEffect {
    private static final int MAXIMUM_STACKS = 10;
    private static final long DURATION_MS = 5_000;

    private final Map<UUID, Deque<Long>> stacks = new ConcurrentHashMap<>();

    @Override
    public String getName() { return "Regenerative Howl"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Upon activating <c>Ferocity <7>gain <a>50",
                "<a>Defense <7>for 5s (up to 10 stacks).");
    }

    @Override
    public void onFerocity(ArmorSetContext context, SkyBlockMob mob) {
        addStack(context.player().getUuid(), System.currentTimeMillis());
    }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        return baseStatistic(DEFENSE, 50 * activeStacks(context.player().getUuid(), System.currentTimeMillis()));
    }

    synchronized void addStack(UUID wearer, long now) {
        if (activeStacks(wearer, now) >= MAXIMUM_STACKS) stacks.get(wearer).poll();
        stacks.computeIfAbsent(wearer, _ -> new ArrayDeque<>()).add(now + DURATION_MS);
    }

    synchronized int activeStacks(UUID wearer, long now) {
        Deque<Long> expirations = stacks.get(wearer);
        if (expirations == null) return 0;
        while (!expirations.isEmpty() && now >= expirations.peek()) expirations.poll();
        return expirations.size();
    }
}
