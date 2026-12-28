package net.swofty.type.skyblockgeneric.gui.inventories.fishing;

import lombok.Getter;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.ServerType;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingRegistry;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingTableDefinition;
import net.swofty.type.skyblockgeneric.fishing.registry.SeaCreatureDefinition;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Predicate;

/** The pages of the Sea Creature Guide, filled from the catch tables. */
@Getter
public enum SeaCreatureCategory {
    BASIC(13, "Basic", "<a>Basic", null, Material.WATER_BUCKET, null, """
            <7>can be caught in the <a>Hub <7>and on
            <7>most other non-fishing islands."""),
    BAYOU(20, "Bayou", "<2>Bayou", null, Material.LILY_PAD, null, """
            <7>can be caught in the <2>Backwater
            <2>Bayou<7>."""),
    MOONGLADE_MARSH(22, "Moonglade Marsh", "<2>Moonglade Marsh", null, Material.SEA_PICKLE, null, """
            <7>can be caught on the <2>Moonglade
            <2>Marsh<7>."""),
    CRIMSON_ISLE(24, "Crimson Isle", "<c>Crimson Isle", null, Material.LAVA_BUCKET, null, """
            <7>can be caught on the <c>Crimson Isle<7>."""),
    WINTER(29, "Winter", "<f>Winter", null, Material.SNOW_BLOCK, null, """
            <7>can be caught on <c>Jerry's Workshop<7>."""),
    SPOOKY(30, "Spooky", "<6>Any Island", "<6>Spooky", Material.CARVED_PUMPKIN, null, """
            <7>can be caught during the <6>Spooky
            <6>Festival<7>."""),
    SHARK(31, "Shark", "<6>Any Island", "<b>Shark", Material.PLAYER_HEAD,
            "ea575977e6bd0c7add94e2d8fdcc2af77e36c44d6b4c67788862a94000be6399", """
            <7>can be caught during the <b>Fishing
            <b>Festival<7>."""),
    HOTSPOT(32, "Hotspot", "<6>Any Island", "<d>Hotspot", Material.PLAYER_HEAD,
            "de9b17db5c4cadef737e2fefb42a0123c32cbeaa1ca8932579eb2f05018612cd", """
            <7>can be caught in <d>Fishing Hotspots<7>."""),
    SPECIAL(33, "Special", "<a>Basic", null, Material.NAUTILUS_SHELL, null, """
            <7>can only be caught under certain
            <7>special conditions.""");

    private final int slot;
    private final String title;
    private final String island;
    private final @Nullable String special;
    private final Material material;
    private final @Nullable String texture;
    private final String description;

    SeaCreatureCategory(int slot, String title, String island, @Nullable String special, Material material,
                        @Nullable String texture, String description) {
        this.slot = slot;
        this.title = title;
        this.island = island;
        this.special = special;
        this.material = material;
        this.texture = texture;
        this.description = description;
    }

    public ItemStack.Builder icon(boolean clickable) {
        String text = "<a>" + title + " Sea Creatures\n<7>View all of the Sea Creatures that\n" + description
                + (clickable ? "\n\n<e>Click to view!" : "");
        return texture == null ? ItemStacks.item(material, text) : ItemStacks.head(texture, text);
    }

    /** The creatures of this page with their weights. */
    public Map<SeaCreatureDefinition, Double> creatures() {
        return switch (this) {
            case BASIC -> {
                Map<SeaCreatureDefinition, Double> creatures = ofTables(table -> table.id().equals("DEFAULT_WATER"));
                creatures.keySet().removeIf(SeaCreatureCategory::isSpecial);
                creatures.putAll(ofTables(table -> table.servers().contains(ServerType.SKYBLOCK_HUB)));
                yield creatures;
            }
            case BAYOU -> ofTables(table -> table.regions().contains("BACKWATER_BAYOU"));
            case MOONGLADE_MARSH -> ofTables(table -> table.servers().contains(ServerType.SKYBLOCK_GALATEA));
            case CRIMSON_ISLE -> ofTables(table -> table.regions().contains("CRIMSON_ISLE"));
            case WINTER -> ofTables(table -> table.servers().contains(ServerType.SKYBLOCK_JERRYS_WORKSHOP));
            case SPOOKY, SHARK, HOTSPOT -> {
                Map<SeaCreatureDefinition, Double> creatures = new LinkedHashMap<>();
                FishingRegistry.getSeaCreatures().stream().filter(creature -> creature.hasTag(name()))
                        .forEach(creature -> creatures.put(creature, creature.weight()));
                yield creatures;
            }
            case SPECIAL -> {
                Map<SeaCreatureDefinition, Double> creatures = ofTables(table -> table.id().equals("DEFAULT_WATER"));
                creatures.keySet().removeIf(creature -> !isSpecial(creature));
                FishingRegistry.getSeaCreatures().stream().filter(creature -> creature.fixedChance() > 0)
                        .forEach(creature -> creatures.put(creature, 0D));
                yield creatures;
            }
        };
    }

    private static boolean isSpecial(SeaCreatureDefinition creature) {
        return creature.fixedChance() > 0 || creature.hasTag("OASIS") || creature.hasTag("ABANDONED_QUARRY");
    }

    private static Map<SeaCreatureDefinition, Double> ofTables(Predicate<FishingTableDefinition> filter) {
        Map<SeaCreatureDefinition, Double> creatures = new LinkedHashMap<>();
        FishingRegistry.getTables().stream().filter(filter).flatMap(table -> table.seaCreatures().stream())
                .forEach(roll -> {
                    SeaCreatureDefinition definition = FishingRegistry.getSeaCreature(roll.seaCreatureId());
                    if (definition != null) creatures.put(definition, roll.chance());
                });
        return creatures;
    }
}
