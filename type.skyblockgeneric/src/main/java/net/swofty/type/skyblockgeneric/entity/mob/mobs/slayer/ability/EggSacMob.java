package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.metadata.other.ArmorStandMeta;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * An egg sac of the Broodfather's Web of Lies. It breaks after a number of hits, however strong.
 *
 * <p>SkyHanni highlights it by its two name stands, {@code SHOOT ME!} and the hatch timer with the
 * hits left, {@code 12s 3/4}. The hitbox is an invisible slime, since arrows pass armour stands.
 */
final class EggSacMob extends SkyBlockMob {
    private final int maxHits;
    private final AtomicInteger hitsLeft;
    private final Runnable onBreak;
    private final LivingEntity body = new LivingEntity(EntityType.ARMOR_STAND);
    private int hatchSeconds;

    EggSacMob(int hits, int hatchSeconds, Runnable onBreak) {
        super(EntityType.SLIME, false);
        this.maxHits = hits;
        this.hitsLeft = new AtomicInteger(hits);
        this.onBreak = onBreak;
        this.hatchSeconds = hatchSeconds;
        initializeMob();
        setInvisible(true);
        setNoGravity(true);
        setSilent(true);
    }

    int hitsLeft() {
        return hitsLeft.get();
    }

    /** Counts one second down and says whether the sac hatches now. */
    boolean countDown() {
        hatchSeconds--;
        setExtraNameTagLine(0, timerLine());
        return hatchSeconds <= 0;
    }

    @Override
    public void onSpawn() {
        body.setNoGravity(true);
        body.setInvisible(true);
        body.editEntityMeta(ArmorStandMeta.class, meta -> {
            meta.setMarker(true);
            meta.setSmall(true);
        });
        body.setHelmet(ItemStack.of(Material.COBWEB));
        body.setInstance(getInstance(), getPosition());
    }

    @Override
    public boolean damage(@NotNull Damage damage) {
        int left = hitsLeft.decrementAndGet();
        if (left < 0) {
            return false;
        }
        setExtraNameTagLine(0, timerLine());
        if (left == 0) {
            remove();
            onBreak.run();
        }
        return true;
    }

    @Override
    public void remove() {
        body.remove();
        super.remove();
    }

    @Override
    public Text buildNameTag() {
        return Text.of("<c><l>SHOOT ME!");
    }

    @Override
    protected List<Text> getExtraNameTagLines() {
        return List.of(timerLine());
    }

    private Text timerLine() {
        return Text.of("<e>{}s <a>{}/{}", hatchSeconds, Math.max(0, hitsLeft.get()), maxHits);
    }

    @Override public boolean hasCollision() { return false; }
    @Override public String getDisplayName() { return "Egg Sac"; }
    @Override public Integer getLevel() { return 1; }
    @Override public List<GoalSelector> getGoalSelectors() { return List.of(); }
    @Override public List<TargetSelector> getTargetSelectors() { return List.of(); }
    @Override public @Nullable SkyBlockLootTable getLootTable() { return null; }
    @Override public SkillCategories getSkillCategory() { return SkillCategories.COMBAT; }
    @Override public long damageCooldown() { return 1000L; }
    @Override public OtherLoot getOtherLoot() { return new OtherLoot(0, 0, 0); }
    @Override public List<MobType> getMobTypes() { return List.of(MobType.ARTHROPOD); }

    @Override
    public ItemStatistics getBaseStatistics() {
        return ItemStatistics.builder().withBase(ItemStatistic.HEALTH, (double) maxHits).build();
    }
}
