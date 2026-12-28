package net.swofty.type.skyblockgeneric.crimson;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** The tiers of the Kuudra boss collection. */
@Getter
@RequiredArgsConstructor
public enum KuudraCollection {
    I(10, "KUUDRA_PET", 400, 1, 10),
    II(100, "UNCOMMON_KUUDRA_CHUNK", 1_000, 2, 15),
    III(500, "RARE_KUUDRA_CHUNK", 2_500, 4, 20),
    IV(2_000, "EPIC_KUUDRA_CHUNK", 10_000, 8, 25),
    V(5_000, "LEGENDARY_KUUDRA_CHUNK", 20_000, 12, 30);

    private final int required;
    private final String itemId;
    private final int crimsonEssence;
    private final int kuudraTeeth;
    private final int skyBlockXp;
}
