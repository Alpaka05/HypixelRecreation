package net.swofty.type.skyblockgeneric.item.set.impl;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;

import java.util.List;
import java.util.function.ToIntFunction;

/** Reads and updates the counters that some sets keep on their worn pieces. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ArmorSetPieces {
    private static final List<PlayerItemOrigin> ARMOR = List.of(PlayerItemOrigin.HELMET,
            PlayerItemOrigin.CHESTPLATE, PlayerItemOrigin.LEGGINGS, PlayerItemOrigin.BOOTS);

    public static int sum(ArmorSetContext context, ToIntFunction<SkyBlockItem> value) {
        int total = 0;
        for (SkyBlockItem piece : context.player().getArmor()) {
            if (belongsTo(context, piece)) total += value.applyAsInt(piece);
        }
        return total;
    }

    /** The progress stored on the worn piece that tracks it for the whole set. */
    public static int progress(ArmorSetContext context, ItemType tracker) {
        return sum(context, piece -> piece.getAttributeHandler().getPotentialType() == tracker
                ? piece.getAttributeHandler().getPieceBonusProgress() : 0);
    }

    public static void addProgress(ArmorSetContext context, int maximum) {
        for (PlayerItemOrigin origin : ARMOR) addProgress(context, origin, maximum);
    }

    public static void addProgress(ArmorSetContext context, PlayerItemOrigin origin, int maximum) {
        SkyBlockItem worn = new SkyBlockItem(origin.getStack(context.player()));
        if (!belongsTo(context, worn) || worn.getAttributeHandler().getPieceBonusProgress() >= maximum) return;
        context.player().updateItem(origin, piece -> piece.getAttributeHandler()
                .setPieceBonusProgress(piece.getAttributeHandler().getPieceBonusProgress() + 1));
    }

    private static boolean belongsTo(ArmorSetContext context, SkyBlockItem piece) {
        return context.registry().getItemTypes().contains(piece.getAttributeHandler().getPotentialType());
    }
}
