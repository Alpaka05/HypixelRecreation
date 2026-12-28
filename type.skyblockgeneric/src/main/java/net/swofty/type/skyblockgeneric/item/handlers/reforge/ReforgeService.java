package net.swofty.type.skyblockgeneric.item.handlers.reforge;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.reforge.Reforge;
import net.swofty.commons.skyblock.item.reforge.ReforgeLoader;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.utility.MathUtility;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.ReforgableComponent;
import net.swofty.type.skyblockgeneric.item.components.ReforgeStoneComponent;
import net.swofty.type.skyblockgeneric.item.components.StandardItemComponent;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

/** Reforging as the Blacksmith, the Anvil and The Hex offer it. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ReforgeService {
    public static final int BASIC_COST = 500;

    public static boolean canReforge(SkyBlockItem item) {
        return item.getAmount() == 1
                && item.hasComponent(ReforgableComponent.class)
                && item.getAttributeHandler().getRarity().isCanReforge();
    }

    public static List<Reforge> getBasicReforges(SkyBlockItem item) {
        return ReforgeLoader.getReforgesForType(item.getComponent(ReforgableComponent.class).getReforgeType());
    }

    /** Rolls a random basic reforge onto the item for {@link #BASIC_COST} coins. */
    public static boolean applyBasic(SkyBlockPlayer player, SkyBlockItem item) {
        if (!canReforge(item)) return false;
        List<Reforge> reforges = getBasicReforges(item);
        if (reforges.isEmpty()) {
            player.sendMessage(Text.key("gui_reforge.no_reforges_available"));
            return false;
        }
        if (player.getCoins() < BASIC_COST) {
            player.sendMessage(Text.key("gui_reforge.not_enough_coins"));
            return false;
        }
        player.removeCoins(BASIC_COST);
        reforge(player, item, reforges.get(MathUtility.random(0, reforges.size() - 1)));
        return true;
    }

    public static boolean isApplicable(Reforge reforge, SkyBlockItem item) {
        if (!canReforge(item)) return false;
        if (!reforge.isApplicableTo(item.getComponent(ReforgableComponent.class).getReforgeType())) return false;
        if (!reforge.getApplicableItems().isEmpty()
                && !reforge.getApplicableItems().contains(item.getAttributeHandler().getTypeAsString())) return false;
        return reforge.getApplicableSlot() == null || item.hasComponent(StandardItemComponent.class)
                && item.getComponent(StandardItemComponent.class).getType().name().equals(reforge.getApplicableSlot());
    }

    public static boolean meetsRequirement(SkyBlockPlayer player, ReforgeStoneComponent stone) {
        return player.getSkills().getCurrentLevel(SkillCategories.MINING) >= stone.getMiningLevel();
    }

    /**
     * Charges the coins of a reforge stone after checking its Mining requirement. The caller consumes the stone and
     * sets the reforge if this returns true.
     */
    public static boolean payStone(SkyBlockPlayer player, ReforgeStoneComponent stone) {
        if (!meetsRequirement(player, stone)) {
            player.sendMessage("<c>You do not meet this item's {} requirement!", "Mining " + stone.getMiningLevel());
            return false;
        }
        if (player.getCoins() < stone.getCost()) {
            player.sendMessage(Text.key("gui_reforge.not_enough_coins"));
            return false;
        }
        player.removeCoins(stone.getCost());
        return true;
    }

    /** Applies a reforge stone to the item. The caller consumes one stone if this returns true. */
    public static boolean applyStone(SkyBlockPlayer player, SkyBlockItem item, SkyBlockItem stoneItem) {
        if (!stoneItem.hasComponent(ReforgeStoneComponent.class)) return false;
        ReforgeStoneComponent stone = stoneItem.getComponent(ReforgeStoneComponent.class);
        Reforge reforge = stone.getReforge();
        if (reforge == null || !isApplicable(reforge, item) || !payStone(player, stone)) return false;
        reforge(player, item, reforge);
        return true;
    }

    private static void reforge(SkyBlockPlayer player, SkyBlockItem item, Reforge reforge) {
        Reforge old = item.getAttributeHandler().getReforge();
        item.getAttributeHandler().setReforge(reforge);
        player.sendMessage(Text.key("gui_reforge.success_message",
                Text.of("<color:{}>{}", item.getAttributeHandler().getRarity().getColor(),
                        old == null ? "" : " " + old.getPrefix()),
                StringUtility.toNormalCase(item.getAttributeHandler().getTypeAsString()),
                Text.of("<color:{}> {}", item.getAttributeHandler().getRarity().getColor(), reforge.getPrefix())));
    }
}
