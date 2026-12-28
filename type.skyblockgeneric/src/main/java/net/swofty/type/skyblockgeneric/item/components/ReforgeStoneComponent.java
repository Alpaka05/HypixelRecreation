package net.swofty.type.skyblockgeneric.item.components;

import lombok.Getter;
import net.swofty.commons.skyblock.item.reforge.Reforge;
import net.swofty.commons.skyblock.item.reforge.ReforgeLoader;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;
import net.swofty.type.skyblockgeneric.item.handlers.anvilcombine.AnvilCombineHandler;
import net.swofty.type.skyblockgeneric.item.handlers.anvilcombine.AnvilCombineRegistry;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeService;
import org.jetbrains.annotations.Nullable;

/**
 * Makes a reforge stone applicable in the regular Anvil.
 */
@Getter
public class ReforgeStoneComponent extends SkyBlockItemComponent {
    private final String reforgeId;
    private final int cost;
    private final int miningLevel;

    public ReforgeStoneComponent(String reforgeId, int cost, int miningLevel) {
        this.reforgeId = reforgeId;
        this.cost = cost;
        this.miningLevel = miningLevel;
        String handlerId = "REFORGE_STONE:" + reforgeId;

        AnvilCombineRegistry.register(handlerId, new AnvilCombineHandler(
                (upgradeItem, _) -> upgradeItem.getAttributeHandler().setReforge(getReforge()),
                (_, upgradeItem, _) -> getReforge() != null && ReforgeService.isApplicable(getReforge(), upgradeItem),
                (_, _, _) -> 0,
                (player, _, _) -> ReforgeService.payStone(player, this)
        ));

        addInheritedComponent(new ExtraUnderNameComponent("Reforge Stone"));
        addInheritedComponent(new AnvilCombinableComponent(handlerId));
        addInheritedComponent(new ExtraRarityComponent("REFORGE STONE"));
    }

    public @Nullable Reforge getReforge() {
        return ReforgeLoader.getReforge(reforgeId);
    }
}
