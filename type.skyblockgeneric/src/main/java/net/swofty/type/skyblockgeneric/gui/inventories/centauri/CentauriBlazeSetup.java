package net.swofty.type.skyblockgeneric.gui.inventories.centauri;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.accessory.AccessoryBagService;
import net.swofty.type.skyblockgeneric.accessory.BagPower;
import net.swofty.type.skyblockgeneric.accessory.TuningStat;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointPetData;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.gems.Gemstone;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;
import net.swofty.type.skyblockgeneric.item.upgrade.EssencePerk;
import net.swofty.type.skyblockgeneric.loadout.LoadoutManager;
import net.swofty.type.skyblockgeneric.potion.ActiveEffect;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import net.swofty.type.skyblockgeneric.potion.ActiveEffects;
import net.swofty.type.skyblockgeneric.potion.CenturyCake;
import net.swofty.type.skyblockgeneric.potion.GodPotion;
import net.swofty.type.skyblockgeneric.potion.Mixin;
import net.swofty.type.skyblockgeneric.potion.PotionEffectType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.wardrobe.WardrobeService;

import java.util.List;
import java.util.Map;

/** Everything the guides recommend for the Inferno Demonlord at Tier IV, worn and ready to fight. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CentauriBlazeSetup {
    private record Supply(ItemType type, int amount) {
    }

    private static final List<ItemType> ARMOR = List.of(ItemType.CROWN_OF_AVARICE, ItemType.INFERNAL_CRIMSON_CHESTPLATE,
            ItemType.INFERNAL_CRIMSON_LEGGINGS, ItemType.INFERNAL_CRIMSON_BOOTS);
    private static final Map<ItemType, String> EQUIPMENT_REFORGES = Map.of(
            ItemType.RIFT_NECKLACE_OUTSIDE, "Strengthened",
            ItemType.ANNIHILATION_CLOAK, "Blood-Soaked",
            ItemType.THE_PRIMORDIAL, "Bloodshot",
            ItemType.DEMONLORD_GAUNTLET, "Glistening");
    private static final List<ItemType> DAGGERS = List.of(ItemType.STARRED_HEARTFIRE_DAGGER, ItemType.STARRED_HEARTMAW_DAGGER);
    private static final List<ItemType> SUPPORT_WEAPONS = List.of(ItemType.RAGNAROCK_AXE, ItemType.HYPERION);
    private static final List<ItemType> TOOLS = List.of(ItemType.WITHER_CLOAK, ItemType.WAND_OF_ATONEMENT,
            ItemType.SOS_FLARE, ItemType.PLASMAFLUX_POWER_ORB);
    private static final List<Supply> SUPPLIES = List.of(
            new Supply(ItemType.BLAZETEKK_HAM_RADIO, 1), new Supply(ItemType.WEIRDER_TUBA, 1),
            new Supply(ItemType.WISPS_ICE_FLAVORED_WATER, 3), new Supply(ItemType.BEACON_5, 1),
            new Supply(ItemType.SCORCHED_POWER_CRYSTAL, 8));
    private static final ItemType PET = ItemType.GOLDEN_DRAGON_PET;
    private static final int BEACON_HOTM_TIER = 5;
    private static final long EFFECT_DURATION_MS = 24 * 3_600_000L;

    public static void apply(SkyBlockPlayer player) {
        if (player.getStash().isItemStashNearFull()) {
            player.sendMessage("<c>Empty your stash first, your current gear might not fit!");
            return;
        }
        raiseProgress(player);
        wearArmor(player);
        wearEquipment(player);
        DAGGERS.forEach(type -> player.addAndUpdateItem(maximized(player, type, Gemstone.JASPER, EnchantmentType.ONE_FOR_ALL)));
        SUPPORT_WEAPONS.forEach(type -> player.addAndUpdateItem(maximized(player, type, Gemstone.JASPER, EnchantmentType.CHIMERA)));
        TOOLS.forEach(type -> player.addAndUpdateItem(maximized(player, new SkyBlockItem(type), Gemstone.JASPER)));
        SUPPLIES.forEach(supply -> player.addAndUpdateItem(new SkyBlockItem(supply.type(), supply.amount())));
        summonPet(player);
        drinkEffects(player);
        fillAccessoryBag(player);
        player.setHealth(player.getMaxHealth());
    }

    private static void raiseProgress(SkyBlockPlayer player) {
        CentauriProgress.maxCollections(player);
        CentauriProgress.maxSkills(player);
        CentauriProgress.maxSlayers(player);
        CentauriProgress.maxCatacombs(player);
        CentauriProgress.maxAttributes(player);
        CentauriProgress.maxFairySouls(player);
        CentauriProgress.maxBank(player);
        EssencePerk.unlockAll(player);
        CentauriProgress.reachHotmTier(player, BEACON_HOTM_TIER);
        KuudraTier.INFERNAL.addCompletion(player);
    }

    /** What was worn returns to its wardrobe slot or the inventory. */
    private static void wearArmor(SkyBlockPlayer player) {
        WardrobeService.unequip(player);
        SkyBlockItem[] worn = player.getArmor();
        List<ItemStack> pieces = ARMOR.stream()
                .map(type -> maximized(player, type, Gemstone.OPAL, EnchantmentType.HABANERO_TACTICS).getItemStack()).toList();
        player.setHelmet(pieces.get(0));
        player.setChestplate(pieces.get(1));
        player.setLeggings(pieces.get(2));
        player.setBoots(pieces.get(3));
        giveBack(player, worn);
    }

    private static void wearEquipment(SkyBlockPlayer player) {
        LoadoutManager.unequipEquipmentSet(player);
        EQUIPMENT_REFORGES.forEach((type, reforge) -> {
            SkyBlockItem piece = new SkyBlockItem(type);
            piece.getAttributeHandler().setReforge(reforge);
            giveBack(player, LoadoutManager.equipPiece(player, maximized(player, piece, Gemstone.OPAL)));
        });
    }

    private static void giveBack(SkyBlockPlayer player, SkyBlockItem... items) {
        for (SkyBlockItem item : items) if (WardrobeService.present(item)) player.addAndUpdateItem(item);
    }

    private static SkyBlockItem maximized(SkyBlockPlayer player, ItemType type, Gemstone gemstone, EnchantmentType ultimate) {
        SkyBlockItem item = new SkyBlockItem(type);
        int level = ultimate.getEnch().getLevelsToApply(player).maximumLevel();
        item.getAttributeHandler().applyEnchantment(new SkyBlockEnchantment(ultimate, level));
        return maximized(player, item, gemstone);
    }

    private static SkyBlockItem maximized(SkyBlockPlayer player, SkyBlockItem item, Gemstone gemstone) {
        CentauriItemMaximizer.maximize(player, item, gemstone);
        return item;
    }

    private static void summonPet(SkyBlockPlayer player) {
        DatapointPetData.UserPetData pets = player.getPetData();
        SkyBlockItem pet = pets.getPet(PET);
        if (pet == null) {
            pet = new SkyBlockItem(PET);
            pet.getAttributeHandler().setRarity(Rarity.LEGENDARY);
            pets.addPet(pet);
        }
        CentauriItemMaximizer.maximize(player, pet);
        pet.getAttributeHandler().getPetData().setHeldItem(ItemType.HEPHAESTUS_REMEDIES);
        pets.setEnabled(PET, true);
        pets.updatePetEntityImpl(player);
    }

    private static void drinkEffects(SkyBlockPlayer player) {
        ActiveEffects effects = ActiveEffectService.stored(player);
        effects.addGodPotion(Math.min(EFFECT_DURATION_MS, GodPotion.MAX_DURATION_MS - effects.getGodPotionMs()));
        for (Mixin mixin : Mixin.values()) effects.addMixin(mixin, EFFECT_DURATION_MS);
        long now = System.currentTimeMillis();
        for (CenturyCake cake : CenturyCake.values()) effects.eat(cake, now);
        effects.extend(new ActiveEffect(PotionEffectType.SMOLDERING_POLARIZATION, 1).withRemaining(EFFECT_DURATION_MS));
        ActiveEffectService.refresh(player);
    }

    private static void fillAccessoryBag(SkyBlockPlayer player) {
        CentauriAccessoryMaximizer.maximize(player);
        player.getAccessoryPowers().setTuning(Map.of(TuningStat.CRIT_DAMAGE, player.getTuningPoints()));
        AccessoryBagService.learn(player, BagPower.STRONG);
    }
}
