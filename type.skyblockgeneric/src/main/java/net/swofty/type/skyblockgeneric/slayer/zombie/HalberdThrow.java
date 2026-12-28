package net.swofty.type.skyblockgeneric.slayer.zombie;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.metadata.display.ItemDisplayMeta;
import net.minestom.server.tag.Tag;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.enchantment.abstr.DamageEventEnchant;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.events.PlayerDamageMobValueUpdateEvent;
import net.swofty.type.skyblockgeneric.hunting.AttributeEffectService;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.AttackService;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/** Throw, the ability of the Halberd of the Shredded. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class HalberdThrow {
    private static final Tag<Combo> COMBO = Tag.Transient("halberd_throw");
    private static final int BASE_MANA_COST = 20;
    private static final double MELEE_DAMAGE_SHARE = 0.10D;
    private static final int MAX_MULTIPLIER = 16;
    // Hypixel does not publish the numbers below.
    private static final long COMBO_WINDOW_MS = 3_000L;
    private static final int FLIGHT_TICKS = 20;
    private static final double BLOCKS_PER_TICK = 1D;
    private static final double HIT_MARGIN = 0.4D;

    record Combo(int multiplier, long thrownAt) {
        static int nextMultiplier(@Nullable Combo last, long now) {
            return last == null || now - last.thrownAt > COMBO_WINDOW_MS
                ? 1 : Math.min(MAX_MULTIPLIER, last.multiplier * 2);
        }
    }

    public static RegisteredAbility ability() {
        return new RegisteredAbility("HALBERD_THROW", "Throw",
            (_, _) -> "Throw your Halberd, damaging all enemies in its path, dealing <c>10% <7>melee damage. "
                + "Consecutive throws cost <9>2x <7>more Mana and deal <c>2x <7>more damage than the previous. <8>(max 16x)",
            RegisteredAbility.AbilityActivation.RIGHT_CLICK,
            0,
            new ThrowCost(),
            (player, item, _, _) -> {
                launch(player, item, multiplier(player));
                return true;
            });
    }

    private static int multiplier(SkyBlockPlayer player) {
        return Combo.nextMultiplier(player.getTag(COMBO), System.currentTimeMillis());
    }

    private static void launch(SkyBlockPlayer player, SkyBlockItem halberd, int multiplier) {
        Vec direction = player.getPosition().direction().mul(BLOCKS_PER_TICK);
        Entity thrown = new Entity(EntityType.ITEM_DISPLAY);
        thrown.setNoGravity(true);
        thrown.editEntityMeta(ItemDisplayMeta.class, meta -> {
            meta.setItemStack(player.getItemInMainHand());
            meta.setPosRotInterpolationDuration(1);
        });
        thrown.setInstance(player.getInstance(), player.getPosition().add(0, player.getEyeHeight(), 0));
        player.playSound(Sound.sound(Key.key("entity.snowball.throw"), Sound.Source.PLAYER, 1f, 0.6f));

        int[] flown = {0};
        thrown.scheduler().submitTask(() -> {
            Pos next = thrown.getPosition().add(direction);
            if (player.isRemoved() || flown[0]++ >= FLIGHT_TICKS || !thrown.getInstance().isChunkLoaded(next)
                || thrown.getInstance().getBlock(next).solid()) {
                thrown.remove();
                return TaskSchedule.stop();
            }
            thrown.teleport(next);
            for (Entity entity : thrown.getInstance().getNearbyEntities(next, 4)) {
                if (entity instanceof SkyBlockMob mob && touches(mob, next)) {
                    hit(player, mob, halberd, multiplier);
                }
            }
            return TaskSchedule.nextTick();
        });
    }

    private static boolean touches(SkyBlockMob mob, Pos point) {
        Pos feet = mob.getPosition();
        double reach = mob.getBoundingBox().width() / 2 + HIT_MARGIN;
        return Math.abs(point.x() - feet.x()) <= reach && Math.abs(point.z() - feet.z()) <= reach
            && point.y() >= feet.y() - HIT_MARGIN && point.y() <= feet.y() + mob.getBoundingBox().height() + HIT_MARGIN;
    }

    private static void hit(SkyBlockPlayer player, SkyBlockMob mob, SkyBlockItem halberd, int multiplier) {
        Map.Entry<Double, Boolean> melee = player.getStatistics().runPrimaryDamageFormula(mob.getStatistics(), player, mob);
        double damage = melee.getKey() * AttributeEffectService.outgoingDamageMultiplier(player.getHuntingData(), mob, false)
            * MELEE_DAMAGE_SHARE * multiplier;
        PlayerDamageMobValueUpdateEvent event = new PlayerDamageMobValueUpdateEvent(player, (float) damage, mob);
        SkyBlockValueEvent.callValueUpdateEvent(event);
        float dealt = ((Number) event.getValue()).floatValue();
        if (!AttackService.applyHit(player, mob, dealt, melee.getValue())) {
            return;
        }

        AttackService.scheduleExtraHits(player, mob, dealt, melee.getValue(),
            player.getStatistics().allStatistics().getOverall(ItemStatistic.FEROCITY));
        for (SkyBlockEnchantment enchantment : halberd.getAttributeHandler().getEnchantments().toList()) {
            if (enchantment.type().getEnch() instanceof DamageEventEnchant enchant) {
                enchant.onDamageDealt(player, mob, dealt, enchantment.level());
            }
        }
        ZombieSlayerWeapon.onHit(player, halberd);
        player.getPetData().dispatch(new PetEvent.MeleeDamageDealt(
            player, player.getPetData().getEnabledPet(), mob, halberd, dealt));
    }

    /** 20 Mana for the first throw, twice as much for every consecutive one. */
    private static final class ThrowCost extends RegisteredAbility.AbilityManaCost {
        private ThrowCost() {
            super(BASE_MANA_COST);
        }

        @Override
        public boolean canUse(SkyBlockPlayer player) {
            return current(player).canUse(player);
        }

        @Override
        public void onUse(SkyBlockPlayer player, RegisteredAbility ability) {
            int multiplier = multiplier(player);
            new RegisteredAbility.AbilityManaCost(BASE_MANA_COST * multiplier).onUse(player, ability);
            player.setTag(COMBO, new Combo(multiplier, System.currentTimeMillis()));
        }

        private static RegisteredAbility.AbilityManaCost current(SkyBlockPlayer player) {
            return new RegisteredAbility.AbilityManaCost(BASE_MANA_COST * multiplier(player));
        }
    }
}
