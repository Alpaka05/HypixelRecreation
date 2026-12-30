package net.swofty.type.skyblockgeneric.seasonal.gift;

import net.swofty.type.skyblockgeneric.autopet.Autopet;
import net.swofty.type.skyblockgeneric.autopet.AutopetTrigger;
import lombok.experimental.UtilityClass;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.metadata.display.ItemDisplayMeta;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.entity.InteractionEntity;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.NonPlayerItemUpdater;
import net.swofty.type.skyblockgeneric.seasonal.SeasonalReward;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Set;

@UtilityClass
public class Gifts {
    /** Places the gift at the feet of the other player, who opens it for both of them. */
    public static void give(SkyBlockPlayer giver, SkyBlockPlayer recipient, GiftType gift) {
        if (recipient.isIronman()) {
            giver.sendMessage("<c>This player is playing a profile mode which doesn't allow gifting!");
            return;
        }
        if (giver.takeItem(gift.getItem(), 1) == null) return;

        Pos position = recipient.getPosition().withView(0, 0);
        Entity display = new Entity(EntityType.ITEM_DISPLAY);
        display.setNoGravity(true);
        display.editEntityMeta(ItemDisplayMeta.class, meta -> meta.setItemStack(
                new NonPlayerItemUpdater(new SkyBlockItem(gift.getItem())).getUpdatedItem().build()));
        InteractionEntity clickArea = new InteractionEntity(0.6f, 0.6f, (player, event) -> {
            if (event.getTarget().isRemoved()) return;
            if (player != recipient) {
                player.sendMessage("<c>This gift is for {}<c>, sorry!", recipient.getFullDisplayName());
                return;
            }
            event.getTarget().remove();
            display.remove();
            open(giver, recipient, gift);
        });
        display.setInstance(recipient.getInstance(), position.add(0, 0.5, 0));
        clickArea.setInstance(recipient.getInstance(), position);
        clickArea.scheduler().buildTask(() -> {
            if (recipient.isOnline() && recipient.getInstance() == clickArea.getInstance()) return;
            clickArea.remove();
            display.remove();
            if (!giver.isOnline()) return;
            giver.addAndUpdateItem(gift.getItem());
            giver.sendMessage("{} <c>disconnected, gift refunded!", recipient.getFullDisplayName());
        }).repeat(TaskSchedule.seconds(1)).schedule();
    }

    private static void open(SkyBlockPlayer giver, SkyBlockPlayer recipient, GiftType gift) {
        Autopet.fire(recipient, AutopetTrigger.OPEN_GIFT);
        reward(recipient, giver, gift);
        if (!giver.isOnline()) return;
        reward(giver, recipient, gift);
        NorthStars.add(giver, gift.getNorthStars());
        giver.sendMessage("<5><l>EXTRA! </l><d>+{} North Star{}", gift.getNorthStars(), gift.getNorthStars() != 1 ? "s" : "");
    }

    private static void reward(SkyBlockPlayer player, SkyBlockPlayer other, GiftType gift) {
        GiftType.Entry entry = gift.roll();
        SeasonalReward reward = entry.reward()
                .multiply(rewardMultiplier(player.getStatistics().getActiveAccessories()));
        player.sendMessage("{} {} <e>gift with {}<e>!", Text.parse(entry.tier().getMarkup()),
                reward.grant(player), other.getFullDisplayName());
    }

    /** What the Gift Talismans do to the coins and Skill XP from gifts. */
    static double rewardMultiplier(Set<ItemType> accessories) {
        if (accessories.contains(ItemType.GOLD_GIFT_TALISMAN)) return 1.25;
        if (accessories.contains(ItemType.PURPLE_GIFT_TALISMAN)) return 1.2;
        if (accessories.contains(ItemType.BLUE_GIFT_TALISMAN)) return 1.15;
        if (accessories.contains(ItemType.GREEN_GIFT_TALISMAN)) return 1.1;
        return accessories.contains(ItemType.WHITE_GIFT_TALISMAN) ? 1.05 : 1;
    }
}
