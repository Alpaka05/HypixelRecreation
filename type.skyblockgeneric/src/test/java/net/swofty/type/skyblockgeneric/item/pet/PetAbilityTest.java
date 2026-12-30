package net.swofty.type.skyblockgeneric.item.pet;

import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointPetData;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.theend.MobEnderman_42;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.PetComponent;
import net.swofty.type.skyblockgeneric.item.components.PetItemComponent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PetAbilityTest {
    private final DatapointPetData.UserPetData pets = new DatapointPetData.UserPetData();
    private TestPlayer player;

    @BeforeAll
    static void initialize() throws IOException {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        parse("pets.yml");
        parse("pets", "petitems.yml");
    }

    @SuppressWarnings("unchecked")
    private static void parse(String... path) throws IOException {
        Map<String, Object> root = YamlFileUtils.loadYaml(
                Path.of("../configuration/skyblock/items", path).toFile());
        for (Map<String, Object> item : (List<Map<String, Object>>) root.get("items")) {
            assertNotNull(ItemConfigParser.parseItem(item), String.valueOf(item.get("id")));
        }
    }

    @BeforeEach
    void createPlayer() {
        player = new TestPlayer();
    }

    @AfterEach
    void cleanup() {
        player.remove();
        List.copyOf(SkyBlockMob.getMobs()).forEach(SkyBlockMob::remove);
    }

    private SkyBlockItem summon(ItemType type, Rarity rarity, int level) {
        SkyBlockItem pet = new SkyBlockItem(type);
        pet.getAttributeHandler().setRarity(rarity);
        pet.getAttributeHandler().getPetData().setLevel(level, rarity);
        pets.addPet(pet);
        pets.setEnabled(type, true);
        return pet;
    }

    @Test
    void everyAbilityOfEveryPetDescribesItself() {
        for (ItemType type : ItemType.values()) {
            SkyBlockItem pet = new SkyBlockItem(type);
            if (!pet.hasComponent(PetComponent.class)) continue;
            for (Rarity rarity : List.of(Rarity.COMMON, Rarity.LEGENDARY, Rarity.MYTHIC)) {
                pet.getAttributeHandler().setRarity(rarity);
                for (PetAbility ability : new DatapointPetData.UserPetData().getAbilities(pet)) {
                    assertFalse(ability.getDescription(rarity, 100).isEmpty(), ability.getName());
                }
            }
        }
    }

    @Test
    void onlyDragonsLevelPastOneHundred() {
        assertEquals(200, summon(ItemType.GOLDEN_DRAGON_PET, Rarity.LEGENDARY, 200)
                .getAttributeHandler().getPetData().getAsLevel(Rarity.LEGENDARY));
        assertEquals(100, summon(ItemType.TIGER_PET, Rarity.LEGENDARY, 200)
                .getAttributeHandler().getPetData().getAsLevel(Rarity.LEGENDARY));
    }

    @Test
    void noPetHasMagicFindAmongItsBaseStatistics() {
        for (ItemType type : List.of(ItemType.GOLDEN_DRAGON_PET, ItemType.JADE_DRAGON_PET, ItemType.BLACK_CAT_PET,
                ItemType.MEGALODON_PET, ItemType.GOBLIN_PET, ItemType.MOLE_PET)) {
            SkyBlockItem pet = summon(type, Rarity.LEGENDARY, 100);
            ItemStatistics statistics = pet.getComponent(PetComponent.class).getStatistics(pet);
            assertEquals(0, statistics.getOverall(ItemStatistic.MAGIC_FIND), type.name());
        }
    }

    @Test
    void bloodScentOnlySmellsSharks() {
        SkyBlockItem megalodon = summon(ItemType.MEGALODON_PET, Rarity.LEGENDARY, 100);
        for (PetAbility ability : pets.getAbilities(megalodon)) {
            assertEquals(0, ability.getStatistics(player, megalodon, new MobEnderman_42())
                    .getOverall(ItemStatistic.MAGIC_FIND), ability.getName());
        }
    }

    @Test
    void heldItemRaisesPetStatistics() {
        SkyBlockItem pet = summon(ItemType.TIGER_PET, Rarity.LEGENDARY, 100);
        PetComponent component = pet.getComponent(PetComponent.class);
        ItemStatistics before = component.getStatistics(pet);

        pet.getAttributeHandler().getPetData().setHeldItem(ItemType.BIG_TEETH);
        assertEquals(before.getOverall(ItemStatistic.CRITICAL_CHANCE) + 5,
                component.getStatistics(pet).getOverall(ItemStatistic.CRITICAL_CHANCE), 0.0001);

        pet.getAttributeHandler().getPetData().setHeldItem(ItemType.IRON_CLAWS);
        assertEquals(before.getOverall(ItemStatistic.CRITICAL_DAMAGE) * 1.4,
                component.getStatistics(pet).getOverall(ItemStatistic.CRITICAL_DAMAGE), 0.0001);
        assertEquals(before.getOverall(ItemStatistic.STRENGTH),
                component.getStatistics(pet).getOverall(ItemStatistic.STRENGTH), 0.0001);
    }

    @Test
    void everyPetItemWithAnEffectExplainsIt() {
        for (ItemType type : List.of(ItemType.ALL_SKILLS_EXP_BOOST, ItemType.COMBAT_EXP_BOOST, ItemType.BIG_TEETH,
                ItemType.IRON_CLAWS, ItemType.SHARPENED_CLAWS, ItemType.HARDENED_SCALES)) {
            assertFalse(new SkyBlockItem(type).getComponent(PetItemComponent.class).getEffectLore().isEmpty());
        }
    }

    @Test
    void skeletonOnlyBuffsArrows() {
        summon(ItemType.SKELETON_PET, Rarity.LEGENDARY, 100);
        SkyBlockMob mob = new MobEnderman_42();
        assertEquals(75, pets.dispatch(new PetEvent.AdditiveDamage(player, null, mob, true)).percent(), 0.0001);
        assertEquals(0, pets.dispatch(new PetEvent.AdditiveDamage(player, null, mob, false)).percent(), 0.0001);
    }

    @Test
    void endermanTakesLessDamageFromEnderMobsAndEarnsMoreExperience() {
        summon(ItemType.ENDERMAN_PET, Rarity.MYTHIC, 100);
        SkyBlockMob mob = new MobEnderman_42();
        assertEquals(70, pets.dispatch(new PetEvent.DamagedByMob(player, null, mob, 100)).damage(), 0.0001);
        assertEquals(150, pets.dispatch(new PetEvent.SkillExperience(
                player, null, SkillCategories.COMBAT, mob, 100)).amount(), 0.0001);
        assertEquals(100, pets.dispatch(new PetEvent.SkillExperience(
                player, null, SkillCategories.MINING, null, 100)).amount(), 0.0001);
    }

    @Test
    void lionRemembersWhoAttackedIt() {
        SkyBlockItem pet = summon(ItemType.LION_PET, Rarity.LEGENDARY, 100);
        SkyBlockMob attacker = new MobEnderman_42();
        SkyBlockMob other = new MobEnderman_42();
        pets.dispatch(new PetEvent.DamagedByMob(player, null, attacker, 1));

        PetAbility ability = pets.getAbilities(pet).stream()
                .filter(candidate -> candidate.getName().equals("King of the Jungle")).findFirst().orElseThrow();
        ItemStatistics base = ItemStatistics.builder().withBase(ItemStatistic.DAMAGE, 100D).build();
        assertEquals(250, ItemStatistics.add(base, ability.getStatistics(player, pet, attacker))
                .getOverall(ItemStatistic.DAMAGE), 0.0001);
        assertEquals(100, ItemStatistics.add(base, ability.getStatistics(player, pet, other))
                .getOverall(ItemStatistic.DAMAGE), 0.0001);
    }

    @Test
    void phoenixSurvivesOneLethalHit() {
        summon(ItemType.PHOENIX_PET, Rarity.LEGENDARY, 100);
        SkyBlockMob mob = new MobEnderman_42();
        assertEquals(0, pets.dispatch(new PetEvent.DamagedByMob(player, null, mob, 1_000_000)).damage());
        assertEquals(0, pets.dispatch(new PetEvent.DamagedByMob(player, null, mob, 5)).damage());
    }

    @Test
    void miningAndMinionBonusesOnlyApplyToTheirTargets() {
        summon(ItemType.MITHRIL_GOLEM_PET, Rarity.LEGENDARY, 100);
        assertEquals(300, pets.dispatch(new PetEvent.BlockMining(
                player, null, MineableBlock.MITHRIL_WEAK, 100)).miningSpeed(), 0.0001);
        assertEquals(100, pets.dispatch(new PetEvent.BlockMining(
                player, null, MineableBlock.STONE, 100)).miningSpeed(), 0.0001);

        summon(ItemType.MAGMA_CUBE_PET, Rarity.LEGENDARY, 100);
        assertEquals(30, pets.dispatch(new PetEvent.MinionSpeed(
                player, null, ItemType.SLIME_MINION, 0)).percentage(), 0.0001);
        assertEquals(0, pets.dispatch(new PetEvent.MinionSpeed(
                player, null, ItemType.COAL_MINION, 0)).percentage(), 0.0001);
    }

    @Test
    void mooshroomCowDropsAMushroomFromCropsOnly() {
        summon(ItemType.MOOSHROOM_COW_PET, Rarity.LEGENDARY, 100);
        List<SkyBlockItem> drops = new ArrayList<>(List.of(new SkyBlockItem(ItemType.WHEAT)));
        PetEvent.CropHarvested harvested = new PetEvent.CropHarvested(player, null, Material.WHEAT, drops);
        pets.dispatch(harvested);
        assertTrue(harvested.bonusDrops().stream().anyMatch(drop -> drop.getItemType().name().endsWith("_MUSHROOM")));
    }

    @Test
    void symbiosisNeedsALevelTwoHundredDragon() {
        SkyBlockItem dragon = summon(ItemType.GOLDEN_DRAGON_PET, Rarity.LEGENDARY, 199);
        summon(ItemType.TIGER_PET, Rarity.LEGENDARY, 100);
        summon(ItemType.LION_PET, Rarity.LEGENDARY, 99);
        summon(ItemType.BEE_PET, Rarity.LEGENDARY, 100);
        assertEquals(0, pets.countOtherMaxedPets(dragon));
        dragon.getAttributeHandler().getPetData().setLevel(200, Rarity.LEGENDARY);
        assertEquals(1, pets.countOtherMaxedPets(dragon));
    }

    @Test
    void strongerSlowIsKeptAndHealingIsReduced() {
        SkyBlockMob mob = new MobEnderman_42();
        double speed = mob.getAttributeValue(Attribute.MOVEMENT_SPEED);
        mob.slow(40, 60_000);
        mob.slow(25, 60_000);
        assertEquals(speed * 0.6, mob.getAttributeValue(
                Attribute.MOVEMENT_SPEED), 0.0001);
        mob.reduceHealing(55, 60_000);
        assertEquals(0.45, mob.getHealingMultiplier(), 0.0001);
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private final Instance testInstance = MinecraftServer.getInstanceManager().createInstanceContainer();

        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "PetTest"), new PlayerConnection() {
                @Override
                public void sendPacket(SendablePacket packet) {
                }

                @Override
                public SocketAddress getRemoteAddress() {
                    return new InetSocketAddress(0);
                }
            });
        }

        @Override
        public Instance getInstance() {
            return testInstance;
        }
    }
}
