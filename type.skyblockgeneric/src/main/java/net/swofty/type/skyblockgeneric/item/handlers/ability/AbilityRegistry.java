package net.swofty.type.skyblockgeneric.item.handlers.ability;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.skyblockgeneric.building.BlockZapper;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;
import net.swofty.type.skyblockgeneric.deployable.DeployAbility;
import net.swofty.type.skyblockgeneric.deployable.Deployable;
import net.swofty.type.skyblockgeneric.item.handlers.ability.abilities.*;
import net.swofty.type.skyblockgeneric.item.handlers.bow.BowRegistry;
import net.swofty.type.skyblockgeneric.item.handlers.necromancy.Necromancy;
import net.swofty.type.skyblockgeneric.slayer.enderman.EndermanKatana;
import net.swofty.type.skyblockgeneric.slayer.gear.SlayerAbilities;
import net.swofty.type.skyblockgeneric.slayer.zombie.HalberdThrow;
import net.swofty.type.skyblockgeneric.slayer.zombie.HealingWand;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AbilityRegistry {
    private static final Map<String, RegisteredAbility> REGISTERED_ABILITIES = new HashMap<>();
    private static final List<String> HURRICANE_UPGRADES = List.of("Double Shot", "Triple Shot", "Quadruple Shot", "Quintuple Shot");

    static {
        register(new DragonRageAbility());

        register(new RegisteredAbility(
                "PARLEY",
                "Parley",
                (_, _) -> "<7>Channel your inner Jerry.",
                RegisteredAbility.AbilityActivation.RIGHT_CLICK,
                20,
                new RegisteredAbility.AbilityManaCost(10),
                (player, _, _, _) -> {
                    player.sendMessage("<a>Jerry!");
                    return true;
                }
        ));

        register(new ImplosionAbility());
        register(new WitherShieldAbility());
        register(new CreeperVeilAbility());
        register(new ShadowWarpAbility());
        register(new WitherImpactAbility());
        register(new InstantTransmissionAbility("INSTANT_TRANSMISSION", 50, true));
        register(new InstantTransmissionAbility("INSTANT_TRANSMISSION_VOID", 45, false));
        register(new EtherTransmissionAbility("ETHER_TRANSMISSION", RegisteredAbility.AbilityActivation.SNEAK_RIGHT_CLICK));
        register(new EtherTransmissionAbility("ETHER_TRANSMISSION_CONDUIT", RegisteredAbility.AbilityActivation.RIGHT_CLICK));

        register(new RegisteredAbility(
            "TRUE_DWARTH",
            "True Dwarth",
            (_, _) -> "<7>Shows the way towards the nearest <6>Emissary <7>while in the <2>Dwarven Mines<7>.",
            RegisteredAbility.AbilityActivation.RIGHT_CLICK,
            20 * 3,
            new RegisteredAbility.NoAbilityCost(),
            (player, _, _, _) -> {
                player.notImplemented();
                return false;
            }
        ));

        register(new RegisteredAbility(
            "SPEED_BOOST",
            "Speed Boost",
            (_, _) -> "<7>Grants <f>+100 Speed <7>for <a>30s<7>.",
            RegisteredAbility.AbilityActivation.RIGHT_CLICK,
            20 * 5,
            new RegisteredAbility.AbilityManaCost(50),
            (player, _, _, _) -> {
                if (player.getStatistics().hasActiveStatistic("Speed Boost")) return false;
                ItemStatistics speedStats = ItemStatistics.builder().withBase(ItemStatistic.SPEED, 100.0).build();
                TemporaryStatistic speedBoost = TemporaryStatistic.builder().withStatistics(speedStats).withExpirationInMs(30000).withDisplayName("Speed Boost").build();
                player.getStatistics().boostStatistic(speedBoost);
                return true;
            }
        ));

        register(new RegisteredPassiveAbility(
            "STORED_POTENTIAL",
            "Stored Potential",
            (_, item) -> {
                int blocksMined = item.getAttributeHandler().getStoredPotential();
                int miningSpeed = Math.min((blocksMined / 100) * 10, 250);
                return """
                    <7>Grants <6>+10⸕ Mining Speed <7>for every
                    100 blocks mined.
                    <8>(Max +250⸕ Mining Speed)

                    <7>Blocks Mined: <a>%d
                    <7>Current Bonus: <a>%d""".formatted(blocksMined, miningSpeed);
            },
            List.of(new RegisteredPassiveAbility.Action<>(
                CustomBlockBreakEvent.class,
                EventNodes.CUSTOM,
                event -> {
                    SkyBlockPlayer player = event.getPlayer();
                    player.updateItemInSlot(player.getHeldSlot(), (item) -> {
                        item.getAttributeHandler().setStoredPotential(item.getAttributeHandler().getStoredPotential() + 1);
                        item.getAttributeHandler().setExtraDynamicStatistics(
                            ItemStatistics.builder().withAdditive(
                                ItemStatistic.MINING_SPEED, (double) Math.min((item.getAttributeHandler().getStoredPotential() / 100) * 10, 250)
                            ).build()
                        );
                    });
                },
                RegisteredPassiveAbility.Action.createDefaultCondition("STORED_POTENTIAL")
            ))
        ));

        for (Deployable deployable : Deployable.values()) register(new DeployAbility(deployable));
        register(new BuildersWandAbility());
        register(BuildersWandAbility.storage());
        register(new RegisteredAbility("GRAND_ZAPPER", "Grand... Zapper?",
                (_, _) -> "<7>Right-Click a block to zap all connected blocks of the same type.",
                RegisteredAbility.AbilityActivation.RIGHT_CLICK_BLOCK, 0, new RegisteredAbility.NoAbilityCost(),
                (player, _, block, _) -> BlockZapper.zap(player, block)));
        CrimsonWeapons.registerAll();
        register(new TheodoliteAbility());
        register(new SoulcryAbility(EndermanKatana.VOIDEDGE));
        register(new SoulcryAbility(EndermanKatana.VORPAL));
        register(new SoulcryAbility(EndermanKatana.ATOMSPLIT));
        register(new GravityStormAbility());
        register(new CellsAlignmentAbility());
        SlayerAbilities.all().forEach(AbilityRegistry::register);
        register(Necromancy.ability());

        register(new InstantHealAbility("INSTANT_HEAL_ZOMBIE", 320, 64, 7));
        register(new InstantHealAbility("INSTANT_HEAL_ORNATE", 420, 84, 7));
        register(new InstantHealAbility("INSTANT_HEAL_FLORID", 500, 100, 8));
        for (HealingWand wand : HealingWand.values()) register(wand.ability());
        register(HalberdThrow.ability());
        register(new HunkerDownAbility());
        register(new LeapAbility("LEAP", 350));
        register(new LeapAbility("LEAP_SILK_EDGE", 400));
        register(new FireBlastAbility());
        register(new InkBombAbility());
        register(new IceBoltAbility("ICE_BOLT", 1_000, 50, false));
        register(new IceBoltAbility("ICE_BOLT_GLACIAL", 1_500, 75, true));
        register(new IceBoltAbility("ICE_BOLT_GLACIAL_STARRED", 1_700, 75, true));
        register(new TerrainTossAbility("TERRAIN_TOSS", 15_000));
        register(new TerrainTossAbility("TERRAIN_TOSS_STARRED", 17_000));
        register(new MoltenWaveAbility("MOLTEN_WAVE", false));
        register(new MoltenWaveAbility("MOLTEN_WAVE_STARRED", true));
        register(new RapidFireAbility());
        register(new ExtremeFocusAbility());
        register(new BurningSoulsAbility());
        register(new LightningStrikeAbility());
        register(new StarfallAbility());
        register(new GuidedBatAbility("GUIDED_BAT", 2_000));
        register(new GuidedBatAbility("GUIDED_BAT_STARRED", 2_250));
        register(new ShowtimeAbility("SHOWTIME", 1_000));
        register(new ShowtimeAbility("SHOWTIME_STARRED", 1_100));
        register(new IceSprayAbility("ICE_SPRAY", 17_000));
        register(new IceSprayAbility("ICE_SPRAY_STARRED", 19_000));
        register(new EnderWarpAbility());
        register(new BonemerangAbility());
        register(RicochetRoseAbility.heatSeekingRose());
        register(RicochetRoseAbility.petalBarrage());
        register(new DaggerThrowAbility());
        register(new ShadowFuryAbility());
        register(new ShadowstepAbility());
        register(new GiantsSlamAbility());
        register(new FlayAbility());
        register(new SalvationAbility());
        register(new AcupunctureAbility("ACUPUNCTURE", 1_500, 10, 200, 100));
        register(new AcupunctureAbility("ACUPUNCTURE_JINXED", 2_222, 12, 180, 60));
        register(HowlAbility.weirdTuba());
        register(HowlAbility.weirderTuba());
        register(new SplashYoFaceAbility());
        register(new GorillaTacticsAbility());
        register(new BigPullAbility());

        register(new RegisteredPassiveAbility("TEMPEST", "Tempest", (_, item) -> {
            int kills = item.getAttributeHandler().getBowKills();
            Integer next = BowRegistry.nextHurricaneUpgrade(kills);
            String upgrade = next == null ? "" : "\n<7>Next Upgrade: <e>%s <8>(<a>%d<7>/<c>%d<8>)".formatted(
                    HURRICANE_UPGRADES.get(BowRegistry.hurricaneAngles(kills).length - 1), kills, next);
            return "<7>The more kills you get using this bow the more powerful it becomes! Reach <6>250 <7>kills to unlock its full potential."
                    + upgrade + "\n\n<7>Kills: <b>" + kills;
        }, List.of(new RegisteredPassiveAbility.Action<>(
                PlayerKilledSkyBlockMobEvent.class,
                EventNodes.CUSTOM,
                event -> event.getPlayer().updateItemInSlot(event.getPlayer().getHeldSlot(), item ->
                        item.getAttributeHandler().setBowKills(item.getAttributeHandler().getBowKills() + 1)),
                RegisteredPassiveAbility.Action.createDefaultCondition("TEMPEST")
        ))));
        registerPassive("TRIPLE_SHOT", "Triple Shot", "<7>Shoots 3 arrows at a time! The 2 extra arrows deal <a>40% <7>of the damage and home to targets.");
        registerPassive("EXPLOSIVE_SHOT", "Explosive Shot", "<7>Creates an explosion on impact! Every Monster caught in this explosion takes the full damage of the weapon!");
        registerPassive("DRAGON_STALKER", "Dragon Stalker", "<7>Deal <a>15% <7>bonus damage to Dragons.");
        registerPassive(WeaponPassives.CLEAVE, "Cleave", "<7>When hitting an entity, monsters in a <a>3 <7>block range will be hit for a portion of that damage too.");
        registerPassive("BANK_BRUISER", "Bank Bruiser", "<7>The <c>❁ Damage <7>of this weapon scales with the number of <6>Coins <7>in your bank. <8>(Capped at 1B)");
        register(new RegisteredPassiveAbility("BEJEWELED_BLADE", "Bejeweled Blade",
                (player, _) -> "<7>Deals <c>+150% ❁ Damage <7>to mobs on <6>Mining Islands<7>.\n\n<7>Current Damage Bonus: <a>"
                        + String.format(Locale.US, "%.1f", player == null ? 0 : WeaponPassives.bankBruiserDamage(player)), List.of()));
        registerPassive("GREED", "Greed", greed("<c>strength and damage bonus", "<c>120", "50,000,000"));
        registerPassive("GREED_STARRED", "Greed", greed("<c>strength and damage bonus", "<c>225", "250,000,000"));
        registerPassive("GREED_STAFF", "Greed", greed("<3>ability damage bonus", "<3>26,000", "100,000,000"));
        registerPassive("GREED_STAFF_STARRED", "Greed", greed("<3>ability damage bonus", "<3>34,000", "500,000,000"));
        registerInfusion("ARROW_INFUSION_MAGMA", "<7>Consumes 1 <6>Magma Cream <7>from the <e>Inventory <7>to <a>double <7>the damage per shot.");
        registerInfusion("ARROW_INFUSION_SLIME", "<7>Will consume Slimeballs in your Inventory to deal <a>5x <7>damage to Magma Cubes and Slimes.");
        registerInfusion("ARROW_INFUSION_PRISMARINE", "<7>Consumes Prismarine Shards in your Inventory to deal <a>+300% <7>damage to Squids, Guardians and Elder Guardians.");
    }

    private static void registerPassive(String id, String name, String description) {
        register(new RegisteredPassiveAbility(id, name, (_, _) -> description, List.of()));
    }

    private static String greed(String bonus, String maximum, String price) {
        return "<7>The " + bonus + " <7>of this item is dependent on the price paid for it at the <5>Dark Auction<7>! The maximum bonus of this item is "
                + maximum + " <7>if the bid was <6>" + price + " Coins <7>or higher!";
    }

    /** Shown in the lore only; the bow handler consumes the item when it shoots. */
    private static void registerInfusion(String id, String description) {
        register(new RegisteredAbility(id, "Arrow Infusion", (_, _) -> description,
                RegisteredAbility.AbilityActivation.ON_SHOOT, 0, new RegisteredAbility.NoAbilityCost(), (_, _, _, _) -> false));
    }

    public static void register(RegisteredAbility ability) {
        REGISTERED_ABILITIES.put(ability.getId(), ability);
    }

    public static RegisteredAbility getAbility(String id) {
        return REGISTERED_ABILITIES.get(id);
    }

    public static Map<String, RegisteredAbility> getRegisteredAbilities() {
        return REGISTERED_ABILITIES;
    }

}
