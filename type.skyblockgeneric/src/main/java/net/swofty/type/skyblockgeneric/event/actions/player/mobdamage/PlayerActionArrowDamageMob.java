package net.swofty.type.skyblockgeneric.event.actions.player.mobdamage;

import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.event.entity.projectile.ProjectileCollideWithEntityEvent;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.enchantment.abstr.DamageEventEnchant;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentRend;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentSoulEater;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentOverload;
import net.swofty.type.skyblockgeneric.entity.ArrowEntityImpl;
import net.swofty.type.skyblockgeneric.entity.mob.MobPart;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossRider;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureMob;
import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.events.PlayerDamageMobValueUpdateEvent;
import net.swofty.type.skyblockgeneric.item.ItemAttributeHandler;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;
import net.swofty.type.skyblockgeneric.item.set.impl.SetHitType;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetEffectDispatcher;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.item.upgrade.EssencePerk;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import net.swofty.type.skyblockgeneric.slayer.enderman.EndermanKatana;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.PlayerStatistics;
import net.swofty.type.skyblockgeneric.utility.AttackService;
import net.swofty.type.skyblockgeneric.utility.HitType;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class PlayerActionArrowDamageMob implements HypixelEventClass {

    @PhasedEvent(node = EventNodes.ALL, requireDataLoaded = false, phase = EventPhase.GAMEPLAY)
    public void run(ProjectileCollideWithEntityEvent event) {
        ArrowEntityImpl arrow;
        if (event.getEntity() instanceof ArrowEntityImpl arrowEntity)
            arrow = arrowEntity;
        else return;

        SkyBlockMob collidedWith;
        if (SlayerBossRider.resolve(MobPart.resolve(event.getTarget())) instanceof SkyBlockMob target)
            collidedWith = target;
        else return;
        if (collidedWith instanceof SlayerBossMob boss && boss.getAbility().isImmuneToRanged()) return;

        SkyBlockPlayer shooter;
        if (arrow.getShooter() instanceof SkyBlockPlayer player)
            shooter = player;
        else return;

        hit(shooter, collidedWith, arrow, ReforgeBonuses.arrowMultiplier(shooter, collidedWith, event.getCollisionPosition()));
        arrow.getOnImpact().accept(event.getCollisionPosition(), collidedWith);
    }

    public static void hit(SkyBlockPlayer shooter, SkyBlockMob mob, ArrowEntityImpl arrow) {
        hit(shooter, mob, arrow, 1);
    }

    private static void hit(SkyBlockPlayer shooter, SkyBlockMob mob, ArrowEntityImpl arrow, double multiplier) {
        if (mob instanceof SeaCreatureMob && new SkyBlockItem(shooter.getItemInMainHand())
                .getAttributeHandler().getPotentialType() != ItemType.PRISMARINE_BOW) return;
        hit(shooter, mob, arrow.getArrowItem().getAttributeHandler().getStatistics(),
                arrow.getDamageMultiplier().applyAsDouble(mob) * multiplier);
    }

    /** Deals the damage of a shot, also for weapons that throw something else than an arrow. */
    public static void hit(SkyBlockPlayer shooter, SkyBlockMob mob, @Nullable ItemStatistics ammunition, double multiplier) {
        ItemStatistics playerStats = shooter.getStatistics().attackStatistics(mob, true);
        if (ammunition != null) playerStats = ItemStatistics.add(playerStats, ammunition);

        Map.Entry<Double, Boolean> hit = PlayerStatistics.runPrimaryDamageFormula(playerStats, mob.getStatistics(), mob);
        double damage = (hit.getKey() + EnchantmentSoulEater.consume(shooter, mob, hit.getValue())) * multiplier
                * ArmorSetEffectDispatcher.getArrowDamageMultiplier(shooter, mob) * ActiveEffectService.bowDamageMultiplier(shooter);
        if (mob instanceof SlayerBossMob boss) {
            damage *= boss.getAbility().arrowDamageMultiplier(new SkyBlockItem(shooter.getItemInMainHand()));
        }
        boolean critical = hit.getValue();
        ItemAttributeHandler weapon = new SkyBlockItem(shooter.getItemInMainHand()).getAttributeHandler();
        SkyBlockEnchantment overload = weapon.getEnchantment(EnchantmentType.OVERLOAD);
        if (critical && overload != null && overload.isUsableBy(shooter)) {
            damage *= EnchantmentOverload.megaCriticalMultiplier(overload.level(), playerStats.getOverall(ItemStatistic.CRITICAL_CHANCE));
        }

        damage = shooter.getPetData().dispatch(new PetEvent.OutgoingDamage(shooter, null, mob, true, damage)).damage()
                + EssencePerk.openingDamage(shooter, mob);
        PlayerDamageMobValueUpdateEvent valueEvent = new PlayerDamageMobValueUpdateEvent(shooter, (float) damage, mob);
        SkyBlockValueEvent.callValueUpdateEvent(valueEvent);
        float damageAmount = ((Number) valueEvent.getValue()).floatValue();
        if (mob instanceof SlayerBossMob boss && boss.getAbility().absorbArrow(boss, damageAmount)) return;
        if (!AttackService.applyHit(shooter, mob, damageAmount, critical, HitType.PROJECTILE)) return;
        ArmorSetEffectDispatcher.onMobHit(shooter, mob, damageAmount, SetHitType.ARROW);
        ActiveEffectService.onHit(shooter, mob);
        mob.recordHit(shooter.getUuid());

        double ferocity = playerStats.getOverall(ItemStatistic.FEROCITY)
                + EndermanKatana.soulcryFerocity(shooter, mob);
        AttackService.scheduleExtraHits(shooter, mob, damageAmount, critical, ferocity, DamageType.ARROW);

        weapon.getEnchantments()
                .filter(enchantment -> enchantment.type().getEnch().getGroups().contains(EnchantItemGroups.BOW)
                        && enchantment.isUsableBy(shooter))
                .forEach(enchantment -> {
                    if (enchantment.type().getEnch() instanceof DamageEventEnchant damageEventEnchant) {
                        damageEventEnchant.onDamageDealt(shooter, mob, damageAmount, enchantment.level());
                    }
                });

        SkyBlockItem mainHandItem = PlayerItemOrigin.getFromCache(shooter.getUuid()).get(PlayerItemOrigin.MAIN_HAND);
        EnchantmentRend.onArrowHit(shooter, mob, damageAmount, critical);
        SkyBlockItem pet = shooter.getPetData().getEnabledPet();
        shooter.getPetData().dispatch(new PetEvent.RangedDamageDealt(shooter, pet, mob, mainHandItem, damageAmount));
    }
}
