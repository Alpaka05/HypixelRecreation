package net.swofty.type.skyblockgeneric.slayer.blaze;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minestom.server.entity.damage.Damage;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.HitType;
import org.jetbrains.annotations.Nullable;

/**
 * A Hellion Shield (Inferno Demonlord II+ and its demons).
 *
 * <p>Damage that is not a strike from a blaze dagger on the shield's attunement is cut by 99 %.
 * Enchantment damage goes through in full but does not count as a strike; Ferocity and Venomous are
 * cut. After {@link #HITS_PER_SWITCH} correct strikes the shield moves on to its next attunement. The
 * shield's state is shown on a name tag as {@code ASHEN ♨8}: the attunement, then the strikes left.
 * SkyHanni reads the number as the single character after {@code " ♨"}; Skyblocker and AlpakaAddons
 * colour the mob by the word.
 */
public final class HellionShield {
    public static final int HITS_PER_SWITCH = 8;
    private static final float REDUCTION = 0.01F;
    private static final int REMEMBERED_HITS = 8;

    private final Attunement[] cycle;
    private final Map<UUID, Deque<Float>> recentStrikes = new HashMap<>();
    private int index;
    private int hitsLeft = HITS_PER_SWITCH;

    /** @param cycle the attunements in the order the shield goes through them */
    public HellionShield(Attunement... cycle) {
        this.cycle = cycle;
    }

    /** The boss's own shield: Ashen, Spirit, Auric, Crystal, Ashen ... */
    public static HellionShield boss() {
        return new HellionShield(Attunement.ASHEN, Attunement.SPIRIT, Attunement.AURIC, Attunement.CRYSTAL);
    }

    public synchronized Attunement current() {
        return cycle[index];
    }

    public synchronized int hitsLeft() {
        return hitsLeft;
    }

    /** {@code ASHEN ♨8}, bold and in the attunement's colour. */
    public synchronized Text line() {
        return Text.of(current().colourTag() + "<l>{} ♨{}", current().name(), hitsLeft);
    }

    /** What the shield makes of one hit, given the attunement of the dagger it was struck with. */
    public synchronized Outcome strike(HitType type, @Nullable Attunement attunement) {
        if (type == HitType.ENCHANTMENT) {
            return Outcome.PASSED;
        }
        if (type != HitType.MELEE || attunement != current()) {
            return Outcome.REDUCED;
        }
        if (--hitsLeft > 0) {
            return Outcome.PASSED;
        }
        index = (index + 1) % cycle.length;
        hitsLeft = HITS_PER_SWITCH;
        return Outcome.SWITCHED;
    }

    /**
     * Applies the shield to one incoming hit and returns the damage that gets through.
     *
     * @param onSwitch run when this hit used up the current attunement (after the switch)
     */
    public float apply(SkyBlockMob shielded, Damage damage, float amount, @Nullable Runnable onSwitch) {
        HitType type = HitType.of(damage);
        SkyBlockPlayer player = damage.getAttacker() instanceof SkyBlockPlayer attacker ? attacker : null;
        SkyBlockItem held = player == null ? null : new SkyBlockItem(player.getItemInMainHand());
        Attunement attunement = BlazeDaggers.attunementOf(held);

        Outcome outcome = strike(type, attunement);
        if (outcome == Outcome.REDUCED) {
            warn(player, type, attunement);
            return amount * REDUCTION;
        }
        if (type == HitType.MELEE) {
            remember(player.getUuid(), amount);
        }
        if (outcome == Outcome.SWITCHED) {
            BlazeDaggers.onShieldSwitch(player, held, shielded, forget(player.getUuid()));
            if (onSwitch != null) {
                onSwitch.run();
            }
        }
        return amount;
    }

    private void warn(@Nullable SkyBlockPlayer player, HitType type, @Nullable Attunement attunement) {
        if (player == null || type == HitType.OTHER) {
            return;
        }
        if (type == HitType.PROJECTILE || attunement == null) {
            player.sendMessage("<c>Your hit was reduced by Hellion Shield!");
        } else {
            player.sendMessage(Text.of("<c>Strike using the " + current().formatted() + "</l> <c>attunement on your dagger!"));
        }
    }

    private synchronized void remember(UUID player, float amount) {
        Deque<Float> strikes = recentStrikes.computeIfAbsent(player, ignored -> new ArrayDeque<>());
        strikes.addLast(amount);
        if (strikes.size() > REMEMBERED_HITS) {
            strikes.removeFirst();
        }
    }

    /** The damage of the player's last eight strikes on this shield, which are then used up. */
    private synchronized double forget(UUID player) {
        Deque<Float> strikes = recentStrikes.remove(player);
        return strikes == null ? 0 : strikes.stream().mapToDouble(Float::doubleValue).sum();
    }

    public enum Outcome {
        REDUCED,
        PASSED,
        /** Passed, and it was the last strike this attunement needed. */
        SWITCHED
    }
}
