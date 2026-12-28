package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetCooldown;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetPieces;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.HEALTH;

public final class GrowthGrowthEffect extends ArmorSetEffect {
    private static final int MAXIMUM = 100;

    private final ArmorSetCooldown cooldown = new ArmorSetCooldown(5_000);

    @Override
    public String getName() { return "Growth"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.ABILITY; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Regen <4>5 Vitality <7>when killing a mob.",
                "Increase the <c>❤ Health <7>bonus of this",
                "armor by <c>1 <8>(Max 100)",
                "<8>Cooldown: <a>5s");
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }

    @Override
    public List<String> getDescription(ArmorSetContext context, SkyBlockItem item) {
        List<String> description = new ArrayList<>(getDescription(context));
        description.add("<7>Bonus HP: <c>" + item.getAttributeHandler().getPieceBonusProgress() + "<7>/<c>" + MAXIMUM);
        return description;
    }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        return baseStatistic(HEALTH, ArmorSetPieces.sum(context, piece -> piece.getAttributeHandler().getPieceBonusProgress()));
    }

    @Override
    public void onMobKill(ArmorSetContext context, SkyBlockMob mob) {
        SkyBlockPlayer player = context.player();
        if (!cooldown.use(player)) return;
        float maximum = player.getMaxVitality(player.getStatistics().allStatistics());
        if (player.getVitality() < maximum) player.refundVitality(Math.min(5, maximum - player.getVitality()));
        ArmorSetPieces.addProgress(context, MAXIMUM);
    }
}
