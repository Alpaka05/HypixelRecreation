package net.swofty.type.skyblockgeneric.enchantment.impl;

import lombok.NonNull;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.DamageEventEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EnchFromTable;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.DamageIndicator;
import net.swofty.type.skyblockgeneric.utility.HitType;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public class EnchantmentCleave implements Ench, EnchFromTable, DamageEventEnchant {
    private static final int MAXIMUM_TARGETS = 12;

    @Override
    public String getDescription(int level) {
        return "Deals <a>" + level * 5 + "% <7>of your damage dealt to other monsters within <a>"
                + Ench.format(radius(level)) + " <7>blocks of the target.";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.of(10, 20, 30, 40, 50, 200)
                .discounted(player, CustomCollectionAward.CLEAVE_DISCOUNT);
    }

    @Override
    public TableLevels getLevelsFromTableToApply(@NonNull SkyBlockPlayer player) {
        return getLevelsToApply(player).upTo(5);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 4;
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return EnchantItemGroups.MELEE_WEAPONS;
    }

    @Override
    public List<EnchantmentSource> getSourcesBesidesTable() {
        return List.of(new EnchantmentSource("Experiments", 6, 6),
                new EnchantmentSource("Bazaar", 6, 6));
    }

    @Override
    public void onDamageDealt(SkyBlockPlayer player, LivingEntity target, double damageDealt, int level) {
        float damage = (float) (damageDealt * level * 0.05);
        if (damage <= 0 || target.getInstance() == null) return;

        target.getInstance().getNearbyEntities(target.getPosition(), radius(level)).stream()
                .filter(entity -> entity != target && entity instanceof SkyBlockMob mob && !mob.isDead()
                        && entity.getEntityType() != EntityType.VILLAGER)
                .limit(MAXIMUM_TARGETS)
                .map(SkyBlockMob.class::cast)
                .toList()
                .forEach(mob -> {
                    mob.damage(HitType.ENCHANTMENT.mark(new Damage(DamageType.PLAYER_ATTACK, player, player,
                            player.getPosition(), damage)));
                    new DamageIndicator().damage(damage).pos(mob.getPosition()).critical(false).display(mob.getInstance());
                });
    }

    private static double radius(int level) {
        return 3 + level * 0.5;
    }
}
