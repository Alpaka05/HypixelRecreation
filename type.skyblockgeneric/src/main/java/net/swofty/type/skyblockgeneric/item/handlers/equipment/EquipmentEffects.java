package net.swofty.type.skyblockgeneric.item.handlers.equipment;

import net.swofty.type.skyblockgeneric.hunting.AttributeEffectService;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.Material;
import net.minestom.server.potion.Potion;
import net.minestom.server.potion.PotionEffect;
import net.minestom.server.registry.RegistryKey;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.dungeons.catacombs.classes.DungeonClassType;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointDungeons;
import net.swofty.type.skyblockgeneric.entity.mob.BestiaryMob;
import net.swofty.type.skyblockgeneric.entity.mob.MobRegistry;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss.CrimsonMinibossMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.LavaSeaCreatureProfiles;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureProfile;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMiniBossMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.ability.WeaponPassives;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import net.swofty.type.skyblockgeneric.trapper.Trapper;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.AbilityDamage;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/** The passive effects of the combat equipment that does not belong to the {@link CrimsonEquipment}. */
public final class EquipmentEffects {
    private static final Set<String> LAVA_SEA_CREATURES = LavaSeaCreatureProfiles.ALL.stream()
            .map(SeaCreatureProfile::id).collect(Collectors.toUnmodifiableSet());
    private static final Set<RegistryKey<DamageType>> FIRE_DAMAGE = Set.of(DamageType.IN_FIRE, DamageType.ON_FIRE,
            DamageType.LAVA, DamageType.HOT_FLOOR, DamageType.CAMPFIRE);
    private static final String SCOURGE = "scourge_cloak";
    private static final String BLOODRUSH = "shadow_assassin_bloodrush";
    private static final String BLOODRUSH_COOLDOWN = "shadow_assassin_bloodrush_cooldown";
    private static final long SCOURGE_MEMORY_MS = 60_000;
    private static final int COCOON_HATCH_SECONDS = 6;
    private static final double MANTICORE_CLAW_PET_SHARE = 0.1;

    private EquipmentEffects() {
    }

    /** How often the statistics of a worn piece, including its reforge and enchantments, count. */
    public static double statisticMultiplier(@Nullable ItemType piece, @Nullable LivingEntity enemy) {
        return switch (piece) {
            case ENDER_NECKLACE, ENDER_CLOAK, ENDER_BELT, ENDER_GAUNTLET -> isOn(ServerType.SKYBLOCK_THE_END) ? 2 : 1;
            case DRAGONFADE_CLOAK -> isOn(ServerType.SKYBLOCK_THE_END) ? 3 : 1;
            case VENGEFUL_MONARCH_GLOVES, STARRED_VENGEFUL_MONARCH_GLOVES -> enemy instanceof SlayerBossMob ? 1.5 : 1;
            case null, default -> 1;
        };
    }

    public static ItemStatistics getStatistics(SkyBlockPlayer player, @Nullable LivingEntity enemy) {
        Set<ItemType> worn = CrimsonEquipment.getWorn(player);
        ItemStatistics.Builder statistics = ItemStatistics.builder();
        if (worn.contains(ItemType.ADAPTIVE_BELT)) addClassBonus(statistics, dungeonClass(player));
        ItemStatistics total = statistics.build();

        if (worn.contains(ItemType.BONE_NECKLACE) && player.getInstance() != null) {
            boolean tank = isOn(ServerType.SKYBLOCK_DUNGEON) && dungeonClass(player) == DungeonClassType.TANK;
            int enemies = AbilityDamage.nearbyMobs(player.getInstance(), player.getPosition(), tank ? 30 : 10).size();
            total = total.addBase(ItemStatistic.DEFENSE, Math.min(tank ? 60D : 30D, 3D * enemies));
        }
        if (worn.contains(ItemType.DRAGONFUSE_GLOVE) && new SkyBlockItem(player.getInventory().getItemStack(player.getHeldSlot()))
                .getAttributeHandler().getPotentialType() == ItemType.ASPECT_OF_THE_DRAGON) {
            total = total.addBase(ItemStatistic.DAMAGE, 35D).addBase(ItemStatistic.STRENGTH, 50D);
        }
        if (worn.contains(ItemType.SHRIVELED_BRACELET) && isSpiderBoss(enemy)) {
            total = total.addBase(ItemStatistic.MAGIC_FIND, 5D);
        }
        if (worn.contains(ItemType.MANTICORE_CLAW)) {
            total = ItemStatistics.add(total,
                    ItemStatistics.multiply(WeaponPassives.petCombatStatistics(player), MANTICORE_CLAW_PET_SHARE));
        }
        if (worn.contains(ItemType.PELT_BELT) && Trapper.isInDesert(player)) {
            total = total.addBase(ItemStatistic.SPEED, 30D);
        }
        if (isLavaSeaCreature(enemy)) {
            int pieces = ArmorSetRegistry.MAGMA_LORD.getWornPieceCount(ArmorSetContext.getWornItems(player));
            if (pieces >= 2) total = total.addBase(ItemStatistic.MAGIC_FIND, 2.5 * (pieces - 1));
        }
        return total;
    }

    private static void addClassBonus(ItemStatistics.Builder statistics, DungeonClassType dungeonClass) {
        switch (dungeonClass) {
            case BERSERK -> statistics.withBase(ItemStatistic.STRENGTH, 10D);
            case HEALER -> statistics.withBase(ItemStatistic.HEALTH, 10D).withBase(ItemStatistic.MENDING, 5D);
            case MAGE -> statistics.withBase(ItemStatistic.INTELLIGENCE, 25D);
            case TANK -> statistics.withBase(ItemStatistic.HEALTH, 5D).withBase(ItemStatistic.DEFENSE, 10D);
            case ARCHER -> statistics.withBase(ItemStatistic.CRITICAL_CHANCE, 2D).withBase(ItemStatistic.CRITICAL_DAMAGE, 5D);
        }
    }

    private static DungeonClassType dungeonClass(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.DUNGEONS, DatapointDungeons.class)
                .getValue().getSelectedClass();
    }

    /** Combat Wisdom that only counts for the killed mob. */
    public static double combatWisdom(SkyBlockPlayer player, SkyBlockMob mob) {
        return mob.getMobTypes().contains(MobType.ANIMAL)
                && CrimsonEquipment.getWorn(player).contains(ItemType.BLOOD_INJECTOR) ? 5 : 0;
    }

    public static double modifyOutgoingDamage(SkyBlockPlayer player, SkyBlockMob mob, double damage) {
        Set<ItemType> worn = CrimsonEquipment.getWorn(player);
        if (worn.contains(ItemType.DEMONLORD_GAUNTLET) && mob.getMobTypes().contains(MobType.INFERNAL)) damage *= 1.15;
        if (mob instanceof SlayerBossMob || mob instanceof SlayerMiniBossMob) {
            if (worn.contains(ItemType.DESTRUCTION_CLOAK)) damage *= 1.025;
            if (worn.contains(ItemType.ANNIHILATION_CLOAK) || worn.contains(ItemType.STARRED_ANNIHILATION_CLOAK)) damage *= 1.05;
        }
        if (isLavaSeaCreature(mob)) {
            if (worn.contains(ItemType.MAGMA_LORD_GAUNTLET)) damage *= 1.3;
            if (worn.contains(ItemType.THUNDERBOLT_NECKLACE)) damage *= 1.1;
        }
        if (worn.contains(ItemType.SHADOW_ASSASSIN_CLOAK) && player.getItemInMainHand().material() != Material.BOW
                && player.getAbilityHandler().getBuff(BLOODRUSH) > 0) {
            player.getAbilityHandler().setBuff(BLOODRUSH, 0, 0);
            damage *= 1.1;
        }
        double scourge = player.getAbilityHandler().getBuff(SCOURGE);
        if (scourge > 0) {
            player.getAbilityHandler().setBuff(SCOURGE, 0, 0);
            damage += scourge;
        }
        return damage;
    }

    public static double modifyIncomingDamage(SkyBlockPlayer player, SkyBlockMob mob, double damage) {
        if (!isLavaSeaCreature(mob)) return damage;
        Set<ItemType> worn = CrimsonEquipment.getWorn(player);
        if (worn.contains(ItemType.MAGMA_LORD_GAUNTLET)) damage *= 0.85;
        if (worn.contains(ItemType.THUNDERBOLT_NECKLACE)) damage *= 0.95;
        return damage;
    }

    /** Delirium Necklace: 8% more fire damage per Strength. Scourge Cloak: 100 times more, 20% of it go into the next hit. */
    public static float modifyFireDamage(SkyBlockPlayer player, RegistryKey<DamageType> type, float damage) {
        if (!FIRE_DAMAGE.contains(type)) return damage;
        Set<ItemType> worn = CrimsonEquipment.getWorn(player);
        double increase = 0;
        if (worn.contains(ItemType.DELIRIUM_NECKLACE)) {
            increase += 0.08 * Math.max(0, player.getStatistics().allStatistics().getOverall(ItemStatistic.STRENGTH));
        }
        if (worn.contains(ItemType.SCOURGE_CLOAK)) increase += 100;
        float taken = (float) (damage * (1 + increase));
        if (worn.contains(ItemType.SCOURGE_CLOAK)) {
            player.getAbilityHandler().setBuff(SCOURGE, taken * 0.2, SCOURGE_MEMORY_MS);
        }
        return taken;
    }

    public static void onTeleport(SkyBlockPlayer player) {
        if (!CrimsonEquipment.getWorn(player).contains(ItemType.SHADOW_ASSASSIN_CLOAK)
                || player.getAbilityHandler().getBuff(BLOODRUSH_COOLDOWN) > 0) return;
        player.getAbilityHandler().setBuff(BLOODRUSH, 1, 5_000);
        player.getAbilityHandler().setBuff(BLOODRUSH_COOLDOWN, 1, 3_000);
    }

    public static void onMobKill(SkyBlockPlayer player, SkyBlockMob mob) {
        Set<ItemType> worn = CrimsonEquipment.getWorn(player);
        if (mob instanceof SlayerMiniBossMob miniBoss) onMiniBossKill(player, worn, miniBoss);
        if (!(mob instanceof SlayerBossMob || mob instanceof CrimsonMinibossMob || isSpiderBoss(mob))
                && !isOn(ServerType.SKYBLOCK_DUNGEON) && ReforgeBonuses.rollsCocoon(player)) cocoon(player, mob);
        if (worn.contains(ItemType.SOULWEAVER_GLOVES) && isOn(ServerType.SKYBLOCK_DUNGEON)
                && mob.getLastDamageSource() != null
                && mob.getLastDamageSource().getType().equals(DamageType.PLAYER_ATTACK)) HauntedSkull.summon(player);
    }

    private static void onMiniBossKill(SkyBlockPlayer player, Set<ItemType> worn, SlayerMiniBossMob mob) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double cocoonChance = 10 + AttributeEffectService.value(player, "L45");
        if ((worn.contains(ItemType.THE_PRIMORDIAL) || worn.contains(ItemType.STARRED_THE_PRIMORDIAL))
                && random.nextDouble(100) < cocoonChance) cocoon(player, mob);

        double fragmentChance = AttributeEffectService.value(player, "L51");
        if (worn.contains(ItemType.VENGEFUL_MONARCH_GLOVES) || worn.contains(ItemType.STARRED_VENGEFUL_MONARCH_GLOVES)) {
            fragmentChance *= 2;
        }
        if (random.nextDouble(100) >= fragmentChance) return;
        ItemType fragment = switch (mob.kind().slayer()) {
            case REVENANT_HORROR -> ItemType.REVENANT_FRAGMENT;
            case TARANTULA_BROODFATHER -> ItemType.TARANTULA_FRAGMENT;
            case SVEN_PACKMASTER -> ItemType.SVEN_FRAGMENT;
            case VOIDGLOOM_SERAPH -> ItemType.VOIDGLOOM_FRAGMENT;
            case INFERNO_DEMONLORD -> ItemType.INFERNO_FRAGMENT;
            case RIFTSTALKER_BLOODFIEND -> null;
        };
        if (fragment != null) player.giveLoot(new SkyBlockItem(fragment), 1, mob.getPosition());
    }

    /** A new mob of the same kind, null for those that only exist as part of a fight. */
    static @Nullable SkyBlockMob hatch(SkyBlockPlayer player, SkyBlockMob cocooned) {
        if (cocooned instanceof SlayerMiniBossMob miniBoss) return SlayerMiniBossMob.create(player.getUuid(), miniBoss.kind());
        if (cocooned instanceof SeaCreatureMob seaCreature) {
            return SeaCreatureMob.create(seaCreature.getProfile(), seaCreature.getOwnerUuid(), false);
        }
        MobRegistry registry = MobRegistry.getFromMob(cocooned);
        return registry == null ? null : registry.asMob();
    }

    private static void cocoon(SkyBlockPlayer player, SkyBlockMob mob) {
        Instance instance = mob.getInstance();
        SkyBlockMob hatched = instance == null ? null : hatch(player, mob);
        if (hatched == null) return;
        Pos position = mob.getPosition();
        player.sendMessage("<a><l>CAUGHT! </l><c>You cocooned a <6>{}<c>!", mob.getDisplayName());
        player.playSound(Sound.sound(Key.key("entity.spider.ambient"), Sound.Source.HOSTILE, 1f, 0.6f));
        MinecraftServer.getSchedulerManager().scheduleTask(() -> {
            if (!player.isRemoved() && player.getInstance() == instance) {
                hatched.setInstance(instance, position);
            }
        }, TaskSchedule.seconds(COCOON_HATCH_SECONDS), TaskSchedule.stop());
    }

    /** Runs once a second for every player. */
    public static void tick(SkyBlockPlayer player, long second) {
        Set<ItemType> worn = CrimsonEquipment.getWorn(player);
        if (worn.contains(ItemType.BALLOON_SNAKE)) player.addEffect(new Potion(PotionEffect.JUMP_BOOST, 1, 30));
        if (worn.contains(ItemType.SOULWEAVER_GLOVES) && isOn(ServerType.SKYBLOCK_DUNGEON)
                && second % HauntedSkull.INTERVAL_SECONDS == 0) HauntedSkull.summon(player);
    }

    private static boolean isSpiderBoss(@Nullable LivingEntity enemy) {
        if (enemy instanceof SlayerBossMob boss) return boss.getProfile().type() == SlayerType.TARANTULA_BROODFATHER;
        return enemy instanceof BestiaryMob mob && Set.of("ARACHNE", "BROOD_MOTHER").contains(mob.getMobID());
    }

    private static boolean isLavaSeaCreature(@Nullable LivingEntity mob) {
        return mob instanceof SeaCreatureMob seaCreature && LAVA_SEA_CREATURES.contains(seaCreature.getMobID());
    }

    private static boolean isOn(ServerType server) {
        return HypixelConst.getTypeLoader() != null && HypixelConst.getTypeLoader().getType() == server;
    }
}
