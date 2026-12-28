package net.swofty.type.skyblockgeneric.item.set.effects;

import java.util.List;

public final class BlazeBlazingAuraEffect extends BlazingAuraEffect {
    public BlazeBlazingAuraEffect() {
        super(0);
    }

    @Override
    public String getName() { return "Blazing Aura"; }

    @Override
    protected List<String> describeAura() {
        return List.of("Damages mobs within <a>5 <7>blocks for <a>3%",
                "of their max <c>❤ Health <7>per second.");
    }
}
