package net.swofty.type.skyblockgeneric.item.set.effects;

import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.MAGIC_FIND;

public final class CrownOfAvariceOverindulgenceEffect extends ArmorSetEffect {
    public static final long MAX_COINS_CONSUMED = 1_000_000_000;
    private static final int CONSUMED_COINS_MULTIPLIER = 5;
    private static final int KEPT_COINS_MULTIPLIER = 2;

    @Override
    public String getName() { return "Overindulgence"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.ABILITY; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return description(0);
    }

    @Override
    public List<String> getDescription(ArmorSetContext context, SkyBlockItem item) {
        return description(coinsConsumed(item));
    }

    private static List<String> description(long coins) {
        List<String> lines = new ArrayList<>(List.of("<2>✿ Mythological <7>mobs deal <c>1.5x", "<7>damage.", ""));
        if (coins < MAX_COINS_CONSUMED) {
            lines.addAll(List.of("You gain <a>5x <6>Coins <7>from <e>Griffin",
                    "<e>Burrows <7>and <2>✿ Mythological <7>mobs,",
                    "but they are consumed by this helmet.",
                    "<8>(Perk changes at 1B Coins consumed)"));
        } else {
            lines.addAll(List.of("You gain <a>2x <6>Coins <7>from <e>Griffin",
                    "<e>Burrows <7>and <2>✿ Mythological <7>mobs."));
        }
        lines.addAll(List.of("",
                "Grants <b>+1✯ Magic Find <7>against <2>✿",
                "<2>Mythological <7>mobs and deal <c>+0.015x❁",
                "<c>Damage <7>for each digit of <6>Coins",
                "consumed.",
                "",
                "Coins Consumed: <6>" + StringUtility.commaify(coins),
                "  <c>+" + damageMultiplier(coins).stripTrailingZeros().toPlainString() + "x❁ Damage",
                "  <b>+" + digits(coins) + "✯ Magic Find <2>✿"));
        return lines;
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }

    @Override
    public ItemStatistics getStatisticsAgainst(ArmorSetContext context, LivingEntity enemy) {
        return CrownOfGreedIndulgenceEffect.isMythological(enemy)
                ? baseStatistic(MAGIC_FIND, digits(coinsConsumed(wornHelmet(context.player())))) : ItemStatistics.empty();
    }

    @Override
    public float modifyOutgoingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        return CrownOfGreedIndulgenceEffect.isMythological(mob)
                ? damage * damageMultiplier(coinsConsumed(wornHelmet(context.player()))).floatValue() : damage;
    }

    @Override
    public float modifyIncomingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        return CrownOfGreedIndulgenceEffect.isMythological(mob) ? damage * 1.5F : damage;
    }

    /** What is left of a mob's coins for the player once the crown, if they wear one, took its share. */
    public static int coinsFor(SkyBlockPlayer player, SkyBlockMob mob, int coins) {
        if (coins <= 0 || !CrownOfGreedIndulgenceEffect.isMythological(mob)) return coins;
        SkyBlockItem crown = wornHelmet(player);
        ItemType type = crown.getAttributeHandler().getPotentialType();
        if (type != ItemType.CROWN_OF_AVARICE && type != ItemType.CROWN_OF_AVARICE_CELEBRATION) return coins;
        long consumed = coinsConsumed(crown);
        if (consumed >= MAX_COINS_CONSUMED) return coins * KEPT_COINS_MULTIPLIER;
        player.updateItem(PlayerItemOrigin.HELMET, item -> item.getAttributeHandler().setCoinsConsumed(
                Math.min(MAX_COINS_CONSUMED, consumed + (long) coins * CONSUMED_COINS_MULTIPLIER)));
        return 0;
    }

    static long coinsConsumed(SkyBlockItem crown) {
        return crown.getAttributeHandler().getPotentialType() == ItemType.CROWN_OF_AVARICE_CELEBRATION
                ? MAX_COINS_CONSUMED : crown.getAttributeHandler().getCoinsConsumed();
    }

    private static SkyBlockItem wornHelmet(SkyBlockPlayer player) {
        return new SkyBlockItem(player.getHelmet());
    }

    private static int digits(long coins) {
        return coins == 0 ? 0 : String.valueOf(coins).length();
    }

    private static BigDecimal damageMultiplier(long coins) {
        return BigDecimal.valueOf(1000 + 15L * digits(coins), 3);
    }
}
