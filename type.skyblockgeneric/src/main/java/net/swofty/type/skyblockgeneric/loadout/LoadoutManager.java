package net.swofty.type.skyblockgeneric.loadout;

import net.swofty.type.skyblockgeneric.community.CommunityUpgrades;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrade;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.UnderstandableSkyBlockItem;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointInventory;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointLoadouts;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointWardrobe;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.ItemRequirementsComponent;
import net.swofty.type.skyblockgeneric.item.components.StandardItemComponent;
import net.swofty.type.skyblockgeneric.skilltree.SkillTreeType;
import net.swofty.type.skyblockgeneric.user.SkyBlockInventory;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.wardrobe.WardrobeService;

public final class LoadoutManager {
    public static final long TREE_SWAP_COOLDOWN = 10 * 60 * 1000L;
    private static final int FREE_TREE_SLOTS = 2;

    private LoadoutManager() {
    }

    public static DatapointLoadouts.LoadoutsData data(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.LOADOUTS, DatapointLoadouts.class).getValue();
    }

    public static void save(SkyBlockPlayer player) {
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.LOADOUTS, DatapointLoadouts.class).setValue(data(player));
    }

    public static int unlockedLoadouts(SkyBlockPlayer player) {
        return Math.min(DatapointLoadouts.LOADOUT_COUNT, WardrobeService.rankSlots(player.getRank())
                + CommunityUpgrades.getLevel(player, CommunityUpgrade.LOADOUTS));
    }

    public static int unlockedEquipmentSets(SkyBlockPlayer player) {
        return Math.min(DatapointLoadouts.EQUIPMENT_SET_COUNT, WardrobeService.equipmentRankSlots(player.getRank())
                + CommunityUpgrades.getLevel(player, CommunityUpgrade.EQUIPMENT_WARDROBE));
    }

    public static int unlockedTreeSlots(SkyBlockPlayer player, SkillTreeType tree) {
        return FREE_TREE_SLOTS + CommunityUpgrades.getLevel(player, tree == SkillTreeType.HOTM
                ? CommunityUpgrade.HOTM_SLOTS : CommunityUpgrade.HOTF_SLOTS);
    }

    public static boolean equip(SkyBlockPlayer player, int index) {
        DatapointLoadouts.LoadoutsData data = data(player);
        if (index < 0 || index >= unlockedLoadouts(player)) return false;
        DatapointLoadouts.Loadout loadout = data.getLoadouts()[index];
        if (loadout.isEmpty()) {
            player.sendMessage("<c>You must customize this loadout before you can equip it!");
            return false;
        }
        long now = System.currentTimeMillis();
        if (!canSwap(data.getActiveHotmSlot(), loadout.getHotmSlot(), data.getLastHotmSwap(), now)
                || !canSwap(data.getActiveHotfSlot(), loadout.getHotfSlot(), data.getLastHotfSwap(), now)) {
            player.sendMessage("<c>You must wait before swapping skill trees again!");
            return false;
        }

        if (loadout.getArmorSet() >= 0) WardrobeService.equip(player, loadout.getArmorSet());
        if (loadout.getEquipmentSet() >= 0) equipEquipmentSet(player, loadout.getEquipmentSet());

        player.getPetData().deselectCurrent();
        if (loadout.getPetType() != null) {
            try {
                player.getPetData().setEnabled(ItemType.valueOf(loadout.getPetType()), true);
            } catch (IllegalArgumentException ignored) {
            }
        }
        player.getPetData().updatePetEntityImpl(player);

        if (loadout.getHotmSlot() >= 0 && loadout.getHotmSlot() != data.getActiveHotmSlot()) {
            data.setActiveHotmSlot(loadout.getHotmSlot());
            data.setLastHotmSwap(now);
        }
        if (loadout.getHotfSlot() >= 0 && loadout.getHotfSlot() != data.getActiveHotfSlot()) {
            data.setActiveHotfSlot(loadout.getHotfSlot());
            data.setLastHotfSwap(now);
        }
        data.setEquipped(index);
        save(player);
        player.sendMessage("<a>Equipped {}!", loadout.getName());
        return true;
    }

    /**
     * Moves the stored equipment of a set onto the player. The worn equipment returns to the set it came from, or to
     * the inventory if it belongs to none, so the stored pieces of the equipped set are always empty.
     */
    public static boolean equipEquipmentSet(SkyBlockPlayer player, int slot) {
        DatapointLoadouts.LoadoutsData data = data(player);
        if (data.getEquippedEquipmentSet() == slot) return true;
        DatapointLoadouts.EquipmentSet target = data.getEquipmentSets()[slot];
        if (target.isEmpty()) {
            if (data.getEquippedEquipmentSet() >= 0 || !wearsEquipment(player)) return false;
            data.setEquippedEquipmentSet(slot);
            save(player);
            return true;
        }

        SkyBlockItem[] stored = target.getPieces();
        for (SkyBlockItem piece : stored) {
            if (WardrobeService.present(piece) && piece.hasComponent(ItemRequirementsComponent.class)
                    && !piece.getComponent(ItemRequirementsComponent.class).ensureCanUse(player)) return true;
        }
        target.setPieces(new SkyBlockItem[4]);
        takeOffEquipment(player, data);
        wearEquipment(player, stored);
        data.setEquippedEquipmentSet(slot);
        save(player);
        return true;
    }

    public static void unequipEquipmentSet(SkyBlockPlayer player) {
        DatapointLoadouts.LoadoutsData data = data(player);
        if (data.getEquippedEquipmentSet() < 0) return;
        takeOffEquipment(player, data);
        save(player);
    }

    private static void takeOffEquipment(SkyBlockPlayer player, DatapointLoadouts.LoadoutsData data) {
        SkyBlockItem[] worn = new SkyBlockItem[4];
        for (int i = 0; i < worn.length; i++) {
            SkyBlockItem piece = currentEquipment(player, i);
            if (WardrobeService.present(piece)) worn[i] = piece;
        }
        wearEquipment(player, new SkyBlockItem[4]);
        SkyBlockItem[] returned = worn;
        if (data.getEquippedEquipmentSet() >= 0) {
            DatapointLoadouts.EquipmentSet source = data.getEquipmentSets()[data.getEquippedEquipmentSet()];
            returned = source.getPieces();
            source.setPieces(worn);
            data.setEquippedEquipmentSet(-1);
        }
        for (SkyBlockItem piece : returned) if (WardrobeService.present(piece)) player.addAndUpdateItem(piece);
    }

    private static void wearEquipment(SkyBlockPlayer player, SkyBlockItem[] pieces) {
        DatapointInventory datapoint = player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.INVENTORY, DatapointInventory.class);
        SkyBlockInventory inventory = datapoint.getValue();
        inventory.setNecklace(understandable(pieces[0]));
        inventory.setCloak(understandable(pieces[1]));
        inventory.setBelt(understandable(pieces[2]));
        inventory.setGloves(understandable(pieces[3]));
        datapoint.setValue(inventory);
    }

    /** Puts a piece into its equipment slot and returns what was worn there, or null if it cannot be worn. */
    public static SkyBlockItem equipPiece(SkyBlockPlayer player, SkyBlockItem item) {
        for (int slot = 0; slot < 4; slot++) {
            if (!acceptsEquipment(slot, item)) continue;
            if (item.hasComponent(ItemRequirementsComponent.class)
                    && !item.getComponent(ItemRequirementsComponent.class).ensureCanUse(player)) return null;
            SkyBlockItem[] worn = new SkyBlockItem[4];
            for (int i = 0; i < worn.length; i++) worn[i] = currentEquipment(player, i);
            SkyBlockItem previous = worn[slot];
            worn[slot] = item;
            wearEquipment(player, worn);
            return previous;
        }
        return null;
    }

    private static boolean wearsEquipment(SkyBlockPlayer player) {
        for (int i = 0; i < 4; i++) if (WardrobeService.present(currentEquipment(player, i))) return true;
        return false;
    }

    public static boolean switchTree(SkyBlockPlayer player, SkillTreeType tree, int slot) {
        if (slot < 0 || slot >= unlockedTreeSlots(player, tree)) return false;
        DatapointLoadouts.LoadoutsData data = data(player);
        int active = activeSlot(data, tree);
        if (slot == active) return true;
        long lastSwap = lastSwap(data, tree);
        long now = System.currentTimeMillis();
        if (!canSwap(active, slot, lastSwap, now)) {
            player.sendMessage("<c>You must wait before swapping trees again!");
            return false;
        }
        if (tree == SkillTreeType.HOTM) {
            data.setActiveHotmSlot(slot);
            data.setLastHotmSwap(now);
        } else {
            data.setActiveHotfSlot(slot);
            data.setLastHotfSwap(now);
        }
        save(player);
        return true;
    }

    public static boolean switchTree(SkyBlockPlayer player, TreeType tree, int slot) {
        return switchTree(player, tree.asSkillTreeType(), slot);
    }

    public static int activeSlot(SkyBlockPlayer player, SkillTreeType tree) {
        return activeSlot(data(player), tree);
    }

    private static int activeSlot(DatapointLoadouts.LoadoutsData data, SkillTreeType tree) {
        return tree == SkillTreeType.HOTM ? data.getActiveHotmSlot() : data.getActiveHotfSlot();
    }

    private static long lastSwap(DatapointLoadouts.LoadoutsData data, SkillTreeType tree) {
        return tree == SkillTreeType.HOTM ? data.getLastHotmSwap() : data.getLastHotfSwap();
    }

    private static boolean canSwap(int active, int requested, long lastSwap, long now) {
        return requested < 0 || requested == active || now - lastSwap >= TREE_SWAP_COOLDOWN;
    }

    public static boolean acceptsEquipment(int component, SkyBlockItem item) {
        if (item == null || item.isNA() || !item.hasComponent(StandardItemComponent.class)) return false;
        StandardItemComponent.StandardItemType type = item.getComponent(StandardItemComponent.class).getType();
        return switch (component) {
            case 0 -> type == StandardItemComponent.StandardItemType.NECKLACE;
            case 1 -> type == StandardItemComponent.StandardItemType.CLOAK;
            case 2 -> type == StandardItemComponent.StandardItemType.BELT;
            case 3 -> type == StandardItemComponent.StandardItemType.GLOVES
                    || type == StandardItemComponent.StandardItemType.BRACELET;
            default -> false;
        };
    }

    public static SkyBlockItem currentEquipment(SkyBlockPlayer player, int component) {
        SkyBlockInventory inventory = player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.INVENTORY, DatapointInventory.class).getValue();
        UnderstandableSkyBlockItem item = switch (component) {
            case 0 -> inventory.getNecklace();
            case 1 -> inventory.getCloak();
            case 2 -> inventory.getBelt();
            default -> inventory.getGloves();
        };
        return new SkyBlockItem(item);
    }

    public static SkyBlockItem currentArmor(SkyBlockPlayer player, int component) {
        ItemStack item = switch (component) {
            case 0 -> player.getHelmet();
            case 1 -> player.getChestplate();
            case 2 -> player.getLeggings();
            default -> player.getBoots();
        };
        return item.isAir() ? null : new SkyBlockItem(item);
    }

    public static SkyBlockItem loadoutArmor(SkyBlockPlayer player, DatapointLoadouts.Loadout loadout, int component) {
        int setIndex = loadout.getArmorSet();
        if (setIndex < 0 || setIndex >= WardrobeService.SLOTS) return null;
        DatapointWardrobe.WardrobeData wardrobe = WardrobeService.data(player);
        if (wardrobe.getEquippedSlot() == setIndex) return currentArmor(player, component);
        return wardrobe.getSets()[setIndex].getPieces()[component];
    }

    public static SkyBlockItem loadoutEquipment(SkyBlockPlayer player, DatapointLoadouts.Loadout loadout, int component) {
        int setIndex = loadout.getEquipmentSet();
        if (setIndex < 0 || setIndex >= DatapointLoadouts.EQUIPMENT_SET_COUNT) return null;
        DatapointLoadouts.LoadoutsData data = data(player);
        if (data.getEquippedEquipmentSet() == setIndex) return currentEquipment(player, component);
        return data.getEquipmentSets()[setIndex].getPieces()[component];
    }

    private static UnderstandableSkyBlockItem understandable(SkyBlockItem item) {
        return (WardrobeService.present(item) ? item : new SkyBlockItem(Material.AIR)).toUnderstandable();
    }

    public enum TreeType {
        HOTM,
        HOTF;

        public SkillTreeType asSkillTreeType() {
            return this == HOTM ? SkillTreeType.HOTM : SkillTreeType.HOTF;
        }
    }
}
