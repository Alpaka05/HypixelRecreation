package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.slayer.zombie.HealingWand;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

public final class ReaperTrollingTheReaperEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Trolling the Reaper"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Healing Wands heal <a>+50%<7>.", "Gain <sbstat:defense:+100> against <2>Undead <7>mobs.",
                "Deal <c>+100% <7>damage to <2>Undead <7>mobs but", "<c>1% <7>to all other mobs.");
    }

    @Override
    public void onEquip(SkyBlockPlayer player) {
        HealingWand.setReaperSetWorn(player, true);
    }

    @Override
    public void onUnequip(SkyBlockPlayer player) {
        HealingWand.setReaperSetWorn(player, false);
    }

    @Override
    public float modifyIncomingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        if (!mob.getMobTypes().contains(MobType.UNDEAD)) return damage;
        double defense = context.player().getStatistics().allStatistics().getOverall(ItemStatistic.DEFENSE)
                + ZombieBulwarkEffect.totalDefense(context);
        return ZombieBulwarkEffect.withExtraDefense(damage, defense, 100);
    }

    @Override
    public float modifyOutgoingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        return mob.getMobTypes().contains(MobType.UNDEAD) ? damage : damage * 0.01F;
    }

    @Override
    public double additiveDamage(ArmorSetContext context, SkyBlockMob mob) {
        return mob.getMobTypes().contains(MobType.UNDEAD) ? 100 : 0;
    }
}
