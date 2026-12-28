package net.swofty.type.skyblockgeneric.item.components;

import net.swofty.type.skyblockgeneric.item.ItemQuantifiable;
import java.util.Map;
import java.util.HashMap;
import lombok.Getter;
import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributeMinionData;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;
import net.swofty.type.skyblockgeneric.item.crafting.ShapedRecipe;
import net.swofty.type.skyblockgeneric.item.crafting.SkyBlockRecipe;
import net.swofty.type.skyblockgeneric.item.handlers.lore.LoreConfig;
import net.swofty.type.skyblockgeneric.minion.MinionIngredient;
import net.swofty.type.skyblockgeneric.minion.MinionRecipe;
import net.swofty.type.skyblockgeneric.minion.MinionRegistry;
import net.swofty.type.skyblockgeneric.minion.SkyBlockMinion;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Getter
public class MinionComponent extends SkyBlockItemComponent {
    private MinionRegistry minionRegistry;
    private ItemType baseItem;

    public MinionComponent(String minionType, String baseItem,
                           boolean isByDefaultCraftable, List<MinionIngredient> ingredients) {
        this(minionType, baseItem, isByDefaultCraftable, ingredients, Map.of());
    }

    /**
     * @param grids nine ingredients for every tier that is not simply surrounded by one material, MINION:8 is the
     *              minion itself at tier 8
     */
    public MinionComponent(String minionType, String baseItem, boolean isByDefaultCraftable,
                           List<MinionIngredient> ingredients, Map<Integer, List<String>> grids) {
        this.minionRegistry = MinionRegistry.valueOf(minionType);
        this.baseItem = ItemType.get(baseItem);

        addInheritedComponent(new SkullHeadComponent((item -> {
            int tier = item.getAttributeHandler().getMinionData().tier();

            return minionRegistry.asSkyBlockMinion().getTiers().get(tier - 1).texture();
        })));
        addInheritedComponent(new PlaceEventComponent("minion"));
        addInheritedComponent(new TrackedUniqueComponent());
        addInheritedComponent(new LoreUpdateComponent(
                new LoreConfig((item, player) -> {
                    boolean mithrilInfusion = item.getAttributeHandler().isMithrilInfused();

                    int percentageSpeed = 0;
                    if (mithrilInfusion)
                        percentageSpeed += 10;

                    return getLore(item, percentageSpeed);
                }, (item, player) -> Text.of("<9>{} {:roman}", getMinionRegistry().getDisplay(),
                        item.getAttributeHandler().getMinionData().tier()).serialize()), true
        ));

        List<SkyBlockRecipe<?>> toReturn = new ArrayList<>();

        getMinionRegistry().asSkyBlockMinion().getTiers().forEach(tier -> {
            if (!tier.craftable()) return; // Skip non-craftable tiers

            List<String> pattern = new ArrayList<>(Arrays.asList(
                    "AAA",
                    "ABA",
                    "AAA"
            ));

            SkyBlockItem item = new SkyBlockItem(getMinionRegistry().getItemType());
            item.getAttributeHandler().setMinionData(new ItemAttributeMinionData.MinionData(tier.tier(), 0));

            if (grids.containsKey(tier.tier())) {
                toReturn.add(gridRecipe(item, grids.get(tier.tier())));
                return;
            }

            ShapedRecipe recipe = new ShapedRecipe(
                    SkyBlockRecipe.RecipeType.MINION,
                    item,
                    MinionRecipe.fromNumber(tier.tier() - 1).getRecipeFunction().apply(new MinionRecipe.MinionRecipeData(
                            ingredients,
                            this.baseItem,
                            getMinionRegistry().getItemType()
                    )),
                    pattern
            );
            recipe.addExtraRequirement('B', (minionItem) -> {
                if (minionItem.hasComponent(MinionComponent.class))
                    return minionItem.getAttributeHandler().getMinionData().tier() == Math.max(1, tier.tier() - 1);
                return true;
            });

            toReturn.add(recipe);
        });

        addInheritedComponent(new CraftableComponent(toReturn.toArray(new SkyBlockRecipe[0]), isByDefaultCraftable));
    }

    private ShapedRecipe gridRecipe(SkyBlockItem result, List<String> grid) {
        Map<Character, ItemQuantifiable> ingredients = new HashMap<>();
        Map<Character, Integer> minionTiers = new HashMap<>();
        for (int slot = 0; slot < grid.size(); slot++) {
            char symbol = (char) ('A' + slot);
            String[] ingredient = grid.get(slot).split(":");
            int number = Integer.parseInt(ingredient[1]);
            if (ingredient[0].equals("MINION")) {
                SkyBlockItem minion = new SkyBlockItem(getMinionRegistry().getItemType());
                minion.getAttributeHandler().setMinionData(new ItemAttributeMinionData.MinionData(number, 0));
                ingredients.put(symbol, new ItemQuantifiable(minion, 1));
                minionTiers.put(symbol, number);
            } else {
                ingredients.put(symbol, new ItemQuantifiable(ItemType.valueOf(ingredient[0]), number));
            }
        }

        ShapedRecipe recipe = new ShapedRecipe(SkyBlockRecipe.RecipeType.MINION, result, ingredients, List.of("ABC", "DEF", "GHI"));
        minionTiers.forEach((symbol, tier) -> recipe.addExtraRequirement(symbol,
                minion -> minion.getAttributeHandler().getMinionData().tier() == tier));
        return recipe;
    }

    public static List<String> getLore(SkyBlockItem item, int percentageSpeed) {
        MinionRegistry minionRegistry = item.getComponent(MinionComponent.class).getMinionRegistry();

        List<String> lore = new ArrayList<>(Arrays.asList(
                "<7>Place this minion and it will start",
                "<7>generating and mining " + StringUtility.toNormalCase(minionRegistry.name()) + "!",
                "<7>Requires an open area to place",
                "<7>" + StringUtility.toNormalCase(minionRegistry.name()) + ". Minions also work",
                "<7>you are offline!",
                ""
        ));

        SkyBlockMinion minion = item.getAttributeHandler().getMinionType().asSkyBlockMinion();
        ItemAttributeMinionData.MinionData data = item.getAttributeHandler().getMinionData();
        SkyBlockMinion.MinionTier tier = minion.getTiers().get(data.tier() - 1);

        double timeBetweenActions = tier.timeBetweenActions() / (1. + percentageSpeed/100.);

        final DecimalFormat formattter = new DecimalFormat("#.##");

        lore.add("<7>Time Between Actions: <a>" + formattter.format(timeBetweenActions) + "s");
        lore.add("<7>Max Storage: <e>" + tier.storage());
        lore.add("<7>Resources Generated: <b>" + data.generatedResources());

        lore.add(" ");
        lore.add("<9><l>RARE");
        return lore;
    }
}
