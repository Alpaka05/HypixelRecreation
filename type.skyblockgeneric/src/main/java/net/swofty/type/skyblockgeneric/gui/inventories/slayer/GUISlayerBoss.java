package net.swofty.type.skyblockgeneric.gui.inventories.slayer;

import java.util.ArrayList;
import java.util.List;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSlayer;
import net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.recipe.GUIRecipeCategory;
import net.swofty.type.skyblockgeneric.item.crafting.SkyBlockRecipe;
import net.swofty.type.skyblockgeneric.slayer.SlayerDefinition;
import net.swofty.type.skyblockgeneric.slayer.SlayerFormat;
import net.swofty.type.skyblockgeneric.slayer.SlayerRegistry;
import net.swofty.type.skyblockgeneric.slayer.SlayerService;
import net.swofty.type.skyblockgeneric.slayer.SlayerTier;
import net.swofty.type.skyblockgeneric.slayer.SlayerTierDefinition;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** One boss: its tiers, level rewards, drops and recipes. */
public class GUISlayerBoss extends StatelessView {
    private static final int FIRST_TIER_SLOT = 11;

    private final SlayerType type;

    public GUISlayerBoss(SlayerType type) {
        this.type = type;
    }

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>(type.displayName(), InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 49);
        Components.back(layout, 48, ctx);

        SlayerDefinition definition = SlayerRegistry.get(type);
        if (definition == null) {
            return;
        }

        definition.tiers().forEach((tier, tierDefinition) ->
            layout.slot(FIRST_TIER_SLOT + tier.ordinal(),
                (s, c) -> tierItem((SkyBlockPlayer) c.player(), definition, tierDefinition),
                (click, c) -> {
                    SkyBlockPlayer player = (SkyBlockPlayer) c.player();
                    String missing = SlayerService.missingRequirement(player, definition, tier);
                    if (missing != null) {
                        player.sendMessage("<c>{}", missing);
                        return;
                    }
                    c.push(new GUISlayerConfirm(type, tier));
                }));

        layout.slot(29, (s, c) -> levelsItem((SkyBlockPlayer) c.player(), definition),
            (click, c) -> c.push(new GUISlayerLevels(type)));
        layout.slot(31, (s, c) -> dropsItem(definition), (click, c) -> c.push(new GUISlayerDrops(type)));

        SkyBlockRecipe.RecipeType recipes = SkyBlockRecipe.RecipeType.valueOf(type.name());
        layout.slot(33, ItemStacks.item(Material.BOOK, Text.of("<a>Slayer Recipes"), List.of(
            Text.of("<8>{}", type.displayName()),
            Text.empty(),
            Text.of("<7>Unlock recipes and collect rare"),
            Text.of("<7>drops in order to craft powerful"),
            Text.of("<7>items."),
            Text.empty(),
            Text.of("<e>Click to view recipes!")
        )), (click, c) -> c.push(new GUIRecipeCategory(recipes),
            GUIRecipeCategory.createInitialState((SkyBlockPlayer) c.player(), recipes)));
    }

    private ItemStack.Builder tierItem(SkyBlockPlayer player, SlayerDefinition definition, SlayerTierDefinition tier) {
        List<Text> lore = new ArrayList<>();
        lore.add(Text.of("<8>{}", tier.tier().difficulty()));
        lore.add(Text.empty());
        String missing = SlayerService.missingRequirement(player, definition, tier.tier());
        if (missing == null) {
            lore.add(Text.of("<7>Health: <c>{}❤", SlayerFormat.commas(Math.round(tier.bossHealth()))));
            lore.add(Text.of("<7>Damage: <c>{} <7>per second", SlayerFormat.commas(Math.round(tier.bossDamage()))));
            lore.add(Text.empty());
            lore.add(Text.of("<7>Reward: <d>{} {} Slayer XP", SlayerFormat.commas(tier.slayerXp()), type.categoryName()));
            lore.add(Text.of("<8>  + Boss drops"));
            lore.add(Text.empty());
            lore.add(Text.of("<7>Cost to start: <6>{} coins", SlayerFormat.commas(SlayerService.questCost(player, tier))));
            lore.add(Text.empty());
            lore.add(Text.of("<e>Click to slay!"));
        } else {
            lore.add(Text.of("<c>{}", missing));
        }
        SlayerTier number = tier.tier();
        return ItemStacks.item(type.menuMaterial(), number.number(),
            Text.of(number.colourTag() + "{} {}", type.displayName(), number.numeral()), lore);
    }

    private ItemStack.Builder levelsItem(SkyBlockPlayer player, SlayerDefinition definition) {
        DatapointSlayer.SlayerProgress progress = player.getSlayerData().progress(type);
        int level = definition.levelForXp(progress.getXp());
        Integer next = definition.xpForLevel(level + 1);
        List<Text> lore = new ArrayList<>(List.of(
            Text.of("<8>{} Slayer LVL {}", type.categoryName(), level),
            Text.empty(),
            Text.of("<5>1. <7>Kill boss to get XP"),
            Text.of("<5>2. <7>Gain LVL from XP"),
            Text.of("<5>3. <7>Unlock rewards per LVL"),
            Text.empty(),
            Text.of("<7>Current LVL: <e>{}", level)
        ));
        if (next != null) {
            lore.add(Text.empty());
            lore.add(Text.of("<7>{} Slayer XP to LVL {}:", type.categoryName(), level + 1));
            lore.add(GUISlayerLevels.progressLine(progress.getXp(), next));
        }
        lore.add(Text.empty());
        lore.add(Text.of("<e>Click to view levels!"));
        return ItemStacks.item(Material.GOLD_BLOCK, Text.of("<5>Boss Leveling Rewards"), lore);
    }

    private ItemStack.Builder dropsItem(SlayerDefinition definition) {
        Text token = definition.tiers().values().stream()
            .flatMap(tier -> tier.tokenItem().stream())
            .findFirst()
            .map(item -> Text.of("<a>{}", item.getDisplayName()))
            .orElse(Text.empty());
        return ItemStacks.item(Material.GOLD_NUGGET, Text.of("<6>Boss Drops"), List.of(
            Text.of("<8>{}", type.displayName()),
            Text.empty(),
            Text.of("<7>Usually, the boss will drop"),
            Text.of("{} <7>which", token),
            Text.of("<7>are used for slayer crafts."),
            Text.empty(),
            Text.of("<7>If you're lucky, you may get"),
            Text.of("<7>one out of <d>{} <7>possible", definition.drops().size()),
            Text.of("<7>drops from this boss!"),
            Text.empty(),
            Text.of("<e>Click to view drops!")
        ));
    }
}
