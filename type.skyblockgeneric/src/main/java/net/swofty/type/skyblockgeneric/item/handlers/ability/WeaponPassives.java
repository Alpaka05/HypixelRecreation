package net.swofty.type.skyblockgeneric.item.handlers.ability;

import net.minestom.server.coordinate.Pos;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.darkauction.Greed;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointBankData;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AbilityComponent;
import net.swofty.type.skyblockgeneric.item.components.PetComponent;
import net.swofty.type.skyblockgeneric.item.handlers.ability.abilities.ExtremeFocusAbility;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.AttackService;

import java.util.EnumSet;
import java.util.Set;

public final class WeaponPassives {
    public static final String CLEAVE = "CLEAVE";
    private static final double CLEAVE_RADIUS = 3;
    private static final double CLEAVE_MAX_SHARE = 0.5;
    private static final double CLEAVE_MIN_SHARE = 0.4;

    private static final float LOVE_TAP_HEAL = 10;

    private static final Set<ItemStatistic> COMBAT_STATISTICS =
            EnumSet.range(ItemStatistic.HEALTH, ItemStatistic.SWING_RANGE);
    private static final Set<ServerType> MINING_ISLANDS = Set.of(
            ServerType.SKYBLOCK_GOLD_MINE, ServerType.SKYBLOCK_DEEP_CAVERNS, ServerType.SKYBLOCK_DWARVEN_MINES);
    private static final double BANK_BRUISER_COIN_CAP = 1_000_000_000;

    private WeaponPassives() {
    }

    /** What a held weapon adds to its own statistics depending on who is holding it. */
    public static ItemStatistics statistics(SkyBlockPlayer player, SkyBlockItem weapon) {
        return switch (weapon.getAttributeHandler().getPotentialType()) {
            case EMERALD_BLADE -> ItemStatistics.builder()
                    .withBase(ItemStatistic.DAMAGE, bankBruiserDamage(player)).build();
            case DAEDALUS_AXE -> daedalusStatistics(player, 4);
            case STARRED_DAEDALUS_AXE -> daedalusStatistics(player, 5);
            case STARRED_MIDAS_SWORD -> fraggedGreed(weapon.getAttributeHandler().getDarkAuctionPrice());
            case HYPERION -> perCatacombsLevel(player, ItemStatistic.INTELLIGENCE, 2);
            case VALKYRIE -> perCatacombsLevel(player, ItemStatistic.STRENGTH, 1);
            case SCYLLA -> perCatacombsLevel(player, ItemStatistic.CRITICAL_DAMAGE, 1);
            case ASTRAEA -> perCatacombsLevel(player, ItemStatistic.DEFENSE, 2);
            case TERMINATOR -> ItemStatistics.builder().withMultiplicative(ItemStatistic.CRITICAL_CHANCE, 0.25).build();
            case null, default -> ItemStatistics.empty();
        };
    }

    public static double damageMultiplier(SkyBlockItem weapon, SkyBlockMob target) {
        return switch (weapon.getAttributeHandler().getPotentialType()) {
            case NECRON_BLADE, HYPERION, VALKYRIE, SCYLLA, ASTRAEA ->
                    target.getMobTypes().contains(MobType.WITHER) ? 1.5 : 1;
            case EMERALD_BLADE -> MINING_ISLANDS.contains(HypixelConst.getTypeLoader().getType()) ? 2.5 : 1;
            case null, default -> 1;
        };
    }

    /** The Livid Dagger doubles critical hits from behind. */
    public static double criticalMultiplier(SkyBlockItem weapon, SkyBlockPlayer player, SkyBlockMob target, boolean critical) {
        return critical && weapon.getAttributeHandler().getPotentialType() == ItemType.LIVID_DAGGER
                && isBehind(player.getPosition(), target.getPosition()) ? 2 : 1;
    }

    public static boolean isBehind(Pos attacker, Pos target) {
        return target.withPitch(0).direction().dot(attacker.sub(target).asVec()) < 0;
    }

    public static double bankBruiserDamage(SkyBlockPlayer player) {
        return bankBruiserDamage(player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.BANK_DATA, DatapointBankData.class).getValue().getAmount());
    }

    static double bankBruiserDamage(double coins) {
        return 2.5 * Math.pow(Math.clamp(coins, 0, BANK_BRUISER_COIN_CAP), 0.25);
    }

    private static ItemStatistics daedalusStatistics(SkyBlockPlayer player, int damagePerTamingLevel) {
        return petCombatStatistics(player).addBase(ItemStatistic.DAMAGE,
                (double) damagePerTamingLevel * player.getSkills().getCurrentLevel(SkillCategories.TAMING));
    }

    /** The base Combat stats of the active pet. */
    public static ItemStatistics petCombatStatistics(SkyBlockPlayer player) {
        ItemStatistics.Builder statistics = ItemStatistics.builder();
        SkyBlockItem pet = player.getPetData().getEnabledPet();
        if (pet != null) {
            ItemStatistics petStatistics = pet.getComponent(PetComponent.class).getStatistics(pet);
            COMBAT_STATISTICS.forEach(statistic -> statistics.withBase(statistic, petStatistics.getBase(statistic)));
        }
        return statistics.build();
    }

    /** The regular bonus is stored on the sword when it is won; only the raised cap comes on top. */
    private static ItemStatistics fraggedGreed(long pricePaid) {
        double extra = Greed.bonus(pricePaid, true) - Greed.bonus(pricePaid, false);
        return ItemStatistics.builder().withBase(ItemStatistic.DAMAGE, extra).withBase(ItemStatistic.STRENGTH, extra).build();
    }

    private static ItemStatistics perCatacombsLevel(SkyBlockPlayer player, ItemStatistic statistic, double amount) {
        double level = player.getDungeonData().catacombsLevel();
        return ItemStatistics.builder().withBase(ItemStatistic.DAMAGE, level).withBase(statistic, level * amount).build();
    }

    /** Runs after a melee hit landed on {@code target}. */
    public static void afterMeleeHit(SkyBlockPlayer player, SkyBlockItem weapon, SkyBlockMob target, float damage, boolean critical) {
        player.getAbilityHandler().removeBuff(ExtremeFocusAbility.NEXT_HIT_BUFF);
        if (weapon.getAttributeHandler().getPotentialType() == ItemType.ZOMBIE_SOLDIER_CUTLASS
                && player.getDungeonRun() != null) player.heal(LOVE_TAP_HEAL);
        if (!weapon.hasComponent(AbilityComponent.class)
                || !weapon.getComponent(AbilityComponent.class).getAbilityIds().contains(CLEAVE)
                || target.getInstance() == null) return;

        for (SkyBlockMob mob : AbilityDamage.mobsWithin(target.getInstance(), target.getPosition(), CLEAVE_RADIUS)) {
            if (mob == target) continue;
            double share = cleaveShare(mob.getPosition().distance(target.getPosition()));
            AttackService.applyHit(player, mob, (float) (damage * share), critical);
        }
    }

    static double cleaveShare(double distance) {
        double reach = Math.min(1, distance / CLEAVE_RADIUS);
        return CLEAVE_MAX_SHARE - (CLEAVE_MAX_SHARE - CLEAVE_MIN_SHARE) * reach;
    }
}
