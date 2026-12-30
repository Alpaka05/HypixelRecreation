package net.swofty.type.skyblockgeneric.event.actions.player.mobdamage;

import net.minestom.server.entity.Entity;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.event.entity.EntityAttackEvent;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.generic.utility.MathUtility;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.enchantment.abstr.DamageEventEnchant;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentSoulEater;
import net.swofty.type.skyblockgeneric.entity.mob.MobPart;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossRider;
import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.events.PlayerDamageMobValueUpdateEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryEffects;
import net.swofty.type.skyblockgeneric.item.handlers.equipment.CrimsonEquipment;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;
import net.swofty.type.skyblockgeneric.item.set.impl.SetHitType;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetEffectDispatcher;
import net.swofty.type.skyblockgeneric.item.handlers.ability.WeaponPassives;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.components.ItemRequirementsComponent;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetEffectDispatcher;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.item.upgrade.EssencePerk;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import net.swofty.type.skyblockgeneric.slayer.enderman.EndermanKatana;
import net.swofty.type.skyblockgeneric.slayer.zombie.ZombieSlayerWeapon;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.AttackService;
import net.swofty.type.skyblockgeneric.utility.HitType;

import java.util.Map;

public class PlayerActionDamageMob implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.ALL, requireDataLoaded = false, phase = EventPhase.GAMEPLAY)
    public void run(EntityAttackEvent event) {
        if (event.getTarget() instanceof SkyBlockPlayer) return;
        if (!(event.getEntity() instanceof SkyBlockPlayer player)) return;
        SkyBlockItem heldItem = new SkyBlockItem(player.getItemInMainHand());
        if (heldItem.hasComponent(ItemRequirementsComponent.class)
                && !heldItem.getComponent(ItemRequirementsComponent.class).ensureCanUse(player)) return;

        Entity targetEntity = SlayerBossRider.resolve(MobPart.resolve(event.getTarget()));
        SkyBlockMob mob;
        if (targetEntity instanceof SkyBlockMob skyBlockMob)
            mob = skyBlockMob;
        else return;
        LivingEntity targetLivingEntity = (LivingEntity) targetEntity;

        boolean absorbsHits = mob instanceof SlayerBossMob boss && boss.getAbility().absorbsHits();
        if (!absorbsHits && mob.isInvulnerableTo(player.getUuid())) return;
        mob.startInvulnerability(player.getUuid(),
                MathUtility.ticksToMilliseconds(player.getStatistics().getInvulnerabilityTime()));

        ItemStatistics entityStats = mob.getStatistics();
        Map.Entry<Double, Boolean> hit = player.getStatistics().runPrimaryDamageFormula(entityStats, player, targetLivingEntity);

        double damage = hit.getKey() + EnchantmentSoulEater.consume(player, mob, hit.getValue());
        damage = player.getPetData().dispatch(new PetEvent.OutgoingDamage(player, null, mob, false, damage)).damage();
        damage *= AccessoryEffects.meleeDamageMultiplier(player, mob);
        boolean critical = hit.getValue();
        damage *= ReforgeBonuses.meleeMultiplier(player, heldItem, mob, critical);
        damage *= WeaponPassives.criticalMultiplier(heldItem, player, mob, critical);
        damage += EssencePerk.openingDamage(player, mob);

        PlayerDamageMobValueUpdateEvent valueEvent = new PlayerDamageMobValueUpdateEvent(
                (SkyBlockPlayer) event.getEntity(), (float) damage, mob);
        SkyBlockValueEvent.callValueUpdateEvent(valueEvent);

        float damageAmount = ((Number) valueEvent.getValue()).floatValue();
        if (!AttackService.applyHit(player, mob, damageAmount, critical, HitType.MELEE)) return;
        mob.recordHit(player.getUuid());
        ArmorSetEffectDispatcher.onMobHit(player, mob, damageAmount, SetHitType.MELEE);
        CrimsonEquipment.onMeleeHit(player, mob);
        AccessoryEffects.onMeleeHit(player);
        ActiveEffectService.onHit(player, mob);
        WeaponPassives.afterMeleeHit(player, heldItem, mob, damageAmount, critical);


        double ferocity = player.getStatistics().allStatistics(player, mob).getOverall(ItemStatistic.FEROCITY)
                + EndermanKatana.soulcryFerocity(player, mob);
        if (player.getPosition().distance(mob.getPosition()) <= AttackService.MAX_MELEE_FEROCITY_DISTANCE)
            AttackService.scheduleExtraHits(player, mob, damageAmount, critical, ferocity);

        // Handle damage event enchantments
        SkyBlockItem mainHandItem = PlayerItemOrigin.getFromCache(player.getUuid()).get(PlayerItemOrigin.MAIN_HAND);
        double damageValue = damageAmount;
        ArmorSetEffectDispatcher.onMeleeHit(player, mob);

        for (SkyBlockEnchantment enchantment : mainHandItem.getAttributeHandler().getEnchantments().toList()) {
            if (enchantment.type().getEnch() instanceof DamageEventEnchant damageEventEnchant
                    && enchantment.isUsableBy(player)) {
                damageEventEnchant.onDamageDealt(player, targetLivingEntity, damageValue,
                        enchantment.level() + ReforgeBonuses.bonusLevels(player, enchantment.type()));
            }
        }

        ZombieSlayerWeapon.onHit(player, mainHandItem);

        SkyBlockItem pet = player.getPetData().getEnabledPet();
        player.getPetData().dispatch(new PetEvent.MeleeDamageDealt(player, pet, mob, mainHandItem, damageValue));
    }
}
