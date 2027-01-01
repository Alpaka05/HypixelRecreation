package net.swofty.type.skyblockgeneric.region.mining;

import lombok.Getter;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.region.mining.handler.MiningHandlers;
import net.swofty.type.skyblockgeneric.region.mining.handler.SkyBlockMiningHandler;
import org.jetbrains.annotations.Nullable;

@Getter
public enum MineableBlock {
    // Default mineable blocks (pickaxe)
    ANDESITE(Material.ANDESITE, MiningHandlers.pickaxe(15, 1), MiningBlockClassification.defaultBlock()),
    GRANITE(Material.GRANITE, MiningHandlers.pickaxe(15, 1), MiningBlockClassification.defaultBlock()),
    DIORITE(Material.DIORITE, MiningHandlers.pickaxe(15, 1), MiningBlockClassification.defaultBlock()),
    STONE(Material.STONE, MiningHandlers.pickaxe(15, 1), MiningBlockClassification.blockBlock()),
    SAND(Material.SAND, MiningHandlers.pickaxe(5, 1), MiningBlockClassification.blockBlock()),
    NETHERRACK(Material.NETHERRACK, MiningHandlers.pickaxe(4, 1), MiningBlockClassification.blockBlock()),
    COBBLESTONE(Material.COBBLESTONE, MiningHandlers.pickaxe(20, 1), MiningBlockClassification.blockBlock()),
    END_STONE(Material.END_STONE, MiningHandlers.pickaxe(30, 1), MiningBlockClassification.blockBlock()),
    OBSIDIAN(Material.OBSIDIAN, MiningHandlers.pickaxe(500, 4), MiningBlockClassification.blockBlock()),

    // Crimson Isle blocks that ignore Mining Speed
    RED_SAND(Material.RED_SAND, MiningHandlers.shovel(0.5), MiningBlockClassification.blockBlock()),
    MYCELIUM(Material.MYCELIUM, MiningHandlers.shovel(0.6), MiningBlockClassification.blockBlock()),
    GLOWSTONE(Material.GLOWSTONE, MiningHandlers.shovel(0.3), MiningBlockClassification.blockBlock()),

    // Mineable blocks (same speed for all tools and hand)
    ICE(Material.ICE, MiningHandlers.hand(10, 1), MiningBlockClassification.blockBlock()),

    // Ores (pickaxe)
    ORE_IRON(Material.IRON_ORE, MiningHandlers.pickaxe(30, 2), MiningBlockClassification.oreBlock()),
    ORE_COAL(Material.COAL_ORE, MiningHandlers.pickaxe(30, 1), MiningBlockClassification.oreBlock()),
    ORE_GOLD(Material.GOLD_ORE, MiningHandlers.pickaxe(30, 3), MiningBlockClassification.oreBlock()),
    ORE_DIAMOND(Material.DIAMOND_ORE, MiningHandlers.pickaxe(30, 3), MiningBlockClassification.oreBlock()),
    ORE_QUARTZ(Material.NETHER_QUARTZ_ORE, MiningHandlers.pickaxe(30, 1), MiningBlockClassification.oreBlock()),
    ORE_REDSTONE(Material.REDSTONE_ORE, MiningHandlers.pickaxe(30, 3), MiningBlockClassification.oreBlock()),
    ORE_LAPIS(Material.LAPIS_ORE, MiningHandlers.pickaxe(30, 2), MiningBlockClassification.oreBlock()),
    ORE_EMERALD(Material.EMERALD_ORE, MiningHandlers.pickaxe(30, 3), MiningBlockClassification.oreBlock()),
    PURE_DIAMOND(Material.DIAMOND_BLOCK, MiningHandlers.pickaxe(600, 3), MiningBlockClassification.oreBlock()),

    // Break time with axe = blockStrength / axe_strength from AxeComponent
    // Vanilla times: Hand=3s, Wooden=1.5s, Stone=0.75s, Iron=0.5s, Diamond=0.4s, Golden=0.25s
    ACACIA_LOG(Material.ACACIA_LOG, MiningHandlers.axe(60, 60), MiningBlockClassification.foragingBlock()),
    ACACIA_WOOD(Material.ACACIA_WOOD, MiningHandlers.axe(60, 60), MiningBlockClassification.foragingBlock()),
    BIRCH_LOG(Material.BIRCH_LOG, MiningHandlers.axe(60, 60), MiningBlockClassification.foragingBlock()),
    BIRCH_WOOD(Material.BIRCH_WOOD, MiningHandlers.axe(60, 60), MiningBlockClassification.foragingBlock()),
    JUNGLE_LOG(Material.JUNGLE_LOG, MiningHandlers.axe(60, 60), MiningBlockClassification.foragingBlock()),
    JUNGLE_WOOD(Material.JUNGLE_WOOD, MiningHandlers.axe(60, 60), MiningBlockClassification.foragingBlock()),
    SPRUCE_LOG(Material.SPRUCE_LOG, MiningHandlers.axe(60, 60), MiningBlockClassification.foragingBlock()),
    SPRUCE_WOOD(Material.SPRUCE_WOOD, MiningHandlers.axe(60, 60), MiningBlockClassification.foragingBlock()),
    STRIPPED_SPRUCE_LOG(Material.STRIPPED_SPRUCE_LOG, MiningHandlers.axe(60, 60), MiningBlockClassification.figForagingBlock()),
    STRIPPED_SPRUCE_WOOD(Material.STRIPPED_SPRUCE_WOOD, MiningHandlers.axe(60, 60), MiningBlockClassification.figForagingBlock()),
    DARK_OAK_LOG(Material.DARK_OAK_LOG, MiningHandlers.axe(60, 60), MiningBlockClassification.foragingBlock()),
    DARK_OAK_WOOD(Material.DARK_OAK_WOOD, MiningHandlers.axe(60, 60), MiningBlockClassification.foragingBlock()),
    MANGROVE_LOG(Material.MANGROVE_LOG, MiningHandlers.axe(60, 60), MiningBlockClassification.mangroveForagingBlock()),
    MANGROVE_WOOD(Material.MANGROVE_WOOD, MiningHandlers.axe(60, 60), MiningBlockClassification.mangroveForagingBlock()),
    OAK_LOG(Material.OAK_LOG, MiningHandlers.axe(60, 60), MiningBlockClassification.foragingBlock()),
    OAK_WOOD(Material.OAK_WOOD, MiningHandlers.axe(60, 60), MiningBlockClassification.foragingBlock()),

    // Farming mineable blocks (instant break)
    WHEAT(Material.WHEAT, MiningHandlers.instant(), MiningBlockClassification.wheatBlock()),
    SUGAR_CANE(Material.SUGAR_CANE, MiningHandlers.instant(), MiningBlockClassification.sugarCaneBlock()),
    CACTUS(Material.CACTUS, MiningHandlers.instant(), MiningBlockClassification.cactusBlock()),
    BROWN_MUSHROOM(Material.BROWN_MUSHROOM, MiningHandlers.instant(), MiningBlockClassification.mushroomBlock()),
    RED_MUSHROOM(Material.RED_MUSHROOM, MiningHandlers.instant(), MiningBlockClassification.mushroomBlock()),
    POTATO(Material.POTATO, MiningHandlers.instant(), MiningBlockClassification.potatoBlock()),
    CARROT(Material.CARROT, MiningHandlers.instant(), MiningBlockClassification.carrotBlock()),
    NETHER_WART(Material.NETHER_WART, MiningHandlers.instant(), MiningBlockClassification.netherWartBlock()),

    // Farming blocks with strength (using instant for now)
    PUMPKIN(Material.PUMPKIN, MiningHandlers.instant(), MiningBlockClassification.pumpkinBlock()),
    CARVED_PUMPKIN(Material.CARVED_PUMPKIN, MiningHandlers.instant(), MiningBlockClassification.pumpkinBlock()),
    MELON(Material.MELON, MiningHandlers.instant(), MiningBlockClassification.melonBlock()),

    // Dwarven mines mineable blocks (pickaxe)
    MITHRIL_WEAK(Material.GRAY_WOOL, MiningHandlers.pickaxe(500, 4), MiningBlockClassification.dwarvenMetalBlock()),
    MITHRIL_WEAK2(Material.CYAN_TERRACOTTA, MiningHandlers.pickaxe(500, 4), MiningBlockClassification.dwarvenMetalBlock()),
    MITHRIL_MEDIUM(Material.PRISMARINE, MiningHandlers.pickaxe(800, 4), MiningBlockClassification.dwarvenMetalBlock()),
    MITHRIL_MEDIUM2(Material.DARK_PRISMARINE, MiningHandlers.pickaxe(800, 4), MiningBlockClassification.dwarvenMetalBlock()),
    MITHRIL_MEDIUM3(Material.PRISMARINE_BRICKS, MiningHandlers.pickaxe(800, 4), MiningBlockClassification.dwarvenMetalBlock()),
    MITHRIL_STRONG(Material.LIGHT_BLUE_WOOL, MiningHandlers.pickaxe(1500, 4), MiningBlockClassification.dwarvenMetalBlock()),
    TITANIUM(Material.POLISHED_DIORITE, MiningHandlers.pickaxe(2000, 5), MiningBlockClassification.dwarvenMetalBlock()),
    GLACITE(Material.PACKED_ICE, MiningHandlers.pickaxe(6000, 9), MiningBlockClassification.dwarvenMetalBlock()),
    UMBER_LOW(Material.TERRACOTTA, MiningHandlers.pickaxe(5600, 9), MiningBlockClassification.dwarvenMetalBlock()),
    UMBER_MEDIUM(Material.BROWN_TERRACOTTA, MiningHandlers.pickaxe(5600, 9), MiningBlockClassification.dwarvenMetalBlock()),
    UMBER_HIGH(Material.SMOOTH_RED_SANDSTONE, MiningHandlers.pickaxe(5600, 9), MiningBlockClassification.dwarvenMetalBlock()),
    TUNGSTEN_LOW(Material.INFESTED_COBBLESTONE, MiningHandlers.pickaxe(5600, 9), MiningBlockClassification.dwarvenMetalBlock()),
    TUNGSTEN_HIGH(Material.CLAY, MiningHandlers.pickaxe(5600, 9), MiningBlockClassification.dwarvenMetalBlock()),
    DWARVEN_GOLD(Material.GOLD_BLOCK, MiningHandlers.pickaxe(600, 3), MiningBlockClassification.oreBlock()),

    // Gemstone veins (pickaxe), as blocks and as shards
    GEMSTONE_RUBY(Material.RED_STAINED_GLASS, MiningHandlers.pickaxe(2500, 6), MiningBlockClassification.gemstoneBlock()),
    GEMSTONE_RUBY_SHARD(Material.RED_STAINED_GLASS_PANE, MiningHandlers.pickaxe(2500, 6), MiningBlockClassification.gemstoneBlock()),
    GEMSTONE_AMBER(Material.ORANGE_STAINED_GLASS, MiningHandlers.pickaxe(3000, 7), MiningBlockClassification.gemstoneBlock()),
    GEMSTONE_AMBER_SHARD(Material.ORANGE_STAINED_GLASS_PANE, MiningHandlers.pickaxe(3000, 7), MiningBlockClassification.gemstoneBlock()),
    GEMSTONE_SAPPHIRE(Material.LIGHT_BLUE_STAINED_GLASS, MiningHandlers.pickaxe(3000, 7), MiningBlockClassification.gemstoneBlock()),
    GEMSTONE_SAPPHIRE_SHARD(Material.LIGHT_BLUE_STAINED_GLASS_PANE, MiningHandlers.pickaxe(3000, 7), MiningBlockClassification.gemstoneBlock()),
    GEMSTONE_JADE(Material.LIME_STAINED_GLASS, MiningHandlers.pickaxe(3000, 7), MiningBlockClassification.gemstoneBlock()),
    GEMSTONE_JADE_SHARD(Material.LIME_STAINED_GLASS_PANE, MiningHandlers.pickaxe(3000, 7), MiningBlockClassification.gemstoneBlock()),
    GEMSTONE_AMETHYST(Material.PURPLE_STAINED_GLASS, MiningHandlers.pickaxe(3000, 7), MiningBlockClassification.gemstoneBlock()),
    GEMSTONE_AMETHYST_SHARD(Material.PURPLE_STAINED_GLASS_PANE, MiningHandlers.pickaxe(3000, 7), MiningBlockClassification.gemstoneBlock()),
    GEMSTONE_OPAL(Material.WHITE_STAINED_GLASS, MiningHandlers.pickaxe(3000, 7), MiningBlockClassification.gemstoneBlock()),
    GEMSTONE_OPAL_SHARD(Material.WHITE_STAINED_GLASS_PANE, MiningHandlers.pickaxe(3000, 7), MiningBlockClassification.gemstoneBlock()),
    GEMSTONE_TOPAZ(Material.YELLOW_STAINED_GLASS, MiningHandlers.pickaxe(3500, 8), MiningBlockClassification.gemstoneBlock()),
    GEMSTONE_TOPAZ_SHARD(Material.YELLOW_STAINED_GLASS_PANE, MiningHandlers.pickaxe(3500, 8), MiningBlockClassification.gemstoneBlock()),
    GEMSTONE_ONYX(Material.BLACK_STAINED_GLASS, MiningHandlers.pickaxe(4000, 9), MiningBlockClassification.gemstoneBlock()),
    GEMSTONE_ONYX_SHARD(Material.BLACK_STAINED_GLASS_PANE, MiningHandlers.pickaxe(4000, 9), MiningBlockClassification.gemstoneBlock()),
    GEMSTONE_AQUAMARINE(Material.BLUE_STAINED_GLASS, MiningHandlers.pickaxe(4000, 9), MiningBlockClassification.gemstoneBlock()),
    GEMSTONE_AQUAMARINE_SHARD(Material.BLUE_STAINED_GLASS_PANE, MiningHandlers.pickaxe(4000, 9), MiningBlockClassification.gemstoneBlock()),
    GEMSTONE_CITRINE(Material.BROWN_STAINED_GLASS, MiningHandlers.pickaxe(4000, 9), MiningBlockClassification.gemstoneBlock()),
    GEMSTONE_CITRINE_SHARD(Material.BROWN_STAINED_GLASS_PANE, MiningHandlers.pickaxe(4000, 9), MiningBlockClassification.gemstoneBlock()),
    GEMSTONE_PERIDOT(Material.GREEN_STAINED_GLASS, MiningHandlers.pickaxe(4000, 9), MiningBlockClassification.gemstoneBlock()),
    GEMSTONE_PERIDOT_SHARD(Material.GREEN_STAINED_GLASS_PANE, MiningHandlers.pickaxe(4000, 9), MiningBlockClassification.gemstoneBlock()),
    ;

    private final Material material;
    private final SkyBlockMiningHandler miningHandler;
    private final MiningBlockClassification blockType;

    MineableBlock(Material material, SkyBlockMiningHandler miningHandler, MiningBlockClassification blockType) {
        this.material = material;
        this.miningHandler = miningHandler;
        this.blockType = blockType;
    }

    /**
     * Get block strength from the handler (backwards compatibility).
     */
    public double getStrength() {
        return miningHandler.getStrength();
    }

    /**
     * Get mining power requirement from the handler (backwards compatibility).
     */
    public int getMiningPowerRequirement() {
        return miningHandler.getMiningPowerRequirement();
    }

    public boolean isDwarvenMetal() {
        return blockType.specificBlockFortune() == ItemStatistic.DWARVEN_METAL_FORTUNE;
    }

    public boolean isOre() {
        return blockType.specificBlockFortune() == ItemStatistic.ORE_FORTUNE;
    }

    public boolean isGemstone() {
        return blockType.specificBlockFortune() == ItemStatistic.GEMSTONE_FORTUNE;
    }

    public boolean isMithril() {
        return name().startsWith("MITHRIL");
    }

    /**
     * Whether the block belongs to the mining skill, as opposed to farming or foraging.
     */
    public boolean isMiningBlock() {
        return blockType.baseSkillFortune() == ItemStatistic.MINING_FORTUNE;
    }

    /** The least and most experience an ore drops, as in vanilla. */
    public int[] getExperienceRange() {
        return switch (this) {
            case ORE_COAL -> new int[]{0, 2};
            case ORE_REDSTONE -> new int[]{1, 5};
            case ORE_LAPIS, ORE_QUARTZ -> new int[]{2, 5};
            case ORE_DIAMOND, ORE_EMERALD -> new int[]{3, 7};
            default -> new int[]{0, 0};
        };
    }

    public int getMithrilPowder() {
        return switch (this) {
            case MITHRIL_WEAK, MITHRIL_WEAK2 -> 1;
            case MITHRIL_MEDIUM, MITHRIL_MEDIUM2, MITHRIL_MEDIUM3 -> 2;
            case MITHRIL_STRONG -> 5;
            default -> 0;
        };
    }

    public String getDisplayName() {
        if (isDwarvenMetal()) return StringUtility.toNormalCase(name().split("_")[0]);
        if (isGemstone()) return StringUtility.toNormalCase(name().split("_")[1]) + " Gemstone";
        return StringUtility.toNormalCase(material.key().value());
    }

    public static SkyBlockItem asBrokenItem(Material material) {
        return material == Material.LAPIS_ORE
                ? new SkyBlockItem(ItemType.LAPIS_LAZULI_ORE)
                : new SkyBlockItem(material);
    }

    /** Planted carrots, potatoes and cocoa beans are blocks with another name than the item they grow. */
    public static @Nullable Material materialOf(Block block) {
        if (block.compare(Block.CARROTS)) return Material.CARROT;
        if (block.compare(Block.POTATOES)) return Material.POTATO;
        if (block.compare(Block.COCOA)) return Material.COCOA_BEANS;
        return Material.fromKey(block.key());
    }

    public static @Nullable MineableBlock get(Block block) {
        return get(materialOf(block));
    }

    public static @Nullable MineableBlock get(@Nullable Material material) {
        for (MineableBlock mineableBlock : values()) {
            if (mineableBlock.getMaterial() == material)
                return mineableBlock;
        }
        return null;
    }
}
