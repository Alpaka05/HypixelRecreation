package net.swofty.type.skyblockgeneric.gui.inventories.blacksmith;

import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent.UpgradeRequirement;
import net.swofty.type.skyblockgeneric.item.upgrade.EssencePerk;
import net.swofty.type.skyblockgeneric.item.upgrade.ItemUpgrades;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class GUISalvageItem extends ItemSlotView {
    public GUISalvageItem() {
        super("Salvage Items");
    }

    @Override
    protected boolean accepts(SkyBlockPlayer player, SkyBlockItem item) {
        return item.getAmount() == 1 && !ItemUpgrades.salvageRewards(item).isEmpty();
    }

    @Override
    protected ItemStack.Builder renderButton(SkyBlockPlayer player, SkyBlockItem item) {
        List<Text> lore = new ArrayList<>();
        lore.add(Text.of("<7>Select items to salvage for materials!"));
        if (!item.isAir() && accepts(player, item)) {
            lore.add(Text.empty());
            lore.add(Text.of("<7>Rewards"));
            ItemUpgrades.salvageRewards(item).stream().map(ItemUpgrades::describe).forEach(lore::add);
        }
        lore.add(Text.empty());
        lore.add(Text.of("<c>CAREFUL: Salvaging an item will delete"));
        lore.add(Text.of("<c>it forever!"));
        return ItemStacks.item(Material.BEACON, 1, Text.of("<c>Salvage Items"), lore);
    }

    @Override
    protected void onButtonClick(SkyBlockPlayer player, SkyBlockItem item, ViewContext ctx) {
        if (item.isAir() || !accepts(player, item)) return;

        List<UpgradeRequirement> rewards = ItemUpgrades.salvageRewards(item);
        replaceItem(player, ctx, new SkyBlockItem(Material.AIR));
        ItemUpgrades.give(player, rewards);
        if (ThreadLocalRandom.current().nextDouble(100) < EssencePerk.COOLED_FORGES.getValue(player)) {
            ItemUpgrades.give(player, rewards.stream()
                    .filter(reward -> reward.type() == UpgradeRequirement.RequirementType.ESSENCE).toList());
        }
        player.playSuccessSound();
    }
}
