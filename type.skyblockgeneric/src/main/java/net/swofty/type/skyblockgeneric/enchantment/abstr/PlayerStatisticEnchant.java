package net.swofty.type.skyblockgeneric.enchantment.abstr;

import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** An enchantment whose statistics depend on the player who wears or holds the item. */
public interface PlayerStatisticEnchant {
    ItemStatistics getStatistics(SkyBlockPlayer player, int level);
}
