package net.swofty.type.backwaterbayou.gui;

import net.minestom.server.inventory.InventoryType;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.BayouSeaCreatures;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureProfile;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;

import java.util.ArrayList;
import java.util.List;

public class GUIBayouSeaCreatures extends StatelessView {
    private static final List<Entry> ENTRIES = List.of(
        new Entry(BayouSeaCreatures.DUMPSTER_DIVER, Rarity.UNCOMMON, "Everybody was dumpster divin'!",
            "f5c5eb5ee072c06580986d12a029e28010c1290875534810c53140bc76dabfeb"),
        new Entry(BayouSeaCreatures.TRASH_GOBBLER, Rarity.COMMON, "Yummers!",
            "18ae7046da98dcb33f3ed42f1dc41d08ac8dfa5db3a3860de5b1b5c056804187"),
        new Entry(BayouSeaCreatures.BANSHEE, Rarity.RARE, "Scream, scream, let it all out!",
            "30ccc3c9a06de657b98f881e23a57ecaeb252c364ddb7b92564f5ed2b8087e3b"),
        new Entry(BayouSeaCreatures.BAYOU_SLUDGE, Rarity.EPIC, "Swampy swampy swamp.",
            "895aeec6b842ada8669f846d65bc49762597824ab944f22f45bf3bbb941abe6c"),
        new Entry(BayouSeaCreatures.ALLIGATOR, Rarity.LEGENDARY,
            "Just because he has thick skin doesn't mean he doesn't get sad sometimes..",
            "5cf6abfbc778b1fac0d6db161e74438a1b468323b6f93fa4d650e42cd0f5802a"),
        new Entry(BayouSeaCreatures.TITANOBOA, Rarity.MYTHIC, "Yet another great reason to keep away from the Backwater Bayou.",
            "645f2c0bbfe3b8b19b7452072db69a5f59da38ff61415545156e5701e1be756d"));

    private record Entry(SeaCreatureProfile creature, Rarity rarity, String description, String texture) {
    }

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Bayou Sea Creatures", InventoryType.CHEST_4_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 31);

        int slot = 10;
        for (Entry entry : ENTRIES) {
            SeaCreatureProfile creature = entry.creature();
            List<Text> lore = new ArrayList<>(Text.of("<7><wrap:34>{}</wrap>", entry.description()).lines());
            lore.add(Text.empty());
            lore.add(Text.of("<7>Health: <c>{:,}", (long) creature.health()));
            lore.add(Text.of("<7>Damage: <c>{:,}", (long) creature.damage()));
            lore.add(Text.of("<7>Fishing XP: <3>{:,}", creature.fishingXpReward()));
            lore.add(Text.empty());
            lore.add(Text.of("<7>Drops:"));
            for (SkyBlockLootTable.LootRecord drop : creature.lootTable().getLootTable()) {
                lore.add(Text.of("<8> ■ <color:{}>{} <8>x{} <8>(<a>{}%<8>)", drop.getItemType().rarity.getColor(),
                    drop.getItemType().getDisplayName(), drop.getAmount(), formatChance(drop.getChancePercent())));
            }
            lore.add(Text.empty());
            lore.add(Text.of("<color:{}><l>{} SEA CREATURE", entry.rarity().getColor(), entry.rarity().name()));
            layout.slot(slot++, ItemStacks.head(entry.texture(), Text.of("<7>[Lvl {}] <color:{}>{}",
                creature.level(), entry.rarity().getColor(), creature.displayName()), lore));
        }
    }

    private static String formatChance(double chance) {
        return chance >= 0.1 ? StringUtility.decimalify(chance, 1)
            : new java.math.BigDecimal(String.valueOf(chance)).toPlainString();
    }
}
