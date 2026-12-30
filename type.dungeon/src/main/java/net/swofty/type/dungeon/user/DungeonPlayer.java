package net.swofty.type.dungeon.user;

import lombok.Getter;
import lombok.Setter;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.TextBody;
import net.swofty.type.dungeon.entity.WatcherUndead;
import net.swofty.type.dungeon.run.CatacombsGame;
import net.swofty.type.skyblockgeneric.dungeon.DungeonRun;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetEffectDispatcher;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

@Getter
@Setter
public class DungeonPlayer extends SkyBlockPlayer {
    private static final SkyBlockRegion CATACOMBS = new SkyBlockRegion("catacombs",
            new Pos(-200, 0, -200), new Pos(200, 255, 200), RegionType.CATACOMBS, ServerType.SKYBLOCK_DUNGEON);

    private static final long MASK_COOLDOWN_MS = 360_000;
    private static final long MASK_COOLDOWN_REDUCTION_MS = 3_600;
    private static final long MASK_EFFECT_MS = 3_000;

    private volatile @Nullable CatacombsGame game;
    private volatile boolean ghost;
    private volatile long maskReadyAt;

    public DungeonPlayer(@NotNull GameProfile gameProfile, @NotNull PlayerConnection playerConnection) {
        super(gameProfile, playerConnection);
    }

    @Override
    public SkyBlockRegion getRegion() {
        return CATACOMBS;
    }

    @Override
    public @Nullable DungeonRun getDungeonRun() {
        CatacombsGame current = game;
        return current == null ? null : current.getDungeonRun();
    }

    @Override
    public boolean damage(@NotNull Damage damage) {
        CatacombsGame current = game;
        if (ghost || current == null || !current.isRunning()) return false;
        boolean damaged = super.damage(damage);
        if (damaged && damage.getAttacker() instanceof WatcherUndead undead) undead.onHit(this);
        return damaged;
    }

    @Override
    public void useReviveStone() {
        CatacombsGame current = game;
        if (current != null) current.openReviveMenu(this);
    }

    @Override
    public void kill() {
        if (!ghost && ArmorSetEffectDispatcher.preventDeath(this)) return;
        setHealth(getMaxHealth());
        CatacombsGame current = game;
        if (current != null && !savedByMask()) current.onDeath(this);
    }

    /** Bonzo's Mask: survive a deadly hit with full health, briefly immune and stronger. */
    private boolean savedByMask() {
        long now = System.currentTimeMillis();
        Set<ItemType> wornItems = ArmorSetContext.getWornItems(this);
        if (ghost || now < maskReadyAt || !wornItems.contains(ItemType.BONZO_MASK)
                && !wornItems.contains(ItemType.STARRED_BONZO_MASK)) return false;
        maskReadyAt = now + MASK_COOLDOWN_MS - MASK_COOLDOWN_REDUCTION_MS * getDungeonData().catacombsLevel();
        setImmuneUntil(now + MASK_EFFECT_MS);
        getStatistics().boostStatistic(TemporaryStatistic.builder()
                .withStatistics(ItemStatistics.builder().withBase(ItemStatistic.STRENGTH, 20D).build())
                .withExpirationInMs(MASK_EFFECT_MS)
                .build());
        sendMessage("<a>Your <9>Bonzo's Mask <a>saved your life!");
        return true;
    }

    @Override
    public void appendSidebar(TextBody.Section section) {
        CatacombsGame current = game;
        if (current != null) current.appendSidebar(section);
    }

    /** Goes from one run to another without leaving the server, which would drop the blessings by itself. */
    public void moveTo(CatacombsGame next) {
        CatacombsGame previous = game;
        if (previous != null) previous.leave(this);
        getStatistics().clearTemporaryStatistics();
        setGame(next);
        setInstance(next.instance(), next.spawnPosition()).thenRun(() -> next.join(this));
    }

    public void becomeGhost() {
        ghost = true;
        setInvisible(true);
        setAllowFlying(true);
        setFlying(true);
    }

    public void leaveGhostState() {
        ghost = false;
        setInvisible(false);
        setFlying(false);
        setAllowFlying(false);
        setHealth(getMaxHealth());
    }
}
