package net.swofty.type.skyblockgeneric.wardrobe;

import net.swofty.type.skyblockgeneric.autopet.Autopet;
import net.swofty.type.skyblockgeneric.autopet.AutopetTrigger;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrades;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrade;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.type.generic.user.categories.Rank;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointWardrobe;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

public final class WardrobeService {
    public static final int SLOTS = 27;

    private WardrobeService() {
    }

    public static int rankSlots(Rank rank) {
        if (rank.isEqualOrHigherThan(Rank.MVP_PLUS)) return 18;
        if (rank.isEqualOrHigherThan(Rank.MVP)) return 14;
        if (rank.isEqualOrHigherThan(Rank.VIP_PLUS)) return 10;
        if (rank.isEqualOrHigherThan(Rank.VIP)) return 6;
        return 4;
    }

    public static int equipmentRankSlots(Rank rank) {
        if (rank.isEqualOrHigherThan(Rank.MVP_PLUS)) return 9;
        if (rank.isEqualOrHigherThan(Rank.MVP)) return 7;
        if (rank.isEqualOrHigherThan(Rank.VIP_PLUS)) return 5;
        if (rank.isEqualOrHigherThan(Rank.VIP)) return 4;
        return 2;
    }

    public static boolean isUnlocked(int slot, SkyBlockPlayer player) {
        return slot < Math.min(SLOTS, rankSlots(player.getRank())
                + CommunityUpgrades.getLevel(player, CommunityUpgrade.ARMOR_WARDROBE));
    }

    public static boolean accepts(int pieceIndex, SkyBlockItem item) {
        if (item == null || item.isNA()) return true;
        Material material = item.getMaterial();
        String key = material.key().value();
        return switch (pieceIndex) {
            case 0 -> key.endsWith("_helmet") || material == Material.PLAYER_HEAD;
            case 1 -> key.endsWith("_chestplate") || material == Material.ELYTRA;
            case 2 -> key.endsWith("_leggings");
            case 3 -> key.endsWith("_boots");
            default -> false;
        };
    }

    public static DatapointWardrobe.WardrobeData data(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.WARDROBE, DatapointWardrobe.class).getValue();
    }

    public static void save(SkyBlockPlayer player) {
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.WARDROBE, DatapointWardrobe.class).setValue(data(player));
    }

    /**
     * Moves the armor of a slot onto the player. The worn armor returns to the slot it came from, or to the
     * inventory if it belongs to none, so the stored pieces of the equipped slot are always empty.
     */
    public static boolean equip(SkyBlockPlayer player, int slot) {
        DatapointWardrobe.WardrobeData data = data(player);
        if (data.getEquippedSlot() == slot) return true;
        DatapointWardrobe.ArmorSet target = data.getSets()[slot];
        if (target.isEmpty()) return adoptWornArmor(player, data, slot);

        boolean complete = target.isComplete();
        SkyBlockItem[] stored = target.getPieces();
        target.setPieces(new SkyBlockItem[4]);
        takeOff(player, data);
        wear(player, stored);
        data.setEquippedSlot(slot);
        if (complete && target.getFirstWorn() == 0) target.setFirstWorn(System.currentTimeMillis());
        save(player);
        Autopet.fire(player, AutopetTrigger.EQUIP_WARDROBE, String.valueOf(slot + 1));
        return true;
    }

    public static void unequip(SkyBlockPlayer player) {
        DatapointWardrobe.WardrobeData data = data(player);
        if (data.getEquippedSlot() < 0) return;
        takeOff(player, data);
        save(player);
    }

    private static boolean adoptWornArmor(SkyBlockPlayer player, DatapointWardrobe.WardrobeData data, int slot) {
        SkyBlockItem[] worn = player.getArmor();
        if (data.getEquippedSlot() >= 0 || Arrays.stream(worn).noneMatch(WardrobeService::present)) return false;
        data.setEquippedSlot(slot);
        DatapointWardrobe.ArmorSet set = data.getSets()[slot];
        if (set.getFirstWorn() == 0 && Arrays.stream(worn).allMatch(WardrobeService::present)) {
            set.setFirstWorn(System.currentTimeMillis());
        }
        save(player);
        return true;
    }

    private static void takeOff(SkyBlockPlayer player, DatapointWardrobe.WardrobeData data) {
        SkyBlockItem[] worn = player.getArmor();
        wear(player, new SkyBlockItem[4]);
        if (data.getEquippedSlot() < 0) {
            giveBack(player, worn);
            return;
        }
        DatapointWardrobe.ArmorSet source = data.getSets()[data.getEquippedSlot()];
        SkyBlockItem[] leftovers = source.getPieces();
        for (int i = 0; i < worn.length; i++) if (!present(worn[i])) worn[i] = null;
        source.setPieces(worn);
        data.setEquippedSlot(-1);
        giveBack(player, leftovers);
    }

    private static void giveBack(SkyBlockPlayer player, SkyBlockItem[] items) {
        for (SkyBlockItem item : items) if (present(item)) player.addAndUpdateItem(item);
    }

    private static void wear(SkyBlockPlayer player, SkyBlockItem[] pieces) {
        player.setHelmet(stack(pieces[0]));
        player.setChestplate(stack(pieces[1]));
        player.setLeggings(stack(pieces[2]));
        player.setBoots(stack(pieces[3]));
    }

    public static boolean present(@Nullable SkyBlockItem item) {
        return item != null && !item.isNA() && !item.isAir();
    }

    private static ItemStack stack(@Nullable SkyBlockItem item) {
        return present(item) ? item.getItemStack() : ItemStack.AIR;
    }
}
