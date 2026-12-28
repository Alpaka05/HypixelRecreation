package net.swofty.type.crimsonisle.kuudra;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.minestom.server.coordinate.Pos;
import net.swofty.type.crimsonisle.kuudra.KuudraPerk.Route;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** One player's part in a run. */
@Getter
@Setter
@RequiredArgsConstructor
public class KuudraMember {
    static final int NOT_MOUNTED = -1;
    static final int BALLISTA = -2;

    private final KuudraPlayer player;
    private final Map<KuudraPerk, Integer> perks = new EnumMap<>(KuudraPerk.class);
    private @Nullable Route route;
    private int tokens;
    private boolean ready;

    private int respawnAtTick;
    private boolean finalKilled;
    private int autoRevives;
    private int cannonballs;

    private @Nullable KuudraCrate picking;
    private @Nullable Pos pickingFrom;
    private int pickingTicks;
    private int pickingNeeded;
    private @Nullable KuudraCrate carrying;
    private int carryingTicks;
    private double hurtWhileCarrying;

    /** Index of the mounted cannon, {@link #BALLISTA} or {@link #NOT_MOUNTED}. */
    private int mounted = NOT_MOUNTED;
    private int nextShotAtTick;
    private int lastPunchTick;
    private int freshToolsUntilTick;
    /** Extra damage against minions in percent from the Kuudra Master essence perk. */
    private double masterDamage;

    private int eatenAtTick;
    private int consumedTicks;
    private boolean inStomach;
    private int diggingPod = -1;
    private double digProgress;

    private List<KuudraLoot.Reward> freeChest = List.of();
    private List<KuudraLoot.Reward> paidChest = List.of();
    private boolean chestClaimed;
    private boolean chestRerolled;
    private boolean shardRerolled;

    public int perkLevel(KuudraPerk perk) {
        return perks.getOrDefault(perk, 0);
    }

    public double perk(KuudraPerk perk) {
        return perk.value(perkLevel(perk));
    }
}
