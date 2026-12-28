package net.swofty.type.skyblockgeneric.event.actions.custom;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.title.Title;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.data.datapoints.DatapointStringList;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.event.custom.PlayerRegionChangeEvent;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.time.Duration;
import java.util.List;

public class ActionNewZoneDisplay implements HypixelEventClass {

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = false, phase = EventPhase.GAMEPLAY)
    public void run(PlayerRegionChangeEvent event) {
        SkyBlockPlayer player = event.getPlayer();

        if (event.getTo() == null || event.getTo().equals(event.getFrom())) {
            return;
        }

        DatapointStringList discoveredZones = player.getSkyblockDataHandler().get(
            SkyBlockDataHandler.Data.VISITED_REGIONS,
            DatapointStringList.class
        );
        List<String> discoveredZonesList = discoveredZones.getValue();

        if (discoveredZonesList.contains(event.getTo().getName())) {
            return;
        }

        discoveredZonesList.add(event.getTo().getName());
        discoveredZones.setValue(discoveredZonesList);

        switch (event.getTo()) {
            case VILLAGE -> onNewZone(player, RegionType.VILLAGE,
                Text.of("Purchase items at the Market."),
                Text.of("Visit the Auction House."),
                Text.of("Manage your Coins in the Bank."),
                Text.of("Enchant items at the Library."));

            case AUCTION_HOUSE -> onNewZone(player, RegionType.AUCTION_HOUSE,
                Text.of("Auction off your special items."),
                Text.of("Bid on other player's items."));

            case CRYPTS ->
                onNewZone(player, RegionType.CRYPTS, Text.of("Explore the Crypts."), Text.of("Watch out for the Zombies that lurk here!"));

            case FORAGING_CAMP -> onNewZone(player, RegionType.FORAGING_CAMP,
                Text.of("Unlock the <2>Foraging Skill <f>at <2>Lumber Jark<f>."),
                Text.of("Purchase Foraging Tools from the <2>Lumber Merchant<f>."),
                Text.of("Travel to the <a>Birch Park<f>."));

            case MINING_DISTRICT -> onNewZone(player, RegionType.MINING_DISTRICT,
                Text.of("Purchase Mining Tools from the <6>Mining Merchant<f>."),
                Text.of("Learn about <3>Reforges <f>at the <6>Blacksmith<f>."),
                Text.of("Travel to the <8>Coal Mine<f>."));

            case SHENS_AUCTION -> onNewZone(player, RegionType.SHENS_AUCTION,
                Text.of("Talk to Damia."),
                Text.of("Bid on high-end items."));

            case BANK -> onNewZone(player, RegionType.BANK,
                Text.of("Talk to the Banker."),
                Text.of("Store your coins to keep them safe."),
                Text.of("Earn interest on your coins."));

            case DEEP_CAVERNS -> onNewZone(player, RegionType.DEEP_CAVERNS,
                Text.of("Talk to the Lift Operator"),
                Text.of("Mine valuable ores."),
                Text.of("Watch out for mobs!"));

            case MOUNTAIN -> onNewZone(player, RegionType.MOUNTAIN,
                Text.of("Climb to the top!"));

            case DWARVEN_MINES -> onNewZone(player, RegionType.DWARVEN_MINES,
                Text.of("Mine rare ores."));

            case GUNPOWDER_MINES -> onNewZone(player, RegionType.GUNPOWDER_MINES,
                Text.of("Talk to the Lift Operator."),
                Text.of("Explore the caverns."),
                Text.of("Mine Coal, Iron ore, and Gold ore."));

            case LAPIS_QUARRY -> onNewZone(player, RegionType.LAPIS_QUARRY,
                Text.of("The Lift Operator will now let you travel to the <b>Lapis Quarry."),
                Text.of("Access to Lapis Lazuli ore."),
                Text.of("Talk to the Lapis Miner."),
                Text.of("Watch out for the zombies!"));

            // TODO: Replace placeholder text with correct Pigmen's Den zone features
            case PIGMENS_DEN -> onNewZone(player, RegionType.PIGMENS_DEN,
                Text.of("The Lift Operator will now let you travel to the <b>Lapis Quarry."),
                Text.of("Access to Lapis Lazuli ore."),
                Text.of("Talk to the Lapis Miner."),
                Text.of("Watch out for the zombies!"));

            case SLIMEHILL -> onNewZone(player, RegionType.SLIMEHILL,
                Text.of("The Lift Operator will now let you travel to the <b>Slimehill."),
                Text.of("Mine Emerald ore."),
                Text.of("This area is covered with slimes!"));

            case DIAMOND_RESERVE -> onNewZone(player, RegionType.DIAMOND_RESERVE,
                Text.of("The Lift Operator will now let you travel to the <b>Diamond Reserve."),
                Text.of("Mine Diamond ore."),
                Text.of("Beware of deadly monsters!"));

            case OBSIDIAN_SANCTUARY -> onNewZone(player, RegionType.OBSIDIAN_SANCTUARY,
                Text.of("The Lift Operator will now let you travel to the <b>Obsidian Sanctuary."),
                Text.of("Mine Obsidian and Diamond."),
                Text.of("Beware of deadly monsters!"),
                Text.of("Talk to <d>Rhys."));

            case GOLD_MINE -> onNewZone(player, RegionType.GOLD_MINE,
                Text.of("Talk to the Lazy Miner."),
                Text.of("Mine for gold, iron, and coal."),
                Text.of("Visit the Iron and Gold Forgers."),
                Text.of("Visit the Blacksmith."),
                Text.of("Talk to Rusty."));

            case COAL_MINE -> onNewZone(player, RegionType.COAL_MINE,
                Text.of("Mine <8>Coal<f>."),
                Text.of("Travel to the Gold Mine."));

            case FARM -> onNewZone(player, RegionType.FARM,
                Text.of("Learn about the Farming Skill at <e>Farmer Rigby<f>."),
                Text.of("Gather <e>Wheat<f>."),
                Text.of("Learn about Minion Upgrades at <e>Arthur<f>."),
                Text.of("Travel to <e>The Barn<f>."));

            case BIRCH_PARK -> onNewZone(player, RegionType.BIRCH_PARK,
                Text.of("Talk to Charlie."),
                Text.of("Chop down Birch logs."));

            case FOREST -> onNewZone(player, RegionType.FOREST,
                Text.of("Visit the <a>Lumber Jack."),
                Text.of("Chop down trees."),
                Text.of("Travel to the <a>Birch Park<f>."));

            case SPRUCE_WOODS -> onNewZone(player, RegionType.SPRUCE_WOODS,
                Text.of("Chop down Spruce logs."));

            case DARK_THICKET -> onNewZone(player, RegionType.DARK_THICKET,
                Text.of("Chop down Dark Oak Logs."),
                Text.of("Talk to <c>Ryan <f>about the <6>Trial of Fire<f>."));

            case TRIALS_OF_FIRE -> onNewZone(player, RegionType.TRIALS_OF_FIRE,
                Text.of("Compete in a <6>Trial of Fire<f>."));

            case SAVANNA_WOODLAND -> onNewZone(player, RegionType.SAVANNA_WOODLAND,
                Text.of("Chop down Acacia logs."));

            case GRAVEYARD -> onNewZone(player, RegionType.GRAVEYARD,
                Text.of("Fight Zombies."),
                Text.of("Travel to the Spider's Den."),
                Text.of("Talk to <7>Pat<f>."),
                Text.of("Investigate the Catacombs."));

            case COMBAT_SETTLEMENT -> onNewZone(player, RegionType.COMBAT_SETTLEMENT,
                Text.of("Buy Combat Tools from the <c>Weaponsmith <f>and <c>Rosetta<f>."),
                Text.of("Talk to <c>Talk <f>at the <2>Archery Range <f>to learn about bows and arrows."),
                Text.of("Learn about <2>Enchanting <f>at the <2>Library<f>."),
                Text.of("Talk to <c>Maxwell <f>at the <6>Thaumaturgist <f>to learn about <6>Accessory Power<f>."));

            case FISHING_OUTPOST -> onNewZone(player, RegionType.FISHING_OUTPOST,
                Text.of("Buy fishing essentials from the <b>Fishing Merchant<f>."),
                Text.of("Talk to <9>Fisherman Gerald <f>and <6>Captain Baha <f>about your <6>Ship<f>."),
                Text.of("Learn about <a>Fishing <f>stats from <b>Gwynnie<f>."));

            case FLOWER_HOUSE -> onNewZone(player, RegionType.FLOWER_HOUSE,
                Text.of("Talk to Marco about <a>Spray Cans<f>."),
                Text.of("Gather flowers."));

            case BAZAAR_ALLEY -> onNewZone(player, RegionType.BAZAAR_ALLEY,
                Text.of("Buy and sell materials in bulk in the Bazaar."));

            case WILDERNESS -> onNewZone(player, RegionType.WILDERNESS,
                Text.of("Fish in the pond."),
                Text.of("Visit <d>Tia the Fairy <f>at the <d>Fairy Pond<f>."),
                Text.of("Discover hidden secrets."));

            case RUINS -> onNewZone(player, RegionType.RUINS,
                Text.of("Explore the ancient ruins."),
                Text.of("Watch out for the guard dogs!"));

            case THE_END -> onNewZone(player, RegionType.THE_END,
                Text.of("Talk to the Pearl Dealer."),
                Text.of("Explore the End Shop."),
                Text.of("Kill Endermen."),
                Text.of("Fight Dragons!"));

            case BACKWATER_BAYOU -> onNewZone(player, RegionType.BACKWATER_BAYOU,
                Text.of("Talk to <2>Junker Joel <f>about <2>Junk<f>, and how to trade it for valuable items!"),
                Text.of("Add and remove <9>Rod Parts <f>at <2>Roddy<f>."),
                Text.of("Fish <2>Bayou Sea Creatures<f>."),
                Text.of("Learn about <d>Fishing Hotspots <f>from <d>Hattie<f>."));

            case ARCHERY_RANGE -> onNewZone(player, RegionType.ARCHERY_RANGE,
                Text.of("Talk to Jax to forge special arrows!"));

            case AURAS_LAB -> onNewZone(player, RegionType.AURAS_LAB,
                Text.of("Speak to Aura."));

            case BARBARIAN_OUTPOST -> onNewZone(player, RegionType.BARBARIAN_OUTPOST,
                Text.of("Kill Barbarians to neutralize your Reputation with the Mage Faction."));

            case BELLY_OF_THE_BEAST -> onNewZone(player, RegionType.BELLY_OF_THE_BEAST,
                Text.of("Collect Heavy Pearls!"),
                Text.of("Find a way to escape!"),
                Text.of("Don't get digested!"));

            case BLAZING_VOLCANO -> onNewZone(player, RegionType.BLAZING_VOLCANO,
                Text.of("Fish for rare loot and find epic secrets."),
                Text.of("Watch out for the lava."));

            case BURNING_DESERT -> onNewZone(player, RegionType.BURNING_DESERT,
                Text.of("Visit <2>Dragontail<f>."),
                Text.of("Collect Red Sand."),
                Text.of("Survive the wildlife."));

            case CATHEDRAL -> onNewZone(player, RegionType.CATHEDRAL,
                Text.of("Find the Dean's office."),
                Text.of("Pray."));

            case CHIEFS_HUT -> onNewZone(player, RegionType.CHIEFS_HUT,
                Text.of("Meet <4><l>Chief Scorn<f>."));

            case SCARLETON_COMMUNITY_CENTER -> onNewZone(player, RegionType.SCARLETON_COMMUNITY_CENTER,
                Text.of("Fill the <a>Town Board <f>requests."));

            case COURTYARD -> onNewZone(player, RegionType.COURTYARD,
                Text.of("Fight the <5><l>Mage Outlaw<f>."));

            case CRIMSON_FIELDS -> onNewZone(player, RegionType.CRIMSON_FIELDS,
                Text.of("Slay Magma Cubes."),
                Text.of("Collect Netherrack."));

            case CRIMSON_ISLE -> onNewZone(player, RegionType.CRIMSON_ISLE,
                Text.of("Battle against brutal mobs!"),
                Text.of("Collect exotic resources like Spores, Thornleaf, Nether Wart, and more!"),
                Text.of("Visit the <e>Dojo<f>."),
                Text.of("Defeat <c>Kuudra<f>."));

            case DOJO -> onNewZone(player, RegionType.DOJO,
                Text.of("Master the trainings."),
                Text.of("Compare your skills with other players."),
                Text.of("Earn your <6>Black Belt<f>."));

            case DRAGONTAIL -> onNewZone(player, RegionType.DRAGONTAIL,
                Text.of("Meet the Piglins, members of the Barbarian Faction."),
                Text.of("Talk to <4><l>Chief Scorn<f>."),
                Text.of("Earn <a>Reputation <f>through the daily <a>Town Board <f>missions."));

            case DRAGONTAIL_AUCTION_HOUSE -> onNewZone(player, RegionType.DRAGONTAIL_AUCTION_HOUSE,
                Text.of("Access the <6>Auction House<f>."));

            case DRAGONTAIL_BANK -> onNewZone(player, RegionType.DRAGONTAIL_BANK,
                Text.of("Deposit and withdraw your coins."));

            case DRAGONTAIL_TOWNSQUARE -> onNewZone(player, RegionType.DRAGONTAIL_TOWNSQUARE,
                Text.of("Spend your coins wisely."));

            case FORGOTTEN_SKULL -> onNewZone(player, RegionType.FORGOTTEN_SKULL,
                Text.of("An unknown skull structure."));

            case IGRUPANS_HOUSE -> onNewZone(player, RegionType.IGRUPANS_HOUSE,
                Text.of("A surprisingly lavish home for a humble chicken farmer..."));

            case MAGE_COUNCIL -> onNewZone(player, RegionType.MAGE_COUNCIL,
                Text.of("Where decisions are made."));

            case MAGE_OUTPOST -> onNewZone(player, RegionType.MAGE_OUTPOST,
                Text.of("Kill Mages to neutralize your Reputation with the Barbarian Faction."));

            case MAGMA_CHAMBER -> onNewZone(player, RegionType.MAGMA_CHAMBER,
                Text.of("Watch out for fireballs!"),
                Text.of("Fight the Magma Cube Boss."),
                Text.of("Beware of lava."));

            case MATRIARCHS_LAIR -> onNewZone(player, RegionType.MATRIARCHS_LAIR,
                Text.of("Beware of the monster!"));

            case MINION_SHOP -> onNewZone(player, RegionType.MINION_SHOP,
                Text.of("Buy Tier XII minions!"));

            case MYSTIC_MARSH -> onNewZone(player, RegionType.MYSTIC_MARSH,
                Text.of("Visit <5>Scarleton<f>."),
                Text.of("Collect Mycelium."),
                Text.of("Don't let the bulls catch up."));

            case ODGERS_HUT -> onNewZone(player, RegionType.ODGERS_HUT,
                Text.of("Try to communicate with Odger."));

            case PLHLEGBLAST_POOL -> onNewZone(player, RegionType.PLHLEGBLAST_POOL,
                Text.of("Lava fish."));

            case RUINS_OF_ASHFANG -> onNewZone(player, RegionType.RUINS_OF_ASHFANG,
                Text.of("Defeat <8><l>Ashfang<f>."));

            case SCARLETON -> onNewZone(player, RegionType.SCARLETON,
                Text.of("Meet the Taika, members of the Mage Faction."),
                Text.of("Talk to <d><l>Queen Nyx<f>."),
                Text.of("Earn <a>Reputation <f>through the daily <a>Town Board <f>missions."));

            case SCARLETON_AUCTION_HOUSE -> onNewZone(player, RegionType.SCARLETON_AUCTION_HOUSE,
                Text.of("Access the <6>Auction House<f>."));

            case SCARLETON_BANK -> onNewZone(player, RegionType.SCARLETON_BANK,
                Text.of("Deposit and withdraw your coins."));

            case SCARLETON_BLACKSMITH -> onNewZone(player, RegionType.SCARLETON_BLACKSMITH,
                Text.of("Talk to Alwin."),
                Text.of("Upgrade and salvage your gear."));

            case SCARLETON_MINION_SHOP -> onNewZone(player, RegionType.SCARLETON_MINION_SHOP,
                Text.of("Buy Tier XII minions!"));

            case SCARLETON_PLAZA -> onNewZone(player, RegionType.SCARLETON_PLAZA,
                Text.of("Heart of the City of Magic."));

            case SMOLDERING_TOMB -> onNewZone(player, RegionType.SMOLDERING_TOMB,
                Text.of("<e>Slay really mean blazes."));

            case STRONGHOLD -> onNewZone(player, RegionType.STRONGHOLD,
                Text.of("Collect Nether Wart."),
                Text.of("Talk to Elle."),
                Text.of("Defeat Bladesoul."));

            case THE_BASTION -> onNewZone(player, RegionType.THE_BASTION,
                Text.of("Don't anger the guards."));

            case THE_DUKEDOM -> onNewZone(player, RegionType.THE_DUKEDOM,
                Text.of("Duel the <8><l>Barbarian Duke X<f>."));

            case THE_WASTELAND -> onNewZone(player, RegionType.THE_WASTELAND,
                Text.of("Look up."));

            case THRONE_ROOM -> onNewZone(player, RegionType.THRONE_ROOM,
                Text.of("Meet <d><l>Queen Nyx<f>."));
        }
    }

    public void onNewZone(SkyBlockPlayer player, RegionType zone, Text... features) {
        player.sendMessage("");
        player.sendMessage("<6><l> NEW AREA DISCOVERED!");
        player.sendMessage(Text.of("<7>  ⏣ ").append("<color:{}>{}", zone.getColor(), zone.getName()));
        player.sendMessage("");
        if (features.length > 0) {
            for (Text feature : features) {
                player.sendMessage(Text.of("<7>   ⬛ <f>").append(feature));
            }
        } else {
            player.sendMessage("<7>   ⬛ <c>Not much yet!");
        }
        player.sendMessage("");

        player.playSound(Sound.sound()
            .type(Key.key("random.levelup"))
            .volume(1f)
            .build());

        player.showTitle(
            Text.of("<color:{}>{}", zone.getColor(), zone.getName()),
            Text.of("<6><l>NEW AREA DISCOVERED!"),
            Title.Times.times(Duration.ofSeconds(1), Duration.ofSeconds(3), Duration.ofSeconds(1))
        );
    }
}
