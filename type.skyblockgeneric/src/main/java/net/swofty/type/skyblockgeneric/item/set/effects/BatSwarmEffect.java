package net.swofty.type.skyblockgeneric.item.set.effects;

import net.minestom.server.entity.EntityType;
import net.swofty.commons.ServerType;
import net.swofty.commons.StringUtility;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetCooldown;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

abstract class BatSwarmEffect extends ArmorSetEffect {
    private final int damage;
    private final ArmorSetCooldown cooldown = new ArmorSetCooldown(30_000);
    private final double intelligenceScaling;

    protected BatSwarmEffect(int damage, double intelligenceScaling) {
        this.damage = damage;
        this.intelligenceScaling = intelligenceScaling;
    }

    @Override
    public String getName() { return "Bat Swarm"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.ABILITY; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Summons two bats that will follow you",
                "and attack nearby enemies, dealing",
                "<c>" + StringUtility.commaify(damage) + " <7>damage upon exploding. Your",
                "bats will not spawn on your island.");
    }

    @Override
    public void onSecond(ArmorSetContext context) {
        SkyBlockPlayer player = context.player();
        if (isOn(ServerType.SKYBLOCK_ISLAND) || !cooldown.isReady(player)) return;
        if (SeekingMinion.launch(player, EntityType.BAT, 2, AbilityDamage.initial(player, damage, intelligenceScaling))) {
            cooldown.use(player);
        }
    }
}
