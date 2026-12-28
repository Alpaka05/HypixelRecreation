package net.swofty.type.skyblockgeneric.event.actions.player.jump;

import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.GameMode;
import net.minestom.server.event.player.PlayerDisconnectEvent;
import net.minestom.server.event.player.PlayerMoveEvent;
import net.minestom.server.event.player.PlayerStartFlyingEvent;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Double Jump of Spider's, Tarantula and Primordial Boots. The client only reports a second jump in mid-air
 * as an attempt to fly, so wearers may fly until they try to.
 */
public class ActionArmorDoubleJump implements HypixelEventClass {
    private static final RegisteredAbility SPIDER = doubleJump(50);
    private static final RegisteredAbility TARANTULA = doubleJump(40);
    private static final RegisteredAbility PRIMORDIAL = doubleJump(20);

    private static final Map<UUID, Wearer> WEARERS = new ConcurrentHashMap<>();

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onMove(PlayerMoveEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        ItemStack boots = player.getBoots();
        Wearer wearer = WEARERS.get(player.getUuid());
        if (wearer == null || wearer.boots() != boots) {
            RegisteredAbility ability = abilityOf(boots);
            if (wearer != null && wearer.ability() != null && ability == null && mayTouchFlight(player)) {
                player.setAllowFlying(false);
            }
            wearer = new Wearer(boots, ability);
            WEARERS.put(player.getUuid(), wearer);
        }
        if (wearer.ability() != null && event.isOnGround() && !player.isAllowFlying() && mayTouchFlight(player)) {
            player.setAllowFlying(true);
        }
    }

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onDoubleJump(PlayerStartFlyingEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        Wearer wearer = WEARERS.get(player.getUuid());
        if (wearer == null || wearer.ability() == null || !mayTouchFlight(player)) return;

        player.setFlying(false);
        player.setAllowFlying(false);
        wearer.ability().execute(player, new SkyBlockItem(wearer.boots()));
    }

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = false, phase = EventPhase.GAMEPLAY)
    public void onDisconnect(PlayerDisconnectEvent event) {
        WEARERS.remove(event.getPlayer().getUuid());
    }

    private static boolean mayTouchFlight(SkyBlockPlayer player) {
        return player.getGameMode() != GameMode.CREATIVE && player.getGameMode() != GameMode.SPECTATOR;
    }

    private static @Nullable RegisteredAbility abilityOf(ItemStack boots) {
        ItemType type = new SkyBlockItem(boots).getAttributeHandler().getPotentialType();
        return switch (type) {
            case SPIDER_BOOTS -> SPIDER;
            case TARANTULA_BOOTS -> TARANTULA;
            case PRIMORDIAL_BOOTS -> PRIMORDIAL;
            case null, default -> null;
        };
    }

    private static RegisteredAbility doubleJump(int mana) {
        return new RegisteredAbility("DOUBLE_JUMP", "Double Jump", (_, _) -> "",
                RegisteredAbility.AbilityActivation.NEVER, 0, new RegisteredAbility.AbilityManaCost(mana),
                (player, _, _, _) -> {
                    player.setVelocity(player.getPosition().direction().withY(0).mul(12).add(new Vec(0, 14, 0)));
                    return true;
                });
    }

    private record Wearer(ItemStack boots, @Nullable RegisteredAbility ability) {
    }
}
