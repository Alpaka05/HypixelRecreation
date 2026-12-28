package net.swofty.type.skyblockgeneric.item.handlers.accessory;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** How many bats fight for a player, for the Bat Person accessories. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SummonedBats {
    private static final Map<UUID, Integer> BATS = new ConcurrentHashMap<>();

    public static void add(SkyBlockPlayer player) {
        BATS.merge(player.getUuid(), 1, Integer::sum);
    }

    public static void remove(SkyBlockPlayer player) {
        BATS.computeIfPresent(player.getUuid(), (_, bats) -> bats == 1 ? null : bats - 1);
    }

    static int count(SkyBlockPlayer player) {
        SkyBlockItem pet = player.getPetData().getEnabledPet();
        boolean batPet = pet != null && pet.getAttributeHandler().getPotentialType() == ItemType.BAT_PET;
        return BATS.getOrDefault(player.getUuid(), 0) + (batPet ? 1 : 0);
    }
}
