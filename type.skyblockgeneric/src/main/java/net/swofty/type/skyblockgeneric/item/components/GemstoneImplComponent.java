package net.swofty.type.skyblockgeneric.item.components;

import lombok.Getter;
import net.swofty.commons.StringUtility;
import net.swofty.type.skyblockgeneric.gems.GemRarity;
import net.swofty.type.skyblockgeneric.gems.Gemstone;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;

import java.util.ArrayList;
import java.util.List;

public class GemstoneImplComponent extends SkyBlockItemComponent {
    @Getter
    private final GemRarity gemRarity;
    @Getter
    private final Gemstone gemstone;

    public GemstoneImplComponent(GemRarity gemRarity, Gemstone gemstone, String skullTexture) {
        this.gemRarity = gemRarity;
        this.gemstone = gemstone;
        addInheritedComponent(new SkullHeadComponent((item) -> {
            return skullTexture;
        }));
        addInheritedComponent(new LoreUpdateComponent(getLore(), false));
        addInheritedComponent(new ExtraRarityComponent("GEMSTONE"));
    }

    private List<String> getLore() {
        String coloredName = "<color:" + gemstone.getColor().asHexString() + ">" + StringUtility.toNormalCase(gemstone.name());
        List<String> lore = new ArrayList<>(gemRarity == GemRarity.ROUGH
                ? getOrigin()
                : gemRarity.getDescription().stream().map(line -> line.replace("{GEM}", coloredName)).toList());
        lore.add("");
        lore.add("<7>Some say that when <e>harnessed");
        lore.add("<e>properly<7>, it can give its owner extra");
        lore.add("<stat:" + gemstone.getCorrespondingStatistic().name().toLowerCase() + ">" + getChiselHint());
        return lore;
    }

    private List<String> getOrigin() {
        return switch (gemstone) {
            case ONYX, CITRINE, AQUAMARINE, PERIDOT ->
                    List.of("<7>Mined from the cold depths of the", "<b>Glacite Tunnels<7>.");
            case OPAL -> List.of("<7>Found sprinkled around the", "<c>Crimson Isle<7>.");
            default -> List.of("<7>Harvested from the plentiful", "<7>gemstone veins in the <5>Crystal", "<5>Hollows<7>.");
        };
    }

    private String getChiselHint() {
        return switch (gemstone) {
            case ONYX -> "<7>; others say it might give <e>bonus treasures<7>.";
            case CITRINE -> "<7>; others say it might <e>highlight treasures<7>.";
            case AQUAMARINE -> "<7>; others say it might grant an <e>additional charge<7>.";
            case PERIDOT -> "<7>; others say it might give bonus <f>Fossil Essence<7>.";
            default -> "<7>.";
        };
    }
}
