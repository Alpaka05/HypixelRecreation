package net.swofty.type.skyblockgeneric.item.components;

import lombok.Getter;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;

import org.jetbrains.annotations.Nullable;

import java.util.List;

@Getter
public class UpgradesComponent extends SkyBlockItemComponent {
    private final List<UpgradeLevel> levels;
    private final @Nullable Prestige prestige;

    public UpgradesComponent(List<UpgradeLevel> levels, @Nullable Prestige prestige) {
        this.levels = levels;
        this.prestige = prestige;
    }

    public record Prestige(
            ItemType item,
            List<UpgradeRequirement> requirements
    ) {}

    public record UpgradeLevel(
            int level,
            List<UpgradeRequirement> requirements
    ) {}

    public record UpgradeRequirement(
            RequirementType type,
            Object requirementData
    ) {
        public enum RequirementType {
            ESSENCE,
            ITEM,
            COINS
        }

        public record EssenceRequirement(
                String essence,
                int amount
        ) {}

        public record ItemRequirement(
                ItemType item,
                int amount
        ) {}
    }
}