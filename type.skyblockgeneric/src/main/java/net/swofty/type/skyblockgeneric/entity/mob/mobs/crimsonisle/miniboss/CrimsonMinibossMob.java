package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss;

import lombok.AccessLevel;
import lombok.Getter;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.ai.target.ClosestEntityTarget;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.swofty.commons.ChatUtility;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.data.datapoints.DatapointLong;
import net.swofty.type.generic.event.HypixelEventHandler;
import net.swofty.type.generic.gui.inventory.item.GUIMaterial;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.entity.mob.BestiaryMob;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.loottable.LootAffector;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.slayer.SlayerFormat;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A Crimson Isle miniboss. Everyone who dealt enough damage gets the kill, the XP and their own loot
 * roll; the killing blow does not matter.
 */
public abstract class CrimsonMinibossMob extends BestiaryMob {
    private static final double ANNOUNCE_RANGE = 64;
    private static final String SEPARATOR = "▬".repeat(64);

    @Getter(AccessLevel.PROTECTED)
    private final MinibossDamageTally damageTally = new MinibossDamageTally();
    private final Map<BlockVec, Block> replacedBlocks = new ConcurrentHashMap<>();
    private float healthBeforeHit;
    private int fightTicks;
    /** Where the boss spawned, on the floor of its arena. */
    @Getter(AccessLevel.PROTECTED)
    private Pos home;

    protected CrimsonMinibossMob(CrimsonMiniboss kind) {
        super(kind.getEntityType());
    }

    /** Must be a constant: the mob's constructor reads it before any subclass field exists. */
    public abstract CrimsonMiniboss kind();

    /** Runs every tick while the boss is alive. */
    protected abstract void fightTick(int tick);

    /** Removes everything the fight left in the world, both on death and when the boss is taken away. */
    protected void cleanup() {
        restoreBlocks();
    }

    /** How much of a hit gets through; 0 means the boss is immune to it. */
    protected float acceptDamage(Damage damage) {
        return kind().getArena().contains(getPosition()) ? damage.getAmount() : 0;
    }

    @Override
    public void spawn() {
        home = getPosition();
        super.spawn();
    }

    @Override
    public void tick(long time) {
        super.tick(time);
        if (getInstance() == null || isDead() || isRemoved()) return;
        fightTick(++fightTicks);
    }

    @Override
    public synchronized boolean damage(@NotNull Damage damage) {
        if (isDead() || isRemoved()) return false;
        float amount = acceptDamage(damage);
        if (amount <= 0) return false;
        Damage applied = amount == damage.getAmount() ? damage : new Damage(damage.getType(), damage.getSource(),
                damage.getAttacker(), damage.getSourcePosition(), amount);

        healthBeforeHit = getHealth();
        boolean result = super.damage(applied);
        if (result && !isDead() && applied.getAttacker() instanceof SkyBlockPlayer player) {
            damageTally.add(player.getUuid(), healthBeforeHit - getHealth());
        }
        return result;
    }

    @Override
    public void kill() {
        cleanup();
        super.kill();
    }

    @Override
    public void remove() {
        cleanup();
        super.remove();
    }

    /** {@link #rewardKill} pays everyone their own loot, so there are no drops for the killer alone. */
    @Override
    protected @Nullable SkyBlockPlayer lootRecipient(@Nullable SkyBlockPlayer killer) {
        return null;
    }

    @Override
    protected void rewardKill(SkyBlockPlayer killer) {
        damageTally.add(killer.getUuid(), healthBeforeHit);
        List<MinibossDamageTally.Entry> ranking = damageTally.ranking();
        for (MinibossDamageTally.Entry entry : ranking) {
            SkyBlockPlayer player = SkyBlockGenericLoader.getFromUUID(entry.player());
            if (player == null || player.getInstance() != getInstance()) continue;
            if (damageTally.qualifiesForLoot(entry.player())) reward(player);
        }
        for (SkyBlockPlayer player : MinibossCombat.players(getInstance())) {
            if (damageTally.of(player.getUuid()) > 0 || isInAnnounceRange(player)) {
                sendSummary(player, killer, ranking);
            }
        }
    }

    protected void reward(SkyBlockPlayer player) {
        HypixelEventHandler.callCustomEvent(new PlayerKilledSkyBlockMobEvent(player, this));
        player.getSkills().increase(player, getSkillCategory(), (double) getOtherLoot().getSkillXPAmount());

        DatapointLong essence = player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.CRIMSON_ESSENCE, DatapointLong.class);
        essence.setValue(essence.getValue() + kind().getCrimsonEssence());
        player.sendMessage("<d>Crimson Essence <8>x{}", kind().getCrimsonEssence());

        List<SkyBlockLootTable.LootRecord> drops = getLootTable().roll(player, this, record ->
                CrimsonMinibossLoot.usesMagicFind(record.getItemType()) ? List.of(LootAffector.MAGIC_FIND) : List.of());
        for (SkyBlockLootTable.LootRecord drop : drops) {
            player.giveLoot(createLoot(drop), drop.getAmount(), getPosition());
            drop.getRarity().announcement().announce(player, drop.getItemType().getDisplayName());
        }
    }

    protected SkyBlockItem createLoot(SkyBlockLootTable.LootRecord drop) {
        return new SkyBlockItem(drop.getItemType(), drop.getAmount());
    }

    private void sendSummary(SkyBlockPlayer viewer, SkyBlockPlayer killer, List<MinibossDamageTally.Entry> ranking) {
        String title = kind().getDisplayName().toUpperCase(Locale.ROOT) + " DOWN!";
        viewer.sendMessage("<a><l>{}", SEPARATOR);
        viewer.sendMessage("<f>{}<6><l>{}", ChatUtility.FontInfo.getCenterSpaces(title), title);
        viewer.sendMessage(Text.empty());
        viewer.sendMessage("<center><a>{}<7> dealt the final blow.</center>", killer.getUsername());
        viewer.sendMessage(Text.empty());
        String[] places = {"<e><l>1st Damager", "<6><l>2nd Damager", "<c><l>3rd Damager"};
        for (int place = 0; place < places.length; place++) {
            if (place >= ranking.size()) {
                viewer.sendMessage("<center>" + places[place] + "</l><7> - N/A</center>");
                continue;
            }
            MinibossDamageTally.Entry entry = ranking.get(place);
            SkyBlockPlayer damager = SkyBlockGenericLoader.getFromUUID(entry.player());
            viewer.sendMessage("<center>" + places[place] + "</l><7> - <a>{}<7> - <e>{}</center>",
                    damager == null ? "Unknown" : damager.getUsername(), SlayerFormat.commas(Math.round(entry.damage())));
        }
        viewer.sendMessage(Text.empty());
        int position = position(ranking, viewer.getUuid());
        viewer.sendMessage("<center><e>Your Damage: <a>{} <7>(Position #{})</center>",
                SlayerFormat.commas(Math.round(damageTally.of(viewer.getUuid()))), position == 0 ? "N/A" : position);
        viewer.sendMessage("<a><l>{}", SEPARATOR);
    }

    static int position(List<MinibossDamageTally.Entry> ranking, UUID player) {
        for (int i = 0; i < ranking.size(); i++) {
            if (ranking.get(i).player().equals(player)) return i + 1;
        }
        return 0;
    }

    public void announceSpawn() {
        for (SkyBlockPlayer player : MinibossCombat.players(getInstance())) {
            if (isInAnnounceRange(player)) {
                player.sendMessage("<c><l>BEWARE - {} Is Spawning.", kind().getDisplayName());
            }
        }
    }

    private boolean isInAnnounceRange(SkyBlockPlayer player) {
        return kind().getArena().contains(player.getPosition(), ANNOUNCE_RANGE);
    }

    @Override
    public Text buildNameTag() {
        StringBuilder symbols = new StringBuilder();
        for (MobType type : getMobTypes()) {
            symbols.append(type.getColor()).append(type.getNameTagSymbol());
        }
        return Text.of("<e>﴾ <8>[<7>Lv{}<8>] {} <c><l>{}</l> {} <e>﴿",
                getLevel(), Text.parse(symbols.toString()), getDisplayName(), healthDisplay());
    }

    protected Text healthDisplay() {
        return Text.of("<a>{}<f>/<a>{}<c>❤", SlayerFormat.health(getHealth()),
                SlayerFormat.health(getAttributeValue(Attribute.MAX_HEALTH)));
    }

    protected void refreshNameTag() {
        updateCustomName(buildNameTag());
    }

    protected void setMaxHealth(double maxHealth) {
        getAttribute(Attribute.MAX_HEALTH).setBaseValue(maxHealth);
    }

    protected double healthRatio() {
        return getHealth() / getAttributeValue(Attribute.MAX_HEALTH);
    }

    protected List<SkyBlockPlayer> arenaPlayers() {
        return MinibossCombat.players(getInstance()).stream()
                .filter(player -> kind().getArena().contains(player.getPosition()))
                .toList();
    }

    /** Brings a boss that chases players back if it got pushed or lured out of its arena. */
    protected void returnToArena() {
        if (kind().getArena().contains(getPosition(), 2)) return;
        getVanillaNavigator().stop();
        teleport(home);
    }

    protected double floorAt(Point point, double fallback) {
        Double floor = kind().getArena().floorBelow(getInstance(), point.x(), point.z(), point.y() + 2);
        return floor == null ? fallback : floor;
    }

    /** Swaps a solid block until {@link #restoreBlock} or the end of the fight. */
    protected boolean replaceBlock(Point point, Block block) {
        Instance instance = getInstance();
        BlockVec position = point.asBlockVec();
        if (instance == null || !instance.isChunkLoaded(position)) return false;
        Block original = instance.getBlock(position);
        if (!original.solid() || replacedBlocks.putIfAbsent(position, original) != null) return false;
        instance.setBlock(position, block);
        return true;
    }

    protected void restoreBlock(Point point) {
        Instance instance = getInstance();
        Block original = replacedBlocks.remove(point.asBlockVec());
        if (instance != null && original != null) instance.setBlock(point, original);
    }

    protected void restoreBlocks() {
        List.copyOf(replacedBlocks.keySet()).forEach(this::restoreBlock);
    }

    @Override
    public void updateNewViewer(@NotNull Player player) {
        super.updateNewViewer(player);
        // A player-shaped mob only exists for the client after SkyBlockMob's own spawn packet.
        if (getEntityType() == EntityType.PLAYER) player.sendPacket(getEquipmentsPacket());
    }

    @Override public String getDisplayName() { return kind().getDisplayName(); }
    @Override public Integer getLevel() { return kind().getLevel(); }
    @Override public List<MobType> getMobTypes() { return kind().getMobTypes(); }
    @Override public OtherLoot getOtherLoot() { return kind().getOtherLoot(); }
    @Override public SkyBlockLootTable getLootTable() { return CrimsonMinibossLoot.of(kind()); }
    @Override public SkillCategories getSkillCategory() { return SkillCategories.COMBAT; }
    @Override public long damageCooldown() { return 500; }
    @Override public int getMaxBestiaryTier() { return 15; }
    @Override public int getBestiaryBracket() { return 7; }
    @Override public String getMobID() { return kind().getMobId(); }
    @Override public GUIMaterial getGuiMaterial() { return new GUIMaterial(kind().getIcon()); }
    @Override public List<GoalSelector> getGoalSelectors() { return List.of(); }

    @Override
    public List<TargetSelector> getTargetSelectors() {
        return List.of(new ClosestEntityTarget(this, 24, entity -> entity instanceof SkyBlockPlayer player
                && !player.isDead() && kind().getArena().contains(player.getPosition())));
    }

    @Override
    public ItemStatistics getBaseStatistics() {
        return ItemStatistics.builder()
                .withBase(ItemStatistic.HEALTH, kind().getHealth())
                .withBase(ItemStatistic.DAMAGE, kind().getDamage())
                .withBase(ItemStatistic.SPEED, 110D)
                .build();
    }
}
