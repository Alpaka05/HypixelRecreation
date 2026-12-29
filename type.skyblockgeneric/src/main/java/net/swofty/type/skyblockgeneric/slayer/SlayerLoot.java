package net.swofty.type.skyblockgeneric.slayer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;
import java.util.random.RandomGenerator;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSlayer;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.rngmeter.RNGMeterService;
import net.swofty.type.skyblockgeneric.rngmeter.RNGMeterState;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryEffects;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * A slayer boss's drops. Every entry rolls on its own, needs the player's slayer level for that boss,
 * and is raised by Magic Find; the RNG Meter only works for the owner of the boss.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SlayerLoot {
    /** Drops this rare or rarer are announced in chat. */
    private static final double ANNOUNCED_CHANCE = 5D;
    private static final int MAX_STACK = 64;

    public record Result(SlayerDrop drop, int amount, double chancePercent) {
    }

    public static void award(SkyBlockPlayer player, SlayerBossMob boss, boolean owner) {
        SlayerType type = boss.getProfile().type();
        SlayerTierDefinition tier = boss.getProfile().tier();
        SlayerDefinition definition = SlayerRegistry.get(type);
        if (definition == null) {
            return;
        }
        DatapointSlayer.SlayerData data = player.getSlayerData();
        int level = SlayerRewards.level(data, type);
        double magicFind = player.getStatistics().allStatistics(player, boss).getOverall(ItemStatistic.MAGIC_FIND)
            + definition.bossMagicFind(level);
        RandomGenerator random = RandomGenerator.getDefault();
        Pos position = boss.getPosition();

        tier.tokenItem().ifPresent(token -> {
            int amount = random.nextInt(tier.tokenDrops(), Math.max(tier.tokenDrops(), tier.tokenDropsMax()) + 1);
            give(player, token, amount * copies(1D, magicFind, random), position);
        });

        SlayerRNGMeter meter = SlayerRNGMeter.of(definition, data);
        SlayerRNGMeter.Reward selected = owner ? selected(player, meter) : null;
        double storedXp = selected == null ? 0 : RNGMeterService.get(player, meter).storedXp();
        for (Result result : roll(definition.drops(), tier.tier(), level, magicFind, selected, storedXp,
                item -> AccessoryEffects.dropChanceMultiplier(player, item), random)) {
            for (int left = result.amount(); left > 0; left -= MAX_STACK) {
                int stack = Math.min(left, MAX_STACK);
                player.giveLoot(result.drop().createItem(stack), stack, position);
            }
            if (selected != null && selected.drop() == result.drop()) {
                RNGMeterService.selectedDropObtained(player, meter, selected);
            }
            if (result.chancePercent() <= ANNOUNCED_CHANCE) {
                announce(player, result, magicFind);
            }
        }
    }

    static List<Result> roll(List<SlayerDrop> drops, SlayerTier tier, int level, double magicFind,
                             @Nullable SlayerRNGMeter.Reward selected, double storedXp, RandomGenerator random) {
        return roll(drops, tier, level, magicFind, selected, storedXp, _ -> 1, random);
    }

    private static List<Result> roll(List<SlayerDrop> drops, SlayerTier tier, int level, double magicFind,
                                     @Nullable SlayerRNGMeter.Reward selected, double storedXp,
                                     ToDoubleFunction<ItemType> chanceMultiplier, RandomGenerator random) {
        List<Result> results = new ArrayList<>();
        for (SlayerDrop drop : drops) {
            SlayerDrop.Roll roll = drop.rolls().get(tier);
            if (roll == null || level < drop.requiredLevel()) {
                continue;
            }
            double chance = roll.chancePercent() / 100D * chanceMultiplier.applyAsDouble(drop.item());
            boolean guaranteed = false;
            if (selected != null && selected.drop() == drop) {
                chance = RNGMeterService.applyDropRate(new RNGMeterState(selected.id(), storedXp), selected, chance);
                guaranteed = storedXp >= selected.requiredXp();
            }
            int copies = Math.max(guaranteed ? 1 : 0, copies(chance, magicFind, random));
            if (copies > 0) {
                results.add(new Result(drop, copies * random.nextInt(roll.minimum(), roll.maximum() + 1),
                    roll.chancePercent()));
            }
        }
        return results;
    }

    /** Magic Find past a certain drop turns into a chance for another copy. */
    static int copies(double chance, double magicFind, RandomGenerator random) {
        double expected = chance * (1 + Math.max(0, magicFind) / 100D);
        int certain = (int) expected;
        return certain + (random.nextDouble() < expected - certain ? 1 : 0);
    }

    private static @Nullable SlayerRNGMeter.Reward selected(SkyBlockPlayer player, SlayerRNGMeter meter) {
        String selected = RNGMeterService.get(player, meter).selectedReward();
        return meter.rewards().stream()
            .filter(reward -> reward.id().equalsIgnoreCase(selected))
            .findFirst()
            .orElse(null);
    }

    static void give(SkyBlockPlayer player, ItemType item, int amount, Pos position) {
        for (int left = amount; left > 0; left -= MAX_STACK) {
            int stack = Math.min(left, MAX_STACK);
            player.giveLoot(new SkyBlockItem(item, stack), stack, position);
        }
    }

    private static void announce(SkyBlockPlayer player, Result result, double magicFind) {
        String title = switch (SlayerDrop.rarity(result.chancePercent())) {
            case EXTRAORDINARY -> "<5><l>VERY RARE DROP! </l>";
            case PRAY_RNGESUS -> "<d><l>CRAZY RARE DROP! </l>";
            case RNGESUS_INCARNATE -> "<c><l>INSANE DROP! </l>";
            default -> "<b><l>RARE DROP!</l>";
        };
        Text name = result.amount() == 1
            ? result.drop().displayName()
            : Text.of("<7>{}x {}", result.amount(), result.drop().displayName());
        Text bonus = magicFind > 0
            ? Text.of(" <b>(+{}% {})", Math.round(magicFind), ItemStatistic.MAGIC_FIND.getCompleteDisplayName())
            : Text.empty();
        player.sendMessage(Text.of(title + " <7>({}<7>){}", name, bonus));
        player.playSound(Sound.sound(Key.key("entity.player.levelup"), Sound.Source.PLAYER, 1f, 1f));
    }
}
