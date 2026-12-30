package net.swofty.type.skyblockgeneric.community.project;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.item.GUIMaterial;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

/**
 * @param goal the contributions of all players together that complete the project
 */
public record CityProject(String id, String name, GUIMaterial icon, long goal, List<String> description,
                          List<Component> components, List<Bonus> bonuses) {

    /**
     * @param fame what the contribution itself earns, on top of the Fame the spent bits are worth
     */
    public record Component(String name, Map<ItemType, Integer> items, int bits, int fame) {
    }

    /** What a player gets for their own contributions, exactly one of the rewards is set. */
    public record Bonus(int contributions, @Nullable Shop shop, int discount, int headstartDays, @Nullable ItemType memento) {
        public Text display() {
            if (memento != null) return Text.of("<c>{}", memento.getDisplayName());
            if (shop != null) return Text.of("<6>{}% discount <7>at {}", discount, shop.name().toLowerCase().replace('_', ' '));
            return Text.of("{} day{} headstart <c>(not finished yet)", headstartDays, headstartDays == 1 ? "" : "s");
        }
    }

    public enum Shop {
        BUILDER,
        FARM_MERCHANT,
        BARTENDER,
        MADDOX,
        JAX
    }
}
