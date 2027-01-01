package net.swofty.type.skyblockgeneric.item.components;

import lombok.Getter;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;

import net.swofty.type.skyblockgeneric.item.handlers.lore.LoreConfig;

import java.util.List;

public class RuneComponent extends SkyBlockItemComponent {
    public static final int MAX_LEVEL = 3;
    private static final int LORE_WIDTH = 36;

    @Getter
    private final int requiredLevel;
    @Getter
    private final String color;
    @Getter
    private final String skullTexture;
    @Getter
    private final RuneableComponent.RuneApplicableTo applicableTo;

    public RuneComponent(int requiredLevel, String color, String applicableTo, String skullTexture) {
        this.requiredLevel = requiredLevel;
        this.color = color;
        this.applicableTo = RuneableComponent.RuneApplicableTo.valueOf(applicableTo);
        this.skullTexture = skullTexture;

        addInheritedComponent(new ExtraRarityComponent("COSMETIC"));
        addInheritedComponent(new TrackedUniqueComponent());
        addInheritedComponent(new ExtraUnderNameComponent(getExtraDisplay()));
        addInheritedComponent(new SkullHeadComponent((item) -> skullTexture));
        addInheritedComponent(new LoreUpdateComponent(new LoreConfig((item, _) ->
                usage(item.getAttributeHandler().getRuneLevel()), null, LoreConfig.LoreConfigLocation.AFTER_ABILITY), false));
    }

    private List<String> usage(int level) {
        String items = applicableTo.name().toLowerCase().replace('_', ' ');
        return StringUtility.splitByWordAndLength("Apply this rune to " + items
                + (level < MAX_LEVEL ? " or fuse two together" : "") + " at the Runic Pedestal!", LORE_WIDTH);
    }

    private List<String> getExtraDisplay() {
        return List.of(
                "<8>Requires level " + requiredLevel,
                StringUtility.toNormalCase(applicableTo.name())
        );
    }

    public String getDisplayName(ItemType type, int level) {
        return getColor() + "◆ " + StringUtility.toNormalCase(type.toString())
                + " " + StringUtility.getAsRomanNumeral(level);
    }
}
