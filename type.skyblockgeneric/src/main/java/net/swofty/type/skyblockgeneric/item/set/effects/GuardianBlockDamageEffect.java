package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetCooldown;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

public final class GuardianBlockDamageEffect extends ArmorSetEffect {
    private final ArmorSetCooldown cooldown = new ArmorSetCooldown(60_000);

    @Override
    public String getName() { return "Block Damage"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.ABILITY; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("If you are at full <c>❤ Health<7>, the first damage",
                "you take will be nullified.",
                "<8>Cooldown: <a>60s");
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }

    @Override
    public float modifyIncomingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        SkyBlockPlayer player = context.player();
        return damage > 0 && player.getHealth() >= player.getMaxHealth() && cooldown.use(player) ? 0 : damage;
    }
}
