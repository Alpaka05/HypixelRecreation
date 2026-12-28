package net.swofty.type.crimsonisle.kuudra;

import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.ItemStack;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkills;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Stands where it is told to and keeps what it is sent. Only takes damage when a test asks for it. */
final class KuudraTestPlayer extends KuudraPlayer {
    final List<String> messages = new ArrayList<>();
    final Map<ItemType, Integer> items = new EnumMap<>(ItemType.class);
    private final Instance world;
    Pos position = KuudraArena.ENTRY;
    ItemStack held = ItemStack.AIR;
    boolean vulnerable;
    boolean sneaking;
    boolean broughtBack;

    KuudraTestPlayer(String name, KuudraRun run) {
        super(new GameProfile(UUID.randomUUID(), name), new PlayerConnection() {
            @Override
            public void sendPacket(SendablePacket packet) {
            }

            @Override
            public SocketAddress getRemoteAddress() {
                return new InetSocketAddress(0);
            }
        });
        PlayerDataService.store(SkyBlockDomain.KEY, getUuid(),
                SkyBlockDataHandler.initUserWithDefaultData(getUuid(), UUID.randomUUID()));
        world = run.instance();
        joined = 0;
        setRun(run);
    }

    void unload() {
        PlayerDataService.evict(SkyBlockDomain.KEY, getUuid());
    }

    long count(String text) {
        return messages.stream().filter(message -> message.contains(text)).count();
    }

    void lookAtPoint(Pos target) {
        position = position.withLookAt(target.sub(0, getEyeHeight(), 0));
    }

    @Override
    public void sendMessage(Component message) {
        messages.add(PlainTextComponentSerializer.plainText().serialize(message));
    }

    @Override
    public boolean damage(Damage damage) {
        return vulnerable && super.damage(damage);
    }

    @Override
    public boolean isSneaking() {
        return sneaking;
    }

    @Override
    public ItemStack getItemInMainHand() {
        return held == null ? ItemStack.AIR : held;
    }

    @Override
    public Instance getInstance() {
        return world;
    }

    @Override
    public Pos getPosition() {
        return position == null ? Pos.ZERO : position;
    }

    @Override
    public CompletableFuture<Void> teleport(Pos target, Vec velocity, long[] chunks, int flags, boolean confirm) {
        position = target;
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public CompletableFuture<Void> setInstance(Instance instance, Pos spawnPosition) {
        broughtBack = true;
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public void addAndUpdateItem(SkyBlockItem item) {
        items.merge(item.getAttributeHandler().getPotentialType(), item.getAmount(), Integer::sum);
    }

    @Override
    public void addAndUpdateItem(ItemType item) {
        items.merge(item, 1, Integer::sum);
    }

    @Override
    public int getAmountInInventory(ItemType type) {
        return items.getOrDefault(type, 0);
    }

    @Override
    public List<SkyBlockItem> takeItem(ItemType type, int amount) {
        if (getAmountInInventory(type) < amount) return null;
        items.merge(type, -amount, Integer::sum);
        return List.of(new SkyBlockItem(type, amount));
    }

    @Override
    public boolean hasTalisman(ItemType talisman) {
        return getAmountInInventory(talisman) > 0;
    }

    @Override
    public DatapointSkills.PlayerSkills getSkills() {
        return new DatapointSkills.PlayerSkills(new HashMap<>(), ItemStatistics.empty()) {
            @Override
            public Integer getCurrentLevel(SkillCategories category) {
                return 50;
            }

            @Override
            public void increase(SkyBlockPlayer player, SkillCategories category, Double value, double bonusWisdom, SkyBlockMob source) {
            }
        };
    }

    @Override
    public Text getFullDisplayName() {
        return Text.of("{}", getUsername());
    }

    @Override
    public float getMaxHealth() {
        return 100;
    }

    @Override
    public void playSound(Sound sound, Sound.Emitter emitter) {
    }

    @Override
    public void playSound(Sound sound) {
    }
}
