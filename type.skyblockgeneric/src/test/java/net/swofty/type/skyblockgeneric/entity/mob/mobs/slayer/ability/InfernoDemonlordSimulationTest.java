package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.classes.DungeonClassType;
import net.swofty.type.skyblockgeneric.item.components.NotFinishedYetComponent;
import net.swofty.type.skyblockgeneric.potion.GodPotion;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import net.swofty.type.skyblockgeneric.deployable.Deployable;
import net.swofty.type.skyblockgeneric.accessory.TuningStat;
import net.swofty.type.skyblockgeneric.accessory.BagPower;
import net.swofty.type.skyblockgeneric.accessory.AccessoryRegistry;
import net.swofty.type.skyblockgeneric.accessory.AccessoryPower;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.event.entity.EntityAttackEvent;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.minestom.server.world.DimensionType;
import net.swofty.commons.ServerType;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.PotatoType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributeHotPotatoBookData;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelGenericLoader;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.bank.PersonalBankService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.InfernoDemonMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossProfile;
import net.swofty.type.skyblockgeneric.event.actions.player.mobdamage.PlayerActionDamageMob;
import net.swofty.type.skyblockgeneric.event.actions.player.mobdamage.PlayerActionDamagedAttacked;
import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.gui.inventories.centauri.CentauriBlazeSetup;
import net.swofty.type.skyblockgeneric.hunting.AttributeRegistry;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelRequirement;
import net.swofty.type.skyblockgeneric.levels.abstr.SkyBlockLevelCauseAbstr;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.slayer.SlayerDefinition;
import net.swofty.type.skyblockgeneric.slayer.SlayerRegistry;
import net.swofty.type.skyblockgeneric.slayer.SlayerTier;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import net.swofty.type.skyblockgeneric.slayer.blaze.Attunement;
import net.swofty.type.skyblockgeneric.slayer.blaze.FirePillar;
import net.swofty.type.skyblockgeneric.slayer.blaze.HellionShield;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.PlayerStatistics;
import net.swofty.commons.skyblock.item.reforge.ReforgeLoader;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Fights the Inferno Demonlord with whole player profiles: {@code gradlew :type.skyblockgeneric:simulationTest}.
 *
 * <p>Hits run through {@link PlayerActionDamageMob} and the boss's own ability, one server tick at a time. A profile
 * names the enchantments and reforges a player would have. One that is not in the project yet is replaced by the
 * statistics the wiki lists for it, printed as "assumed", and drops out by itself as soon as the real one exists.
 */
@Tag("simulation")
class InfernoDemonlordSimulationTest {
    private static final int FLOOR = 39;
    private static final Pos ARENA = new Pos(0.5, FLOOR + 1, 0.5);
    /** Out of the 4 blocks Quazii's beam reaches, where a player who avoids it stands. */
    private static final Pos STAND = ARENA.add(6, 0, 0);
    private static final double CATACOMBS_50_XP = 569_809_640;
    private static final double BOSS_HEALTH = 150_000_000;
    private static final int DEMON_ATTACK_TICKS = 16;
    private static final int PILLAR_CLICK_TICKS = 2;
    /** What a player loses on every change of attunement or target. */
    private static final int SWAP_TICKS = 5;

    @BeforeAll
    static void loadLikeTheServer() throws IOException {
        MinecraftServer.init();
        HypixelConst.setTypeLoader((HypixelTypeLoader) Proxy.newProxyInstance(
                InfernoDemonlordSimulationTest.class.getClassLoader(), new Class<?>[]{HypixelTypeLoader.class},
                (_, method, _) -> method.getName().equals("getType") ? ServerType.SKYBLOCK_CRIMSON_ISLE : null));
        ItemAttribute.registerItemAttributes();
        AccessoryRegistry.load();
        for (File file : YamlFileUtils.getYamlFiles(new File("./configuration/skyblock/items"))) {
            Object items = YamlFileUtils.loadYaml(file).get("items");
            if (items instanceof List<?> list) list.forEach(InfernoDemonlordSimulationTest::parseItem);
        }
        ReforgeLoader.loadAllReforges();
        SlayerRegistry.loadAll();
        SkyBlockLevelRequirement.loadFromYaml();
        for (String events : List.of("enchantment.impl", "item.set.sets", "item.events")) {
            HypixelGenericLoader.loopThroughPackage("net.swofty.type.skyblockgeneric." + events, SkyBlockValueEvent.class)
                    .forEach(SkyBlockValueEvent::cacheEvent);
        }
        SkyBlockValueEvent.register();
    }

    @SuppressWarnings("unchecked")
    private static void parseItem(Object item) {
        ItemConfigParser.parseItem((Map<String, Object>) item);
    }

    /** Everything a player can bring to the fight in late 2026, apart from consumables that skip mechanics. */
    private static Fighter maxed() {
        Fighter fighter = new Fighter("Maxed");
        fighter.progress(60, 1_000_000, 45_000, 10);
        fighter.getDungeonData().complete(CatacombsFloor.FLOOR_ONE, DungeonClassType.BERSERK, CATACOMBS_50_XP, 0);
        fighter.wear(new String[]{"INFERNAL_CRIMSON_HELMET", "INFERNAL_CRIMSON_CHESTPLATE",
                "INFERNAL_CRIMSON_LEGGINGS", "INFERNAL_CRIMSON_BOOTS"}, piece -> {
            fighter.recombobulate(piece);
            fighter.potatoBooks(piece, PotatoType.ARMOR, 15);
            fighter.enchant(piece, "GROWTH", 7, null);
            fighter.enchant(piece, "PROTECTION", 7, null);
            fighter.reforge(piece, "Ancient", stats(HEALTH, 7, DEFENSE, 7, STRENGTH, 35, CRITICAL_CHANCE, 15,
                    INTELLIGENCE, 25, CRITICAL_DAMAGE, 50));
        });
        fighter.daggers("HEARTFIRE_DAGGER", "HEARTMAW_DAGGER", dagger -> {
            fighter.recombobulate(dagger);
            fighter.potatoBooks(dagger, PotatoType.WEAPONS, 15);
            fighter.enchant(dagger, "ONE_FOR_ALL", 1, additive(500));
            fighter.reforge(dagger, "Fabled", ItemStatistics.add(stats(STRENGTH, 75, CRITICAL_DAMAGE, 50),
                    ItemStatistics.builder().withMultiplicative(DAMAGE, 1.075).build()));
        });
        fighter.pet("GOLDEN_DRAGON_PET", Rarity.LEGENDARY, 200);
        PersonalBankService.data(fighter).addAmount(1_000_000_000);
        fighter.accessories(1, true);
        fighter.drinkGodPotion();
        fighter.assume("10 Dominus stacks", additive(100));
        fighter.assume("Overflux Power Orb", Deployable.OVERFLUX_POWER_ORB.getStatistics());
        // Wand of Atonement and Overflux Power Orb
        fighter.healPerSecond = 120 + 50;
        return fighter;
    }

    /** What the Toy Box hands out with one click. */
    private static Fighter toyBox() {
        Fighter fighter = new Fighter("ToyBox");
        fighter.arena = Arena.create();
        CentauriBlazeSetup.apply(fighter);
        fighter.wearPutOnArmor();
        fighter.ashenAuric = fighter.carried(ItemType.HEARTFIRE_DAGGER);
        fighter.spiritCrystal = fighter.carried(ItemType.HEARTMAW_DAGGER);
        fighter.hold(Attunement.ASHEN);
        fighter.assume("10 Dominus stacks", additive(100));
        fighter.assume("SOS Flare", Deployable.SOS_FLARE.getStatistics());
        fighter.healPerSecond = 120 + 50;
        return fighter;
    }

    /** Combat 45, Blaze Slayer 6 and the daggers it unlocks, but Burning armor and half the accessories. */
    private static Fighter mid() {
        Fighter fighter = new Fighter("Mid");
        fighter.progress(45, 20_000, 20_000, 4);
        fighter.wear(new String[]{"BURNING_CRIMSON_HELMET", "BURNING_CRIMSON_CHESTPLATE",
                "BURNING_CRIMSON_LEGGINGS", "BURNING_CRIMSON_BOOTS"}, piece -> {
            fighter.recombobulate(piece);
            fighter.potatoBooks(piece, PotatoType.ARMOR, 10);
            fighter.enchant(piece, "GROWTH", 6, null);
            fighter.enchant(piece, "PROTECTION", 6, null);
            fighter.reforge(piece, "Fierce", null);
        });
        fighter.daggers("HEARTFIRE_DAGGER", "HEARTMAW_DAGGER", dagger -> {
            fighter.potatoBooks(dagger, PotatoType.WEAPONS, 10);
            fighter.enchant(dagger, "ONE_FOR_ALL", 1, additive(500));
            fighter.reforge(dagger, "Spicy", null);
        });
        fighter.pet("BLAZE_PET", Rarity.LEGENDARY, 100);
        fighter.accessories(2, false);
        fighter.drinkGodPotion();
        fighter.assume("Overflux Power Orb", Deployable.OVERFLUX_POWER_ORB.getStatistics());
        // Wand of Atonement and Overflux Power Orb
        fighter.healPerSecond = 120 + 50;
        return fighter;
    }

    @Test
    void aMaxedProfileFarmsTierFour() {
        fight(maxed(), true);
        Result result = fight(maxed(), false);

        assertTrue(result.killed(), result.toString());
        assertTrue(result.seconds() <= 40, result.toString());
    }

    @Test
    void theToyBoxSetupFarmsTierFour() {
        fight(toyBox(), true);
        Result result = fight(toyBox(), false);

        assertTrue(result.killed(), result.toString());
        assertTrue(result.seconds() <= 40, result.toString());
    }

    // TEMP
    @Test
    void variants() {
        for (String reforge : List.of("Fabled", "Withered", "Coldfused")) for (boolean chimera : new boolean[]{false, true})
            for (BagPower power : List.of(BagPower.BLOODY, BagPower.HURTFUL, BagPower.STRONG, BagPower.SHADED)) {
            Fighter f = toyBox();
            for (SkyBlockItem d : List.of(f.ashenAuric, f.spiritCrystal)) {
                d.getAttributeHandler().setReforge(reforge);
                if (chimera) {
                    SkyBlockItem fresh = d;
                    fresh.getAttributeHandler().removeEnchantment(EnchantmentType.ONE_FOR_ALL);
                    fresh.getAttributeHandler().applyEnchantment(new SkyBlockEnchantment(EnchantmentType.CHIMERA, 5));
                    net.swofty.type.skyblockgeneric.gui.inventories.centauri.CentauriItemMaximizer.maximize(f, fresh);
                }
            }
            f.hold(Attunement.ASHEN);
            net.swofty.type.skyblockgeneric.accessory.AccessoryBagService.learn(f, power);
            System.out.println("VARIANT " + reforge + " " + (chimera ? "CHIM" : "OFA") + " " + power);
            fight(f, false);
        }
    }

    @Test
    void aMidProfileHasTheDamageForTierFour() {
        fight(mid(), true);
        Result result = fight(mid(), false);

        assertTrue(result.projectedSeconds() >= 40, result.toString());
        assertTrue(result.projectedSeconds() <= 180, result.toString());
    }

    /**
     * @param demonsConnect whether every attack of the demons lands, as on a player who stands still, or none, as on
     *                      one who keeps out of their reach
     */
    private static Result fight(Fighter player, boolean demonsConnect) {
        Arena arena = Arena.create();
        player.enter(arena);

        SlayerDefinition definition = SlayerRegistry.get(SlayerType.INFERNO_DEMONLORD);
        SlayerBossMob boss = SlayerBossMob.create(player.getUuid(), player.getUsername(), new SlayerBossProfile(
                SlayerType.INFERNO_DEMONLORD, definition.tiers().get(SlayerTier.IV), definition.bossMobTypes(),
                SlayerType.INFERNO_DEMONLORD.entityType()));
        boss.setInstance(arena, ARENA).join();
        InfernoDemonlordAbility ability = (InfernoDemonlordAbility) boss.getAbility();
        PlayerActionDamageMob attack = new PlayerActionDamageMob();
        player.printProfile(boss);

        int tick = 0;
        int nextSwing = 0;
        Attunement held = null;
        List<Point> pillar = List.of();
        for (; tick < 180 * 20 && !boss.isDead() && !player.died; tick++) {
            player.dodge(ability);
            boss.scheduler().processTick();
            player.scheduler().processTick();
            Demonsplit split = ability.split();
            InfernoDemonMob demon = split == null ? null : fighting(split);
            if (split != null) {
                split.quazii().scheduler().processTick();
                split.typhoeus().scheduler().processTick();
            }
            if (demonsConnect && demon != null && tick % DEMON_ATTACK_TICKS == 0) {
                PlayerActionDamagedAttacked.hit(demon, player, demon.getBaseStatistics().getOverall(DAMAGE));
            }
            if (tick % 20 == 19) player.regenerate();

            if (!ability.pillars().isEmpty()) {
                if (pillar.isEmpty()) pillar = arena.pillar();
                if (tick % PILLAR_CLICK_TICKS == 0) pillar.stream().anyMatch(block -> FirePillar.hit(arena, block));
                continue;
            }
            pillar = List.of();
            SkyBlockMob target = split == null ? boss : demon;
            HellionShield shield = split == null ? ability.shield() : demon == null ? null : demon.getShield();
            if (target == null || shield == null || target.isDead() || tick < nextSwing) continue;
            if (shield.current() != held) {
                held = shield.current();
                player.hold(held);
                nextSwing = tick + SWAP_TICKS;
                continue;
            }
            target.startInvulnerability(player.getUuid(), 0);
            float before = target.getHealth();
            attack.run(new EntityAttackEvent(player, target));
            player.recordHit(held, before - target.getHealth());
            nextSwing = tick + (int) player.getStatistics().getInvulnerabilityTime();
        }

        Result result = new Result(player.name + (demonsConnect ? ", standing still" : ", kiting"), boss.isDead(), player.died, tick / 20D, player.lowestHealth,
                player.getMaxHealth(), Math.max(0, boss.getHealth()));
        System.out.println(result);
        double demonHit = 25_000 * 100 / (100 + player.getStatistics().allStatistics().getOverall(DEFENSE));
        System.out.println(String.format(Locale.US, "[%s] a demon hits for %,.0f, survives %d in a row", player.name,
                demonHit, (int) Math.ceil(player.getMaxHealth() / demonHit) - 1));
        player.printHits();
        if (!boss.isDead()) boss.despawnBoss();
        player.leave();
        return result;
    }

    private static InfernoDemonMob fighting(Demonsplit split) {
        return List.of(split.quazii(), split.typhoeus()).stream()
                .filter(demon -> !demon.isDead() && !demon.isRemoved() && !demon.isImmune())
                .findFirst().orElse(null);
    }

    private static ItemStatistics stats(Object... amounts) {
        ItemStatistics statistics = ItemStatistics.empty();
        for (int i = 0; i < amounts.length; i += 2) {
            statistics = statistics.addBase((ItemStatistic) amounts[i], ((Number) amounts[i + 1]).doubleValue());
        }
        return statistics;
    }

    private static ItemStatistics additive(double percent) {
        return ItemStatistics.empty().addAdditive(DAMAGE, percent / 100);
    }

    private record Result(String profile, boolean killed, boolean died, double seconds, double lowestHealth,
                          double maxHealth, double bossHealthLeft) {
        /** How long the kill takes at this pace, for a player who dies on the way. */
        private double projectedSeconds() {
            return seconds * BOSS_HEALTH / (BOSS_HEALTH - bossHealthLeft);
        }

        @Override
        public String toString() {
            return String.format(Locale.US, "[%s] %s after %.1f s, lowest health %,.0f of %,.0f, boss health left %,.0f, kill at this pace %.0f s",
                    profile, killed ? "boss slain" : died ? "player died" : "out of time",
                    seconds, lowestHealth, maxHealth, bossHealthLeft, projectedSeconds());
        }
    }

    private interface Upgrade {
        void apply(SkyBlockItem item);
    }

    private static final class Arena extends InstanceContainer {
        private final Set<Player> players = new HashSet<>();

        private Arena() {
            super(UUID.randomUUID(), DimensionType.OVERWORLD);
            setGenerator(unit -> unit.modifier().fillHeight(FLOOR - 4, FLOOR + 1, Block.NETHERRACK));
        }

        private static Arena create() {
            Arena arena = new Arena();
            MinecraftServer.getInstanceManager().registerInstance(arena);
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) arena.loadChunk(x, z).join();
            }
            return arena;
        }

        private List<Point> pillar() {
            List<Point> blocks = new ArrayList<>();
            for (int x = -20; x <= 20; x++) {
                for (int y = FLOOR + 1; y <= FLOOR + 6; y++) {
                    for (int z = -20; z <= 20; z++) {
                        if (getBlock(x, y, z).compare(Block.ORANGE_CONCRETE)) blocks.add(new Vec(x, y, z));
                    }
                }
            }
            return blocks;
        }

        @Override
        public Set<Player> getPlayers() {
            return players == null ? Set.of() : players;
        }
    }

    private static final class Fighter extends SkyBlockPlayer {
        private final String name;
        private final List<String> assumed = new ArrayList<>();
        private final Map<ItemType, List<Double>> hits = new java.util.EnumMap<>(ItemType.class);
        /** Statistics of what the project does not have yet, for the whole player and for the dagger in hand. */
        private ItemStatistics assumedStatistics = ItemStatistics.empty();
        private final Map<SkyBlockItem, ItemStatistics> assumedDaggerStatistics = new java.util.IdentityHashMap<>();
        private SkyBlockItem ashenAuric;
        private SkyBlockItem spiritCrystal;
        private SkyBlockItem heldDagger;
        private boolean upgradingDagger;
        private double healPerSecond;
        private Arena arena;
        private Pos position = STAND;
        private float life;
        private float lowestHealth;
        private boolean died;

        private final PlayerStatistics statistics = new PlayerStatistics(this) {
            @Override
            public ItemStatistics allNonPetStatistics(SkyBlockPlayer causer, net.minestom.server.entity.LivingEntity enemy) {
                ItemStatistics all = ItemStatistics.add(super.allNonPetStatistics(causer, enemy), assumedStatistics);
                return heldDagger == null ? all : ItemStatistics.add(all,
                        assumedDaggerStatistics.getOrDefault(heldDagger, ItemStatistics.empty()));
            }
        };

        private Fighter(String name) {
            super(new GameProfile(UUID.randomUUID(), "Sim" + name), new PlayerConnection() {
                @Override
                public void sendPacket(SendablePacket packet) {
                }

                @Override
                public SocketAddress getRemoteAddress() {
                    return new InetSocketAddress(0);
                }
            });
            this.name = name;
            SkyBlockDataHandler data = SkyBlockDataHandler.initUserWithDefaultData(getUuid(), UUID.randomUUID());
            // Without an owner nothing is written through to Redis
            for (SkyBlockDataHandler.Data datapoint : SkyBlockDataHandler.Data.values()) data.get(datapoint).setUser(null);
            PlayerDataService.store(SkyBlockDomain.KEY, getUuid(), data);
        }

        private void progress(int skillLevel, int slayerXp, double skyBlockXp, int attributeLevel) {
            for (SkillCategories category : SkillCategories.values()) {
                double experience = Arrays.stream(category.asCategory().getRewards()).limit(skillLevel)
                        .mapToDouble(reward -> reward.requirement()).sum();
                getSkills().getSkills().put(category, experience);
            }
            for (SlayerType type : SlayerType.values()) getSlayerData().progress(type).addXp(slayerXp);
            getSkyBlockExperience().getCompletedExperienceCauses().add(new SkyBlockLevelCauseAbstr() {
                @Override
                public double xpReward() {
                    return skyBlockXp;
                }
            });
            // Infernal Ruler and Warrior
            for (String attribute : List.of("E18", "E27")) {
                getHuntingData().getSyphoned().put(attribute,
                        AttributeRegistry.get(attribute).rarity().cumulativeForLevel(attributeLevel));
            }
        }

        private void wear(String[] pieces, Upgrade upgrade) {
            KuudraTier.of(ItemType.valueOf(pieces[0])).addCompletion(this);
            PlayerItemOrigin[] slots = {PlayerItemOrigin.HELMET, PlayerItemOrigin.CHESTPLATE,
                    PlayerItemOrigin.LEGGINGS, PlayerItemOrigin.BOOTS};
            for (int i = 0; i < pieces.length; i++) {
                SkyBlockItem piece = new SkyBlockItem(ItemType.valueOf(pieces[i]));
                upgrade.apply(piece);
                slots[i].setStack(this, piece.getItemStack());
                PlayerItemOrigin.getFromCache(getUuid()).put(slots[i], piece);
            }
        }

        private void wearPutOnArmor() {
            SkyBlockItem[] armor = getArmor();
            PlayerItemOrigin[] slots = {PlayerItemOrigin.HELMET, PlayerItemOrigin.CHESTPLATE,
                    PlayerItemOrigin.LEGGINGS, PlayerItemOrigin.BOOTS};
            for (int i = 0; i < slots.length; i++) PlayerItemOrigin.getFromCache(getUuid()).put(slots[i], armor[i]);
        }

        private SkyBlockItem carried(ItemType type) {
            return Arrays.stream(getInventory().getItemStacks()).map(SkyBlockItem::new)
                    .filter(item -> item.getAttributeHandler().getPotentialType() == type).findFirst().orElseThrow();
        }

        /** Every {@code step}th finished accessory with the Bloody power, all tuning points in Crit Damage. */
        private void accessories(int step, boolean recombobulated) {
            List<SkyBlockItem> finished = AccessoryPower.effective(Arrays.stream(ItemType.values()).map(SkyBlockItem::new)
                    .filter(item -> AccessoryPower.isAccessory(item) && !item.hasComponent(NotFinishedYetComponent.class)).toList());
            for (int i = 0; i < finished.size(); i += step) {
                if (recombobulated) recombobulate(finished.get(i));
                getAccessoryBag().setInSlot(i, finished.get(i));
            }
            getAccessoryPowers().setSelected(BagPower.BLOODY);
            getAccessoryPowers().setTuning(Map.of(TuningStat.CRIT_DAMAGE, getTuningPoints()));
            getStatistics().updateAccessoryStatistics();
        }

        private void drinkGodPotion() {
            ActiveEffectService.stored(this).addGodPotion(GodPotion.durationMs(0));
        }

        private void daggers(String ashenAuricType, String spiritCrystalType, Upgrade upgrade) {
            upgradingDagger = true;
            ashenAuric = new SkyBlockItem(ItemType.valueOf(ashenAuricType));
            spiritCrystal = new SkyBlockItem(ItemType.valueOf(spiritCrystalType));
            upgrade.apply(ashenAuric);
            upgrade.apply(spiritCrystal);
            upgradingDagger = false;
            hold(Attunement.ASHEN);
        }

        private void pet(String type, Rarity rarity, int level) {
            SkyBlockItem pet = new SkyBlockItem(ItemType.valueOf(type));
            pet.getAttributeHandler().setRarity(rarity);
            pet.getAttributeHandler().getPetData().setLevel(level, rarity);
            getPetData().addPet(pet);
            getPetData().setEnabled(ItemType.valueOf(type), true);
        }

        private void recombobulate(SkyBlockItem item) {
            item.getAttributeHandler().setRecombobulated(true);
        }

        private void potatoBooks(SkyBlockItem item, PotatoType type, int amount) {
            ItemAttributeHotPotatoBookData.HotPotatoBookData data = new ItemAttributeHotPotatoBookData.HotPotatoBookData();
            data.setPotatoType(type);
            data.addAmount(ItemType.HOT_POTATO_BOOK, amount);
            item.getAttributeHandler().setHotPotatoBookData(data);
        }

        private void enchant(SkyBlockItem item, String enchantment, int level, ItemStatistics otherwise) {
            EnchantmentType type = Arrays.stream(EnchantmentType.values())
                    .filter(value -> value.name().equals(enchantment)).findFirst().orElse(null);
            if (type != null) item.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(type, level));
            else assume(item, enchantment + " " + level, otherwise);
        }

        private void reforge(SkyBlockItem item, String reforge, ItemStatistics otherwise) {
            if (ReforgeLoader.getReforge(reforge) != null) item.getAttributeHandler().setReforge(reforge);
            else assume(item, reforge + " reforge", otherwise);
        }

        private void assume(SkyBlockItem item, String what, ItemStatistics statistics) {
            String source = what + " on " + item.getAttributeHandler().getPotentialType();
            if (upgradingDagger) {
                assumed.add(source);
                assumedDaggerStatistics.merge(item, statistics, ItemStatistics::add);
            } else {
                assume(source, statistics);
            }
        }

        private void assume(String what, ItemStatistics statistics) {
            assumed.add(what);
            assumedStatistics = ItemStatistics.add(assumedStatistics, statistics);
        }

        private void hold(Attunement attunement) {
            heldDagger = attunement == Attunement.ASHEN || attunement == Attunement.AURIC ? ashenAuric : spiritCrystal;
            heldDagger.getAttribute("blaze_attunement").setValue(attunement.name());
            setItemInMainHand(heldDagger.getItemStack());
            PlayerItemOrigin.getFromCache(getUuid()).put(PlayerItemOrigin.MAIN_HAND, heldDagger);
        }

        private void enter(Arena arena) {
            this.arena = arena;
            arena.players.add(this);
            life = getMaxHealth();
            lowestHealth = life;
        }

        private void leave() {
            PlayerItemOrigin.clearCache(getUuid());
            PlayerDataService.evict(SkyBlockDomain.KEY, getUuid());
        }

        /** Walks off a fire pit during its warning. */
        private void dodge(InfernoDemonlordAbility ability) {
            position = STAND;
            for (int step = 1; step <= 12 && covered(ability); step++) position = STAND.add(step, 0, 0);
        }

        private boolean covered(InfernoDemonlordAbility ability) {
            return ability.pits().stream().anyMatch(pit -> pit.covers(position));
        }

        private void regenerate() {
            double max = getMaxHealth();
            double natural = (max / 100 + 1.5) * statistics.allStatistics().getOverall(HEALTH_REGENERATION) / 100;
            life = (float) Math.min(max, life + natural + healPerSecond);
        }

        private void recordHit(Attunement attunement, double dealt) {
            hits.computeIfAbsent(heldDagger.getAttributeHandler().getPotentialType(), _ -> new ArrayList<>()).add(dealt);
        }

        private void printProfile(SkyBlockMob boss) {
            ItemStatistics shown = statistics.attackStatistics(boss, false);
            StringBuilder line = new StringBuilder("[" + name + "]");
            for (ItemStatistic statistic : List.of(HEALTH, DEFENSE, TRUE_DEFENSE, STRENGTH, CRITICAL_CHANCE,
                    CRITICAL_DAMAGE, BONUS_ATTACK_SPEED, DAMAGE)) {
                line.append(String.format(Locale.US, " %s %,.0f,", statistic.getDisplayName(),
                        statistic == DAMAGE ? shown.getBase(DAMAGE) : shown.getOverall(statistic)));
            }
            System.out.println(line.append(String.format(Locale.US, " additive +%.0f%%",
                    (shown.getAdditive(DAMAGE) - 1) * 100)));
            System.out.println("[" + name + "] Accessory Power " + getMagicalPower() + " from " + getEffectiveAccessories().size() + " accessories");
            System.out.println("[" + name + "] assumed: " + String.join("; ", assumed));
        }

        private void printHits() {
            hits.forEach((dagger, dealt) -> System.out.println(String.format(Locale.US,
                    "[%s] %s: %d hits, median %,.0f", name, dagger, dealt.size(),
                    dealt.stream().sorted().skip(dealt.size() / 2).findFirst().orElse(0D))));
        }

        @Override
        public PlayerStatistics getStatistics() {
            return statistics;
        }

        @Override
        public Arena getInstance() {
            return arena;
        }

        @Override
        public Pos getPosition() {
            return position == null ? Pos.ZERO : position;
        }

        @Override
        public SkyBlockRegion getRegion() {
            return null;
        }

        @Override
        public float getHealth() {
            return life;
        }

        @Override
        public void setHealth(float health) {
            life = health;
        }

        @Override
        public boolean damage(Damage damage) {
            life -= damage.getAmount();
            lowestHealth = Math.min(lowestHealth, life);
            if (life <= 0) died = true;
            return true;
        }
    }
}
