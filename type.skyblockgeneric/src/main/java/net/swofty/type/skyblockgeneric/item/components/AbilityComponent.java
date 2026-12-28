package net.swofty.type.skyblockgeneric.item.components;

import lombok.Getter;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityRegistry;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class AbilityComponent extends SkyBlockItemComponent {
    private static final Map<ItemType, String> WITHER_SCROLLS = new EnumMap<>(Map.of(
            ItemType.IMPLOSION_SCROLL, "IMPLOSION",
            ItemType.WITHER_SHIELD_SCROLL, "WITHER_SHIELD",
            ItemType.SHADOW_WARP_SCROLL, "SHADOW_WARP"));

    @Getter
    private final List<String> abilityIds;

    public AbilityComponent(List<String> abilityIds) {
        this.abilityIds = abilityIds;
    }

    /** Every ability of an item, including those that upgrades like the Etherwarp Conduit or Wither Scrolls added to it. */
    public static List<RegisteredAbility> of(SkyBlockItem item) {
        List<RegisteredAbility> abilities = new ArrayList<>();
        if (item.hasComponent(AbilityComponent.class)) {
            abilities.addAll(item.getComponent(AbilityComponent.class).getAbilities());
        }
        Map<ItemType, Integer> upgrades = item.getAttributeHandler().getAppliedUpgrades();
        if (upgrades.isEmpty()) return abilities;
        if (upgrades.containsKey(ItemType.ETHERWARP_CONDUIT)) abilities.add(AbilityRegistry.getAbility("ETHER_TRANSMISSION"));
        abilities.addAll(scrollAbilities(upgrades));
        return abilities;
    }

    /** The abilities a click casts: every Wither Scroll of the item, otherwise only the first matching ability. */
    public static List<RegisteredAbility> castBy(SkyBlockItem item, RegisteredAbility.AbilityActivation activation) {
        List<RegisteredAbility> scrolls = scrollAbilities(item.getAttributeHandler().getAppliedUpgrades());
        return of(item).stream()
                .filter(ability -> ability.getActivation() == activation)
                .limit(Math.max(1, scrolls.size()))
                .toList();
    }

    private static List<RegisteredAbility> scrollAbilities(Map<ItemType, Integer> upgrades) {
        List<String> scrolls = WITHER_SCROLLS.keySet().stream().filter(upgrades::containsKey).map(WITHER_SCROLLS::get).toList();
        return (scrolls.size() == WITHER_SCROLLS.size() ? List.of("WITHER_IMPACT") : scrolls).stream()
                .map(AbilityRegistry::getAbility)
                .toList();
    }

    public List<RegisteredAbility> getAbilities() {
        return abilityIds.stream()
                .map(AbilityRegistry::getAbility)
                .filter(Objects::nonNull)
                .toList();
    }

    public RegisteredAbility getAbility(RegisteredAbility.AbilityActivation type) {
        return getAbilities().stream()
                .filter(ability -> ability.getActivation() == type)
                .findFirst()
                .orElse(null);
    }
}