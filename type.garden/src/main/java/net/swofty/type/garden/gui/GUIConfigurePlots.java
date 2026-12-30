package net.swofty.type.garden.gui;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.inventory.click.Click;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.garden.config.GardenPlotDefinition;
import net.swofty.type.garden.greenhouse.GreenhouseRuntime;
import net.swofty.type.garden.plot.GardenPlotService;
import net.swofty.type.garden.user.SkyBlockGarden;
import net.swofty.type.generic.gui.inventory.ItemStackCreator;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.garden.GardenData;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class GUIConfigurePlots extends StatelessView {
    private static final int[] PLOT_SLOTS = {
        2, 3, 4, 5, 6,
        11, 12, 13, 14, 15,
        20, 21, 22, 23, 24,
        29, 30, 31, 32, 33,
        38, 39, 40, 41, 42
    };

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Configure Plots", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.close(layout, 49);

        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        GardenData.GardenCoreData core = GardenGuiSupport.core(player);
        SkyBlockGarden garden = GardenGuiSupport.garden(player);
        if (garden == null) return;
        for (GardenPlotDefinition plot : garden.getPlotService().getPlots()) {
            layout.slot(PLOT_SLOTS[plot.gridIndex()], (_, c) -> buildPlotItem((SkyBlockPlayer) c.player(), core, plot),
                (click, c) -> click((SkyBlockPlayer) c.player(), garden, plot, click.click() instanceof Click.Right, c));
        }
    }

    private static void click(SkyBlockPlayer player, SkyBlockGarden garden, GardenPlotDefinition plot, boolean right, ViewContext ctx) {
        GardenData.GardenCoreData core = GardenGuiSupport.core(player);
        boolean unlocked = plot.defaultUnlocked() || core.getUnlockedPlots().contains(plot.id());
        if (!unlocked) {
            unlock(player, garden, plot);
            ctx.session(Object.class).refresh();
        } else if (right || plot.defaultUnlocked()) {
            player.closeInventory();
            player.teleport(plot.defaultUnlocked() ? player.getRespawnPoint() : GreenhouseRuntime.center(plot));
        } else if (!"GREENHOUSE".equals(core.getPlotPresets().get(plot.id()))) {
            String problem = GreenhouseRuntime.build(player, garden, plot);
            player.sendMessage(problem != null ? problem : "§aYou built a Greenhouse on §bPlot " + plot.number() + "§a!");
            ctx.session(Object.class).refresh();
        }
    }

    private static void unlock(SkyBlockPlayer player, SkyBlockGarden garden, GardenPlotDefinition plot) {
        GardenData.GardenCoreData core = GardenGuiSupport.core(player);
        if (core.getLevel() < plot.gardenLevel()) {
            player.sendMessage("§cYou need Garden Level " + StringUtility.getAsRomanNumeral(plot.gardenLevel()) + " to unlock this plot!");
            return;
        }
        GardenPlotService.Cost cost = garden.getPlotService().getCost(plot, core);
        if (!player.removeItemFromPlayer(ItemType.valueOf(cost.item()), cost.amount())) {
            player.sendMessage("§cYou need more Compost to unlock this!");
            return;
        }
        core.getUnlockedPlots().add(plot.id());
        player.sendMessage("§aUnlocked Garden Plot §7- §b" + plot.number() + "§a!");
        player.playSuccessSound();
    }

    private net.minestom.server.item.ItemStack.Builder buildPlotItem(SkyBlockPlayer player, GardenData.GardenCoreData core, GardenPlotDefinition plot) {
        boolean unlocked = plot.defaultUnlocked() || core.getUnlockedPlots().contains(plot.id());
        Material material = unlocked ? plotMaterial(core, plot) : Material.OAK_BUTTON;
        int displayNumber = plot.number();

        if ("central".equalsIgnoreCase(plot.id())) {
            return ItemStackCreator.getStack(
                "§aThe Barn",
                Material.LIGHT_BLUE_TERRACOTTA,
                1,
                "",
                "§eRight-click to teleport to this plot!"
            );
        }

        if (!unlocked) {
            GardenPlotService.Cost cost = GardenGuiSupport.garden(player).getPlotService().getCost(plot, core);
            ItemType item = ItemType.valueOf(cost.item());
            boolean affordable = player.getAmountInInventory(item) + player.getSackItems().getAmount(item) >= cost.amount();
            return ItemStackCreator.getStack(
                "§ePlot §7- §b" + displayNumber,
                material,
                1,
                "§7Requirement",
                (core.getLevel() >= plot.gardenLevel() ? "§a✔" : "§c✖") + " Garden Level " + StringUtility.getAsRomanNumeral(plot.gardenLevel()),
                "",
                "§7Cost:",
                "§a" + item.getDisplayName() + " §8x" + cost.amount(),
                "",
                "§7Rewards:",
                "§8+§a3 §6☘ Farming Fortune",
                "§8+§b5 SkyBlock XP",
                "",
                affordable ? "§eClick to unlock!" : "§cYou need more Compost to unlock this!"
            );
        }

        String preset = StringUtility.toNormalCase(core.getPlotPresets().getOrDefault(plot.id(), plot.displayName()));
        boolean greenhouse = "GREENHOUSE".equals(core.getPlotPresets().get(plot.id()));
        return ItemStackCreator.getStack(
            "§aPlot §7- §b" + displayNumber,
            material,
            1,
            greenhouse ? "§7Greenhouse Plot" : "§7Preset: §a" + preset,
            "",
            greenhouse ? "§aYour Greenhouse stands here!" : "§eLeft-click to build a Greenhouse!",
            "§eRight-click to teleport to this plot!"
        );
    }

    private Material plotMaterial(GardenData.GardenCoreData core, GardenPlotDefinition plot) {
        String preset = core.getPlotPresets().getOrDefault(plot.id(), "").toUpperCase();
        return switch (preset) {
            case "SUGAR_CANE" -> Material.SUGAR_CANE;
            case "POTATO" -> Material.POTATO;
            case "MUSHROOM" -> Material.RED_MUSHROOM;
            case "WILD_ROSE" -> Material.ROSE_BUSH;
            case "GREENHOUSE" -> Material.WHITE_STAINED_GLASS;
            default -> Material.CARVED_PUMPKIN;
        };
    }
}
