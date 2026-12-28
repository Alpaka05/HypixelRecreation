package net.swofty.type.crimsonisle.kuudra;

import lombok.Getter;
import lombok.Setter;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.ServerType;
import net.swofty.commons.text.Text;
import net.swofty.commons.text.TextBody;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** A player on the Crimson Isle, who behaves like any other until they enter a Kuudra run. */
@Getter
@Setter
public class KuudraPlayer extends SkyBlockPlayer {
    private static final SkyBlockRegion HOLLOW = new SkyBlockRegion("kuudras_hollow",
            new Pos(-200, 0, -200), new Pos(0, 255, 0), RegionType.KUUDRA_HOLLOW, ServerType.SKYBLOCK_CRIMSON_ISLE);

    private volatile @Nullable KuudraRun run;
    private volatile boolean ghost;
    private volatile long immuneUntil;

    public KuudraPlayer(@NotNull GameProfile profile, @NotNull PlayerConnection connection) {
        super(profile, connection);
    }

    @Override
    public @Nullable SkyBlockRegion getRegion() {
        return run == null ? super.getRegion() : HOLLOW;
    }

    @Override
    public Text getRegionSuffix() {
        KuudraRun current = run;
        return current == null ? super.getRegionSuffix() : Text.of(" <8>(T{})", current.getTier().number());
    }

    @Override
    public boolean onReelIn(Pos hook) {
        KuudraRun current = run;
        if (current == null) return super.onReelIn(hook);
        current.onReelIn(this, hook);
        return true;
    }

    @Override
    public boolean damage(@NotNull Damage damage) {
        KuudraRun current = run;
        if (current == null) return super.damage(damage);
        if (ghost || !current.isFighting() || System.currentTimeMillis() < immuneUntil) return false;
        damage.setAmount((float) (damage.getAmount() * current.damageTakenMultiplier(this)));
        boolean applied = super.damage(damage);
        if (applied) current.onHurt(this, damage);
        return applied;
    }

    @Override
    public void kill() {
        KuudraRun current = run;
        if (current == null) {
            super.kill();
            return;
        }
        setHealth(getMaxHealth());
        current.onDeath(this);
    }

    @Override
    public void appendSidebar(TextBody.Section section) {
        super.appendSidebar(section);
        KuudraRun current = run;
        if (current != null) current.appendSidebar(section);
    }

    void becomeGhost() {
        ghost = true;
        setInvisible(true);
        setAllowFlying(true);
        setFlying(true);
    }

    void leaveGhostState() {
        ghost = false;
        setInvisible(false);
        setFlying(false);
        setAllowFlying(false);
        setHealth(getMaxHealth());
    }
}
