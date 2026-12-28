package net.swofty.type.skyblockgeneric.entity;

import lombok.Getter;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.metadata.other.FishingHookMeta;
import net.minestom.server.event.entity.EntityTickEvent;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.sound.SoundEvent;
import net.minestom.server.timer.Scheduler;
import net.swofty.commons.ServerType;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.fishing.item.FishingItemSupport;
import net.swofty.type.skyblockgeneric.fishing.FishingMedium;
import net.swofty.type.skyblockgeneric.fishing.FishingService;
import net.swofty.type.skyblockgeneric.fishing.FishingSession;
import net.swofty.type.skyblockgeneric.fishing.lava.GoldenFishService;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.fishing.FishingTiming;
import net.swofty.type.skyblockgeneric.fishing.hotspot.FishingHotspotService;
import net.swofty.type.skyblockgeneric.item.components.FishingBaitComponent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.flying_fish.RapidDecayAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.minestom.server.tag.Tag;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.entity.hologram.HologramEntity;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.random.RandomGenerator;

public class FishingHook {

	public static final List<FishingHook> activeHooks = new CopyOnWriteArrayList<>();
	private static final double INITIAL_SPEED_MULTIPLIER = 10.0;
	private static final double BOB_SPEED = 0.1;
	private static final double BOB_AMOUNT = 0.09;
	private static final double SURFACE_OFFSET = -0.02;
	private static final double MAX_PULL_DOWN = 0.3;
	private static final double PULL_DOWN_RECOVERY_SPEED = 0.016666666666666666;
	private static final double CONTROLLER_DRAG = 0.2;
	private static final double WATER_CHECK_OFFSET = -0.2;
	private static final Tag<String> ITEM_TYPE = Tag.String("item_type");
	private static final int BITE_WINDOW_TICKS = 20;
	private static final double MAX_RISE_PER_TICK = 0.5;
	private static final double MAX_OWNER_DISTANCE = 32;
	private static final double INDICATOR_OFFSET = 0.6;
	private static final double FISH_BLOCKS_PER_TICK = 0.1;
	private final SkyBlockPlayer owner;
	private final SkyBlockItem rod;
	private final FishingMedium requiredMedium;
	private final Entity hook;
	private final Entity controller;
	@Getter
	private boolean isRemoved = false;
	private double bobTick = 0;
	private double pullDownOffset = 0;
	private Double stableWaterY = null;
	private final HologramEntity indicator = new HologramEntity(Text.empty());
	private final int heldSlot;
	private final String heldItemType;
	private int approachTicks;
	private int countdownTicks;
	private int biteWindowTicks;
	private double fishAngle;
	private boolean sessionStarted = false;

	public FishingHook(SkyBlockPlayer owner, SkyBlockItem rod) {
		this.owner = owner;
		this.rod = rod;
		this.heldSlot = owner.getHeldSlot();
		this.heldItemType = owner.getItemInMainHand().getTag(ITEM_TYPE);
		ItemType rodType = rod.getAttributeHandler().getPotentialType();
		var rodMetadata = FishingItemSupport.getRodMetadata(rodType == null ? null : rodType.name());
        this.requiredMedium = rodMetadata == null ? FishingMedium.WATER : rodMetadata.getMedium();

		this.hook = new Entity(EntityType.FISHING_BOBBER);
		this.hook.editEntityMeta(FishingHookMeta.class, meta -> {
			meta.setOwnerEntity(owner);
		});

		this.controller = new Entity(EntityType.TEXT_DISPLAY);
		this.controller.setNoGravity(true);

		this.controller.eventNode().addListener(EntityTickEvent.class,
				event -> tick(event.getEntity()));
	}

	public static FishingHook getFishingHookForOwner(@NotNull SkyBlockPlayer owner) {
		for (FishingHook fishingHook : activeHooks) {
			if (!fishingHook.owner.getUuid().equals(owner.getUuid())) continue;
			if (fishingHook.owner == owner && !fishingHook.controller.isRemoved()) return fishingHook;
			fishingHook.remove();
		}
		return null;
	}

	public static int countNear(@NotNull SkyBlockPlayer player, double radius, int limit) {
		return (int) activeHooks.stream()
				.filter(hook -> !hook.controller.isRemoved() && hook.controller.getInstance() == player.getInstance())
				.filter(hook -> hook.controller.getPosition().distanceSquared(player.getPosition()) <= radius * radius)
				.limit(limit).count();
	}

	public static void removeAll(@NotNull SkyBlockPlayer owner) {
		for (FishingHook fishingHook : activeHooks) {
			if (fishingHook.owner == owner) fishingHook.remove();
		}
	}

	public void spawn(Instance instance) {
		Pos spawnPos = owner.getPosition().add(0, owner.getEyeHeight(), 0);
		spawn(instance, spawnPos);
	}

	public void spawn(Instance instance, Pos pos) {
		activeHooks.add(this);
		this.controller.setInstance(instance, pos);
		this.hook.setInstance(instance, pos);
		this.controller.addPassenger(hook);
		this.indicator.setAutoViewable(false);
		this.indicator.setInstance(instance, pos);
		this.controller.setVelocity(owner.getPosition().direction().mul(INITIAL_SPEED_MULTIPLIER));
		float pitch = (float) 1/3 + (float) (Math.random() * (0.5 - 1.0 / 3.0));
		owner.playSound(
				Sound.sound()
						.type(Key.key("entity.fishing_bobber.throw"))
						.source(Sound.Source.NEUTRAL)
						.volume(0.5f)
						.pitch(pitch)
						.build()
		);
	}

	private boolean shouldKeepExisting() {
		// Checks if the user is still in the same instance as the hook
		Instance instance = controller.getInstance();
		if (instance == null) return false;
		if (owner.getInstance() != instance) return false;
		if (owner.getPosition().distanceSquared(controller.getPosition()) > MAX_OWNER_DISTANCE * MAX_OWNER_DISTANCE) return false;
		// Checks if the owner is still holding the rod they cast
		return owner.getHeldSlot() == heldSlot
			&& Objects.equals(owner.getItemInMainHand().getTag(ITEM_TYPE), heldItemType);
	}

	private void tick(@NotNull Entity controller) {
		Instance instance = controller.getInstance();
		if (instance == null) return;
		if (!shouldKeepExisting()) {
			remove();
			return;
		}

		Pos pos = controller.getPosition();
		FishingMedium mediumAtHook = getCurrentMedium();
		if (mediumAtHook == null) {
			if (sessionStarted) {
				FishingService.clearSession(owner.getUuid());
				sessionStarted = false;
				hideIndicator();
			}
			stableWaterY = null;
			controller.setNoGravity(false); // Re-enable gravity to fall/stop
			return;
		}

		if (mediumAtHook != requiredMedium) {
			remove();
			return;
		}

		// Hook is in valid fishing liquid
		controller.setNoGravity(true);
		if (stableWaterY == null) {
			// First time hitting water, establish stable surface Y
			stableWaterY = getWaterSurface(instance, pos) + SURFACE_OFFSET;
			bobTick = 0;
			pullDownOffset = 0;
			// show particles
			instance.playSound(Sound.sound()
					.type(SoundEvent.ENTITY_FISHING_BOBBER_SPLASH)
					.source(Sound.Source.PLAYER)
					.volume(0.25f)
					.pitch(0.8f) // 0.6-1.4 in vanilla
					.build()
			);
			instance.sendGroupedPacket(new ParticlePacket(
					Particle.SPLASH,
					controller.getPosition(),
					new Pos(0.1, 0.001, 0.1),
					0, 5
			));
			startFishingSession();
		}

		bobTick += BOB_SPEED;
		double yBob = Math.sin(bobTick) * BOB_AMOUNT;

		pullDownOffset = Math.max(pullDownOffset - PULL_DOWN_RECOVERY_SPEED, 0);
		double targetY = Math.min(stableWaterY + yBob - pullDownOffset, pos.y() + MAX_RISE_PER_TICK);
		Pos targetPos = new Pos(pos.x(), targetY, pos.z());

		controller.teleport(targetPos);
		controller.setVelocity(controller.getVelocity().mul(CONTROLLER_DRAG));
		tickBite(targetPos);
	}

	public boolean notInWater() {
		return getCurrentMedium() == null;
	}

	public void showBiteAnimation() {
		Instance instance = controller.getInstance();
		if (instance == null) return;

		instance.playSound(Sound.sound()
				.type(SoundEvent.ENTITY_FISHING_BOBBER_SPLASH)
				.source(Sound.Source.PLAYER)
				.build()
		);
		instance.sendGroupedPacket(new ParticlePacket(
				Particle.SPLASH,
				controller.getPosition(),
				new Pos(0.1, 0.001, 0.1),
				0, 20
		));

		pullDownOffset = Math.min(pullDownOffset + 0.15, MAX_PULL_DOWN);
		bobTick += Math.PI / 6;
	}

	public void remove() {
		activeHooks.remove(this);
		if (this.isRemoved) return;
		this.isRemoved = true;
		FishingService.clearSession(owner.getUuid());
		indicator.remove();
		hook.remove();
		controller.remove();
	}

	public void tryRetrieve(SkyBlockItem rodInHand) {
		if (owner.onReelIn(getSpawnPosition())) return;
		if (requiredMedium == FishingMedium.LAVA && GoldenFishService.tryHook(owner, rodInHand, getSpawnPosition())) {
			return;
		}
		FishingSession session = FishingService.getSession(owner.getUuid());
		if (session == null || !session.biteReady() || System.currentTimeMillis() > session.biteWindowEndsAt()) {
			return;
		}

		FishingService.resolveCatch(owner, rodInHand, this);
	}

	private double getWaterSurface(Instance instance, Pos pos) {
		int blockY = pos.blockY();
		if (!requiredMedium.matches(instance.getBlock(pos))) {
			blockY = (int) Math.floor(pos.y() + WATER_CHECK_OFFSET);
		}
		while (requiredMedium.matches(instance.getBlock(pos.blockX(), blockY + 1, pos.blockZ()))) {
			blockY++;
		}

		String levelStr = instance.getBlock(pos.blockX(), blockY, pos.blockZ()).getProperty("level");
		int level = levelStr == null ? 0 : Integer.parseInt(levelStr);
		// Levels of 8 and above are falling liquid, which fills the whole block
		return blockY + (level == 0 || level >= 8 ? 1.0 : (8 - level) / 8.0);
	}

	public Scheduler getScheduler() {
		return hook.scheduler();
	}

	public Instance getInstance() {
		return controller.getInstance();
	}

	public Pos getSpawnPosition() {
		return controller.getPosition();
	}

	private void startFishingSession() {
		if (sessionStarted) {
			return;
		}

		FishingSession session = FishingService.beginCast(owner, rod, requiredMedium);
		sessionStarted = true;
		if (requiredMedium == FishingMedium.LAVA && HypixelConst.getTypeLoader().getType() == ServerType.SKYBLOCK_CRIMSON_ISLE) {
			GoldenFishService.onCast(owner, controller.getPosition());
		}
        FishingBaitComponent bait = FishingItemSupport.getBait(session.baitItemId());
		waitForNextBite(bait);
	}

	private void waitForNextBite(@Nullable FishingBaitComponent bait) {
		biteWindowTicks = 0;
		fishAngle = Math.random() * Math.PI * 2;
		RandomGenerator random = RandomGenerator.getDefault();
		if (FishingTiming.attractsInstantly(
				FishingService.enchantmentLevel(rod, EnchantmentType.FLASH) * RapidDecayAbility.flashMultiplier(owner), random)) {
			approachTicks = 1;
			countdownTicks = 0;
			return;
		}

		ItemStatistics hotspotBuffs = FishingHotspotService.getActiveHotspotBuffs(owner, requiredMedium, controller.getPosition());
		approachTicks = (int) FishingService.computeWaitTicks(owner, rod, bait, hotspotBuffs);
		countdownTicks = FishingTiming.countdownTicks(FishingService.enchantmentLevel(rod, EnchantmentType.QUICK_BITE), random);
	}

	private void tickBite(Pos position) {
		FishingSession session = FishingService.getSession(owner.getUuid());
		if (session == null || session.resolved()) return;

		if (approachTicks > 0) {
			approachTicks--;
		} else if (countdownTicks > 0) {
			// Hypixel shows tenths of a second, which change every second tick
			if (countdownTicks % 2 == 0 || !indicator.isViewer(owner)) {
				showIndicator(position, Text.of("<e><l>{}", String.format(Locale.ROOT, "%.1f", countdownTicks / 20D)));
			}
			showApproachingFish(position);
			countdownTicks--;
		} else if (biteWindowTicks == 0) {
			long now = System.currentTimeMillis();
			FishingService.updateSession(session.withBiteTiming(now, now + BITE_WINDOW_TICKS * 50L).withBiteReady(true));
			biteWindowTicks = BITE_WINDOW_TICKS;
			showIndicator(position, Text.of("<c><l>!!!"));
			showBiteAnimation();
		} else if (--biteWindowTicks == 0) {
			FishingService.updateSession(session.withBiteReady(false));
			hideIndicator();
			waitForNextBite(FishingItemSupport.getBait(session.baitItemId()));
		}
	}

	private void showIndicator(Pos position, Text text) {
		indicator.setText(text);
		indicator.teleport(position.add(0, INDICATOR_OFFSET, 0));
		indicator.addViewer(owner);
	}

	private void hideIndicator() {
		indicator.removeViewer(owner);
	}

	private void showApproachingFish(Pos position) {
		if (requiredMedium != FishingMedium.WATER) return;
		double distance = countdownTicks * FISH_BLOCKS_PER_TICK;
		controller.getInstance().sendGroupedPacket(new ParticlePacket(
				Particle.FISHING,
				position.add(Math.cos(fishAngle) * distance, 0.1, Math.sin(fishAngle) * distance),
				Pos.ZERO,
				0, 1
		));
	}

	private FishingMedium getCurrentMedium() {
		Instance instance = controller.getInstance();
		if (instance == null) {
			return null;
		}

		Pos pos = controller.getPosition();
		FishingMedium current = FishingMedium.fromBlock(instance.getBlock(pos));
		return current != null ? current : FishingMedium.fromBlock(instance.getBlock(pos.add(0, WATER_CHECK_OFFSET, 0)));
	}
}
