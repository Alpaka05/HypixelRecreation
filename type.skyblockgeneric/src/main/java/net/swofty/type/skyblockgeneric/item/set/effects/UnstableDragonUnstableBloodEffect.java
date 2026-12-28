package net.swofty.type.skyblockgeneric.item.set.effects;

import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.ServerType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetCooldown;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.DAMAGE;

public final class UnstableDragonUnstableBloodEffect extends ArmorSetEffect {
    private static final double RADIUS = 8;
    private static final double DAMAGE = 3_000;

    private final ArmorSetCooldown cooldown = new ArmorSetCooldown(15_000);

    @Override
    public String getName() { return "Unstable Blood"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Sometimes strikes nearby mobs with",
                "lightning. It's unstable!");
    }

    @Override
    public void onSecond(ArmorSetContext context) {
        SkyBlockPlayer player = context.player();
        if (isOn(ServerType.SKYBLOCK_ISLAND)) return;
        List<SkyBlockMob> mobs = AbilityDamage.mobsWithin(player.getInstance(), player.getPosition(), RADIUS);
        if (mobs.isEmpty() || !cooldown.use(player)) return;
        for (SkyBlockMob mob : mobs) {
            Entity lightning = new Entity(EntityType.LIGHTNING_BOLT);
            lightning.setInstance(player.getInstance(), mob.getPosition());
            lightning.scheduler().scheduleTask(lightning::remove, TaskSchedule.tick(10), TaskSchedule.stop());
            AbilityDamage.hit(player, mob, DAMAGE);
        }
    }
}
