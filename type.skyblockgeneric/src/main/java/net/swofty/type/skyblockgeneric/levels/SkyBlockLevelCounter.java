package net.swofty.type.skyblockgeneric.levels;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import net.swofty.type.skyblockgeneric.accessory.AccessoryPower;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryFamily;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryRegistry;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointMuseum;
import net.swofty.type.skyblockgeneric.skilltree.HotfService;
import net.swofty.type.skyblockgeneric.skilltree.HotmService;
import net.swofty.type.skyblockgeneric.skilltree.TreePowder;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.function.LongSupplier;
import java.util.function.LongToDoubleFunction;
import java.util.function.ToLongFunction;

/** Amounts that are worth SkyBlock XP for every point. The name is stored in the profile. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum SkyBlockLevelCounter {
    /** The highest a player ever had counts, so taking accessories out of the bag costs nothing. */
    MAGICAL_POWER(player -> AccessoryPower.total(player.getAccessoryBag().getAllAccessories(), player.getAbiphoneContacts(), false),
            power -> power, null, true),
    PET_SCORE(player -> player.getPetData().getPetScore(), score -> 3 * score, null, true),
    ABIPHONE_CONTACTS(SkyBlockPlayer::getAbiphoneContacts, contacts -> 10 * contacts, null, true),
    MUSEUM_DONATIONS(player -> player.getMuseumData().getDonationXp(), xp -> xp, DatapointMuseum.MuseumData::getHighestDonationXp, false),
    /** One for every family tier and ten more for every tenth milestone, which are ten tiers each. */
    BESTIARY_TIERS(player -> player.getBestiaryData().getTotalTiers(), tiers -> tiers + tiers / 100 * 10,
            () -> BestiaryRegistry.families().stream().mapToInt(BestiaryFamily::maxTier).sum(), false),
    MITHRIL_POWDER(player -> HotmService.totalPowder(player, TreePowder.MITHRIL),
            powder -> powderXp(powder, 350_000, 2_400, 3.75, 12_500_000), () -> 12_500_000, true),
    GEMSTONE_POWDER(player -> HotmService.totalPowder(player, TreePowder.GEMSTONE),
            powder -> powderXp(powder, 350_000, 2_500, 4.25, 20_000_000), () -> 20_000_000, true),
    GLACITE_POWDER(player -> HotmService.totalPowder(player, TreePowder.GLACITE),
            powder -> powderXp(powder, 350_000, 2_500, 4.25, 20_000_000), () -> 20_000_000, true),
    FOREST_WHISPERS(HotfService::totalWhispers,
            whispers -> powderXp(whispers, 600_000, 2_400, 3.75, 12_500_000), () -> 12_500_000, true),
    MINING_FIESTA_ORES(null, ores -> Math.min(ores, 1_000_000) / 5_000, () -> 1_000_000, true),
    FISHING_FESTIVAL_SHARKS(null, sharks -> Math.min(sharks, 5_000) / 50, () -> 5_000, true),
    /** Worth nothing by itself, the Rock Milestones are reached with it. */
    ORES_MINED(null, _ -> 0, () -> 0, true);

    private final @Nullable ToLongFunction<SkyBlockPlayer> measure;
    private final LongToDoubleFunction xp;
    private final @Nullable LongSupplier highest;
    private final boolean keepsHighest;

    /** The amount the player has now, given the one that is stored. */
    public long measure(SkyBlockPlayer player, long stored) {
        if (measure == null) return stored;
        long measured = measure.applyAsLong(player);
        return keepsHighest ? Math.max(stored, measured) : measured;
    }

    public double xp(long amount) {
        return xp.applyAsDouble(amount);
    }

    public boolean isCapped() {
        return highest != null;
    }

    public double getMaximumXp() {
        return highest == null ? 0 : xp(highest.getAsLong());
    }

    /** Linear up to a certain amount, from there on every point takes longer until the cap is reached. */
    private static double powderXp(long powder, long linearUntil, double perPoint, double factor, long cap) {
        double linear = Math.floor(Math.min(powder, linearUntil) / perPoint);
        if (powder <= linearUntil) return linear;
        double excess = Math.min(powder, cap) - linearUntil;
        return linear + Math.floor(factor * (Math.sqrt(1 + 8 * Math.sqrt(1_758_267D / cap * excess + 9)) - 3));
    }
}
