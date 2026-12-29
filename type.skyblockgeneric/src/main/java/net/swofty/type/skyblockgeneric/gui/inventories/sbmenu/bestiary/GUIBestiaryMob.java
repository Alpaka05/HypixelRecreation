package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.bestiary;

import lombok.RequiredArgsConstructor;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryFamily;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryRegistry;
import net.swofty.type.skyblockgeneric.entity.mob.BestiaryMob;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class GUIBestiaryMob extends StatelessView {

    private static final Map<Integer, int[]> SLOTS = Map.of(
            1, new int[]{22},
            2, new int[]{21, 23},
            3, new int[]{20, 22, 24},
            4, new int[]{19, 21, 23, 25},
            5, new int[]{20, 21, 22, 23, 24},
            6, new int[]{21, 22, 23, 30, 31, 32},
            7, new int[]{19, 20, 21, 22, 23, 24, 25}
    );

    private final BestiaryFamily family;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>(Text.of("{} ➜ {}", family.categoryName(), family.name()),
                InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 49);
        Components.back(layout, 48, ctx);
        GUIBestiary.overallProgress(layout);

        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        layout.slot(4, (_, _) -> ItemStacks.of(family.icon(),
                family.displayName(player.getBestiaryData().getTier(family)), BestiaryLore.family(player, family)));

        List<String> mobIds = family.mobIds();
        int[] slots = SLOTS.get(mobIds.size());
        for (int i = 0; i < mobIds.size(); i++) {
            String mobId = mobIds.get(i);
            BestiaryMob mob = BestiaryRegistry.mob(mobId);
            layout.slot(slots[i], (_, _) -> variant(player, mobId, mob));
        }
    }

    private ItemStack.Builder variant(SkyBlockPlayer player, String mobId, @Nullable BestiaryMob mob) {
        List<Text> lore = new ArrayList<>();
        if (mob != null) {
            OtherLoot otherLoot = mob.getOtherLoot();
            lore.add(BestiaryLore.mobTypes(mob));
            lore.add(Text.empty());
            lore.add(Text.of("<7>Mob Stats:"));
            lore.add(Text.of("<7>Health: <c>{}<glyph:stat_health>",
                    Math.round(mob.getBaseStatistics().getOverall(ItemStatistic.HEALTH).floatValue())));
            lore.add(Text.of("<7>Damage: <c>{}<glyph:stat_ability_damage>",
                    Math.round(mob.getBaseStatistics().getOverall(ItemStatistic.DAMAGE).floatValue())));
            lore.add(Text.of("<7>Coins per Kill: <6>{}", otherLoot.getCoinAmount()));
            lore.add(Text.of("<7>{} Exp: <3>{}", mob.getSkillCategory().asCategory().getName(), otherLoot.getSkillXPAmount()));
            lore.add(Text.of("<7>XP Orbs: <3>{}", otherLoot.getXpOrbAmount()));
            lore.add(Text.empty());
        }
        lore.add(Text.of("<7>Kills: <a>{:,}", player.getBestiaryData().getAmount(mobId)));
        lore.add(Text.of("<7>Deaths: <a>{:,}", player.getDeathData().getAmount(mobId)));
        if (mob == null) return ItemStacks.of(family.icon(), Text.of("<f>{}", family.name()), lore);

        SkyBlockLootTable lootTable = mob.getLootTable();
        Map<BestiaryDropRarity, List<SkyBlockLootTable.LootRecord>> lootByRarity = new EnumMap<>(BestiaryDropRarity.class);
        if (lootTable != null) {
            for (SkyBlockLootTable.LootRecord drop : lootTable.getLootTable()) {
                lootByRarity.computeIfAbsent(drop.getRarity(), _ -> new ArrayList<>()).add(drop);
            }
        }
        lootByRarity.forEach((rarity, drops) -> {
            lore.add(Text.empty());
            lore.add(rarity.displayName());
            for (SkyBlockLootTable.LootRecord drop : drops) {
                lore.add(rarity.showsChance()
                        ? Text.of(" <8>■ <f>{} <8>(<a>{}%<8>)", drop.getItemType().getDisplayName(), drop.getChancePercent())
                        : Text.of(" <8>■ <f>{}", drop.getItemType().getDisplayName()));
            }
        });
        return ItemStacks.of(mob.getGuiMaterial(), Text.of("<8>[<7>Lv{}<8>] <f>{}", mob.getLevel(), mob.getDisplayName()), lore);
    }
}
