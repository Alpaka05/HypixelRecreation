package net.swofty.type.skyblockgeneric.minion.actions;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.Instance;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.utility.MathUtility;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.minion.IslandMinionData;
import net.swofty.type.skyblockgeneric.minion.MinionAction;
import net.swofty.type.skyblockgeneric.utility.DamageIndicator;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

@RequiredArgsConstructor
@Getter
public class MinionKillMobAction extends MinionAction {
    private final Supplier<SkyBlockMob> mobSupplier;
    private SkyBlockMob template;

    @Override
    protected @Nullable Work findPlacement(IslandMinionData.IslandMinion minion, Instance island) {
        List<Pos> positions = getReach(minion);
        if (findMob(positions, island) != null) return null;

        Collections.shuffle(positions);
        Pos free = positions.stream()
                .filter(pos -> island.getBlock(pos).air() && island.getBlock(pos.add(0, 1, 0)).air())
                .findFirst().orElseThrow(() -> new RuntimeException("No position to spawn mob"));
        return new Work(free, () -> mobSupplier.get().setInstance(island, free.add(0.5, 0, 0.5)));
    }

    /** Mobs only live on a loaded island, so there is nothing to prepare for the time offline. */
    @Override
    public boolean fillGap(IslandMinionData.IslandMinion minion, Instance island) {
        return false;
    }

    @Override
    protected @NotNull Work findHarvest(IslandMinionData.IslandMinion minion, Instance island) {
        SkyBlockMob mob = findMob(getReach(minion), island);
        if (mob == null) return new Work(minion.getPosition().add(1, 0, 0), () -> {
        });

        return new Work(mob.getPosition(), () -> {
            if (mob.isDead()) return;

            DamageIndicator indicator = new DamageIndicator();
            indicator.pos(mob.getPosition());
            indicator.damage(mob.getHealth());
            indicator.critical(false);
            indicator.display(island);

            mob.damage(new Damage(DamageType.GENERIC_KILL, null, minion.getMinionEntity(), null, 0));
            mob.kill();
        });
    }

    @Override
    public @NotNull Map<ItemType, Integer> rollDrops() {
        return roll(getTemplate().getLootTable());
    }

    private synchronized SkyBlockMob getTemplate() {
        if (template == null) template = mobSupplier.get();
        return template;
    }

    private @Nullable SkyBlockMob findMob(List<Pos> positions, Instance island) {
        Class<? extends SkyBlockMob> mobClass = getTemplate().getClass();
        return positions.stream()
                .flatMap(pos -> SkyBlockMob.getMobFromFuzzyPosition(pos).stream())
                .filter(mob -> mob.getInstance() == island && mob.getClass() == mobClass)
                .findFirst().orElse(null);
    }

    private static List<Pos> getReach(IslandMinionData.IslandMinion minion) {
        List<Pos> positions = new ArrayList<>();
        for (Pos pos : MathUtility.getRangeExcludingSelf(minion.getPosition(), 2 + minion.getBonusRange())) {
            for (int height = -3; height <= 2; height++) {
                positions.add(pos.add(0, height, 0));
            }
        }
        return positions;
    }
}
