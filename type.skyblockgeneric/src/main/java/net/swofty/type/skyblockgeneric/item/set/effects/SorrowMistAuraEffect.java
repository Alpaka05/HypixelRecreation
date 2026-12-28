package net.swofty.type.skyblockgeneric.item.set.effects;

import net.minestom.server.entity.LivingEntity;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

public final class SorrowMistAuraEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Mist Aura"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Hides the wearer in a guise of mist,",
                "multiplying damage from ghosts by",
                "<c>0.6x<7>.");
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 2; }

    @Override
    public float modifyIncomingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        return isGhost(mob) ? damage * 0.6F : damage;
    }

    static boolean isGhost(LivingEntity enemy) {
        return enemy instanceof SkyBlockMob mob && mob.getDisplayName().equals("Ghost");
    }
}
