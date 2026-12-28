package net.swofty.type.crimsonisle.dojo;

import lombok.Getter;
import net.minestom.server.component.DataComponents;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityCreature;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.tag.Tag;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.skyblockgeneric.crimson.DojoTest;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * One attempt at a {@link DojoTest}. All callbacks are invoked while holding the session's monitor.
 */
@Getter
public abstract class DojoSession {
    public static final int CANCEL_SLOT = 8;
    protected static final int TICKS_PER_SECOND = 20;

    private static final Tag<Boolean> CHALLENGE_ITEM = Tag.Boolean("dojo-challenge-item");
    private static final int GAIN_DISPLAY_TICKS = 2 * TICKS_PER_SECOND;

    protected final SkyBlockPlayer player;
    protected final DojoArena arena;
    private final DojoTest test;
    private final List<Entity> entities = new CopyOnWriteArrayList<>();
    private int points;
    private int lastGain;
    private int lastGainTick;
    private int ticks;
    private boolean finished;

    protected DojoSession(DojoTest test, SkyBlockPlayer player, DojoArena arena) {
        this.test = test;
        this.player = player;
        this.arena = arena;
    }

    protected abstract void build();

    protected abstract void onTick();

    protected void giveItems() {
    }

    protected void onAttack(Entity target) {
    }

    protected void onArrowHit(BlockVec position) {
    }

    /** Whether falling into the lava ends the attempt instead of putting the player back on the platform. */
    protected boolean endsOnFall() {
        return true;
    }

    protected String getDifficulty() {
        return null;
    }

    protected Pos getSpawn() {
        return arena.standingOn(0, 0, 0);
    }

    public final void begin() {
        giveItems();
        player.getInventory().setItemStack(CANCEL_SLOT, item(Material.BARRIER, "<c>Cancel challenge"));
    }

    public final void handleAttack(Entity target) {
        onAttack(target);
    }

    /** The collision point lies on the face of the block, so step into it along the arrow's flight. */
    public final void handleArrowHit(Point collision, Vec velocity) {
        onArrowHit(collision.add(velocity.normalize().mul(0.1)).asBlockVec());
    }

    public final void tick() {
        if (finished) return;
        ticks++;
        if (arena.isBelowFloor(player.getPosition())) {
            if (endsOnFall()) {
                finish();
                return;
            }
            player.teleport(getSpawn());
        }
        onTick();
        if (ticks >= test.getDurationSeconds() * TICKS_PER_SECOND) finish();
    }

    protected final void finish() {
        finished = true;
    }

    protected final void addPoints(int amount) {
        points = Math.max(0, points + amount);
        lastGain = amount;
        lastGainTick = ticks;
    }

    public final boolean isShowingGain() {
        return lastGain != 0 && ticks - lastGainTick < GAIN_DISPLAY_TICKS;
    }

    public final int getSecondsLeft() {
        return Math.max(0, test.getDurationSeconds() - ticks / TICKS_PER_SECOND);
    }

    protected final void spawn(Entity entity, Pos position) {
        entities.add(entity);
        entity.setInstance(arena.getInstance(), position);
    }

    protected final void despawn(Entity entity) {
        entities.remove(entity);
        entity.remove();
    }

    final void removeEntities() {
        entities.forEach(Entity::remove);
        entities.clear();
    }

    protected final void buildPlatform(int radius, Block block) {
        arena.fillLayer(radius + 10, -DojoArena.LAVA_DEPTH, Block.LAVA);
        arena.fillLayer(radius, 0, block);
    }

    protected static void name(EntityCreature entity, String markup, Object... arguments) {
        entity.set(DataComponents.CUSTOM_NAME, Text.of(markup, arguments).asComponent());
        entity.setCustomNameVisible(true);
    }

    protected static ItemStack item(Material material, String name) {
        return ItemStacks.notEditable(ItemStacks.named(material, name)).set(CHALLENGE_ITEM, true).build();
    }

    static boolean isChallengeItem(ItemStack item) {
        return item.hasTag(CHALLENGE_ITEM);
    }
}
