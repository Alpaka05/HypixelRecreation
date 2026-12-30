package net.swofty.type.dungeon.entity;

import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.damage.Damage;
import net.swofty.commons.text.Text;
import net.swofty.dungeons.catacombs.mob.CatacombsMobStats.Stats;
import net.swofty.type.dungeon.run.CatacombsGame;
import net.swofty.type.dungeon.user.DungeonPlayer;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiConsumer;

/** Floats around the Fairy Room. Every hit takes one of its hearts, also those of ghosts. */
public final class CatacombsFairy extends CatacombsMob {
    private static final Stats STATS = new Stats("FAIRY", "Genevieve", 1, 4, 0, 0, 0, 0, 0);
    private static final int HOVER_TICKS = 20;
    private static final double HOVER_SPEED = 0.5;

    private boolean rising;

    public CatacombsFairy(CatacombsGame game, BiConsumer<CatacombsFairy, DungeonPlayer> onDeath) {
        CatacombsFairy[] self = new CatacombsFairy[1];
        super(game, EntityType.ALLAY, STATS, STATS.displayName(), Behaviour.PASSIVE, () -> {
            if (self[0].getLastDamageSource() != null
                    && self[0].getLastDamageSource().getAttacker() instanceof DungeonPlayer killer) {
                onDeath.accept(self[0], killer);
            }
        });
        self[0] = this;
        setNoGravity(true);
    }

    public void say(DungeonPlayer player, String line, Object... arguments) {
        player.sendMessage(Text.of("<d>{} the Fairy<f>: {}", getDisplayName(), Text.of(line, arguments)));
    }

    @Override
    public boolean damage(@NotNull Damage damage) {
        damage.setAmount(1);
        return super.damage(damage);
    }

    @Override
    protected boolean canBeHitByGhosts() {
        return true;
    }

    @Override
    protected void rewardKill(SkyBlockPlayer player) {
    }

    @Override
    public void aiTick(long time) {
        super.aiTick(time);
        if (getAliveTicks() % HOVER_TICKS != 0) return;
        rising = !rising;
        setVelocity(getVelocity().withY(rising ? HOVER_SPEED : -HOVER_SPEED));
    }

    @Override
    public Text buildNameTag() {
        return Text.of("<d>{} the Fairy <a>{}<f>/<a>{}<c>❤", getDisplayName(), (int) Math.ceil(getHealth()), STATS.health());
    }
}
