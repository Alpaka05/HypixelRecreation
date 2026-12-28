package net.swofty.type.skyblockgeneric.entity.mob.mobs.spidersden.arachne;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.entity.mob.impl.MobDefinition;
import net.swofty.type.skyblockgeneric.item.upgrade.Essence;
import net.swofty.type.skyblockgeneric.slayer.SlayerFormat;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

/** Hides twice behind her brood and only comes back once all of it is dead. */
public abstract class ArachneBoss extends ArachneSpider {
    private static final float MAXIMUM_HIT = 1_000;
    private static final double[] BROOD_HEALTH_SHARES = {0.5, 0.2};
    private static final int[] BROOD_SIZES = {10, 20};
    private static final String SEPARATOR = "▬".repeat(64);

    private final Supplier<ArachneSpider> brood;
    private final int essence;
    private final List<ArachneSpider> aliveBrood = new ArrayList<>();
    private int broodsReleased;
    private float lastHit;

    protected ArachneBoss(MobDefinition definition, Supplier<ArachneSpider> brood, int essence) {
        super(definition);
        this.brood = brood;
        this.essence = essence;
    }

    @Override
    public List<Populator> getPopulators() {
        return List.of();
    }

    @Override
    protected boolean isImmuneTo(Damage damage) {
        return isHiding() || super.isImmuneTo(damage) || damage.getType().equals(DamageType.ARROW);
    }

    public boolean isHiding() {
        return !aliveBrood.isEmpty();
    }

    @Override
    public boolean damage(@NotNull Damage damage) {
        lastHit = Math.min(damage.getAmount(), MAXIMUM_HIT);
        Damage limited = new Damage(damage.getType(), damage.getSource(), damage.getAttacker(), damage.getSourcePosition(), lastHit);
        if (!super.damage(limited)) return false;
        if (!isDead() && broodsReleased < BROOD_SIZES.length
                && getHealth() <= getAttributeValue(Attribute.MAX_HEALTH) * BROOD_HEALTH_SHARES[broodsReleased]) {
            releaseBrood(BROOD_SIZES[broodsReleased++]);
        }
        return true;
    }

    private void releaseBrood(int size) {
        Pos position = getPosition();
        for (int i = 0; i < size; i++) {
            ArachneSpider spider = brood.get();
            aliveBrood.add(spider);
            spider.setInstance(getInstance(), position);
        }
        setVisibleToPlayers(false);
    }

    @Override
    public void tick(long time) {
        super.tick(time);
        if (!isHiding() || isRemoved()) return;
        freeze(1_000);
        aliveBrood.removeIf(spider -> spider.isDead() || spider.isRemoved());
        if (!isHiding()) setVisibleToPlayers(true);
    }

    @Override
    public void remove() {
        aliveBrood.forEach(ArachneSpider::despawnQuietly);
        aliveBrood.clear();
        super.remove();
    }

    @Override
    protected void rewardKill(SkyBlockPlayer killer) {
        super.rewardKill(killer);
        getDamageContributions().merge(killer.getUuid(), (double) lastHit, Double::sum);
        List<Map.Entry<UUID, Double>> ranking = getDamageContributions().entrySet().stream()
                .sorted(Map.Entry.<UUID, Double>comparingByValue().reversed()).toList();
        for (int place = 0; place < ranking.size(); place++) {
            SkyBlockPlayer player = SkyBlockGenericLoader.getFromUUID(ranking.get(place).getKey());
            if (player == null || player.getInstance() != getInstance()) continue;
            Essence.SPIDER.add(player, essence);
            player.sendMessage("<a><l>{}", SEPARATOR);
            player.sendMessage("<center><6><l>ARACHNE DOWN!</center>");
            player.sendMessage(Text.empty());
            player.sendMessage("<center><a>{}<7> dealt the final blow.</center>", killer.getUsername());
            player.sendMessage("<center><e>Your Damage: <a>{} <7>(Position #{})</center>",
                    SlayerFormat.commas(Math.round(ranking.get(place).getValue())), place + 1);
            player.sendMessage("<a><l>{}", SEPARATOR);
            player.sendMessage("<d>Spider Essence <8>x{}", essence);
        }
    }
}
