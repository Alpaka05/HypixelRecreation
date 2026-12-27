package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.component.DataComponents;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.EntityDamage;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.SkullHeadComponent;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import net.swofty.type.skyblockgeneric.slayer.SlayerService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Comparator;

/**
 * What every Zombie slayer boss does regardless of tier: it heals from arrows, regenerates when it has not hurt a
 * player for a while, slam dunks a stationary fight from tier III on and is lost when it enters the Village.
 */
abstract class ZombieSlayerAbility extends SlayerAbilitySupport {
    static final double TARGET_RANGE = 24D;
    // Hypixel does not publish the numbers below.
    private static final long IDLE_REGENERATION_DELAY_MS = 8_000L;
    private static final double IDLE_REGENERATION_PER_SECOND = 0.02D;
    private static final int SLAM_DUNK_STATIONARY_TICKS = 100;
    private static final int SLAM_DUNK_CHECK_TICKS = 10;
    private static final double SLAM_DUNK_PULL = 22D;
    private static final double SLAM_DUNK_LIFT = 8D;

    private volatile long lastDamageDealt = System.currentTimeMillis();
    private BlockVec bossBlock;
    private BlockVec targetBlock;
    private int bossStationaryTicks;
    private int targetStationaryTicks;

    @Override
    public void onSpawn(SlayerBossMob boss) {
        lastDamageDealt = System.currentTimeMillis();
        repeating(boss, 20, 20, () -> {
            if (System.currentTimeMillis() - lastDamageDealt >= IDLE_REGENERATION_DELAY_MS) {
                healBoss(boss, boss.getProfile().tier().bossHealth() * IDLE_REGENERATION_PER_SECOND);
            }
            SkyBlockRegion region = SkyBlockRegion.getRegionOfPosition(boss.getPosition());
            if (region != null && region.getType() == RegionType.VILLAGE) {
                SlayerService.handleBossLost(boss.getOwnerUuid());
            }
        });
        if (boss.getProfile().tier().tier().number() >= 3) {
            repeating(boss, SLAM_DUNK_CHECK_TICKS, SLAM_DUNK_CHECK_TICKS, () -> checkSlamDunk(boss));
        }
    }

    @Override
    public void onMeleeHit(SlayerBossMob boss, SkyBlockPlayer target) {
        lastDamageDealt = System.currentTimeMillis();
    }

    @Override
    public boolean absorbArrow(SlayerBossMob boss, float amount) {
        healBoss(boss, amount);
        return true;
    }

    @Override
    public float modifyIncomingDamage(SlayerBossMob boss, Damage damage, float amount) {
        return amount;
    }

    private void checkSlamDunk(SlayerBossMob boss) {
        SkyBlockPlayer target = target(boss);
        if (target == null || boss.isFrozen()) {
            bossStationaryTicks = 0;
            targetStationaryTicks = 0;
            return;
        }

        BlockVec currentBossBlock = boss.getPosition().asBlockVec();
        BlockVec currentTargetBlock = target.getPosition().asBlockVec();
        bossStationaryTicks = currentBossBlock.equals(bossBlock) ? bossStationaryTicks + SLAM_DUNK_CHECK_TICKS : 0;
        targetStationaryTicks = currentTargetBlock.equals(targetBlock) ? targetStationaryTicks + SLAM_DUNK_CHECK_TICKS : 0;
        bossBlock = currentBossBlock;
        targetBlock = currentTargetBlock;

        if (Math.max(bossStationaryTicks, targetStationaryTicks) >= SLAM_DUNK_STATIONARY_TICKS) {
            bossStationaryTicks = 0;
            targetStationaryTicks = 0;
            slamDunk(boss, target);
        }
    }

    private void slamDunk(SlayerBossMob boss, SkyBlockPlayer target) {
        Vec towardsBoss = boss.getPosition().sub(target.getPosition()).asVec().withY(0);
        Vec pull = towardsBoss.lengthSquared() < 0.01 ? Vec.ZERO : towardsBoss.normalize().mul(SLAM_DUNK_PULL);
        target.setVelocity(pull.withY(SLAM_DUNK_LIFT));
        target.playSound(Sound.sound(Key.key("entity.iron_golem.attack"), Sound.Source.HOSTILE, 1f, 0.8f));
        hurt(boss, target, boss.getProfile().tier().bossDamage());
    }

    /** Who the boss fights: its AI target, otherwise the closest player. */
    SkyBlockPlayer target(SlayerBossMob boss) {
        if (boss.getTarget() instanceof SkyBlockPlayer player && !player.isRemoved()
            && player.getInstance() == boss.getInstance()
            && player.getPosition().distance(boss.getPosition()) <= TARGET_RANGE) {
            return player;
        }
        return nearbyPlayers(boss, TARGET_RANGE).stream()
            .min(Comparator.comparingDouble(player -> player.getPosition().distanceSquared(boss.getPosition())))
            .orElse(null);
    }

    /** Damage that ignores Defense. */
    void hurt(SlayerBossMob boss, SkyBlockPlayer player, double amount) {
        lastDamageDealt = System.currentTimeMillis();
        damage(boss, player, amount);
    }

    void hurtThroughDefense(SlayerBossMob boss, SkyBlockPlayer player, double amount) {
        double defense = Math.max(0, player.getStatistics().allStatistics().getOverall(ItemStatistic.DEFENSE));
        hurt(boss, player, amount * 100D / (100D + defense));
    }

    /** Kills outright, past any absorption. */
    void execute(SlayerBossMob boss, SkyBlockPlayer player) {
        lastDamageDealt = System.currentTimeMillis();
        player.damage(new EntityDamage(boss, player.getHealth() + player.getAdditionalHearts() + 1F));
    }

    void healBoss(SlayerBossMob boss, double amount) {
        if (boss.isDead() || boss.isRemoved()) {
            return;
        }
        heal(boss, amount);
        boss.updateCustomName(boss.buildNameTag());
    }

    static ItemStack glowing(Material material) {
        return ItemStack.builder(material).set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true).build();
    }

    /** The Reaper Mask is the head of this boss. */
    static ItemStack revenantHead() {
        SkyBlockItem mask = new SkyBlockItem(ItemType.REAPER_MASK);
        if (!mask.hasComponent(SkullHeadComponent.class)) {
            return ItemStack.AIR;
        }
        return ItemStacks.head(mask.getComponent(SkullHeadComponent.class).getSkullTexture(mask), "").build();
    }
}
