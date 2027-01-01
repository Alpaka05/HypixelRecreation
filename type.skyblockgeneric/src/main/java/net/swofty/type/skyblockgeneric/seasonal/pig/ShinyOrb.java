package net.swofty.type.skyblockgeneric.seasonal.pig;

import net.swofty.type.skyblockgeneric.potion.Mixin;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import lombok.Getter;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.timer.Task;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.entity.InteractionEntity;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.pigyear.MobShinyPig;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** An orb placed for a Shiny Pig: the pig explodes away from it, and once it is back the orb can be looted. */
public final class ShinyOrb {
    private static final String TEXTURE = "82cde068e99a4f98c31f87b4cc06be14b229aca4f7281a416c7e2f553223db74";
    /** How the pig flies off and how long the orb waits are not published. */
    private static final int EXPLOSION_TICKS = 20;
    private static final int LANDED_TICKS = EXPLOSION_TICKS + 40;
    private static final int LIFETIME_TICKS = 60 * 20;
    private static final int CHECK_TICKS = 5;
    private static final double LAUNCH_SPEED = 20;
    private static final double LAUNCH_LIFT = 12;
    private static final double CHARGE_DISTANCE = 2.5;

    @Getter
    private final SkyBlockPlayer owner;
    private final MobShinyPig pig;
    private final Pos position;
    private final LivingEntity stand = new LivingEntity(EntityType.ARMOR_STAND);
    private final InteractionEntity clickArea;
    private final Task task;
    private int age;
    private boolean charged;

    public static void place(SkyBlockPlayer player, MobShinyPig pig) {
        if (pig.hasOrb() || pig.isRemoved() || player.takeItem(ItemType.SHINY_ORB, 1) == null) return;
        pig.follow(new ShinyOrb(player, pig));
    }

    private ShinyOrb(SkyBlockPlayer owner, MobShinyPig pig) {
        this.owner = owner;
        this.pig = pig;
        this.position = pig.getPosition().withView(0, 0);

        stand.setInvisible(true);
        stand.setNoGravity(true);
        stand.setHelmet(ItemStacks.head(TEXTURE, Text.empty(), List.of()).build());
        stand.setInstance(pig.getInstance(), position);
        clickArea = new InteractionEntity(1, 2.2f, (player, _) -> {
            if (player == owner) loot();
        });
        clickArea.setInstance(pig.getInstance(), position);
        task = stand.scheduler().buildTask(this::tick).repeat(TaskSchedule.tick(CHECK_TICKS)).schedule();
    }

    private void tick() {
        age += CHECK_TICKS;
        if (!owner.isOnline() || owner.getInstance() != stand.getInstance() || age >= LIFETIME_TICKS) {
            owner.sendMessage("<c>Your Shiny Orb and associated pig expired and disappeared.");
            remove();
        } else if (age == EXPLOSION_TICKS) {
            explode();
        } else if (!charged && age >= LANDED_TICKS && pig.getPosition().distance(position) <= CHARGE_DISTANCE) {
            charged = true;
            owner.sendMessage("<6><l>SHINY! <e>The orb is charged! Click on it for loot!");
            owner.playSound(Sound.sound(Key.key("entity.player.levelup"), Sound.Source.PLAYER, 1f, 1f));
        }
    }

    private void explode() {
        double angle = ThreadLocalRandom.current().nextDouble(2 * Math.PI);
        pig.setVelocity(new Vec(Math.cos(angle) * LAUNCH_SPEED, LAUNCH_LIFT, Math.sin(angle) * LAUNCH_SPEED));
        owner.playSound(Sound.sound(Key.key("entity.generic.explode"), Sound.Source.NEUTRAL, 1f, 1f), position);
    }

    private void loot() {
        if (!charged || stand.isRemoved()) return;
        pig.reward(owner);
        remove();
        owner.addAndUpdateItem(new SkyBlockItem(ItemType.SHINY_SHARD));
        Text reward = ShinyOrbLoot.roll().grant(owner);
        owner.sendMessage("<6><l>SHINY! <e>You received a <9>Shiny Token <e>and {} <e>from the Shiny Pig's orb!", reward);
        if (ActiveEffectService.hasMixin(owner, Mixin.PIG_BRAIN)
                && ThreadLocalRandom.current().nextDouble() < Mixin.SHINY_PIG_EXTRA_ITEM_CHANCE) {
            owner.sendMessage("<6><l>SHINY! <e>You received an extra {} <e>from the Shiny Pig's orb!",
                    ShinyOrbLoot.roll().grant(owner));
        }
    }

    private void remove() {
        task.cancel();
        stand.remove();
        clickArea.remove();
        pig.despawnQuietly();
    }
}
