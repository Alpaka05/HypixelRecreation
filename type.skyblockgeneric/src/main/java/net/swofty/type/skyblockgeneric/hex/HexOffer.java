package net.swofty.type.skyblockgeneric.hex;

import lombok.Builder;
import lombok.Singular;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent.UpgradeRequirement;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * One upgrade The Hex lists for an item.
 *
 * @param requirements coins and essence, which {@code application} charges together with the levels; only the
 *                     ingredients are taken by The Hex itself
 * @param blocked      why the upgrade cannot be bought even if the player could afford it
 */
@Builder
public record HexOffer(
        ItemStack icon,
        Text name,
        List<Text> description,
        int levels,
        @Singular List<HexIngredient> ingredients,
        @Singular List<UpgradeRequirement> requirements,
        String action,
        @Nullable Text blocked,
        Application application
) {
    @FunctionalInterface
    public interface Application {
        /** Charges the player and returns the upgraded item, or null if nothing was charged or changed. */
        @Nullable SkyBlockItem apply(SkyBlockPlayer player, SkyBlockItem item);
    }
}
