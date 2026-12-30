package net.swofty.type.garden.gui;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.garden.GardenServices;
import net.swofty.type.garden.config.GardenConfigRegistry;
import net.swofty.type.garden.greenhouse.GreenhouseCrop;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.garden.GardenData;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GUICropAnalyzer extends StatelessView {
    private static final String GREENHOUSE_SKIN = "_GREENHOUSE_SKIN";

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Crop Analyzer", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.backOrClose(layout, 49, ctx);

        List<GreenhouseCrop> mutations = GardenServices.greenhouse().getMutations();
        for (int slot = 0; slot < mutations.size(); slot++) {
            GreenhouseCrop mutation = mutations.get(slot);
            layout.slot(slot, (_, c) -> display((SkyBlockPlayer) c.player(), mutation), (_, c) -> {
                analyze((SkyBlockPlayer) c.player(), mutation);
                c.session(Object.class).refresh();
            });
        }
    }

    private static ItemStack.Builder display(SkyBlockPlayer player, GreenhouseCrop mutation) {
        boolean analyzed = GardenGuiSupport.greenhouse(player).getAnalyzedMutations().contains(mutation.id());
        List<String> lore = new ArrayList<>(List.of(
            "§7Spreading Conditions:"
        ));
        lore.addAll(conditions(mutation));
        lore.addAll(List.of(
            "",
            "§7Surface: §e" + StringUtility.toNormalCase(mutation.surface()),
            "§7Size: §e" + mutation.size() + "x" + mutation.size(),
            "§7Growth Stages: §e" + mutation.stages(),
            "",
            "§7Analysis cost: §6" + StringUtility.commaify(mutation.analysisCoins()) + " Coins",
            "§7Reward: §c+" + StringUtility.commaify(mutation.analysisCopper()) + " Copper"
        ));
        if (!analyzed) lore.add("§7First analysis: §c+" + StringUtility.commaify(mutation.firstAnalysisCopper()) + " Copper");
        lore.add("");
        lore.add(analyzed ? "§aANALYZED" : "§cNot analyzed yet!");
        lore.add("§eClick to analyze!");
        return GardenGuiSupport.itemWithLore(mutation.id(), GardenGuiSupport.colorForRarity(mutation.rarity().name()) + mutation.displayName(), lore);
    }

    private static List<String> conditions(GreenhouseCrop mutation) {
        if (mutation.condition() == null) {
            return mutation.spread().entrySet().stream()
                .map(entry -> " §8- §a" + entry.getValue() + "x " + StringUtility.toNormalCase(entry.getKey())).toList();
        }
        return List.of(switch (mutation.condition()) {
            case ALONE -> " §8- §a0 adjacent crops";
            case ALL_POSITIVE_EFFECTS -> " §8- §aAll positive crop effects";
            case EXPLOSION -> " §8- §aExplode a Turtlellini with a Blastberry twice";
            case UNAVAILABLE -> " §8- §cNot available yet";
        });
    }

    static void analyze(SkyBlockPlayer player, GreenhouseCrop mutation) {
        if (player.getCoins() < mutation.analysisCoins()) {
            player.sendMessage("§cYou don't have enough coins!");
            return;
        }
        if (!player.removeItemFromPlayer(ItemType.valueOf(mutation.id()), 1)) {
            player.sendMessage("§cYou don't have the required items!");
            return;
        }
        player.removeCoins(mutation.analysisCoins());
        GardenData.GardenGreenhouseData greenhouse = GardenGuiSupport.greenhouse(player);
        GardenData.GardenCoreData core = GardenGuiSupport.core(player);
        boolean first = greenhouse.getAnalyzedMutations().add(mutation.id());
        int copper = mutation.analysisCopper() + (first ? mutation.firstAnalysisCopper() : 0);
        core.setCopper(core.getCopper() + copper);
        player.sendMessage("§aYou analyzed " + mutation.displayName() + " §aand received §c+" + StringUtility.commaify(copper) + " Copper§a!");
        player.playSuccessSound();
        if (first) reachMilestones(player, greenhouse);
    }

    private static void reachMilestones(SkyBlockPlayer player, GardenData.GardenGreenhouseData greenhouse) {
        for (Map<String, Object> milestone : GardenServices.greenhouse().getDnaMilestones()) {
            int level = GardenConfigRegistry.getInt(milestone, "level", 0);
            if (level <= greenhouse.getDnaMilestone()
                || greenhouse.getAnalyzedMutations().size() < GardenConfigRegistry.getInt(milestone, "analyses_required", 0)) continue;
            greenhouse.setDnaMilestone(level);
            player.sendMessage("  §b§lDNA MILESTONE §8" + (level - 1) + "➜§3" + level);
            for (Object raw : GardenConfigRegistry.getList(milestone, "rewards")) {
                String reward = String.valueOf(raw);
                ItemType item = ItemType.get(reward);
                if (reward.endsWith(GREENHOUSE_SKIN)) {
                    greenhouse.getOwnedGreenhouseSkins().add(reward.substring(0, reward.length() - GREENHOUSE_SKIN.length()).toLowerCase());
                } else if (item != null) {
                    player.addAndUpdateItem(item);
                }
                player.sendMessage("    §8+§a" + (item != null ? item.getDisplayName() : reward.startsWith("+") ? reward.substring(1)
                    : StringUtility.toNormalCase(reward)));
            }
        }
    }
}
