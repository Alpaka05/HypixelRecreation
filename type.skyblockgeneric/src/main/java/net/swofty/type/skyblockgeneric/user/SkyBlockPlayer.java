package net.swofty.type.skyblockgeneric.user;

import net.swofty.type.skyblockgeneric.autopet.Autopet;
import net.swofty.type.skyblockgeneric.autopet.AutopetTrigger;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryEffects;
import net.swofty.type.skyblockgeneric.item.components.ItemRequirementsComponent;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentBank;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentLastStand;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.swofty.type.skyblockgeneric.item.handlers.ability.abilities.CreeperVeilAbility;
import net.swofty.type.skyblockgeneric.enchantment.ArmorEnchantments;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.PersonalAutomation;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.PiggyBank;
import net.swofty.type.skyblockgeneric.accessory.AccessoryPower;
import net.swofty.type.skyblockgeneric.item.handlers.equipment.CrimsonEquipment;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointMinionData;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrades;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrade;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.phoenix.EternalCoinsAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.PlayerHand;
import net.minestom.server.entity.RelativeFlags;
import net.minestom.server.event.inventory.InventoryCloseEvent;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.inventory.Inventory;
import net.minestom.server.inventory.PlayerInventory;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.play.UpdateHealthPacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.ServerType;
import net.minestom.server.tag.Tag;
import net.swofty.commons.skyblock.PlayerShopData;
import net.swofty.commons.skyblock.SkyBlockPlayerProfiles;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.UnderstandableSkyBlockItem;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.commons.text.TextBody;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.data.HypixelDataHandler;
import net.swofty.type.generic.data.datapoints.*;
import net.swofty.type.generic.gui.inventory.HypixelInventoryGUI;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.bazaar.BazaarConnector;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.*;
import net.swofty.type.skyblockgeneric.data.monogdb.CoopDatabase;
import net.swofty.type.generic.entity.drop.ItemDrops;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.type.skyblockgeneric.dungeon.DungeonRun;
import net.swofty.type.skyblockgeneric.entity.DroppedItemEntityImpl;
import net.swofty.type.skyblockgeneric.event.actions.player.ActionPlayerChangeHypixelMenuDisplay;
import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.ValueUpdateEvent;
import net.swofty.type.skyblockgeneric.event.value.events.MaxHealthValueUpdateEvent;
import net.swofty.type.skyblockgeneric.event.value.events.MiningValueUpdateEvent;
import net.swofty.type.skyblockgeneric.garden.SkyBlockEditableWorldHandle;
import net.swofty.type.skyblockgeneric.garden.SkyBlockGardenHandle;
import net.swofty.type.skyblockgeneric.hunting.AttributeEffectService;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;
import net.swofty.type.skyblockgeneric.item.components.AccessoryComponent;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryPassives;
import net.swofty.type.skyblockgeneric.item.components.AbiphoneComponent;
import net.swofty.type.skyblockgeneric.item.components.ArrowComponent;
import net.swofty.type.skyblockgeneric.item.components.RuneComponent;
import net.swofty.type.skyblockgeneric.item.components.SackComponent;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetEffectDispatcher;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.item.upgrade.Essence;
import net.swofty.type.skyblockgeneric.levels.CustomLevelAward;
import net.swofty.type.skyblockgeneric.levels.SkyBlockEmblems;
import net.swofty.type.skyblockgeneric.levels.abstr.SkyBlockLevelCauseAbstr;
import net.swofty.type.skyblockgeneric.mission.MissionData;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import net.swofty.type.skyblockgeneric.noteblock.SkyBlockSongsHandler;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import net.swofty.type.skyblockgeneric.region.mining.MiningFormulas;
import net.swofty.type.skyblockgeneric.region.mining.handler.SkyBlockMiningHandler;
import net.swofty.type.skyblockgeneric.skilltree.HotmAbilityService;
import net.swofty.type.skyblockgeneric.skilltree.HotmPerks;
import net.swofty.type.skyblockgeneric.skilltree.HotmService;
import net.swofty.type.skyblockgeneric.skill.skills.RunecraftingSkill;
import net.swofty.type.skyblockgeneric.user.island.IslandVisits;
import net.swofty.type.skyblockgeneric.user.island.SkyBlockIsland;
import net.swofty.type.skyblockgeneric.user.statistics.PlayerStatistics;
import net.swofty.type.skyblockgeneric.utility.DeathMessageCreator;
import net.swofty.type.skyblockgeneric.utility.PlayerInventoryCrafting;
import org.intellij.lang.annotations.MagicConstant;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@Getter
public class SkyBlockPlayer extends HypixelPlayer {
    private final PlayerAbilityHandler abilityHandler = new PlayerAbilityHandler(this);
    @Getter
    private final PlayerStatistics statistics = new PlayerStatistics(this);
    public float health = 100;
    private float absorption;
    @Setter
    public boolean isBankDelayed = false;
    @Setter
    private float mana = 100;
    private float overflowMana;
    private float vitality = 100;
    private boolean vitalityDiscovered = false;
    /** Until when nothing can hurt this player, after an item saved their life. */
    @Setter
    private volatile long immuneUntil;
    @Setter
    private boolean inLaunchpad = false;
    @Setter
    public boolean bypassBuild = false;
    @Setter
    public boolean speedManaged = false;
    @Setter
    private SkyBlockIsland skyBlockIsland;
    /** The island this player is a guest on, null while they are at home or on another server type. */
    @Setter
    private volatile @Nullable SkyBlockIsland visitedIsland;
    @Setter
    private SkyBlockGardenHandle skyBlockGarden;
    private static final float VITALITY_REGENERATION_PER_SECOND = 0.05F;
    private static final long VITALITY_CONVERSION_MS = 10_000;
    private static final long COMBAT_DURATION_MS = 10_000;
    private final Queue<VitalityUse> vitalityUses = new ConcurrentLinkedQueue<>();
    private volatile long lastCombat;

    private record VitalityUse(float amount, long expiresAt) {
    }

    /**
     * Set while the player is inside a challenge arena outside the island's regions, where the
     * SkyBlock Menu is replaced and straying is allowed.
     */
    @Getter
    @Setter
    private boolean inChallenge = false;

    /** Gear, skills and effects do nothing, as inside the Matriarch's stomach. */
    @Getter
    @Setter
    private boolean reducedToBaseStatistics = false;
    private static final Tag<Integer> fallHeight = Tag.Integer("fallHeight");

    private static final Pattern SACK_PATTERN = Pattern.compile("^(?:(SMALL|MEDIUM|LARGE|ENCHANTED)_)?(.+?)_SACK$");


    public SkyBlockPlayer(@NotNull GameProfile gameProfile, @NotNull PlayerConnection playerConnection) {
        super(playerConnection, gameProfile);
    }

	public SkyBlockDataHandler getSkyblockDataHandler() {
        return SkyBlockDataHandler.getUser(this.getUuid());
    }

    public DatapointMuseum.MuseumData getMuseumData() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.MUSEUM_DATA, DatapointMuseum.class).getValue();
    }

    public SkyBlockSongsHandler getSongHandler() {
        return new SkyBlockSongsHandler(this);
    }

    public FairySoulHandler getFairySoulHandler() {
        return new FairySoulHandler(this);
    }

    public @Nullable SkyBlockPlayerProfiles getProfiles() {
        return SkyBlockPlayerProfiles.get(this.getUuid());
    }

    public DatapointPetData.UserPetData getPetData() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.PET_DATA, DatapointPetData.class).getValue();
    }

    public MissionData getMissionData() {
        MissionData data = getSkyblockDataHandler().get(SkyBlockDataHandler.Data.MISSION_DATA, DatapointMissionData.class).getValue();
        data.setSkyBlockPlayer(this);
        return data;
    }

    @Override
    public @NotNull CompletableFuture<Void> teleport(@NotNull Pos position, @NotNull Vec velocity, long @Nullable [] chunks,
                                                                              @MagicConstant(flagsFromClass = RelativeFlags.class) int flags,
                                                                              boolean shouldConfirm) {
        setFallHeight(position.blockY());
        return super.teleport(position, velocity, chunks, flags, shouldConfirm);
    }

    public void setFallHeight(int fallHeight) {
        setTag(SkyBlockPlayer.fallHeight, fallHeight);
    }

    public Integer getFallHeight() {
        return getTag(SkyBlockPlayer.fallHeight);
    }

    @Override
    public Text getFullDisplayName() {
        DatapointSkyBlockExperience.PlayerSkyBlockExperience experience = getSkyBlockExperience();
        SkyBlockEmblems.SkyBlockEmblem emblem = experience.getEmblem();
        return getFullDisplayName(emblem, experience.getLevel().getColor());
    }

    public Text getFullDisplayName(String levelColor) {
        DatapointSkyBlockExperience.PlayerSkyBlockExperience experience = getSkyBlockExperience();
        return getFullDisplayName(experience.getEmblem(), levelColor);
    }

    public Text getFullDisplayName(SkyBlockEmblems.SkyBlockEmblem displayEmblem) {
        DatapointSkyBlockExperience.PlayerSkyBlockExperience experience = getSkyBlockExperience();
        return getFullDisplayName(displayEmblem, experience.getLevel().getColor());
    }

    public DatapointArcheryPractice.ArcheryPracticeData getArcheryPracticeData() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.ARCHERY_PRACTICE, DatapointArcheryPractice.class).getValue();
    }

    public Text getFullDisplayName(SkyBlockEmblems.SkyBlockEmblem displayEmblem, String levelColor) {
        DatapointSkyBlockExperience.PlayerSkyBlockExperience experience = getSkyBlockExperience();

        Text prefix = Text.of("<8>[" + levelColor + "{}<8>] ", experience.getLevel());
        if (displayEmblem != null) {
            prefix = prefix.append("{} ", displayEmblem.emblem());
        }
        return prefix.append("{}", getRank().displayName(getUsername()));
    }

    public PlayerShopData getShoppingData() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SHOPPING_DATA, DatapointShopData.class).getValue();
    }

    public DatapointCollection.PlayerCollection getCollection() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.COLLECTION, DatapointCollection.class).getValue();
    }

    public DatapointHunting.HuntingData getHuntingData() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.HUNTING, DatapointHunting.class).getValue();
    }

    public DatapointSkills.PlayerSkills getSkills() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SKILLS, DatapointSkills.class).getValue().attach(this);
    }

    public boolean isOnIsland() {
        return getInstance() != null
                && getInstance() != HypixelConst.getInstanceContainer()
                && getInstance() != HypixelConst.getEmptyInstance();
    }

    public boolean isOnGarden() {
        return skyBlockGarden != null
                && HypixelConst.getTypeLoader().getType() == ServerType.SKYBLOCK_GARDEN
                && isOnIsland();
    }

    public @Nullable SkyBlockEditableWorldHandle getEditableWorldHandle() {
        if (HypixelConst.getTypeLoader().getType() == ServerType.SKYBLOCK_GARDEN && skyBlockGarden != null) {
            return skyBlockGarden;
        }
        if (HypixelConst.getTypeLoader().getType() == ServerType.SKYBLOCK_ISLAND) {
            SkyBlockIsland visited = visitedIsland;
            return visited != null ? visited.getGuestHandle() : skyBlockIsland;
        }
        return null;
    }

    public boolean isGuest() {
        return visitedIsland != null;
    }

    /** The island the player stands on: their own, or the one they are visiting. */
    public SkyBlockIsland getCurrentIsland() {
        SkyBlockIsland visited = visitedIsland;
        return visited != null ? visited : skyBlockIsland;
    }

    @Override
    public void sendTo(ServerType type, boolean force) {
        if (isGuest() && type == ServerType.SKYBLOCK_ISLAND && !force) {
            IslandVisits.returnHome(this);
            return;
        }
        super.sendTo(type, force);
    }

    public @Nullable SkyBlockItem getArrow() {
        for (int i = 0; i < 36; i++) {
            ItemStack stack = getInventory().getItemStack(i);
            SkyBlockItem item = new SkyBlockItem(stack);
            if (item.hasComponent(ArrowComponent.class)) {
                return item;
            }
        }

        if (!hasCustomCollectionAward(CustomCollectionAward.QUIVER)) return null;

        DatapointQuiver.PlayerQuiver quiver = getQuiver();
        return quiver.getFirstItemInQuiver();
    }

    public int getAmountOfEmptySlots() {
        int amountOfEmptySlots = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = getInventory().getItemStack(i);
            if (stack.material() == Material.AIR) amountOfEmptySlots++;
        }
        return amountOfEmptySlots;
    }

    public boolean hasEmptySlots(int amount) {
        return getAmountOfEmptySlots() >= amount;
    }

    public @Nullable SkyBlockItem getAndConsumeArrow() {
        boolean consume = !ArmorSetContext.getWornItems(this).contains(ItemType.SKELETON_MASTER_CHESTPLATE);
        // Check Inventory first
        for (int i = 0; i < 36; i++) {
            ItemStack stack = getInventory().getItemStack(i);
            SkyBlockItem item = new SkyBlockItem(stack);
            if (item.hasComponent(ArrowComponent.class)) {
                if (!consume) return item;
                if (item.getAmount() > 1) {
                    item.setAmount(item.getAmount() - 1);
                    getInventory().setItemStack(i, PlayerItemUpdater.playerUpdate(this, item.getItemStack()).build());
                    ActionPlayerChangeHypixelMenuDisplay.runCheck(this);
                } else {
                    getInventory().setItemStack(i, ItemStack.of(Material.AIR));
                }
                return item;
            }
        }

        if (!hasCustomCollectionAward(CustomCollectionAward.QUIVER)) return null;

        DatapointQuiver.PlayerQuiver quiver = getQuiver();
        SkyBlockItem item = quiver.getFirstItemInQuiver();
        if (item == null) return null;
        if (!consume) return item;

        if (item.getAmount() > 1) {
            item.setAmount(item.getAmount() - 1);
            quiver.setFirstItemInQuiver(item);
        } else {
            quiver.setFirstItemInQuiver(null);
        }
        getSkyblockDataHandler().get(SkyBlockDataHandler.Data.QUIVER, DatapointQuiver.class).setValue(quiver);
        ActionPlayerChangeHypixelMenuDisplay.runCheck(this);
        return item;
    }

    public boolean hasTalisman(ItemType talisman) {
        return getTalismans().stream().anyMatch(talisman1 -> talisman1 == talisman);
    }

    /** The accessories that have an effect, of those in the inventory and in the Accessory Bag. */
    public List<SkyBlockItem> getEffectiveAccessories() {
        return AccessoryPower.effective(Stream.concat(getAccessoryBag().getAllAccessories().stream(),
                Stream.of(getAllInventoryItems()))
                .filter(item -> AccessoryPower.isAccessory(item) && ItemRequirementsComponent.canUse(item, this)).toList());
    }

    public List<ItemType> getTalismans() {
        return getEffectiveAccessories().stream()
                .map(item -> item.getAttributeHandler().getPotentialType()).toList();
    }

    public Integer getMagicalPower() {
        return AccessoryPower.total(getAccessoryBag().getAllAccessories(), getAbiphoneContacts(), isInsideDungeon());
    }

    public DatapointInteger getAbiphoneContactTrios() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.ABIPHONE_CONTACT_TRIOS, DatapointInteger.class);
    }

    public int getTuningPoints() {
        return AccessoryPower.tuningPoints(getAccessoryBag().getAllAccessories(), getMagicalPower())
                + (int) AttributeEffectService.value(this, "L25");
    }

    public int getAbiphoneContacts() {
        return Stream.of(getAllInventoryItems())
                .filter(item -> item.hasComponent(AbiphoneComponent.class))
                .mapToInt(item -> item.getAttributeHandler().getAbiphoneNPCs().size()).max().orElse(0);
    }

    public boolean isInsideDungeon() {
        return HypixelConst.getTypeLoader() != null
                && HypixelConst.getTypeLoader().getType() == ServerType.SKYBLOCK_DUNGEON;
    }

    public void setMuseumData(DatapointMuseum.MuseumData data) {
        getSkyblockDataHandler().get(SkyBlockDataHandler.Data.MUSEUM_DATA, DatapointMuseum.class).setValue(data);
    }

    public SkyBlockItem[] getAllInventoryItems() {
        return Stream.of(getInventory().getItemStacks())
                .map(SkyBlockItem::new)
                .toArray(SkyBlockItem[]::new);
    }

    public Map<Integer, SkyBlockItem> getAllOfComponentInInventory(Class<? extends SkyBlockItemComponent> component) {
        Map<Integer, SkyBlockItem> map = new HashMap<>();

        for (int i = 0; i < 36; i++) {
            ItemStack stack = getInventory().getItemStack(i);
            SkyBlockItem item = new SkyBlockItem(stack);
            if (item.getAttributeHandler().getPotentialType() == null) continue;

            if (item.hasComponent(component)) {
                map.put(i, item);
            }
        }

        return map;
    }

    public Map<Integer, Integer> getAllOfTypeInInventory(ItemType type) {
        Map<Integer, Integer> map = new HashMap<>();

        for (int i = 0; i < 36; i++) {
            ItemStack stack = getInventory().getItemStack(i);
            SkyBlockItem item = new SkyBlockItem(stack);
            if (item.getAttributeHandler().getPotentialType() == null) continue;

            if (item.getAttributeHandler().getPotentialType() == type) {
                map.put(i, stack.amount());
            }
        }

        return map;
    }

    public void setItemInHand(@Nullable SkyBlockItem item) {
        if (item == null) {
            setItemInHand(PlayerHand.MAIN, ItemStack.of(Material.AIR));
            return;
        }

        setItemInHand(PlayerHand.MAIN, PlayerItemUpdater.playerUpdate(this, item.getItemStack()).build());
    }

    public int getAmountInInventory(ItemType type) {
        return getAllOfTypeInInventory(type).values().stream().mapToInt(Integer::intValue).sum();
    }

    public boolean removeItemFromPlayer(ItemType type, int amount) {
        int inventoryAmount = getAmountInInventory(type);
        int sacksAmount = getSackItems().getAmount(type);
        int leftToTakeFromSacks = amount - inventoryAmount;

        if ((inventoryAmount + sacksAmount) < amount) return false;

        if (inventoryAmount >= amount) {
            takeItem(type, amount);
        } else if (inventoryAmount >= 1) {
            takeItem(type, inventoryAmount);
            getSackItems().decrease(type, leftToTakeFromSacks);
        } else {
            getSackItems().decrease(type, amount);
        }

        return true;
    }

    public boolean removeItemsFromPlayer(Map<ItemType, Integer> items) {
        for (Map.Entry<ItemType, Integer> item : items.entrySet()) {
            int amount = item.getValue();
            ItemType type = item.getKey();

            int inventoryAmount = getAmountInInventory(type);
            int sacksAmount = getSackItems().getAmount(type);

            if ((inventoryAmount + sacksAmount) < amount) return false;
        }
        for (Map.Entry<ItemType, Integer> item : items.entrySet()) {
            removeItemFromPlayer(item.getKey(), item.getValue());
        }
        return true;
    }

    public boolean isCoop() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.IS_COOP, DatapointBoolean.class).getValue();
    }

    public ProfileMode getProfileMode() {
        return ProfileMode.fromStored(getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.PROFILE_MODE, net.swofty.type.generic.data.datapoints.DatapointString.class)
                .getValue());
    }

    public boolean isIronman() {
        return getProfileMode() == ProfileMode.IRONMAN;
    }

    public CoopDatabase.Coop getCoop() {
        return CoopDatabase.getFromMember(getUuid());
    }

    public @Nullable ArmorSetRegistry getArmorSet() {
        return ArmorSetRegistry.getArmorSet(usableType(getBoots()), usableType(getLeggings()),
                usableType(getChestplate()), usableType(getHelmet()));
    }

    private @Nullable ItemType usableType(ItemStack piece) {
        SkyBlockItem item = new SkyBlockItem(piece);
        return ItemRequirementsComponent.canUse(item, this) ? item.getAttributeHandler().getPotentialType() : null;
    }

    /** Whether this player is dead inside a dungeon run and only watches it. */
    public boolean isGhost() {
        return false;
    }

    /** The dungeon run this player is in, null outside of the Catacombs. */
    public @Nullable DungeonRun getDungeonRun() {
        return null;
    }

    /** Right-clicking a Revive Stone, which only works in the Catacombs. */
    public void useReviveStone() {
    }

    public boolean isInMasterMode() {
        DungeonRun run = getDungeonRun();
        return run != null && run.mode() == CatacombsMode.MASTER;
    }

    @Override
    public void takeKnockback(float strength, double x, double z) {
        if (ThreadLocalRandom.current().nextDouble(100) < AttributeEffectService.value(this, "E26")) return;
        double multiplier = ArmorSetEffectDispatcher.getKnockbackMultiplier(this);
        if (multiplier > 0) super.takeKnockback((float) (strength * multiplier), x, z);
    }

    public int getRuneLevel() {
        return RunecraftingSkill.getUnlockedRune(this);
    }

    public boolean isWearingItem(SkyBlockItem item) {
        SkyBlockItem[] armor = getArmor();

        for (SkyBlockItem armorItem : armor) {
            if (armorItem == null) continue;
            if (armorItem.getAttributeHandler().getPotentialType() == item.getAttributeHandler().getPotentialType()) {
                return true;
            }
        }

        return CrimsonEquipment.getWorn(this).contains(item.getAttributeHandler().getPotentialType());
    }

    public SkyBlockItem[] getArmor() {
        return new SkyBlockItem[] {
                new SkyBlockItem(getHelmet()),
                new SkyBlockItem(getChestplate()),
                new SkyBlockItem(getLeggings()),
                new SkyBlockItem(getBoots())
        };
    }

    public SkyBlockItem updateItem(PlayerItemOrigin origin, Consumer<SkyBlockItem> update) {
        ItemStack toUpdate = origin.getStack(this);
        if (toUpdate == null) return null;

        SkyBlockItem item = new SkyBlockItem(toUpdate);
        update.accept(item);

        origin.setStack(this, PlayerItemUpdater.playerUpdate(this, item.getItemStack()).build());
        return item;
    }

    public SkyBlockItem updateItemInSlot(int slot, Consumer<SkyBlockItem> update) {
        ItemStack toUpdate = getInventory().getItemStack(slot);
        if (toUpdate == null) return null;

        SkyBlockItem item = new SkyBlockItem(toUpdate);
        update.accept(item);

        getInventory().setItemStack(slot, PlayerItemUpdater.playerUpdate(this, item.getItemStack()).build());
        return item;
    }

    public @Nullable SkyBlockRegion getRegion() {
        if (HypixelConst.getTypeLoader().getType() == ServerType.SKYBLOCK_GARDEN) {
            return SkyBlockRegion.getGardenRegion();
        }
        if (getEditableWorldHandle() != null) return SkyBlockRegion.getIslandRegion();
        return SkyBlockRegion.getRegionOfPosition(this.getPosition());
    }

    /** Shown behind the region on the scoreboard, such as the tier of an instance. */
    public Text getRegionSuffix() {
        return Text.empty();
    }

    /** Called when the player reels in a rod. True if the hook pulled something else than a catch. */
    public boolean onReelIn(Pos hook) {
        return false;
    }

    public void addAndUpdateItem(@Nullable List<SkyBlockItem> items) {
        if (items == null) return;
        for (SkyBlockItem item : items) {
            addAndUpdateItem(item);
        }
    }

    public void addAndUpdateItem(@Nullable SkyBlockItem item) {
        if (item == null) return;
        if (item.isNA()) return;
        Essence essence = Essence.byItem(item.getAttributeHandler().getPotentialType());
        if (essence != null) {
            essence.add(this, item.getAmount());
            return;
        }

        ItemStack toAdd = PlayerItemUpdater.playerUpdate(
                this,
                item.getItemStack(),
                true).build();

        // Check if inventory can fit the item
        if (canFitItem(toAdd)) {
            this.getInventory().addItemStack(toAdd);
        } else {
            // Add to stash since inventory is full
            addToStash(item);
        }
    }

    public void addAndUpdateItem(UnderstandableSkyBlockItem item) {
        addAndUpdateItem(new SkyBlockItem(item));
    }

    public void addAndUpdateItem(ItemType item) {
        addAndUpdateItem(new SkyBlockItem(item));
    }

    public void addAndUpdateItem(ItemType item, int amount) {
        for (int i = 0; i < amount; i++) {
            addAndUpdateItem(new SkyBlockItem(item));
        }
    }

    public void addAndUpdateItem(ItemStack item) {
        addAndUpdateItem(new SkyBlockItem(item));
    }

    public void giveLoot(SkyBlockItem item, int amount, @Nullable Pos source) {
        ItemType type = item.getAttributeHandler().getPotentialType();
        if (type != null && canInsertItemIntoSacks(type, amount)) {
            getSackItems().increase(type, amount);
            PersonalAutomation.compactSacks(this, type);
            return;
        }
        if (amount == item.getAmount() && putRuneIntoSack(item)) return;
        if (getSkyBlockExperience().getLevel().asInt() >= 6) {
            PersonalAutomation.receive(this, item);
            return;
        }

        Instance instance = getInstance();
        if (instance == null) {
            addAndUpdateItem(item);
            return;
        }

        Pos origin = source == null ? getPosition() : source;
        Pos[] offsets = {
                new Pos(1, 0, 0), new Pos(-1, 0, 0),
                new Pos(0, 1, 0), new Pos(0, -1, 0),
                new Pos(0, 0, 1), new Pos(0, 0, -1)
        };
        Pos nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Pos offset : offsets) {
            Pos candidate = origin.add(offset);
            if (!instance.getBlock(candidate).air()) continue;
            double distance = candidate.distanceSquared(getPosition());
            if (distance < nearestDistance) {
                nearest = candidate;
                nearestDistance = distance;
            }
        }

        Pos dropPosition = nearest == null ? origin.add(0.5, 1.5, 0.5) : nearest.add(0.5, 0.5, 0.5);
        ItemDrops.dropAt(new DroppedItemEntityImpl(item, this), instance, dropPosition);
    }

    public int countItem(ItemType item) {
        AtomicInteger count = new AtomicInteger();
        getAllOfTypeInInventory(item).forEach((stack, meow) -> count.addAndGet(meow));
        return count.get();
    }

    public boolean takeItem(SkyBlockItem itemToTake) {
        for (int i = 0; i < 36; i++) {
            ItemStack stack = getInventory().getItemStack(i);
            SkyBlockItem item = new SkyBlockItem(stack);
            if (item.isSimilar(itemToTake)) {
                getInventory().setItemStack(i, ItemStack.of(Material.AIR));
                return true;
            }
        }

        return false;
    }

    public @Nullable List<SkyBlockItem> takeItem(ItemType type, int amount) {
        List<SkyBlockItem> consumedItems = new ArrayList<>();
        Map<Integer, Integer> map = getAllOfTypeInInventory(type);
        int total = map.values().stream().mapToInt(Integer::intValue).sum();
        if (total < amount) return null;

        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            if (amount <= 0) break;

            int slot = entry.getKey();
            int currentAmount = entry.getValue();

            SkyBlockItem skyBlockItem = new SkyBlockItem(getInventory().getItemStack(slot));
            skyBlockItem.setAmount(Math.min(skyBlockItem.getAmount(), amount));

            consumedItems.add(skyBlockItem);
            ItemStack item = getInventory().getItemStack(slot).consume(amount);

            getInventory().setItemStack(slot, item);
            amount -= Math.min(amount, currentAmount);
        }
        return consumedItems;
    }

    public DatapointQuiver.PlayerQuiver getQuiver() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.QUIVER, DatapointQuiver.class).getValue();
    }

    public DatapointShipState.ShipState getShipState() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SHIP_STATE, DatapointShipState.class).getValue();
    }

    public DatapointTrophyFish.TrophyFishData getTrophyFishData() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.TROPHY_FISH, DatapointTrophyFish.class).getValue();
    }

    public DatapointSlayer.SlayerData getSlayerData() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SLAYER, DatapointSlayer.class).getValue();
    }

    public DatapointDungeons.DungeonData getDungeonData() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.DUNGEONS, DatapointDungeons.class).getValue();
    }

    public void setDungeonData(DatapointDungeons.DungeonData data) {
        getSkyblockDataHandler().get(SkyBlockDataHandler.Data.DUNGEONS, DatapointDungeons.class).setValue(data);
    }

    /** Adds server-specific sidebar lines, e.g. the state of a dungeon run. */
    public void appendSidebar(TextBody.Section section) {
    }

    public DatapointAccessoryPowers.AccessoryPowers getAccessoryPowers() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.ACCESSORY_POWERS, DatapointAccessoryPowers.class).getValue();
    }

    public DatapointAccessoryBag.PlayerAccessoryBag getAccessoryBag() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.ACCESSORY_BAG, DatapointAccessoryBag.class).getValue();
    }

    public DatapointSackOfSacks.PlayerSackOfSacks getSackOfSacks() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SACK_OF_SACKS, DatapointSackOfSacks.class).getValue();
    }

    public DatapointItemsInSacks.PlayerItemsInSacks getSackItems() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.ITEMS_IN_SACKS, DatapointItemsInSacks.class).getValue();
    }

    public DatapointStash.PlayerStash getStash() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.STASH, DatapointStash.class).getValue();
    }

    /**
     * Check if the inventory can fit the given item.
     * Takes into account both empty slots and existing stackable stacks.
     */
    public boolean canFitItem(ItemStack item) {
        if (item == null || item.isAir()) return true;

        int amount = item.amount();
        int maxStackSize = item.material().maxStackSize();

        // For non-stackable items, just check for empty slots
        if (maxStackSize == 1) {
            return hasEmptySlots(1);
        }

        // For stackable items, check existing stacks first
        for (int i = 0; i < 36; i++) {
            ItemStack stack = getInventory().getItemStack(i);
            if (stack.isAir()) {
                // Empty slot can hold up to maxStackSize
                amount -= maxStackSize;
            } else if (stack.isSimilar(item) && stack.amount() < maxStackSize) {
                // Existing stack can hold more
                amount -= (maxStackSize - stack.amount());
            }
            if (amount <= 0) return true;
        }
        return false;
    }

    /**
     * Add an item to the player's stash when inventory is full.
     * Routes to item stash (non-stackable) or material stash (stackable).
     */
    public void addToStash(SkyBlockItem item) {
        DatapointStash.PlayerStash stash = getStash();
        ItemType type = item.getAttributeHandler().getPotentialType();
        int maxStackSize = item.getMaterial().maxStackSize();

        // The material stash only stores amounts, so an item that was modified has to go to the item stash.
        boolean isStackable = maxStackSize > 1
                && (type == null || item.isSimilar(new SkyBlockItem(type, item.getAmount())));
        String stashType;

        if (isStackable) {
            // Add to material stash (unlimited)
            stash.addToMaterialStash(type, item.getAmount());
            stashType = "material";
        } else {
            // Add to item stash (720 limit)
            boolean added = stash.addToItemStash(item);
            stashType = "item";

            if (!added) {
                // Stash is full - item is lost
                int overflowCount = 1;
                sendMessage("<c>Uh oh! <e>{} <c>item{} couldn't be stashed because you hit the item stash limit!",
                        overflowCount, overflowCount > 1 ? "s" : "");
                return;
            }

            // Check for near-full warning
            if (stash.isItemStashNearFull()) {
                sendMessage("<c>YOUR STASH IS ALMOST AT MAX CAPACITY!");
            }
        }

        // Send stash notification with clickable message
        sendStashNotification(stashType);
    }

    /**
     * Send a clickable notification that an item was added to the stash.
     */
    public void sendStashNotification(String stashType) {
        sendMessage("<e>One or more items didn't fit in your inventory and were added to your {0} stash! "
                + "<click:run:'/pickupstash {0}'><6>Click here <e>to pick them up!</click>", stashType);
    }

    public BazaarConnector getBazaarConnector() {
        return new BazaarConnector(this);
    }

    public List<SkyBlockItem> getAllSacks() {
        List<SkyBlockItem> sacks = new ArrayList<>(getSackOfSacks().getAllSacks());
        for (SkyBlockItem item : getAllInventoryItems()) {
            if (item.hasComponent(SackComponent.class)) {
                sacks.add(item);
            }
        }
        return sacks;
    }

    public int getMaxSackStorage(ItemType sack) {
        int maxStorage = 0;
        String sackCategory = "";

        Matcher matcher = SACK_PATTERN.matcher(sack.name());
        if (matcher.find()) {
            sackCategory = matcher.group(2);
        } else {
            org.tinylog.Logger.warn("Invalid sack name: {}", sack.name());
            return 0;
        }

        for (SkyBlockItem skyBlockItem : getAllSacks()) {
            matcher = SACK_PATTERN.matcher(skyBlockItem.getAttributeHandler().getTypeAsString());
            if (matcher.find()) {
                String otherCategory = matcher.group(2);
                if (sackCategory.equals(otherCategory) && skyBlockItem.hasComponent(SackComponent.class)) {
                    maxStorage += skyBlockItem.getComponent(SackComponent.class).getCapacity(skyBlockItem);
                }
            }
        }
        return maxStorage;
    }

    /** How many of an item the player's sacks can hold. */
    public int getSackCapacity(ItemType item) {
        return getAllSacks().stream()
                .filter(sack -> sack.hasComponent(SackComponent.class)
                        && sack.getComponent(SackComponent.class).getValidItems().contains(item))
                .mapToInt(sack -> getMaxSackStorage(sack.getAttributeHandler().getPotentialType())).max().orElse(0);
    }

    /** How many more of an item the player's sacks can take. */
    public int getSackSpace(SkyBlockItem item) {
        return Math.max(0, getSackCapacity(item.getAttributeHandler().getPotentialType()) - getSackItems().getAmount(item));
    }

    /** Runes are stored per level, which only the item itself knows. */
    public boolean putRuneIntoSack(SkyBlockItem rune) {
        if (!rune.hasComponent(RuneComponent.class) || getSackSpace(rune) < rune.getAmount()) return false;
        getSackItems().increase(rune, rune.getAmount());
        return true;
    }

    public boolean canInsertItemIntoSacks(ItemType item) {
        if (item == null || new SkyBlockItem(item).hasComponent(RuneComponent.class)) return false;
        for (SkyBlockItem sack : getAllSacks()) {
            if (sack.hasComponent(SackComponent.class)) {
                SackComponent sackInstance = sack.getComponent(SackComponent.class);
                for (ItemType linker : sackInstance.getValidItems()) {
                    if (linker == item) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    public boolean canInsertItemIntoSacks(ItemType item, Integer amount) {
        if (!canInsertItemIntoSacks(item)) return false;

        List<Map<SkyBlockItem, Integer>> maxStorages = new ArrayList<>();
        for (SkyBlockItem sack : getAllSacks()) {
            if (sack.hasComponent(SackComponent.class)) {
                SackComponent sackInstance = sack.getComponent(SackComponent.class);
                for (ItemType linker : sackInstance.getValidItems()) {
                    if (linker == item) {
                        if (!maxStorages.contains(sack)) {
                            maxStorages.add(Map.of(sack, getMaxSackStorage(sack.getAttributeHandler().getPotentialType())));
                        }
                    }
                }
            }
        }

        maxStorages.sort((map1, map2) -> {
            Integer value1 = map1.values().iterator().next();
            Integer value2 = map2.values().iterator().next();
            return value2.compareTo(value1);
        });

        return maxStorages.getFirst().values().iterator().next() >= getSackItems().getAmount(item) + amount;
    }

    public String getShortenedDisplayName() {
        return getUsername();
    }

    public float getMaxVitality(ItemStatistics statistics) {
        return statistics.getOverall(ItemStatistic.VITALITY).floatValue();
    }

    public void spendVitality(float amount) {
        float used = Math.min(vitality, amount);
        vitality -= used;
        vitalityDiscovered = true;
        vitalityUses.add(new VitalityUse(used, System.currentTimeMillis() + VITALITY_CONVERSION_MS));
        ArmorEnchantments.onVitalityUsed(this, used);
    }

    /** The Vitality spent within the last 10 seconds, which the Vitality enchantments convert. */
    public double getRecentlyUsedVitality() {
        long now = System.currentTimeMillis();
        vitalityUses.removeIf(use -> use.expiresAt() < now);
        return vitalityUses.stream().mapToDouble(VitalityUse::amount).sum();
    }

    public void enterCombat() {
        boolean wasInCombat = isInCombat();
        lastCombat = System.currentTimeMillis();
        if (!wasInCombat) Autopet.fire(this, AutopetTrigger.ENTER_COMBAT);
    }

    public boolean isInCombat() {
        return System.currentTimeMillis() - lastCombat < COMBAT_DURATION_MS;
    }

    @Override
    public boolean damage(@NotNull Damage damage) {
        if (System.currentTimeMillis() < immuneUntil) return false;
        if (damage.getType() != DamageType.OUT_OF_WORLD && CreeperVeilAbility.blocks(this, damage.getAmount())) return false;
        float reduced = AccessoryEffects.reduceEnvironmentalDamage(this, damage);
        if (reduced <= 0 && damage.getAmount() > 0) return false;
        damage.setAmount(reduced);
        damage.setAmount(ArmorEnchantments.reduceEnvironmentalDamage(this, damage));
        boolean damaged = super.damage(damage);
        if (damaged && damage.getAttacker() instanceof SkyBlockMob mob) {
            enterCombat();
            ArmorEnchantments.onDamagedByMob(this, mob, damage.getAmount());
        }
        return damaged;
    }

    public void refundVitality(float amount) {
        vitality += amount;
    }

    public void regenerateVitality(float maxVitality) {
        if (CreeperVeilAbility.isVeiled(this)) return;
        vitality = Math.min(maxVitality, vitality + maxVitality * VITALITY_REGENERATION_PER_SECOND);
    }

    public void heal(float amount) {
        setHealth(Math.min(getMaxHealth(), getHealth() + amount * (float) ActiveEffectService.healingMultiplier(this)));
    }

    public float getMaxMana() {
        return (float) (100 + getStatistics().allStatistics().getOverall(ItemStatistic.INTELLIGENCE));
    }

    /** Mana on top of the maximum, which does not regenerate. */
    public void addOverflowMana(float amount) {
        mana = Math.max(mana, getMaxMana()) + amount;
        overflowMana += amount;
    }

    public void trimMana() {
        float maxMana = getMaxMana();
        overflowMana = Math.clamp(mana - maxMana, 0, overflowMana);
        mana = Math.min(mana, maxMana + overflowMana);
    }

    public boolean hasCustomCollectionAward(CustomCollectionAward award) {
        Map.Entry<ItemType, Integer> entry = CustomCollectionAward.AWARD_CACHE.get(award);
        if (entry == null) return false;

        return getCollection().get(entry.getKey()) >= entry.getValue();
    }

    public boolean hasCustomLevelAward(CustomLevelAward award) {
        return getSkyBlockExperience().getLevel().asInt() >= CustomLevelAward.getLevel(award);
    }

    public DatapointFairySouls.PlayerFairySouls getFairySouls() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.FAIRY_SOULS, DatapointFairySouls.class).getValue();
    }

    public DatapointSkyBlockExperience.PlayerSkyBlockExperience getSkyBlockExperience() {
        DatapointSkyBlockExperience.PlayerSkyBlockExperience experience = getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SKYBLOCK_EXPERIENCE,
                DatapointSkyBlockExperience.class
        ).getValue();
        experience.setAttachedPlayer(this);
        return experience;
    }

    public boolean hasUnlockedXPCause(SkyBlockLevelCauseAbstr cause) {
        return getSkyBlockExperience().hasExperienceFor(cause);
    }

    public PlayerEnchantmentHandler getEnchantmentHandler() {
        return new PlayerEnchantmentHandler(this);
    }

    public Double getMiningSpeed() {
        return this.getStatistics().allStatistics().getOverall(ItemStatistic.MINING_SPEED);
    }

    public double getTimeToMine(SkyBlockItem item, Block b) {
        MineableBlock block = MineableBlock.get(b);
        if (block == null) return -1;
        if (getRegion() == null) return -1;

        SkyBlockMiningHandler handler = block.getMiningHandler();

        // Check if block breaks instantly
        if (handler.breaksInstantly()) {
            return 0;
        }

        // Check if tool can break this block
        if (!handler.canToolBreak(item)) {
            return -1;
        }

        // Check breaking power requirement
        if (handler.getMiningPowerRequirement() > HotmAbilityService.breakingPower(this, item)) {
            return -1;
        }

        // Handle vanilla-like fixed break times (e.g., logs with axes)
        if (handler.usesVanillaBreakTime()) {
            return handler.getBreakTimeForTool(item);
        }

        if (handler.getStrength() > 0) {
            // Use handler's speed statistic
            double speed = this.getStatistics().allStatistics().getOverall(handler.getSpeedStatistic());
            speed += HotmPerks.blockMiningSpeed(HotmService.activeTree(this), block);
            speed = getPetData().dispatch(new PetEvent.BlockMining(this, null, block, speed)).miningSpeed();
            double time = MiningFormulas.breakTicks(handler.getStrength(), speed, !block.isOre() && !block.isDwarvenMetal() && !block.isGemstone());
            ValueUpdateEvent event = new MiningValueUpdateEvent(this, time, item);
            SkyBlockValueEvent.callValueUpdateEvent(event);
            time = (double) event.getValue();

            return time;
        }

        return -1;
    }

    public @NonNull Double getDefense() {
        return this.getStatistics().allStatistics().getOverall(ItemStatistic.DEFENSE);
    }

    public void playSuccessSound() {
        playSound(Sound.sound(Key.key("block.note_block.pling"), Sound.Source.PLAYER, 1.0f, 2.0f));
    }

    public double getCoins() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.COINS, DatapointDouble.class).getValue();
    }

    public void setCoins(double amount) {
        getSkyblockDataHandler().get(SkyBlockDataHandler.Data.COINS, DatapointDouble.class).setValue(amount);
    }

    public void addCoins(double amount) {
        setCoins(getCoins() + amount);
    }

    public void removeCoins(double amount) {
        setCoins(getCoins() - amount);
    }

    public Integer getBits() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.BITS, DatapointInteger.class).getValue();
    }

    public void setBits(int amount) {
        getSkyblockDataHandler().get(SkyBlockDataHandler.Data.BITS, DatapointInteger.class).setValue(amount);
    }

    public void addBits(int amount) {
        boolean doubled = getStatistics().getActiveAccessories().contains(ItemType.BITS_TALISMAN) && Math.random() < 0.1;
        setBits(getBits() + (doubled ? amount * 2 : amount));
    }

    public void removeBits(int amount) {
        setBits(getBits() - amount);
    }

    public Integer getGems() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.GEMS, DatapointInteger.class).getValue();
    }

    public void setGems(int amount) {
        getSkyblockDataHandler().get(SkyBlockDataHandler.Data.GEMS, DatapointInteger.class).setValue(amount);
    }

    public void addGems(int amount) {
        setGems(getGems() + amount);
    }

    public void removeGems(int amount) {
        setGems(getGems() - amount);
    }

    public int maxItemFit(ItemType targetType) {
        int fit = 0;
        int maxStack = targetType.material.maxStackSize();

        PlayerInventory inv = getInventory();
        int size = inv.getSize();

        for (int slot = 0; slot < size; slot++) {
            ItemStack stack = inv.getItemStack(slot);
            // Interpret the stack via ItemType
            ItemType slotType = ItemType.fromMaterial(stack.material());

            if (slotType == ItemType.AIR || slotType == null) {
                fit += maxStack;
            } else if (slotType.equals(targetType)) {
                fit += (maxStack - stack.amount());
            }
        }
        return fit;
    }

    public Long getBoosterCookieExpirationDate() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.BOOSTER_COOKIE_EXPIRATION_DATE, DatapointLong.class).getValue();
    }

    public void setBoosterCookieExpirationDate(long timestamp) {
        getSkyblockDataHandler().get(SkyBlockDataHandler.Data.BOOSTER_COOKIE_EXPIRATION_DATE, DatapointLong.class).setValue(timestamp);
    }

    public int getMinionSlots() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.MINION_DATA, DatapointMinionData.class).getValue().getSlots()
                + CommunityUpgrades.getLevel(this, CommunityUpgrade.MINION_SLOTS);
    }

    public boolean isBoosterCookieActive() {
        return getBoosterCookieExpirationDate() >= System.currentTimeMillis();
    }

    public DatapointKat.PlayerKat getKatData() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.KAT, DatapointKat.class).getValue();
    }

    public DatapointBestiary.PlayerBestiary getBestiaryData() {
        DatapointBestiary.PlayerBestiary bestiary = getSkyblockDataHandler().get(SkyBlockDataHandler.Data.BESTIARY, DatapointBestiary.class).getValue();
        bestiary.setAttachedPlayer(this);
        return bestiary;
    }

    public Long getExperience() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.EXPERIENCE, DatapointLong.class).getValue();
    }

    public void setExperience(long value) {
        getSkyblockDataHandler().get(SkyBlockDataHandler.Data.EXPERIENCE, DatapointLong.class).setValue(value);

        int level;
        float progressToNext;

        // Determine the level from total experience
        if (value <= 352) {
            level = (int) (Math.sqrt(value + 9) - 3);
        } else if (value <= 1507) {
            level = (int) (8.1 + Math.sqrt((2.0 / 5.0) * (value - 195.975)));
        } else {
            level = (int) (18.0555 + Math.sqrt((2.0 / 9.0) * (value - 752.9861)));
        }

        int expToNextLevel = experienceToNextLevel(level);
        long expIntoLevel = value - experienceAtLevel(level);
        progressToNext = expToNextLevel > 0 ? (float) expIntoLevel / expToNextLevel : 0f;

        setLevel(level);
        setExp(progressToNext);
    }

    private static long experienceAtLevel(int level) {
        if (level <= 16) return (long) level * level + 6L * level;
        if (level <= 31) return (long) (2.5 * level * level - 40.5 * level + 360);
        return (long) (4.5 * level * level - 162.5 * level + 2220);
    }

    private static int experienceToNextLevel(int level) {
        if (level <= 15) return 2 * level + 7;
        if (level <= 30) return 5 * level - 38;
        return 9 * level - 158;
    }

    /** Spends whole levels and lowers the stored experience with them, so that they do not come back with the next orb. */
    public void removeLevels(int levels) {
        int level = Math.max(0, getLevel() - levels);
        long experience = experienceAtLevel(level) + (long) (getExp() * experienceToNextLevel(level));
        getSkyblockDataHandler().get(SkyBlockDataHandler.Data.EXPERIENCE, DatapointLong.class).setValue(experience);
        setLevel(level);
    }

    public void addExperience(long value) {
        setExperience(getExperience() + Math.round(value
                * AccessoryPassives.experienceMultiplier(getStatistics().getActiveAccessories())));
    }

    public void removeExperience(long value) {
        setExperience(getExperience() - value);
    }

    public DatapointDeaths.PlayerDeaths getDeathData() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.DEATHS, DatapointDeaths.class).getValue();
    }

    public DatapointCollectedMobTypeRewards.PlayerCollectedMobTypeRewards getCollectedMobTypesData() {
        return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.COLLECTED_MOB_TYPE_REWARDS, DatapointCollectedMobTypeRewards.class).getValue();
    }

    @Override
    public void kill() {
        if (ArmorSetEffectDispatcher.preventDeath(this)) return;
        setHealth(Math.max(1, getMaxHealth()));
        net.swofty.type.skyblockgeneric.slayer.SlayerService.handlePlayerDeath(this);
        teleport(HypixelConst.getTypeLoader().getLoaderValues().spawnPosition().apply(getOriginServer()));

        DeathMessageCreator creator = new DeathMessageCreator(this.lastDamage);
        sendMessage("<c>☠ <7>You {}", creator.createPersonal());

        getDeathData().increase(this.lastDamage, 1);

        playSound(Sound.sound(Key.key("block.anvil.fall"), Sound.Source.PLAYER, 1.0f, 2.0f));

        if (HypixelConst.isIslandServer()) return;

        if (!isBoosterCookieActive() && !getPetData().hasActiveAbility(EternalCoinsAbility.class)
                && getArmorSet() != ArmorSetRegistry.EMERALD) {
            double loss = getCoins() / 2 * EnchantmentBank.lostShare(this);
            double remainingLoss = PiggyBank.absorbDeath(this, loss);
            if (remainingLoss == loss) sendMessage("<c>You died and lost {:.1} coins!", loss);
            setCoins(getCoins() - remainingLoss);
        }

        if (!HypixelConst.getTypeLoader().getLoaderValues().announceDeathMessages()) return;

        SkyBlockGenericLoader.getLoadedPlayers().forEach(player -> {
            if (player.getUuid().equals(getUuid())) return;
            if (player.getInstance() != getInstance()) return;

            player.sendMessage("<c>☠ <7>{} <7>{}", getFullDisplayName(), creator.createOther());
        });
    }

    public float getMaxHealth() {
        return getMaxHealth(getStatistics().allStatistics());
    }

    public float getMaxHealth(ItemStatistics statistics) {
        float maxHealth = statistics.getOverall(ItemStatistic.HEALTH).floatValue();
        MaxHealthValueUpdateEvent event = new MaxHealthValueUpdateEvent(this, maxHealth);
        SkyBlockValueEvent.callValueUpdateEvent(event);
        return (float) event.getValue();
    }

    public double reduceTrueDamage(double damage) {
        return reduceTrueDamage(damage, 0);
    }

    public double reduceTrueDamage(double damage, double bonusTrueDefense) {
        double trueDefense = Math.max(0, getStatistics().allStatistics().getOverall(ItemStatistic.TRUE_DEFENSE) + bonusTrueDefense);
        return damage * 100 / (100 + trueDefense);
    }

    @Override
    public float getHealth() {
        return this.health;
    }

    @Override
    public void setHealth(float health) {
        if ((System.currentTimeMillis() - joined) < 3000) return;
        if (health <= 0) {
            kill();
            return;
        }
        float healthBefore = this.health;
        float maxHealth = getMaxHealth();
        this.health = health;
        EnchantmentLastStand.onHealthLost(this, healthBefore, health, maxHealth);
        this.sendPacket(new UpdateHealthPacket((health / maxHealth) * 20, 20, 20));
    }

    @Override
    public float getAdditionalHearts() {
        return this.absorption;
    }

    @Override
    public void setAdditionalHearts(float absorption) {
        this.absorption = absorption;
        refreshAbsorptionHearts(getMaxHealth());
    }

    /** Shows the absorption on the scale of the red hearts, at most one row of it. */
    public void refreshAbsorptionHearts(float maxHealth) {
        super.setAdditionalHearts(absorption > 0 ? Math.min(20, (absorption / maxHealth) * 20) : 0);
    }

    @Override
    public void releaseMenuItems() {
        if (SkyBlockDataHandler.getUser(this) == null) return;

        ItemStack cursorItem = getInventory().getCursorItem();
        getInventory().setCursorItem(ItemStack.AIR);
        try {
            super.releaseMenuItems();
        } finally {
            if (!cursorItem.isAir()) addAndUpdateItem(cursorItem);
            PlayerInventoryCrafting.returnCraftingGrid(this);
        }
    }

    @Override
    public void closeInventory() {
        Inventory tempInv = (Inventory) this.getOpenInventory();
        super.closeInventory();
        if (HypixelInventoryGUI.GUI_MAP.containsKey(this.getUuid())) {
            HypixelInventoryGUI gui = net.swofty.type.generic.gui.inventory.HypixelInventoryGUI.GUI_MAP.get(this.getUuid());

            if (gui == null) return;
            if (tempInv == null) return;
            gui.onClose(new InventoryCloseEvent(tempInv, this, true), net.swofty.type.generic.gui.inventory.HypixelInventoryGUI.CloseReason.SERVER_EXITED);
            net.swofty.type.generic.gui.inventory.HypixelInventoryGUI.GUI_MAP.remove(this.getUuid());
        }
    }

    public static Text getDisplayName(UUID uuid) {
        if (SkyBlockGenericLoader.getLoadedPlayers().stream().anyMatch(player -> player.getUuid().equals(uuid))) {
            return SkyBlockGenericLoader.getLoadedPlayers().stream().filter(player -> player.getUuid().equals(uuid)).findFirst().get().getFullDisplayName();
        } else {
            // Fallback for offline name display: use Hypixel account data (rank + ign)
            HypixelDataHandler account = HypixelDataHandler.getOfOfflinePlayer(uuid);
            return Text.of("{}", account.get(HypixelDataHandler.Data.RANK, DatapointRank.class).getValue()
                    .displayName(account.get(HypixelDataHandler.Data.IGN, DatapointString.class).getValue()));
        }
    }

    public static String getRawName(UUID uuid) {
        if (SkyBlockGenericLoader.getLoadedPlayers().stream().anyMatch(player -> player.getUuid().equals(uuid))) {
            return SkyBlockGenericLoader.getLoadedPlayers().stream().filter(player -> player.getUuid().equals(uuid)).findFirst().get().getUsername();
        } else {
            HypixelDataHandler account = HypixelDataHandler.getOfOfflinePlayer(uuid);
            return account.get(HypixelDataHandler.Data.IGN, DatapointString.class).getValue();
        }
    }
}
