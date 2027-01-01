package net.swofty.type.skyblockgeneric.item.handlers.necromancy;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.entity.metadata.display.ItemDisplayMeta;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.tag.Tag;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributeSouls.Soul;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.generic.entity.InteractionEntity;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss.CrimsonMinibossMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;

/** Raise Souls: monsters killed with the weapon leave their soul, which it absorbs and raises to fight for its owner. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Necromancy {
    private static final int MAX_SOULS = 3;
    private static final int REAPER_MASK_SOULS = 2;
    private static final List<ItemType> SOUL_WHISPER_PIECES = List.of(ItemType.NECROMANCER_LORD_CHESTPLATE,
            ItemType.NECROMANCER_LORD_LEGGINGS, ItemType.NECROMANCER_LORD_BOOTS);
    private static final double SOUL_WHISPER_DAMAGE = 1.2;
    private static final int INVENTORY_SLOTS = 36;
    /** Hypixel does not publish how long a soul stays on the ground. */
    private static final Duration SOUL_LIFETIME = Duration.ofMinutes(1);
    private static final Map<EntityType, Material> SKULLS = Map.of(
            EntityType.ZOMBIE, Material.ZOMBIE_HEAD,
            EntityType.HUSK, Material.ZOMBIE_HEAD,
            EntityType.DROWNED, Material.ZOMBIE_HEAD,
            EntityType.ZOMBIE_VILLAGER, Material.ZOMBIE_HEAD,
            EntityType.ZOMBIFIED_PIGLIN, Material.ZOMBIE_HEAD,
            EntityType.SKELETON, Material.SKELETON_SKULL,
            EntityType.STRAY, Material.SKELETON_SKULL,
            EntityType.WITHER_SKELETON, Material.WITHER_SKELETON_SKULL);
    private static final Tag<Integer> SUMMON_COST = Tag.Transient("raise_souls_cost");
    private static final Map<UUID, List<RaisedSoul>> RAISED = new ConcurrentHashMap<>();

    public static RegisteredAbility ability() {
        return new RegisteredAbility("RAISE_SOULS", "Raise Souls",
                (_, _) -> "<7>Monsters you kill using this item will drop their soul. You can click on their souls on the "
                        + "ground using this item to absorb them and then spawn them to fight by your side.\n\n"
                        + "<7>Mana cost is based on the power of the monsters that you summon. Shift right-click to view "
                        + "and remove souls from this item. If your summoned monster dies the soul will be removed.\n\n"
                        + "<7>Max Souls: <d>" + MAX_SOULS,
                RegisteredAbility.AbilityActivation.RIGHT_CLICK, 20, new SummonCost(),
                (player, item, _, _) -> {
                    if (!player.isSneaking()) return summon(player, item);
                    player.openView(new GUISouls());
                    return false;
                });
    }

    private static boolean isNecromancerWeapon(SkyBlockItem item) {
        return item.getAttributeHandler().getPotentialType() == ItemType.REAPER_SCYTHE;
    }

    public static void onMobKilled(SkyBlockPlayer player, SkyBlockMob mob) {
        if (!SKULLS.containsKey(mob.getEntityType()) || mob instanceof SlayerBossMob || mob instanceof CrimsonMinibossMob
                || mob.getLastDamageSource() == null || !mob.getLastDamageSource().getType().equals(DamageType.PLAYER_ATTACK)
                || !isNecromancerWeapon(new SkyBlockItem(player.getItemInMainHand()))
                || ThreadLocalRandom.current().nextDouble(100) >= soulChance(mob.getLevel())) return;
        dropSoul(player, soulOf(mob), mob.getInstance(), mob.getPosition());
    }

    /** In percent: the higher the level of the monster, the rarer its soul. */
    static int soulChance(int level) {
        return Math.clamp(100 - level, 1, 100);
    }

    static Soul soulOf(SkyBlockMob mob) {
        return new Soul(mob.getDisplayName(), mob.getLevel(), mob.getEntityType().name(),
                mob.getBaseStatistics().getOverall(ItemStatistic.HEALTH), mob.getBaseStatistics().getOverall(ItemStatistic.DAMAGE));
    }

    private static void dropSoul(SkyBlockPlayer player, Soul soul, @Nullable Instance instance, Pos position) {
        if (instance == null) return;
        Entity skull = new Entity(EntityType.ITEM_DISPLAY);
        skull.setNoGravity(true);
        skull.editEntityMeta(ItemDisplayMeta.class, meta -> meta.setItemStack(ItemStack.of(skullOf(soul))));
        InteractionEntity clickArea = new InteractionEntity(1, 1, (_, event) -> {
            if (event.getTarget().isRemoved() || !absorb(player, soul)) return;
            event.getTarget().remove();
            skull.remove();
        });
        // Only the killer sees the soul and can therefore absorb it
        skull.setAutoViewable(false);
        clickArea.setAutoViewable(false);
        skull.setInstance(instance, position.withView(0, 0).add(0, 0.5, 0)).thenRun(() -> skull.addViewer(player));
        clickArea.setInstance(instance, position).thenRun(() -> clickArea.addViewer(player));
        skull.scheduleRemove(SOUL_LIFETIME);
        clickArea.scheduleRemove(SOUL_LIFETIME);
    }

    static Material skullOf(Soul soul) {
        return SKULLS.getOrDefault(EntityType.fromKey(soul.entityType()), Material.SKELETON_SKULL);
    }

    /** @return false if the player does not hold a weapon with room for the soul */
    static boolean absorb(SkyBlockPlayer player, Soul soul) {
        SkyBlockItem weapon = new SkyBlockItem(player.getItemInMainHand());
        if (!isNecromancerWeapon(weapon) || weapon.getAttributeHandler().getSouls().size() >= maxSouls(player)) return false;
        List<Soul> souls = new ArrayList<>(weapon.getAttributeHandler().getSouls());
        souls.add(soul);
        player.updateItemInSlot(player.getHeldSlot(), item -> item.getAttributeHandler().setSouls(souls));
        player.playSound(Sound.sound(Key.key("entity.experience_orb.pickup"), Sound.Source.PLAYER, 1f, 1f));
        return true;
    }

    static int maxSouls(SkyBlockPlayer player) {
        Set<ItemType> worn = ArmorSetContext.getWornItems(player);
        return MAX_SOULS + (worn.contains(ItemType.REAPER_MASK) ? REAPER_MASK_SOULS : 0)
                + (int) SOUL_WHISPER_PIECES.stream().filter(worn::contains).count();
    }

    static double damageMultiplier(SkyBlockPlayer player) {
        Set<ItemType> worn = ArmorSetContext.getWornItems(player);
        return worn.containsAll(SOUL_WHISPER_PIECES) && worn.contains(ItemType.NECROMANCER_LORD_HELMET) ? SOUL_WHISPER_DAMAGE : 1;
    }

    static int manaCost(List<Soul> souls) {
        return souls.stream().mapToInt(soul ->
                (int) (Math.round(soul.damage() / 50) + Math.round(soul.health() / 100_000))).sum();
    }

    /** The souls of the weapon that are not fighting at the moment, as many as the player can have raised. */
    static List<Soul> resting(SkyBlockPlayer player, SkyBlockItem weapon) {
        List<Soul> resting = new ArrayList<>(weapon.getAttributeHandler().getSouls());
        List<RaisedSoul> raised = raisedBy(player);
        raised.forEach(soul -> resting.remove(soul.getSoul()));
        return resting.subList(0, Math.clamp(maxSouls(player) - raised.size(), 0, resting.size()));
    }

    static List<RaisedSoul> raisedBy(SkyBlockPlayer player) {
        return RAISED.getOrDefault(player.getUuid(), List.of());
    }

    static boolean summon(SkyBlockPlayer player, SkyBlockItem weapon) {
        List<Soul> resting = List.copyOf(resting(player, weapon));
        if (resting.isEmpty()) return false;
        player.setTag(SUMMON_COST, manaCost(resting));
        for (Soul soul : resting) {
            RaisedSoul raised = new RaisedSoul(player, soul);
            RAISED.computeIfAbsent(player.getUuid(), _ -> new CopyOnWriteArrayList<>()).add(raised);
            raised.setInstance(player.getInstance(), player.getPosition());
        }
        return true;
    }

    static void forget(SkyBlockPlayer player, RaisedSoul raised) {
        RAISED.computeIfPresent(player.getUuid(), (_, souls) -> {
            souls.remove(raised);
            return souls.isEmpty() ? null : souls;
        });
    }

    /** Takes one such soul out of the weapon it is stored in. */
    static void removeSoul(SkyBlockPlayer player, Soul soul) {
        for (int slot = 0; slot < INVENTORY_SLOTS; slot++) {
            List<Soul> souls = new ArrayList<>(new SkyBlockItem(player.getInventory().getItemStack(slot))
                    .getAttributeHandler().getSouls());
            if (!souls.remove(soul)) continue;
            player.updateItemInSlot(slot, item -> item.getAttributeHandler().setSouls(souls));
            return;
        }
    }

    private static final class SummonCost extends RegisteredAbility.AbilityManaCost {
        private SummonCost() {
            super(0);
        }

        @Override
        protected int baseCost(SkyBlockPlayer player) {
            return player.isSneaking() ? 0 : manaCost(resting(player, new SkyBlockItem(player.getItemInMainHand())));
        }

        @Override
        public void onUse(SkyBlockPlayer player, RegisteredAbility ability) {
            new RegisteredAbility.AbilityManaCost(player.getTag(SUMMON_COST)).onUse(player, ability);
        }

        @Override
        public @Nullable String getLoreDisplay(SkyBlockItem item) {
            return null;
        }
    }
}
