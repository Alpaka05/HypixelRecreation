package net.swofty.type.crimsonisle.matriarch;

import lombok.Getter;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.title.Title;
import net.minestom.server.component.DataComponents;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.entity.metadata.display.AbstractDisplayMeta;
import net.minestom.server.entity.metadata.display.BlockDisplayMeta;
import net.minestom.server.entity.metadata.display.ItemDisplayMeta;
import net.minestom.server.entity.metadata.other.InteractionMeta;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCrimsonIsle.CrimsonIsleData;
import net.swofty.type.skyblockgeneric.hunting.AttributeEffectService;
import net.swofty.type.skyblockgeneric.hunting.AttributeId;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.equipment.CrimsonEquipment;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.DeathMessageCreator;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/** One player's visit to the Belly of the Beast. Everything it spawns is only visible to that player. */
class StomachRun {
    static final Pos ENTRANCE = new Pos(-540.5, 11, -888.5);
    static final Pos EXIT = new Pos(-526.5, 40, -888.5, 90, 0);
    static final List<Pos> PEARL_PILES = List.of(
            new Pos(-543.5, 14.5, -898.5), new Pos(-530.5, 14.5, -889.5), new Pos(-548.5, 14.5, -885.5));
    static final List<Pos> TONSILS = List.of(new Pos(-542.5, 27.5, -888.5), new Pos(-539.5, 27.5, -888.5));

    private static final Pos LOWER_CORNER = new Pos(-558, 9, -904);
    private static final Pos UPPER_CORNER = new Pos(-526, 34, -873);
    private static final int PIGS_PER_TONSIL = 5;
    private static final int HITS_NEEDED = 3;
    private static final double TONSIL_BOOST = 12;
    private static final double ACID_START = 10;
    private static final double ACID_RISE_PER_TICK = 1D / 100;
    private static final float ACID_DAMAGE = 5;
    private static final int ACID_DAMAGE_INTERVAL = 20;
    private static final AttributeId MATRIARCH_CUBS = AttributeId.parse("L27");

    @Getter
    private final SkyBlockPlayer player;
    private final Instance instance;
    private final List<Entity> entities = new ArrayList<>();
    private final Map<Entity, Integer> pileHits = new HashMap<>();
    private final Map<Entity, Entity> pileDisplays = new HashMap<>();
    private final List<Entity> pigs = new ArrayList<>();
    private Entity acid;
    private int tonsilHits;
    @Getter
    private int collected;
    private boolean touchedAcid;
    private int ticks;
    @Getter
    private boolean finished;

    StomachRun(SkyBlockPlayer player, Instance instance) {
        this.player = player;
        this.instance = instance;
    }

    void start(int availablePearls) {
        player.setReducedToBaseStatistics(true);
        player.setHealth(player.getMaxHealth());
        player.teleport(ENTRANCE);

        for (int i = 0; i < Math.min(availablePearls, PEARL_PILES.size()); i++) spawnPile(PEARL_PILES.get(i));
        TONSILS.forEach(this::spawnTonsil);
        acid = new Entity(EntityType.BLOCK_DISPLAY);
        acid.editEntityMeta(BlockDisplayMeta.class, meta -> {
            meta.setBlockState(Block.LIME_STAINED_GLASS);
            meta.setHasNoGravity(true);
            meta.setScale(new Vec(UPPER_CORNER.x() - LOWER_CORNER.x(), 0.1, UPPER_CORNER.z() - LOWER_CORNER.z()));
            meta.setPosRotInterpolationDuration(ACID_DAMAGE_INTERVAL);
        });
        spawn(acid, LOWER_CORNER.withY(ACID_START));
    }

    void tick() {
        if (finished) return;
        if (!player.isOnline() || player.getInstance() != instance || !isInside(player.getPosition())) {
            finish();
            return;
        }
        ticks++;
        double acidHeight = acidHeight();
        if (ticks % ACID_DAMAGE_INTERVAL != 0) return;
        acid.teleport(LOWER_CORNER.withY(acidHeight));
        if (player.getPosition().y() < acidHeight) burn();
    }

    void hit(Entity target) {
        if (finished) return;
        if (pileHits.containsKey(target)) hitPile(target);
        else if (pigs.contains(target)) hitTonsil();
    }

    void finish() {
        finished = true;
        entities.forEach(Entity::remove);
        entities.clear();
        player.setReducedToBaseStatistics(false);
    }

    double acidHeight() {
        return ACID_START + ticks * ACID_RISE_PER_TICK;
    }

    private void burn() {
        touchedAcid = true;
        Damage damage = new Damage(DamageType.GENERIC, null, null, null, ACID_DAMAGE);
        damage.setTag(DeathMessageCreator.FATE, "digested by The Matriarch");
        if (player.getHealth() <= ACID_DAMAGE) {
            finish();
            Matriarch.startDigestionCooldown(player);
        }
        player.damage(damage);
    }

    private void hitPile(Entity pile) {
        if (pileHits.merge(pile, 1, Integer::sum) < hitsNeeded()) {
            player.playSound(Sound.sound(Key.key("block.slime_block.hit"), Sound.Source.BLOCK, 1f, 1f));
            return;
        }
        pileHits.remove(pile);
        despawn(pile);
        despawn(pileDisplays.remove(pile));
        collected++;

        CrimsonIsleData data = CrimsonIsleService.getData(player);
        data.collectPearl();
        CrimsonIsleService.save(player, data);
        player.addAndUpdateItem(ItemType.HEAVY_PEARL);
        if (findsSecondPearl()) {
            player.addAndUpdateItem(ItemType.HEAVY_PEARL);
            player.sendMessage("<7>Your <6>Matriarch Cubs <7>attribute has granted you <a>1 <7>additional <6>Heavy Pearl<7>!");
        }
        player.playSuccessSound();

        if (pileHits.isEmpty()) {
            player.sendMessage("<c>Find a way to reach the top of the stomach!");
            player.showTitle(Text.of("<c>ESCAPE!"), Text.of("<c>Find a way to get to the top!"), Title.DEFAULT_TIMES);
        } else {
            player.showTitle(Text.empty(), Text.of("<b>You collected a Heavy Pearl!"),
                    Title.Times.times(Duration.ZERO, Duration.ofSeconds(2), Duration.ofMillis(500)));
        }
    }

    boolean findsSecondPearl() {
        return ThreadLocalRandom.current().nextDouble(100)
                < AttributeEffectService.value(player.getHuntingData(), MATRIARCH_CUBS);
    }

    private void hitTonsil() {
        player.playSound(Sound.sound(Key.key("entity.pig.hurt"), Sound.Source.HOSTILE, 1f, 0.6f));
        if (++tonsilHits < hitsNeeded()) {
            player.setVelocity(new Vec(0, TONSIL_BOOST, 0));
            return;
        }
        boolean perfect = collected >= CrimsonIsleData.PEARLS_PER_BATCH && !touchedAcid;
        finish();
        player.teleport(EXIT);
        if (perfect) player.getAchievementHandler().addProgressByTrigger("skyblock.the_perfect_heist_trigger", 1);
    }

    private int hitsNeeded() {
        return CrimsonEquipment.getWorn(player).contains(ItemType.FLAMING_FIST) ? 1 : HITS_NEEDED;
    }

    private void spawnPile(Pos position) {
        Entity display = new Entity(EntityType.ITEM_DISPLAY);
        display.editEntityMeta(ItemDisplayMeta.class, meta -> {
            meta.setItemStack(new SkyBlockItem(ItemType.HEAVY_PEARL).getItemStack());
            meta.setHasNoGravity(true);
            meta.setScale(new Vec(1.5));
            meta.setBillboardRenderConstraints(AbstractDisplayMeta.BillboardConstraints.VERTICAL);
        });
        spawn(display, position.add(0, 0.75, 0));

        Entity hitbox = new Entity(EntityType.INTERACTION);
        hitbox.editEntityMeta(InteractionMeta.class, meta -> {
            meta.setWidth(1.5f);
            meta.setHeight(1.5f);
            meta.setResponse(true);
            meta.setHasNoGravity(true);
        });
        spawn(hitbox, position);
        pileHits.put(hitbox, 0);
        pileDisplays.put(hitbox, display);
    }

    private void spawnTonsil(Pos bottom) {
        for (int i = 0; i < PIGS_PER_TONSIL; i++) {
            Entity pig = new Entity(EntityType.PIG);
            pig.setNoGravity(true);
            pig.set(DataComponents.CUSTOM_NAME, Text.of("Dinnerbone").asComponent());
            pigs.add(pig);
            spawn(pig, bottom.add(0, i * 0.9, 0));
        }
    }

    private void spawn(Entity entity, Pos position) {
        entity.setAutoViewable(false);
        entities.add(entity);
        entity.setInstance(instance, position).thenRun(() -> {
            if (!entity.isRemoved()) entity.addViewer(player);
        });
    }

    private void despawn(Entity entity) {
        entities.remove(entity);
        entity.remove();
    }

    static boolean isInside(Pos position) {
        return position.x() >= LOWER_CORNER.x() && position.x() <= UPPER_CORNER.x()
                && position.y() >= LOWER_CORNER.y() && position.y() <= UPPER_CORNER.y()
                && position.z() >= LOWER_CORNER.z() && position.z() <= UPPER_CORNER.z();
    }
}
