package net.swofty.type.skyblockgeneric.entity;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.metadata.other.FishingHookMeta;
import net.minestom.server.instance.Instance;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;
import net.swofty.type.skyblockgeneric.race.RaceManager;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** The bobber of a Grappling Hook. Reeling it in flings the owner towards it. */
public class GrapplingHook extends Entity {
    private static final Map<UUID, GrapplingHook> ACTIVE = new ConcurrentHashMap<>();
    private static final String COOLDOWN = "GRAPPLING_HOOK";
    private static final long COOLDOWN_MS = 2000;
    private static final double THROW_BLOCKS_PER_TICK = 1.5;
    private static final double GRAVITY_PER_TICK = 0.04;
    private static final double MAX_ROPE_LENGTH = 33;
    private static final double PULL_PER_BLOCK = 2;
    private static final double MAX_PULL = 40;
    private static final double LIFT = 6;
    private static final double BAT_PERSON_MULTIPLIER = 1.5;

    private final SkyBlockPlayer owner;
    private Vec velocityPerTick;
    private boolean anchored;

    private GrapplingHook(SkyBlockPlayer owner, double power) {
        super(EntityType.FISHING_BOBBER);
        this.owner = owner;
        this.velocityPerTick = owner.getPosition().direction().mul(THROW_BLOCKS_PER_TICK * power);
        setNoGravity(true);
        this.hasPhysics = false;
        editEntityMeta(FishingHookMeta.class, meta -> meta.setOwnerEntity(owner));
    }

    public static void use(SkyBlockPlayer player) {
        if (RaceManager.forbidsGrapplingHook(player)) return;
        boolean batPerson = player.getArmorSet() == ArmorSetRegistry.BAT_PERSON;
        double power = batPerson ? BAT_PERSON_MULTIPLIER : 1;
        GrapplingHook active = ACTIVE.get(player.getUuid());
        if (active == null) {
            GrapplingHook hook = new GrapplingHook(player, power);
            ACTIVE.put(player.getUuid(), hook);
            hook.setInstance(player.getInstance(), player.getPosition().add(0, player.getEyeHeight(), 0));
            player.playSound(Sound.sound(Key.key("entity.fishing_bobber.throw"), Sound.Source.NEUTRAL, 0.5f, 0.4f));
            return;
        }

        active.remove();
        player.playSound(Sound.sound(Key.key("entity.fishing_bobber.retrieve"), Sound.Source.NEUTRAL, 1f, 1f));
        if (!batPerson && player.getAbilityHandler().getBuff(COOLDOWN) > 0) {
            player.sendMessage("<c>Whoa! Slow down there!");
            return;
        }
        player.getAbilityHandler().setBuff(COOLDOWN, 1, COOLDOWN_MS);
        player.setVelocity(pull(player.getPosition(), active.getPosition(), power));
    }

    public static Vec pull(Pos from, Pos hook, double power) {
        Vec rope = hook.sub(from).asVec();
        if (rope.isZero()) return Vec.ZERO;
        double speed = Math.min(MAX_PULL, rope.length() * PULL_PER_BLOCK) * power;
        return rope.normalize().mul(speed).add(0, LIFT, 0);
    }

    @Override
    public void update(long time) {
        Instance instance = getInstance();
        if (instance == null) return;
        if (!owner.isOnline() || owner.getInstance() != instance || !isHeld()
                || getPosition().distance(owner.getPosition()) > MAX_ROPE_LENGTH * BAT_PERSON_MULTIPLIER) {
            remove();
            return;
        }
        if (anchored) return;

        velocityPerTick = velocityPerTick.sub(0, GRAVITY_PER_TICK, 0);
        int steps = Math.max(1, (int) Math.ceil(velocityPerTick.length() / 0.4));
        Pos position = getPosition();
        for (int step = 0; step < steps; step++) {
            Pos next = position.add(velocityPerTick.div(steps));
            if (!instance.isChunkLoaded(next) || instance.getBlock(next).solid()) {
                anchored = true;
                break;
            }
            position = next;
        }
        refreshPosition(position);
    }

    private boolean isHeld() {
        return new SkyBlockItem(owner.getItemInMainHand()).getAttributeHandler().getPotentialType() == ItemType.GRAPPLING_HOOK;
    }

    @Override
    public void remove() {
        ACTIVE.remove(owner.getUuid(), this);
        super.remove();
    }
}
