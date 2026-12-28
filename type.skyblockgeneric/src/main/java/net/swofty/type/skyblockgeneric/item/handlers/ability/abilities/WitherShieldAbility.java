package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.MinecraftServer;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class WitherShieldAbility extends RegisteredAbility {
    static final int VITALITY_COST = 50;
    private static final int SHIELD_TICKS = 100;
    private static final double DAMAGE_REDUCTION = 0.1;

    public WitherShieldAbility() {
        super("WITHER_SHIELD", "Wither Shield",
                (_, _) -> "<7>Reduces damage taken by <c>10% <7>for <e>5 <7>seconds. Also grants an absorption shield that scales based on your Catacombs Level.",
                AbilityActivation.RIGHT_CLICK, ImplosionAbility.COOLDOWN_TICKS, new ShieldCost(),
                (player, _, _, _) -> {
                    if (isShielded(player)) return false;
                    shield(player);
                    return true;
                });
    }

    static boolean isShielded(SkyBlockPlayer player) {
        return player.getAbilityHandler().getBuff(WitherImpactAbility.SHIELD_BUFF) > 0;
    }

    static float absorption(int catacombsLevel) {
        return (float) ((12 + catacombsLevel * 0.32) * 50);
    }

    /** Whoever calls this has already paid the Vitality; the unused part of the shield is refunded. */
    static void shield(SkyBlockPlayer player) {
        float absorption = absorption(player.getDungeonData().catacombsLevel());
        player.getAbilityHandler().setBuff(WitherImpactAbility.SHIELD_BUFF, DAMAGE_REDUCTION, SHIELD_TICKS * 50L);
        player.setAdditionalHearts(absorption);
        player.playSound(Sound.sound(Key.key("entity.zombie_villager.cure"), Sound.Source.PLAYER, 1f, 0.6984127f));

        MinecraftServer.getSchedulerManager().scheduleTask(() -> {
            if (!player.isOnline()) return;
            float left = Math.min(absorption, player.getAdditionalHearts());
            player.setAdditionalHearts(0);
            player.refundVitality(VITALITY_COST * left / absorption);
        }, TaskSchedule.tick(SHIELD_TICKS), TaskSchedule.stop());
    }

    private static final class ShieldCost extends AbilityManaCost {
        private final AbilityVitalityCost vitality = new AbilityVitalityCost(VITALITY_COST);

        private ShieldCost() {
            super(150);
        }

        @Override
        public boolean canUse(SkyBlockPlayer player) {
            return super.canUse(player) && vitality.canUse(player);
        }

        @Override
        public void onUse(SkyBlockPlayer player, RegisteredAbility ability) {
            super.onUse(player, ability);
            vitality.onUse(player, ability);
        }

        @Override
        public void onFail(SkyBlockPlayer player) {
            if (super.canUse(player)) vitality.onFail(player);
            else super.onFail(player);
        }

        @Override
        public String getLoreDisplay() {
            return super.getLoreDisplay() + "\n" + vitality.getLoreDisplay();
        }
    }
}
