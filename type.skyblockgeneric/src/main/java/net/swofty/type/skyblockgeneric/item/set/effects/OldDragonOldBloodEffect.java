package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.DEFENSE;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.HEALTH;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.SPEED;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.TRUE_DEFENSE;

public final class OldDragonOldBloodEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Old Blood"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Increases the strength of <9>Growth<7>,",
                "<9>Protection<7>, <9>Feather Falling<7>, <9>Sugar",
                "<9>Rush<7>, and <9>True Protection <7>while worn.");
    }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        double health = 0;
        double defense = 0;
        double trueDefense = 0;
        double speed = 0;
        for (SkyBlockItem piece : context.player().getArmor()) {
            for (SkyBlockEnchantment enchantment : piece.getAttributeHandler().getEnchantments().toList()) {
                switch (enchantment.type().name()) {
                    case "GROWTH" -> health += 10 * enchantment.level();
                    case "PROTECTION" -> defense += 2 * enchantment.level();
                    case "TRUE_PROTECTION" -> trueDefense += 3 * enchantment.level();
                    case "SUGAR_RUSH" -> speed += enchantment.level();
                    default -> {
                    }
                }
            }
        }
        return ItemStatistics.builder().withBase(HEALTH, health).withBase(DEFENSE, defense)
                .withBase(TRUE_DEFENSE, trueDefense).withBase(SPEED, speed).build();
    }
}
