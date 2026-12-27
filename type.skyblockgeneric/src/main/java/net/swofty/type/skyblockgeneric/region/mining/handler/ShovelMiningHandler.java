package net.swofty.type.skyblockgeneric.region.mining.handler;

import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.ShovelComponent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;

import java.util.List;

/**
 * Mining handler for soft blocks such as red sand and mycelium. They ignore Mining Speed and use
 * vanilla hardness instead, so any tool or a bare hand breaks them and shovels are faster.
 */
public class ShovelMiningHandler implements SkyBlockMiningHandler {
    private static final double TICKS_PER_HARDNESS = 30;

    private final double hardness;

    public ShovelMiningHandler(double hardness) {
        this.hardness = hardness;
    }

    @Override
    public List<Class<? extends SkyBlockItemComponent>> getValidToolComponents() {
        return List.of();
    }

    @Override
    public double getStrength() {
        return hardness;
    }

    @Override
    public int getMiningPowerRequirement() {
        return 0;
    }

    @Override
    public boolean usesVanillaBreakTime() {
        return true;
    }

    @Override
    public int getFixedBreakTime() {
        return breakTime(1);
    }

    @Override
    public int getBreakTimeForTool(SkyBlockItem tool) {
        if (tool == null || !tool.hasComponent(ShovelComponent.class)) return getFixedBreakTime();
        return breakTime(shovelSpeed(tool.getMaterial().key().value()));
    }

    static int shovelSpeed(String material) {
        return switch (material) {
            case "wooden_shovel" -> 2;
            case "stone_shovel" -> 4;
            case "iron_shovel" -> 6;
            case "golden_shovel" -> 12;
            default -> 8;
        };
    }

    int breakTime(int toolSpeed) {
        return Math.max(1, (int) Math.ceil(hardness * TICKS_PER_HARDNESS / toolSpeed));
    }

    @Override
    public String getHandlerName() {
        return "Shovel";
    }
}
