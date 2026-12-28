package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import lombok.NonNull;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.swofty.commons.ServerType;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.user.PlayerAbilityHandler;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class ExtremeFocusAbility extends RegisteredAbility {
    public static final String REDUCTION_BUFF = "EXTREME_FOCUS_REDUCTION";
    public static final String NEXT_HIT_BUFF = "EXTREME_FOCUS_NEXT_HIT";
    private static final int MINIMUM_MANA = 20;
    private static final long DURATION_MS = 5000;

    public ExtremeFocusAbility() {
        super("EXTREME_FOCUS", "Extreme Focus",
                (_, _) -> "<7>While in <d>The End<7>, consume all of your remaining <b>Mana <7>and gain the following buffs for every <b>100 Mana <7>consumed:\n<8>- <7>Damage Reduction: <a>1% <8>(Max 20%, last 5s)\n<8>- <7>Next Hit Damage: <c>+25% <8>(Max 500%)",
                AbilityActivation.RIGHT_CLICK, 0, new AllManaCost(),
                (player, _, _, _) -> {
                    if (HypixelConst.getTypeLoader().getType() != ServerType.SKYBLOCK_THE_END) return false;
                    PlayerAbilityHandler handler = player.getAbilityHandler();
                    handler.setBuff(REDUCTION_BUFF, damageReduction(player.getMana()), DURATION_MS);
                    handler.setBuff(NEXT_HIT_BUFF, nextHitBonus(player.getMana()), DURATION_MS);
                    player.playSound(Sound.sound(Key.key("entity.zombie_villager.converted"), Sound.Source.PLAYER, 0.3f, 2f));
                    return true;
                });
    }

    static double damageReduction(double mana) {
        return Math.min(0.2, Math.floor(mana / 100) * 0.01);
    }

    static double nextHitBonus(double mana) {
        return Math.min(5, Math.floor(mana / 100) * 0.25);
    }

    private static final class AllManaCost extends AbilityManaCost {
        private AllManaCost() {
            super(MINIMUM_MANA);
        }

        @Override
        public void onUse(@NonNull SkyBlockPlayer player, @NonNull RegisteredAbility ability) {
            showUse(player, ability, player.getMana());
            player.setMana(0);
        }
    }
}
