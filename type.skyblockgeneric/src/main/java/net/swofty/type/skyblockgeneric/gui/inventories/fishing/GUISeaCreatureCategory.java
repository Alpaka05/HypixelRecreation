package net.swofty.type.skyblockgeneric.gui.inventories.fishing;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureProfile;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureSpawner;
import net.swofty.type.skyblockgeneric.fishing.registry.SeaCreatureDefinition;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GUISeaCreatureCategory extends StatelessView {
    private static final int[] SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34
    };

    private final SeaCreatureCategory category;

    public GUISeaCreatureCategory(SeaCreatureCategory category) {
        this.category = category;
    }

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>(category.getTitle() + " Sea Creatures", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        for (int slot : SLOTS) {
            layout.slot(slot, ItemStack.AIR.builder());
        }
        Components.close(layout, 49);
        Components.back(layout, 48, ctx);
        layout.slot(4, category.icon(false));

        Map<SeaCreatureDefinition, Double> creatures = category.creatures();
        double totalWeight = creatures.values().stream().mapToDouble(Double::doubleValue).sum();
        List<SeaCreatureDefinition> sorted = creatures.keySet().stream()
                .filter(definition -> SeaCreatureSpawner.canSpawn(definition.id()))
                .sorted(Comparator.comparingInt(SeaCreatureDefinition::requiredFishingLevel))
                .limit(SLOTS.length)
                .toList();

        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        for (int i = 0; i < sorted.size(); i++) {
            SeaCreatureDefinition definition = sorted.get(i);
            layout.slot(SLOTS[i], icon(player, definition, creatures.get(definition), totalWeight));
        }
    }

    private ItemStack.Builder icon(SkyBlockPlayer player, SeaCreatureDefinition definition, double weight, double totalWeight) {
        SeaCreatureProfile profile = SeaCreatureSpawner.getProfile(definition.id());
        Text name = Text.of("<7>[Lvl {}] {} (<color:{}><l>{}</l><7>)", profile.level(), profile.displayName(),
                profile.rarity().getColor(), profile.rarity().name());

        List<Text> lore = new ArrayList<>();
        lore.add(Text.parse(profile.mobTypes().stream()
                .map(MobType::getFullDisplayName).map(Text::serialize)
                .collect(Collectors.joining("<7>, "))));
        lore.add(Text.empty());
        lore.add(Text.of("<7>Fishing Skill: <a>{}", definition.requiredFishingLevel()));
        if (definition.fixedChance() > 0) {
            lore.add(Text.of("<7>Spawn Chance: <a>{}%", StringUtility.decimalify(definition.fixedChance(), 2)));
        } else if (category == SeaCreatureCategory.SPECIAL) {
            lore.add(Text.of("<7>Spawn Weight: <a>{}", (int) weight));
        } else {
            lore.add(Text.of("<7>Spawn Chance: <a>{}% <8>({} Weight)",
                    StringUtility.decimalify(weight / totalWeight * 100D, 2), (int) weight));
        }
        lore.add(Text.empty());
        lore.add(Text.of("<7>Categories:"));
        lore.add(Text.parse("<7>- Liquid: " + (definition.hasTag("LAVA") ? "<c>Lava" : "<b>Water")));
        lore.add(Text.parse("<7>- Island: " + category.getIsland()));
        if (category.getSpecial() != null) lore.add(Text.parse("<7>- Special: " + category.getSpecial()));
        if (definition.requiredBaitId() != null) {
            lore.add(Text.empty());
            lore.add(Text.of("<7>Special Requirements:"));
            lore.add(Text.of("<7>- <f>{}", ItemType.valueOf(definition.requiredBaitId()).getDisplayName()));
        }
        lore.add(Text.empty());
        lore.add(Text.of("<7>Kills: <b>{:,}", player.getBestiaryData().getAmount(profile.id())));

        return profile.headTexture() == null
                ? ItemStacks.item(Material.FISHING_ROD, 1, name, lore)
                : ItemStacks.head(profile.headTexture(), name, lore);
    }
}
