package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;

import java.util.List;

public final class FrozenBlazeFrozenBlazingAuraEffect extends BlazingAuraEffect {
    private static final double SLOWNESS_PERCENT = 15;

    public FrozenBlazeFrozenBlazingAuraEffect() {
        super(300);
    }

    @Override
    public String getName() { return "Frozen Blazing Aura"; }

    @Override
    protected List<String> describeAura() {
        return List.of("Damages mobs in a <a>5 <7>block range for",
                "<a>300 <7>base damage + <a>3% <7>of their max",
                "<c>❤ Health <7>every second and applies",
                "<b>Slowness I <7>for <e>4 <7>seconds.");
    }

    @Override
    protected void affect(SkyBlockMob mob) {
        mob.slow(SLOWNESS_PERCENT, 4_000);
    }
}
