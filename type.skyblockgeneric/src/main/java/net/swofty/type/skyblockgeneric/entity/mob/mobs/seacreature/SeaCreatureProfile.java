package net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature;

import net.minestom.server.item.ItemStack;
import net.minestom.server.entity.PlayerSkin;
import net.minestom.server.entity.EquipmentSlot;
import java.util.Map;
import java.util.List;
import java.util.function.Supplier;
import net.minestom.server.entity.EntityType;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import org.jetbrains.annotations.Nullable;

/**
 * Immutable, declarative description of a sea creature. The concrete mob
 * class just hands one of these to {@link SeaCreatureMob} and the base
 * class does the rest — no abstract-method ceremony, no per-creature
 * duplicated builder boilerplate.
 */
public record SeaCreatureProfile(
        String id,
        String displayName,
        int level,
        EntityType entityType,
        double health,
        double damage,
        double speed,
        long damageCooldownMs,
        long fishingXpReward,
        int xpOrbs,
        List<MobType> mobTypes,
        SeaCreatureBehaviour behaviour,
        SkyBlockLootTable lootTable,
        double defense,
        int coins,
        Rarity rarity,
        @Nullable String catchMessage,
        @Nullable String headTexture,
        boolean wearsHead,
        @Nullable Material heldItem,
        Supplier<SeaCreatureAbility> ability,
        int bestiaryTiers,
        int bestiaryBracket,
        SeaCreatureAppearance appearance
) {

    public ItemStatistics asBaseStatistics() {
        return ItemStatistics.builder()
                .withBase(ItemStatistic.HEALTH, health)
                .withBase(ItemStatistic.DAMAGE, damage)
                .withBase(ItemStatistic.SPEED, speed)
                .withBase(ItemStatistic.DEFENSE, defense)
                .build();
    }

    public OtherLoot asOtherLoot() {
        return new OtherLoot(HypixelConst.isIslandServer() ? 0 : fishingXpReward, coins, xpOrbs);
    }

    public static Builder builder(String id) {
        return new Builder(id);
    }

    public static final class Builder {
        private final String id;
        private String displayName;
        private int level = 1;
        private EntityType entityType = EntityType.SQUID;
        private double health = 100D;
        private double damage = 0D;
        private double speed = 30D;
        private long damageCooldownMs = 500L;
        private long fishingXpReward = 0L;
        private int xpOrbs = 0;
        private List<MobType> mobTypes = List.of(MobType.AQUATIC);
        private SeaCreatureBehaviour behaviour = SeaCreatureBehaviour.passive(8);
        private SkyBlockLootTable lootTable = null;
        private double defense = 0D;
        private int coins = 0;
        private Rarity rarity = Rarity.COMMON;
        private String catchMessage;
        private String headTexture;
        private boolean wearsHead;
        private Material heldItem;
        private Supplier<SeaCreatureAbility> ability = () -> SeaCreatureAbility.NONE;
        private int bestiaryTiers = 15;
        private int bestiaryBracket = 4;
        private PlayerSkin skin = null;
        private Map<EquipmentSlot, ItemStack> equipment = Map.of();
        private int slimeSize = 0;
        private boolean invisible = false;

        private Builder(String id) {
            this.id = id;
            this.displayName = id;
        }

        public Builder displayName(String displayName) { this.displayName = displayName; return this; }
        public Builder level(int level) { this.level = level; return this; }
        public Builder entityType(EntityType entityType) { this.entityType = entityType; return this; }
        public Builder health(double health) { this.health = health; return this; }
        public Builder damage(double damage) { this.damage = damage; return this; }
        public Builder speed(double speed) { this.speed = speed; return this; }
        public Builder damageCooldownMs(long damageCooldownMs) { this.damageCooldownMs = damageCooldownMs; return this; }
        public Builder fishingXpReward(long fishingXpReward) { this.fishingXpReward = fishingXpReward; return this; }
        public Builder xpOrbs(int xpOrbs) { this.xpOrbs = xpOrbs; return this; }
        public Builder mobTypes(MobType... mobTypes) { this.mobTypes = List.of(mobTypes); return this; }
        public Builder behaviour(SeaCreatureBehaviour behaviour) { this.behaviour = behaviour; return this; }
        public Builder lootTable(SkyBlockLootTable lootTable) { this.lootTable = lootTable; return this; }

        public Builder defense(double defense) { this.defense = defense; return this; }
        public Builder coins(int coins) { this.coins = coins; return this; }
        public Builder rarity(Rarity rarity) { this.rarity = rarity; return this; }
        public Builder catchMessage(String catchMessage) { this.catchMessage = catchMessage; return this; }
        public Builder headTexture(String headTexture) { this.headTexture = headTexture; return this; }
        public Builder wearsHead() { this.wearsHead = true; return this; }
        public Builder heldItem(Material heldItem) { this.heldItem = heldItem; return this; }
        public Builder ability(Supplier<SeaCreatureAbility> ability) { this.ability = ability; return this; }
        public Builder bestiary(int tiers, int bracket) { this.bestiaryTiers = tiers; this.bestiaryBracket = bracket; return this; }

        public Builder skin(PlayerSkin skin) { this.skin = skin; return this; }
        public Builder equipment(Map<EquipmentSlot, ItemStack> equipment) { this.equipment = equipment; return this; }
        public Builder slimeSize(int slimeSize) { this.slimeSize = slimeSize; return this; }
        public Builder invisible(boolean invisible) { this.invisible = invisible; return this; }

        public SeaCreatureProfile build() {
            return new SeaCreatureProfile(
                    id, displayName, level, entityType,
                    health, damage, speed, damageCooldownMs,
                    fishingXpReward, xpOrbs, mobTypes, behaviour, lootTable,
                    defense, coins, rarity, catchMessage, headTexture, wearsHead, heldItem, ability,
                    bestiaryTiers, bestiaryBracket,
                    new SeaCreatureAppearance(skin, equipment, slimeSize, invisible)
            );
        }
    }
}
