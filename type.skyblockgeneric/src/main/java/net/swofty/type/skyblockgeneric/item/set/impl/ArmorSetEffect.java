package net.swofty.type.skyblockgeneric.item.set.impl;

import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.Set;

public abstract class ArmorSetEffect {
    public abstract String getName();

    public abstract ArmorSetBonusType getType();

    public abstract List<String> getDescription(ArmorSetContext context);

    /** The description on one particular piece, for bonuses that differ per piece. */
    public List<String> getDescription(ArmorSetContext context, SkyBlockItem item) {
        return getDescription(context);
    }

    public int getRequiredPieces(ArmorSetContext context) {
        return context.registry().getPieceCount();
    }

    public Set<ItemType> getRequiredItems() {
        return Set.of();
    }

    public boolean isRelevantTo(ItemType itemType) {
        return getRequiredItems().isEmpty() || getRequiredItems().contains(itemType);
    }

    public boolean isActive(ArmorSetContext context) {
        return getRequiredItems().isEmpty()
                ? context.wornPieces() >= getRequiredPieces(context)
                : context.wornItems().containsAll(getRequiredItems());
    }

    public ItemStatistics getStatistics(ArmorSetContext context) {
        return ItemStatistics.empty();
    }

    /** Statistics that only count against {@code mob}, on top of {@link #getStatistics}. */
    public ItemStatistics getStatisticsAgainst(ArmorSetContext context, SkyBlockMob mob) {
        return ItemStatistics.empty();
    }

    public float modifyIncomingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        return damage;
    }

    public float modifyOutgoingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        return damage;
    }

    /** Percent added to the additive damage multiplier, for bonuses that do not multiply the finished damage. */
    public double additiveDamage(ArmorSetContext context, SkyBlockMob mob) {
        return 0;
    }

    public int modifyManaCost(ArmorSetContext context, int manaCost) {
        return manaCost;
    }

    /** Called for every melee hit that landed, unlike {@link #modifyOutgoingDamage}, which also sees swings on cooldown. */
    public void onMeleeHit(ArmorSetContext context, SkyBlockMob mob) {
    }

    /** Bonuses computed from the wearer's finished statistics, e.g. one stat turned into another. */
    public ItemStatistics convertStatistics(ItemStatistics total) {
        return total;
    }

    public void onMobKill(ArmorSetContext context, SkyBlockMob mob) {
    }

    public void onMobHit(ArmorSetContext context, SkyBlockMob mob, float damage, SetHitType hitType) {
    }

    public void onSneak(ArmorSetContext context) {
    }

    public double getArrowSpeedMultiplier(ArmorSetContext context) {
        return 1;
    }

    /** The damage multiplier of the two extra arrows fired with each shot, 0 for none. */
    public double getExtraArrowDamage(ArmorSetContext context) {
        return 0;
    }

    public Text getActionBarDisplay(ArmorSetContext context) {
        return Text.empty();
    }

    public void onEquip(SkyBlockPlayer player) {
    }

    public void onUnequip(SkyBlockPlayer player) {
    }

    protected ItemStatistics baseStatistic(ItemStatistic statistic, double value) {
        return ItemStatistics.builder().withBase(statistic, value).build();
    }

    protected String statistic(ItemStatistic statistic, double value) {
        String signedValue = value > 0 ? "+" + StringUtility.decimalify(value, 1) : StringUtility.decimalify(value, 1);
        return "<sbstat:" + statistic.name().toLowerCase() + ":" + signedValue + ">";
    }
}
