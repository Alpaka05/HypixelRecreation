package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SkeletonBoneShieldEffect extends ArmorSetEffect {
    private static final int BONES = 3;
    private static final long REGENERATION_MS = 30_000;

    private final Map<UUID, Deque<Long>> used = new ConcurrentHashMap<>();

    @Override
    public String getName() { return "Bone Shield"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.ABILITY; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("A Bone Shield will surround you,",
                "nullifying damage you take but",
                "consuming a bone in the process.",
                "Bones regenerate every <a>30 <7>seconds.");
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }

    @Override
    public float modifyIncomingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        return damage > 0 && useBone(context.player().getUuid(), System.currentTimeMillis()) ? 0 : damage;
    }

    synchronized boolean useBone(UUID wearer, long now) {
        Deque<Long> usedBones = used.computeIfAbsent(wearer, _ -> new ArrayDeque<>());
        while (!usedBones.isEmpty() && now >= usedBones.peek()) usedBones.poll();
        if (usedBones.size() >= BONES) return false;
        long last = usedBones.isEmpty() ? now : usedBones.peekLast();
        usedBones.add(last + REGENERATION_MS);
        return true;
    }
}
