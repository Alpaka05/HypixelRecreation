package net.swofty.type.garden.gui;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.garden.GardenServices;
import net.swofty.type.garden.config.GardenConfigRegistry;
import net.swofty.type.generic.gui.inventory.ItemStackCreator;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.garden.GardenData;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GUIComposterUpgrades extends StatelessView {
    private static final List<Branch> BRANCHES = List.of(
        new Branch(11, "speed", "Composter Speed", Material.CLOCK),
        new Branch(12, "multi_drop", "Multi Drop", Material.HOPPER),
        new Branch(13, "fuel_cap", "Fuel Cap", Material.LAVA_BUCKET),
        new Branch(14, "organic_matter_cap", "Organic Matter Cap", Material.COMPOSTER),
        new Branch(15, "cost_reduction", "Cost Reduction", Material.GOLD_INGOT));

    private record Branch(int slot, String id, String name, Material icon) {
    }

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Composter Upgrades", InventoryType.CHEST_4_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.backOrClose(layout, 31, ctx);
        for (Branch branch : BRANCHES) {
            layout.slot(branch.slot(), (_, c) -> display((SkyBlockPlayer) c.player(), branch), (_, c) -> {
                buy((SkyBlockPlayer) c.player(), branch);
                c.session(Object.class).refresh();
            });
        }
    }

    private static Map<String, Object> nextTier(GardenData.GardenComposterData data, Branch branch) {
        return GardenServices.composter().getUpgrade(branch.id(), data.getUpgrades().getOrDefault(branch.id(), 0) + 1);
    }

    private static ItemStack.Builder display(SkyBlockPlayer player, Branch branch) {
        GardenData.GardenComposterData data = GardenGuiSupport.composter(player);
        List<String> lore = new ArrayList<>(List.of(
            "§7Current Tier: §e" + data.getUpgrades().getOrDefault(branch.id(), 0) + "§7/§a" + GardenServices.composter().getMaximumTier(branch.id()),
            ""
        ));
        Map<String, Object> next = nextTier(data, branch);
        int level = GardenServices.composter().getBranchUnlockGardenLevel(branch.id());
        if (next.isEmpty()) {
            lore.add("§a§lMAXED");
        } else {
            lore.add("§7Upgrade Cost:");
            costs(next).forEach((item, amount) -> lore.add(item.rarity.getLegacyColor() + item.getDisplayName() + " §8x" + amount));
            lore.add("§c" + StringUtility.commaify(GardenConfigRegistry.getInt(next, "copper", 0)) + " Copper");
            lore.add("");
            lore.add(GardenGuiSupport.core(player).getLevel() < level
                ? "§cRequires Garden Level " + StringUtility.getAsRomanNumeral(level) + "!" : "§eClick to upgrade!");
        }
        return ItemStackCreator.getStack("§a" + branch.name(), branch.icon(), 1, lore);
    }

    private static Map<ItemType, Integer> costs(Map<String, Object> tier) {
        Map<ItemType, Integer> costs = new LinkedHashMap<>();
        GardenConfigRegistry.getSection(tier, "items").forEach((id, amount) -> costs.put(ItemType.valueOf(id), ((Number) amount).intValue()));
        return costs;
    }

    private static void buy(SkyBlockPlayer player, Branch branch) {
        GardenData.GardenComposterData data = GardenGuiSupport.composter(player);
        GardenData.GardenCoreData core = GardenGuiSupport.core(player);
        Map<String, Object> next = nextTier(data, branch);
        if (next.isEmpty()) return;
        if (core.getLevel() < GardenServices.composter().getBranchUnlockGardenLevel(branch.id())) {
            player.sendMessage("§cYour Garden Level is too low for this upgrade!");
            return;
        }
        int copper = GardenConfigRegistry.getInt(next, "copper", 0);
        if (core.getCopper() < copper) {
            player.sendMessage("§cYou don't have enough Copper.");
            return;
        }
        if (!player.removeItemsFromPlayer(costs(next))) {
            player.sendMessage("§cYou don't have the required items!");
            return;
        }
        GardenGuiSupport.syncComposter(player);
        core.setCopper(core.getCopper() - copper);
        data.getUpgrades().merge(branch.id(), 1, Integer::sum);
        player.playSuccessSound();
    }
}
