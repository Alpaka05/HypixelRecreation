package net.swofty.type.skyblockgeneric.data;

import net.minestom.server.MinecraftServer;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointMuseum;
import net.swofty.type.skyblockgeneric.item.ConfigurableSkyBlockItem;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MuseumMilestoneTest {
    private static final List<ItemType> ARMOR_SET = List.of(ItemType.LAPIS_ARMOR_HELMET, ItemType.LAPIS_ARMOR_CHESTPLATE,
            ItemType.LAPIS_ARMOR_LEGGINGS, ItemType.LAPIS_ARMOR_BOOTS);

    @Test
    void everyHundredDonationXpAreAMilestoneAndArmorSetsCountOnce() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        Map<ItemType, ConfigurableSkyBlockItem> originals = new HashMap<>();
        for (ItemType type : donations()) {
            originals.put(type, ConfigurableSkyBlockItem.getFromID(type.name()));
            ItemConfigParser.parseItem(Map.of("id", type.name(), "material", "stone", "components",
                    List.of(Map.of("id", "MUSEUM", "museum_category", "SPECIAL", "donation_xp", 60)))).register();
        }
        try {
            DatapointMuseum.MuseumData museum = new DatapointMuseum.MuseumData();
            ARMOR_SET.forEach(type -> museum.getCurrentlyInMuseum().add(new SkyBlockItem(type)));
            assertEquals(0, museum.getMilestone());

            museum.getPreviouslyInMuseum().add(new SkyBlockItem(ItemType.ANCIENT_ROSE));
            assertEquals(1, museum.getMilestone());
        } finally {
            originals.forEach((type, original) -> {
                if (original != null) original.register();
                else new ConfigurableSkyBlockItem(type.name(), type.material, List.of(), Map.of()).register();
            });
        }
    }

    private static List<ItemType> donations() {
        return Stream.concat(ARMOR_SET.stream(), Stream.of(ItemType.ANCIENT_ROSE)).toList();
    }
}
