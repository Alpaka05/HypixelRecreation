package net.swofty.type.skyblockgeneric.item.components;

import lombok.Getter;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@Getter
public class ShortBowComponent extends BowComponent {
    private static final String SHOT_COOLDOWN = "SHORTBOW_SHOT";
    /** Tick rounding must not delay a shot by a whole extra click. */
    private static final long TOLERANCE_MS = 25;

    private final float cooldown;

    public ShortBowComponent(float cooldown, String bowHandlerId, boolean shouldBeArrow) {
        super(bowHandlerId, shouldBeArrow);

        this.cooldown = cooldown;
    }

    @Override
    public void onBowShoot(SkyBlockPlayer player, SkyBlockItem item, double power) {
        if (player.getAbilityHandler().getBuff(SHOT_COOLDOWN) > 0) return;
        double attackSpeed = player.getStatistics().allStatistics().getOverall(ItemStatistic.BONUS_ATTACK_SPEED);
        player.getAbilityHandler().setBuff(SHOT_COOLDOWN, 1, ticksPerShot(attackSpeed) * 50L - TOLERANCE_MS);
        super.onBowShoot(player, item, power);
    }

    static int ticksPerShot(double bonusAttackSpeed) {
        if (bonusAttackSpeed >= 67) return 4;
        if (bonusAttackSpeed >= 41) return 5;
        if (bonusAttackSpeed >= 12) return 7;
        return 9;
    }
}
