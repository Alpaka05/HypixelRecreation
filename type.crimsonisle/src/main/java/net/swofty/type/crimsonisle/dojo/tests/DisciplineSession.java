package net.swofty.type.crimsonisle.dojo.tests;

import lombok.RequiredArgsConstructor;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityCreature;
import net.minestom.server.entity.EntityType;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.type.crimsonisle.dojo.DojoArena;
import net.swofty.type.crimsonisle.dojo.DojoSession;
import net.swofty.type.skyblockgeneric.crimson.DojoTest;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class DisciplineSession extends DojoSession {
    private static final int PLATFORM_RADIUS = 9;
    private static final int MAX_ZOMBIES = 10;
    private static final int SECONDS_PER_SWORD = 30;
    private static final int CORRECT_HIT_POINTS = 8;
    private static final int WRONG_HIT_POINTS = -16;

    private final Map<Entity, Weapon> zombies = new HashMap<>();
    private int unlockedSwords = 1;

    public DisciplineSession(SkyBlockPlayer player, DojoArena arena) {
        super(DojoTest.DISCIPLINE, player, arena);
    }

    @Override
    protected void build() {
        buildPlatform(PLATFORM_RADIUS, Block.POLISHED_BLACKSTONE_BRICKS);
    }

    @Override
    protected void giveItems() {
        giveSword(0);
    }

    @Override
    protected boolean endsOnFall() {
        return false;
    }

    @Override
    protected void onTick() {
        int unlocked = Math.min(Weapon.values().length, 1 + getTicks() / (SECONDS_PER_SWORD * TICKS_PER_SECOND));
        if (unlocked > unlockedSwords) {
            giveSword(unlockedSwords);
            unlockedSwords = unlocked;
        }
        if (getTicks() % 5 == 0 && zombies.size() < MAX_ZOMBIES) spawnZombie();
        if (getTicks() % 20 == 0) {
            zombies.keySet().forEach(zombie -> ((EntityCreature) zombie).getNavigator().setPathTo(player.getPosition()));
        }
    }

    private void giveSword(int index) {
        Weapon weapon = Weapon.values()[index];
        player.getInventory().setItemStack(index, item(weapon.sword, "<f>" + weapon.displayName + " Sword"));
    }

    private void spawnZombie() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        Weapon weapon = Weapon.values()[random.nextInt(unlockedSwords)];
        EntityCreature zombie = new EntityCreature(EntityType.ZOMBIE);
        zombie.setHelmet(ItemStack.of(weapon.helmet));
        name(zombie, "<f>{}", weapon.displayName);

        int range = PLATFORM_RADIUS - 1;
        Pos position = arena.standingOn(random.nextInt(-range, range + 1), 0, random.nextInt(-range, range + 1));
        zombies.put(zombie, weapon);
        spawn(zombie, position);
    }

    @Override
    protected void onAttack(Entity target) {
        Weapon weapon = zombies.remove(target);
        if (weapon == null) return;
        addPoints(player.getItemInMainHand().material() == weapon.sword ? CORRECT_HIT_POINTS : WRONG_HIT_POINTS);
        despawn(target);
    }

    @RequiredArgsConstructor
    private enum Weapon {
        WOOD("Wood", Material.WOODEN_SWORD, Material.LEATHER_HELMET),
        IRON("Iron", Material.IRON_SWORD, Material.IRON_HELMET),
        GOLD("Gold", Material.GOLDEN_SWORD, Material.GOLDEN_HELMET),
        DIAMOND("Diamond", Material.DIAMOND_SWORD, Material.DIAMOND_HELMET);

        private final String displayName;
        private final Material sword;
        private final Material helmet;
    }
}
