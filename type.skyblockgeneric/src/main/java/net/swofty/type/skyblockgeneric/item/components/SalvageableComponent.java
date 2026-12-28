package net.swofty.type.skyblockgeneric.item.components;

import lombok.Getter;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;

import java.util.List;

@Getter
public class SalvageableComponent extends SkyBlockItemComponent {
    private final List<UpgradesComponent.UpgradeRequirement> rewards;

    public SalvageableComponent(List<UpgradesComponent.UpgradeRequirement> rewards) {
        this.rewards = List.copyOf(rewards);
    }
}
