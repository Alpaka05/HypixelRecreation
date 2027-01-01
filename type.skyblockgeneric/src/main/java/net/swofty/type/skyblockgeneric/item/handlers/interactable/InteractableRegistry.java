package net.swofty.type.skyblockgeneric.item.handlers.interactable;

import net.swofty.type.skyblockgeneric.item.handlers.HamRadios;
import net.swofty.type.skyblockgeneric.autopet.Autopet;
import net.swofty.type.skyblockgeneric.accessory.AccessoryBagService;
import net.swofty.type.skyblockgeneric.accessory.SpiderRelics;
import net.swofty.type.skyblockgeneric.gui.inventories.GUIDungeonAccessory;
import net.swofty.type.skyblockgeneric.crimson.KuudraProgress;
import net.swofty.type.skyblockgeneric.gui.inventories.GUIBoosterCookie;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.entity.hologram.ServerHolograms;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.garden.VinylSet;
import net.swofty.type.skyblockgeneric.gui.inventories.GUIPersonalAutomation;
import net.swofty.type.skyblockgeneric.harp.MelodyHair;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryToggle;
import net.swofty.type.skyblockgeneric.gui.inventories.GUISynthesizer;
import net.swofty.type.skyblockgeneric.entity.GrapplingHook;
import net.swofty.type.skyblockgeneric.fishing.bayou.BoxOfJunk;
import net.swofty.type.skyblockgeneric.gui.inventories.GUIEnrichmentSwapper;
import net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.GUISkyBlockMenu;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AbiphoneComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.gui.inventories.GUINewYearCakeBag;
import net.swofty.type.skyblockgeneric.potion.Consumables;
import net.swofty.type.skyblockgeneric.seasonal.spooky.SpookyItems;
import net.swofty.type.skyblockgeneric.user.island.SkyBlockIsland;
import net.swofty.type.skyblockgeneric.utility.JerryInformation;

import java.util.HashMap;
import java.util.Map;

public class InteractableRegistry {
    private static final Map<String, InteractableItemConfig> REGISTERED_HANDLERS = new HashMap<>();
    private static final int BAITS_PER_BOX = 160;

    static {
        register("SKYBLOCK_MENU_INTERACT", InteractableItemConfig.builder().rightClickHandler(
                ((skyBlockPlayer, skyBlockItem) -> skyBlockPlayer.openView(new GUISkyBlockMenu()))
        ).leftClickHandler(
                ((skyBlockPlayer, skyBlockItem) -> skyBlockPlayer.openView(new GUISkyBlockMenu()))
        ).inventoryInteractHandler(
                ((skyBlockPlayer, skyBlockItem) -> {
                    skyBlockPlayer.openView(new GUISkyBlockMenu());
                    return false;
                })
        ).build());
        // Hypixel's Maddox Batphone: rings Maddox and opens his Slayer menu from anywhere. This is
        // how slayer quests are started away from the Hub, the Crimson Isle above all.
        register("SYNTHESIZER", InteractableItemConfig.builder().rightClickHandler(
                (player, item) -> player.openView(new GUISynthesizer(item))).build());

        register("MADDOX_BATPHONE_INTERACT", InteractableItemConfig.builder().rightClickHandler(
                ((player, skyBlockItem) -> net.swofty.type.skyblockgeneric.slayer.MaddoxPhone.call(player))
        ).build());
        register("ACCESSORY_ENRICHMENT_SWAPPER", InteractableItemConfig.builder().rightClickHandler(
                (player, skyBlockItem) -> player.openView(new GUIEnrichmentSwapper())
        ).build());
        register("ACCESSORY_TOGGLE_INTERACT", InteractableItemConfig.builder()
                .rightClickHandler(AccessoryToggle::toggle)
                .bagHandler((player, slot) -> AccessoryToggle.toggle(player, AccessoryBagService.configurable(player, slot), slot)).build());
        register("REVIVE_STONE_INTERACT", InteractableItemConfig.builder()
                .rightClickHandler((player, _) -> player.useReviveStone()).build());
        register("DUNGEON_ACCESSORY_INTERACT", InteractableItemConfig.builder()
                .rightClickHandler(GUIDungeonAccessory::open)
                .bagHandler((player, slot) -> GUIDungeonAccessory.open(player, AccessoryBagService.configurable(player, slot), slot)).build());
        register("RELIC_MAGNET_INTERACT", InteractableItemConfig.builder()
                .rightClickHandler(SpiderRelics::pointToNearest).build());
        register("MELODY_HAIR_INTERACT", InteractableItemConfig.builder()
                .leftClickHandler((player, _) -> MelodyHair.tuneUp(player))
                .rightClickHandler((player, _) -> MelodyHair.playNote(player)).build());
        register("VINYL_SET_INTERACT", InteractableItemConfig.builder().rightClickHandler(VinylSet::fill).build());
        register("PERSONAL_AUTOMATION_INTERACT", InteractableItemConfig.builder()
                .rightClickHandler(GUIPersonalAutomation::open)
                .bagHandler((player, slot) -> GUIPersonalAutomation.open(player, AccessoryBagService.configurable(player, slot), slot)).build());
        registerBaitBox("COMMON", ItemType.COMMON_BAIT);
        registerBaitBox("UNCOMMON", ItemType.UNCOMMON_BAIT);
        registerBaitBox("RARE", ItemType.RARE_BAIT);
        registerBaitBox("EPIC", ItemType.DARK_BAIT);
        registerBaitBox("LEGENDARY", ItemType.LIGHT_BAIT);
        registerBaitBox("MYTHIC", ItemType.MYTHIC_BAIT);
        registerBaitBox("WHALE", ItemType.WHALE_BAIT);
        register("KUUDRA_CHUNK_INTERACT", InteractableItemConfig.builder().rightClickHandler(
                KuudraProgress::upgradePet
        ).build());
        registerBundle("ECCENTRIC_PAINTING_BUNDLE_INTERACT", ItemType.ECCENTRIC_PAINTING, 9);
        register("BUNDLE_OF_MAGMA_ARROWS_INTERACT", InteractableItemConfig.builder().rightClickHandler(
                (player, _) -> MagmaArrowBundle.open(player)).build());
        register("REAPER_PEPPER_INTERACT", InteractableItemConfig.builder().rightClickHandler(
                (player, _) -> ReaperPepper.eat(player)).build());
        register("HORSEMAN_CANDLE_INTERACT", InteractableItemConfig.builder().rightClickHandler(
                (player, _) -> SpookyItems.lightHorsemanCandle(player)).build());
        register("BAT_FIREWORK_INTERACT", InteractableItemConfig.builder().rightClickHandler(
                (player, _) -> SpookyItems.launchBatFirework(player)).build());
        register("BOX_OF_JUNK_INTERACT", InteractableItemConfig.builder().rightClickHandler(
                (player, skyBlockItem) -> BoxOfJunk.open(player)
        ).build());
        register("AUTOPET_RULES_INTERACT", InteractableItemConfig.builder().rightClickHandler((player, item) -> {
            if (Autopet.consumePack(player)) consumeHeld(player, item);
        }).build());
        register("ABIPHONE_CONTACTS_TRIO", InteractableItemConfig.builder()
                .rightClickHandler((player, _) -> AbiphoneComponent.useTrio(player)).build());
        register("MATRIARCHS_PERFUME", InteractableItemConfig.builder().rightClickHandler((player, item) -> {
            if (CrimsonIsleService.applyPerfume(player)) consumeHeld(player, item);
        }).build());
        register("BLAZE_DAGGER_ATTUNE", InteractableItemConfig.builder().rightClickHandler(
                net.swofty.type.skyblockgeneric.slayer.blaze.BlazeDaggers::attune
        ).build());
        register("MOVE_JERRY_INTERACT", InteractableItemConfig.builder().rightClickHandler(
                ((player, skyBlockItem) -> {
                    if (player.isGuest() || !HypixelConst.isIslandServer() && !HypixelConst.isGarden()) {
                        player.sendMessage("<c>You can't move Jerry here! He doesn't belong here!");
                        return;
                    }

                    Point position = player.getTargetBlockPosition(5);
                    if (position == null) {
                        return;
                    }

                    // Move up one block and center jerry
                    position = position.add(0.5, 1, 0.5);

                    SkyBlockIsland island = player.getSkyBlockIsland();
                    JerryInformation jerryInformation = island.getJerryInformation();

                    ServerHolograms.ExternalHologram hologram = jerryInformation.getHologram();
                    ServerHolograms.removeExternalHologram(hologram);

                    jerryInformation.setJerryPosition(new Pos(position).withLookAt(player.getPosition()));
                    jerryInformation.getJerry().teleport(jerryInformation.getJerryPosition());
                    jerryInformation.getJerry().lookAt(player.getPosition().add(0, 1.4, 0));

                    hologram = ServerHolograms.ExternalHologram.builder()
                            .text(hologram.getText())
                            .instance(hologram.getInstance())
                            .pos(jerryInformation.getJerryPosition().add(0, 1, 0))
                            .build();

                    ServerHolograms.addExternalHologram(hologram);
                    jerryInformation.setHologram(hologram);
                    skyBlockItem.setAmount(0);
                })
        ).build());
        register("GOD_POTION_INTERACT", InteractableItemConfig.builder().rightClickHandler(Consumables::drinkGodPotion).build());
        register("MIXIN_INTERACT", InteractableItemConfig.builder().rightClickHandler(Consumables::drinkMixin).build());
        register("HAM_RADIO_INTERACT", InteractableItemConfig.builder().rightClickHandler(HamRadios::switchChannel)
                .leftClickHandler(HamRadios::switchChannel).build());
        register("GUMMY_POLAR_BEAR_INTERACT", InteractableItemConfig.builder().rightClickHandler(
                (player, _) -> Consumables.eatGummyBear(player)).build());
        register("BOOSTER_COOKIE_INTERACT", InteractableItemConfig.builder().rightClickHandler(
                (player, _) -> new GUIBoosterCookie().open(player)).build());
        register("NEW_YEAR_CAKE_BAG_INTERACT", InteractableItemConfig.builder().rightClickHandler(
                (player, _) -> new GUINewYearCakeBag(player.getHeldSlot()).open(player)).build());
        register("GRAPPLING_HOOK_INTERACT", InteractableItemConfig.builder()
                .rightClickHandler((player, _) -> GrapplingHook.use(player)).build());
        register("MOVE_SAM_INTERACT", InteractableItemConfig.builder().rightClickHandler(
                ((player, skyBlockItem) -> {
                    if (player.isGuest() || !HypixelConst.isIslandServer()) {
                        player.sendMessage("<c>You can't move Sam here! She doesn't belong here!");
                        return;
                    }

                    Point position = player.getTargetBlockPosition(5);
                    if (position == null || player.getSkyBlockIsland() == null) {
                        return;
                    }

                    position = position.add(0.5, 1, 0.5);
                    player.getSkyBlockIsland().setSamPosition(new Pos(position).withLookAt(player.getPosition()));
                    HypixelNPC.updateForPlayer(player);
                    skyBlockItem.setAmount(0);
                })
        ).build());
    }

    private static void registerBaitBox(String kind, ItemType bait) {
        registerBundle("OPEN_BOX_OF_FISHING_BAIT_" + kind, bait, BAITS_PER_BOX);
    }

    private static void registerBundle(String id, ItemType content, int amount) {
        register(id, InteractableItemConfig.builder().rightClickHandler(
                (player, item) -> {
                    consumeHeld(player, item);
                    player.addAndUpdateItem(content, amount);
                }
        ).build());
    }

    private static void consumeHeld(SkyBlockPlayer player, SkyBlockItem item) {
        if (item.getAmount() > 1) {
            item.setAmount(item.getAmount() - 1);
            player.setItemInHand(item);
        } else {
            player.setItemInMainHand(ItemStack.AIR);
        }
    }

    public static void register(String id, InteractableItemConfig handler) {
        REGISTERED_HANDLERS.put(id, handler);
    }

    public static InteractableItemConfig getHandler(String id) {
        return REGISTERED_HANDLERS.get(id);
    }
}