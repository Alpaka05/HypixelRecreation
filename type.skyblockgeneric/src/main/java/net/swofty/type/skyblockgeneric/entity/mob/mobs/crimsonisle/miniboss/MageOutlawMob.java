package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss;

import net.minestom.server.color.Color;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.metadata.other.ArmorStandMeta;
import net.minestom.server.entity.metadata.other.EndCrystalMeta;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.particle.Particle;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.impl.MobPlayerSkin;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;

public class MageOutlawMob extends CrimsonMinibossMob implements MobPlayerSkin {
    private static final int PAUSE_TICKS = 60;
    private static final int CRYSTAL_TICKS = 220;
    private static final double CRYSTAL_BREAK_DAMAGE = 10_000_000;
    private static final double PULL_BACK_RANGE = 16;
    private static final double HOVER_HEIGHT = 4;
    private static final int HOVER_TICKS = 10;
    private static final int LIGHTNING_SETS = 3;
    private static final int LIGHTNING_SET_TICKS = 40;
    private static final int LIGHTNING_DELAY_TICKS = 20;
    private static final int REDSTONE_TICKS = 60;
    private static final double REDSTONE_RADIUS = 10;
    static final int SKULL_APPROACH_TICKS = 160;
    static final double SKULL_ORBIT_RADIUS = 6;

    private enum Attack { NONE, CRYSTAL, LIGHTNING, REDSTONE, SKULLS }

    private final List<SummonedSkull> approachingSkulls = new CopyOnWriteArrayList<>();
    private final Set<UUID> trapped = new HashSet<>();
    private final List<Point> chargedBlocks = new ArrayList<>();
    private volatile Attack attack = Attack.NONE;
    private Attack previous = Attack.NONE;
    private int attackStart;
    private int nextAttack = PAUSE_TICKS;
    private Entity crystal;
    private double damageAtCrystalStart;
    private boolean reflecting;

    public MageOutlawMob() {
        super(CrimsonMiniboss.MAGE_OUTLAW);
    }

    @Override
    public CrimsonMiniboss kind() {
        return CrimsonMiniboss.MAGE_OUTLAW;
    }

    @Override
    public void onSpawn() {
        setHasPhysics(false);
        setNoGravity(true);
        setItemInMainHand(ItemStack.of(Material.BLAZE_ROD));
    }

    @Override
    protected SkyBlockItem createLoot(SkyBlockLootTable.LootRecord drop) {
        SkyBlockItem item = super.createLoot(drop);
        if (drop.getItemType() == ItemType.ENCHANTED_BOOK) {
            item.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.COUNTER_STRIKE, 5));
        }
        return item;
    }

    @Override
    public boolean hasCollision() {
        return false;
    }

    @Override
    public void takeKnockback(float strength, double x, double z) {
    }

    @Override
    public List<TargetSelector> getTargetSelectors() {
        return List.of();
    }

    private boolean isShielded() {
        return attack == Attack.LIGHTNING || attack == Attack.REDSTONE;
    }

    @Override
    protected float acceptDamage(Damage damage) {
        if (attack == Attack.SKULLS) return 0;
        if (isShielded()) {
            reflect(damage);
            return 0;
        }
        return super.acceptDamage(damage);
    }

    private void reflect(Damage damage) {
        if (reflecting || !(damage.getAttacker() instanceof SkyBlockPlayer player) || player.isDead()) return;
        reflecting = true;
        try {
            MinibossCombat.strike(this, player, damage.getAmount());
        } finally {
            reflecting = false;
        }
    }

    @Override
    protected void fightTick(int tick) {
        List<SkyBlockPlayer> players = arenaPlayers();
        SkyBlockPlayer nearest = MinibossCombat.nearest(players, getPosition());
        if (nearest != null) lookAt(nearest);
        int elapsed = tick - attackStart;
        switch (attack) {
            case NONE -> {
                if (tick >= nextAttack && !players.isEmpty()) start(chooseAttack(), tick, players);
            }
            case CRYSTAL -> tickCrystal(elapsed, tick);
            case LIGHTNING -> tickLightning(elapsed, tick, players);
            case REDSTONE -> tickRedstone(elapsed, tick);
            case SKULLS -> tickSkulls(tick);
        }
    }

    private Attack chooseAttack() {
        List<Attack> options = new ArrayList<>(List.of(Attack.CRYSTAL, Attack.LIGHTNING, Attack.REDSTONE, Attack.SKULLS));
        options.remove(previous);
        return options.get(ThreadLocalRandom.current().nextInt(options.size()));
    }

    private void start(Attack next, int tick, List<SkyBlockPlayer> players) {
        attack = next;
        attackStart = tick;
        switch (next) {
            case CRYSTAL -> {
                damageAtCrystalStart = getDamageTally().total();
                trapped.clear();
                players.forEach(player -> trapped.add(player.getUuid()));
                crystal = new Entity(EntityType.END_CRYSTAL);
                crystal.setNoGravity(true);
                crystal.editEntityMeta(EndCrystalMeta.class, meta -> meta.setShowingBottom(false));
                crystal.setInstance(getInstance(), getPosition().add(0, 5, 0));
            }
            case SKULLS -> {
                for (int i = 0; i < 2; i++) {
                    SummonedSkull skull = new SummonedSkull(this, SummonedSkull.SMALL, Math.PI * i);
                    approachingSkulls.add(skull);
                    skull.setInstance(getInstance(), skull.orbit(0));
                }
            }
            default -> {
            }
        }
    }

    private void finishAttack(int tick) {
        previous = attack;
        attack = Attack.NONE;
        nextAttack = tick + PAUSE_TICKS;
    }

    private void tickCrystal(int elapsed, int tick) {
        if (elapsed >= CRYSTAL_TICKS || getDamageTally().total() - damageAtCrystalStart >= CRYSTAL_BREAK_DAMAGE) {
            removeCrystal();
            finishAttack(tick);
            return;
        }
        for (SkyBlockPlayer player : MinibossCombat.players(getInstance())) {
            boolean inside = kind().getArena().contains(player.getPosition());
            if (inside) {
                trapped.add(player.getUuid());
                if (elapsed % 20 == 0) {
                    MinibossCombat.beam(getInstance(), Particle.END_ROD, crystal.getPosition().add(0, 1, 0),
                            player.getPosition().add(0, 1, 0));
                    MinibossCombat.strike(this, player, kind().getDamage());
                }
            } else if (trapped.contains(player.getUuid())) {
                // Players who died or warped away are far off; only those walking out get pulled back.
                if (kind().getArena().contains(player.getPosition(), PULL_BACK_RANGE)) {
                    player.teleport(getHome());
                } else {
                    trapped.remove(player.getUuid());
                }
            }
        }
    }

    private void removeCrystal() {
        if (crystal != null) crystal.remove();
        crystal = null;
    }

    private void hover(int elapsed, int duration) {
        double ground = getHome().y();
        double lift = Math.min(1, Math.min(elapsed, duration - elapsed) / (double) HOVER_TICKS);
        refreshPosition(getPosition().withY(ground + HOVER_HEIGHT * Math.max(0, lift)));
        if (elapsed % 4 == 0) {
            MinibossCombat.particles(getInstance(), Particle.DUST.withProperties(new Color(60, 120, 255), 1.5f),
                    getPosition().add(0, 1, 0), 0.8, 30);
        }
    }

    private void tickLightning(int elapsed, int tick, List<SkyBlockPlayer> players) {
        int duration = HOVER_TICKS + LIGHTNING_SETS * LIGHTNING_SET_TICKS + HOVER_TICKS;
        hover(elapsed, duration);
        int sinceHover = elapsed - HOVER_TICKS;
        if (sinceHover >= 0 && sinceHover < LIGHTNING_SETS * LIGHTNING_SET_TICKS) {
            int inSet = sinceHover % LIGHTNING_SET_TICKS;
            if (inSet == 0) players.forEach(this::chargeBlocksBelow);
            if (inSet == LIGHTNING_DELAY_TICKS) strikeChargedBlocks(players);
        }
        if (elapsed >= duration) finishAttack(tick);
    }

    private void chargeBlocksBelow(SkyBlockPlayer player) {
        Pos feet = player.getPosition();
        double floor = floorAt(feet, feet.y());
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                Point block = new BlockVec(feet.blockX() + x, (int) floor - 1, feet.blockZ() + z);
                if (replaceBlock(block, x == 0 && z == 0 ? Block.SEA_LANTERN : Block.NETHER_BRICKS)) {
                    chargedBlocks.add(block);
                }
            }
        }
    }

    private void strikeChargedBlocks(List<SkyBlockPlayer> players) {
        Set<Point> struck = Set.copyOf(chargedBlocks);
        for (Point block : struck) {
            if (getInstance().getBlock(block).compare(Block.SEA_LANTERN)) {
                Entity lightning = new Entity(EntityType.LIGHTNING_BOLT);
                lightning.setInstance(getInstance(), new Pos(block.x() + 0.5, block.y() + 1, block.z() + 0.5));
                lightning.scheduleRemove(Duration.ofSeconds(1));
            }
            restoreBlock(block);
        }
        chargedBlocks.clear();
        for (SkyBlockPlayer player : players) {
            if (struck.contains(player.getPosition().sub(0, 0.5, 0).asBlockVec())) {
                MinibossCombat.strike(this, player, kind().getDamage());
            }
        }
    }

    private void tickRedstone(int elapsed, int tick) {
        int duration = HOVER_TICKS + REDSTONE_TICKS + HOVER_TICKS;
        hover(elapsed, duration);
        int sinceHover = elapsed - HOVER_TICKS;
        Pos center = getHome();
        if (sinceHover >= 0 && sinceHover < REDSTONE_TICKS && sinceHover % 5 == 0) {
            restoreBlocks();
            double radius = REDSTONE_RADIUS * (sinceHover + 5) / REDSTONE_TICKS;
            int points = (int) Math.ceil(Math.PI * 2 * radius);
            for (int i = 0; i < points; i++) {
                double angle = Math.PI * 2 * i / points;
                replaceBlock(center.add(Math.cos(angle) * radius, -1, Math.sin(angle) * radius), Block.REDSTONE_BLOCK);
            }
            MinibossCombat.ring(getInstance(), Particle.DUST.withProperties(new Color(255, 0, 0), 1.5f),
                    center.add(0, 1.5, 0), radius, 32);
        } else if (sinceHover == REDSTONE_TICKS) {
            restoreBlocks();
            MinibossCombat.particles(getInstance(), Particle.EXPLOSION, center, REDSTONE_RADIUS / 2, 15);
            MinibossCombat.sound(getInstance(), "entity.generic.explode", center, 1f, 1f);
            for (SkyBlockPlayer player : arenaPlayers()) {
                if (MinibossCombat.horizontalDistance(player.getPosition(), center) <= REDSTONE_RADIUS) {
                    MinibossCombat.strike(this, player, kind().getDamage());
                }
            }
        }
        if (elapsed >= duration) finishAttack(tick);
    }

    private void tickSkulls(int tick) {
        approachingSkulls.removeIf(skull -> skull.isDead() || skull.isRemoved());
        if (approachingSkulls.isEmpty()) {
            finishAttack(tick);
            return;
        }
        if (tick - attackStart < SKULL_APPROACH_TICKS) return;
        approachingSkulls.forEach(SummonedSkull::despawnQuietly);
        approachingSkulls.clear();
        SummonedSkull merged = new SummonedSkull(this, SummonedSkull.MERGED, 0);
        merged.setInstance(getInstance(), merged.orbit(0));
        finishAttack(tick);
    }

    @Override
    protected void cleanup() {
        super.cleanup();
        removeCrystal();
        chargedBlocks.clear();
    }

    @Override public String getSkinTexture() { return null; }
    @Override public String getSkinSignature() { return null; }

    static final class SummonedSkull extends MinibossSummonMob {
        static final Stats SMALL = new Stats("Summoned Skull", "MAGE_SKULL_50", EntityType.ARMOR_STAND, 119,
                200_000, 1_000, 0, new OtherLoot(178, 39, 130), false, List.of(MobType.ARCANE));
        static final Stats MERGED = new Stats("Summoned Skull", "MAGE_SKULL_100", EntityType.ARMOR_STAND, 157,
                500_000, 2_000, 0, new OtherLoot(235, 52, 172), false, List.of(MobType.ARCANE));

        private final MageOutlawMob outlaw;
        private final double phase;

        SummonedSkull(MageOutlawMob outlaw, Stats stats, double phase) {
            super(outlaw, stats);
            this.outlaw = outlaw;
            this.phase = phase;
        }

        @Override
        public void onSpawn() {
            setHasPhysics(false);
            setNoGravity(true);
            setInvisible(true);
            editEntityMeta(ArmorStandMeta.class, meta -> meta.setSmall(true));
            setHelmet(ItemStack.of(Material.WITHER_SKELETON_SKULL));
        }

        @Override
        public boolean hasCollision() {
            return false;
        }

        @Override
        public void takeKnockback(float strength, double x, double z) {
        }

        /** The small skulls spiral in on the Outlaw, the merged one keeps circling. */
        Pos orbit(int tick) {
            double radius = stats() == MERGED ? SKULL_ORBIT_RADIUS / 2
                    : SKULL_ORBIT_RADIUS * Math.max(0, 1 - (double) tick / SKULL_APPROACH_TICKS);
            double angle = phase + tick * 0.08;
            return outlaw.getPosition().add(Math.cos(angle) * radius, 1.5, Math.sin(angle) * radius);
        }

        @Override
        protected void summonTick(int tick) {
            refreshPosition(orbit(tick));
            if (stats() != MERGED || tick % 20 != 0) return;
            SkyBlockPlayer target = MinibossCombat.nearest(outlaw.arenaPlayers(), getPosition());
            if (target == null) return;
            Pos from = getPosition().add(0, 0.8, 0);
            MinibossCombat.beam(getInstance(), Particle.WITCH, from, target.getPosition().add(0, 1, 0));
            MinibossCombat.strike(this, target, stats().damage());
        }
    }
}
