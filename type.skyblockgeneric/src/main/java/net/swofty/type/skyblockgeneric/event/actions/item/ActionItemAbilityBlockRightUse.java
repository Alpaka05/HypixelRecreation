package net.swofty.type.skyblockgeneric.event.actions.item;

import lombok.SneakyThrows;
import net.minestom.server.entity.PlayerHand;
import net.minestom.server.event.player.PlayerBlockInteractEvent;
import net.minestom.server.instance.block.BlockFace;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AbilityComponent;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.Set;

public class ActionItemAbilityBlockRightUse implements HypixelEventClass {
    private static final Set<String> FLATTENED_BY_SHOVEL = Set.of("grass_block", "dirt", "coarse_dirt", "podzol",
            "mycelium", "rooted_dirt");
    private static final Set<String> TILLED_BY_HOE = Set.of("grass_block", "dirt", "coarse_dirt", "dirt_path",
            "rooted_dirt");

    @SneakyThrows
    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerBlockInteractEvent event) {
        // The client reports a click once for every hand that did nothing with it.
        if (event.getHand() != PlayerHand.MAIN) return;
        ItemStack itemStack = event.getPlayer().getItemInMainHand();
        SkyBlockItem item = new SkyBlockItem(itemStack);
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();

        if (item.hasComponent(AbilityComponent.class)) {
            AbilityComponent abilityComponent = item.getComponent(AbilityComponent.class);
            RegisteredAbility ability;
            ability = abilityComponent.getAbility(RegisteredAbility.AbilityActivation.RIGHT_CLICK_BLOCK);
            if (ability == null && consumesUseOnBlock(itemStack.material(), event)) {
                List<RegisteredAbility> abilities = player.isSneaking()
                        ? AbilityComponent.castBy(item, RegisteredAbility.AbilityActivation.SNEAK_RIGHT_CLICK) : List.of();
                if (abilities.isEmpty()) {
                    abilities = AbilityComponent.castBy(item, RegisteredAbility.AbilityActivation.RIGHT_CLICK);
                }
                ability = abilities.isEmpty() ? null : abilities.getFirst();
            }
            if (ability != null) {
                player.getAbilityHandler().cast(item, ability, event.getBlockPosition(), event.getBlockFace());
            }
        }
    }

    /**
     * The client flattens or tills these blocks, or tries to place the tripwire hook, on its own and then
     * never sends the item-use packet that {@link ActionItemAbilityRightUse} listens for.
     */
    private static boolean consumesUseOnBlock(Material material, PlayerBlockInteractEvent event) {
        if (material == Material.TRIPWIRE_HOOK) return true;
        if (event.getBlockFace() == BlockFace.BOTTOM) return false;
        Set<String> tillable = switch (material.key().value()) {
            case String name when name.endsWith("_shovel") -> FLATTENED_BY_SHOVEL;
            case String name when name.endsWith("_hoe") -> TILLED_BY_HOE;
            default -> Set.of();
        };
        return tillable.contains(event.getBlock().key().value())
                && event.getInstance().getBlock(event.getBlockPosition().add(0, 1, 0)).air();
    }
}
