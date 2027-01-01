package net.swofty.type.garden.events.custom;

import net.swofty.type.skyblockgeneric.item.handlers.accessory.SeasonalAccessories;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.garden.GardenCropRegistry;
import net.swofty.type.garden.GardenServices;
import net.swofty.type.garden.config.GardenConfigRegistry;
import net.swofty.type.garden.gui.GardenGuiSupport;
import net.swofty.type.garden.plot.GardenPlotService;
import net.swofty.type.garden.user.SkyBlockGarden;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;
import net.swofty.type.skyblockgeneric.farming.FarmingCrop;
import net.swofty.type.skyblockgeneric.garden.GardenData;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;
import net.swofty.type.skyblockgeneric.region.mining.MiningFormulas;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class ActionGardenBlockBreak implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true)
    public void run(CustomBlockBreakEvent event) {
        SkyBlockPlayer player = event.getPlayer();
        if (!player.isOnGarden() || Boolean.TRUE.equals(event.getPlayerPlaced())) {
            return;
        }

        event.getDrops().stream().filter(drop -> FarmingCrop.of(drop.getAttributeHandler().getPotentialType()) != null)
            .collect(Collectors.groupingBy(drop -> FarmingCrop.of(drop.getAttributeHandler().getPotentialType()),
                Collectors.summingLong(SkyBlockItem::getAmount)))
            .forEach((harvested, amount) -> GardenServices.milestones().advanceCropMilestone(player, harvested.name(), amount));

        GardenCropRegistry.CropContext crop = GardenCropRegistry.fromMaterial(event.getMaterial());
        if (crop == null) {
            return;
        }

        long now = System.currentTimeMillis();
        GardenData.GardenVisitorsData visitors = GardenGuiSupport.visitors(player);
        GardenData.GardenPersonalData personal = GardenGuiSupport.personal(player);
        visitors.setLastFarmingActivityAt(now);

        double totalFortune = player.getStatistics().allStatistics().getOverall(ItemStatistic.FARMING_FORTUNE)
            + (crop.specificFortune() == null
            ? 0D
            : player.getStatistics().allStatistics().getOverall(crop.specificFortune()));
        personal.setSowdust(personal.getSowdust() + Math.round(player.getPetData().dispatch(new PetEvent.ResourceGain(
            player, null, PetEvent.Resource.SOWDUST,
            GardenServices.chips().calculateGardenSowdust(totalFortune, crop.doubleBreakCrop()))).amount()
            * (ReforgeBonuses.has(new SkyBlockItem(player.getItemInMainHand()), "Earthy") ? 1.05 : 1)));

        trySpawnPest(player, crop, now);
    }

    private void trySpawnPest(SkyBlockPlayer player, GardenCropRegistry.CropContext crop, long now) {
        GardenData.GardenCoreData core = GardenGuiSupport.core(player);
        GardenData.GardenPestsData pests = GardenGuiSupport.pests(player);
        if (core.getLevel() < GardenConfigRegistry.getInt(
            GardenConfigRegistry.getConfig("pests.yml"),
            "start_garden_level",
            5
        )) {
            return;
        }
        if (now < pests.getCooldownEndsAt()) {
            return;
        }

        List<Map<String, Object>> eligible = GardenServices.pests().getPests().stream()
            .filter(entry -> !GardenConfigRegistry.getBoolean(entry, "trap_only", false))
            .filter(entry -> core.getLevel() >= GardenConfigRegistry.getInt(entry, "garden_level", 5))
            .filter(entry -> GardenConfigRegistry.getString(entry, "crop", "").equalsIgnoreCase(crop.cropId()))
            .toList();
        if (eligible.isEmpty()) {
            return;
        }
        if (ThreadLocalRandom.current().nextDouble() > GardenServices.pests().getBaseSpawnChance()
            * SeasonalAccessories.pestChanceMultiplier(player.getStatistics().getActiveAccessories())) {
            return;
        }

        SkyBlockGarden garden = GardenGuiSupport.garden(player);
        if (garden == null) {
            return;
        }

        GardenPlotService plotService = garden.getPlotService();
        String plotId = plotService.getPlotAt(player.getPosition()) == null
            ? "central"
            : plotService.getPlotAt(player.getPosition()).id();

        int bonusPests = MiningFormulas.rollPercentage(player.getStatistics().allStatistics()
            .getOverall(ItemStatistic.BONUS_PEST_CHANCE), ThreadLocalRandom.current().nextDouble());
        for (int spawned = 0; spawned <= bonusPests; spawned++) {
            Map<String, Object> chosen = eligible.get(ThreadLocalRandom.current().nextInt(eligible.size()));
            GardenData.GardenPestState pest = new GardenData.GardenPestState();
            pest.setPestId(GardenConfigRegistry.getString(chosen, "id", ""));
            pest.setPlotId(plotId);
            pest.setSpawnedAt(now + spawned);
            pests.getActivePests().add(pest);
            player.sendMessage("§cA §6" + GardenConfigRegistry.getString(chosen, "display_name", "Pest")
                + " §chas infested your Garden!");
        }
        pests.setCooldownEndsAt(now + GardenServices.pests().calculateSpawnCooldownSeconds(new net.swofty.type.garden.pest.GardenPestService.CooldownModifiers(
            false,
            0,
            false,
            ReforgeBonuses.worn(player, "Squeaky"),
            pests.getRepellentEndsAt() > now,
            pests.isRepellentMax()
        )) * 1000L);
        pests.setLastSpawnCheckAt(now);
    }
}
