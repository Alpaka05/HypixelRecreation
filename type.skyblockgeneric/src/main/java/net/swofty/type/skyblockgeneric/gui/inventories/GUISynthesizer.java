package net.swofty.type.skyblockgeneric.gui.inventories;

import lombok.RequiredArgsConstructor;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

/** Every X, Y or Z placed in a Synthesizer raises one of its statistics by 1, which is stored on the necklace itself. */
@RequiredArgsConstructor
public class GUISynthesizer extends StatelessView {
    private static final int[] SLOTS = {11, 13, 15};
    private final SkyBlockItem synthesizer;

    public record Ingredient(ItemType item, ItemStatistic statistic, int maximum) {
        public int placed(SkyBlockItem synthesizer) {
            return synthesizer.getAttributeHandler().getExtraDynamicStatistics().getOverall(statistic).intValue();
        }
    }

    public static List<Ingredient> ingredients(ItemType synthesizer) {
        return switch (synthesizer) {
            case SYNTHESIZER_V1 -> List.of(new Ingredient(ItemType.X, ItemStatistic.HEALTH, 30));
            case SYNTHESIZER_V2 -> List.of(new Ingredient(ItemType.X, ItemStatistic.HEALTH, 30),
                    new Ingredient(ItemType.Y, ItemStatistic.DEFENSE, 30));
            case SYNTHESIZER_V3 -> List.of(new Ingredient(ItemType.X, ItemStatistic.HEALTH, 40),
                    new Ingredient(ItemType.Y, ItemStatistic.DEFENSE, 40),
                    new Ingredient(ItemType.Z, ItemStatistic.INTELLIGENCE, 60));
            default -> List.of();
        };
    }

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>(Text.literal(synthesizer.getDisplayName()), InventoryType.CHEST_3_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 22);
        List<Ingredient> ingredients = ingredients(synthesizer.getAttributeHandler().getPotentialType());
        for (int i = 0; i < ingredients.size(); i++) {
            Ingredient ingredient = ingredients.get(i);
            layout.slot(SLOTS[i], (_, _) -> ItemStacks.item(Material.PAPER, 1, """
                            <5>{}
                            <7>Current Bonus: <8>{}/{} {}

                            <e>Click to synthesize!""", ingredient.item().getDisplayName(), ingredient.placed(synthesizer),
                    ingredient.maximum(), ingredient.statistic().getCompleteDisplayName()),
                    (_, c) -> {
                        synthesize((SkyBlockPlayer) c.player(), synthesizer, ingredient);
                        c.session(DefaultState.class).refresh();
                    });
        }
    }

    public static void synthesize(SkyBlockPlayer player, SkyBlockItem synthesizer, Ingredient ingredient) {
        ItemStack held = player.getItemInMainHand();
        if (new SkyBlockItem(held).getAttributeHandler().getPotentialType()
                != synthesizer.getAttributeHandler().getPotentialType()) return;
        int amount = Math.min(player.getAmountInInventory(ingredient.item()),
                ingredient.maximum() - ingredient.placed(synthesizer));
        if (amount <= 0 || !player.removeItemFromPlayer(ingredient.item(), amount)) return;
        ItemStatistics statistics = synthesizer.getAttributeHandler().getExtraDynamicStatistics()
                .addBase(ingredient.statistic(), (double) amount);
        synthesizer.getAttributeHandler().setExtraDynamicStatistics(statistics);
        player.setItemInMainHand(synthesizer.getItemStack());
    }
}
