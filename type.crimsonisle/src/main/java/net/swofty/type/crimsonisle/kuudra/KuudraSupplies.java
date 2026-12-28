package net.swofty.type.crimsonisle.kuudra;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.title.Title;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.metadata.other.InteractionMeta;
import net.minestom.server.instance.block.Block;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.crimson.CrimsonEssencePerk;
import net.swofty.type.skyblockgeneric.entity.NameTagStand;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Elle's supplies: the crates in the lava, the piles which become the Ballista, and its fuel. */
@RequiredArgsConstructor
class KuudraSupplies {
    static final int FUEL_CELLS = 4;
    private static final int[] PICKUP_TICKS = {60, 80, 100, 120, 140};
    private static final double HOOK_REACH = 7;
    private static final double PULL_BLOCKS = 7;
    private static final double MAXIMUM_MOVEMENT = 0.5;
    private static final int PROGRESS_BARS = 20;

    private static final int CARRY_LIMIT_TICKS = 60 * 20;
    private static final double CARRY_DAMAGE_LIMIT = 0.75;

    private static final double PROGRESS_PER_PUNCH = 3;
    private static final int PUNCH_COOLDOWN_TICKS = 4;
    private static final int FRESH_TOOLS_TICKS = 5 * 20;
    private static final double SLAM_PROGRESS_LOSS = 10;
    private static final double MOB_PROGRESS_LOSS = 1;
    private static final List<String> SLAM_LINES = List.of("BRUH", "That's a lot of damage!",
            "I'm sure that'll buff out... I hope..", "Argh, that didn't sound healthy.",
            "Guys!! You need to focus the tentacles!");
    private static final Map<ItemType, double[]> ORGANS = Map.of(
            ItemType.KUUDRAS_KIDNEY, new double[]{10, 5},
            ItemType.KUUDRAS_LUNG, new double[]{20, 10},
            ItemType.KUUDRAS_HEART, new double[]{30, 15});

    private final KuudraRun run;
    @Getter
    private final List<KuudraCrate> crates = new ArrayList<>();
    @Getter
    private final List<Pile> piles = new ArrayList<>();
    @Getter
    private int fuel;
    private int buildsFromTick = Integer.MAX_VALUE;

    void dropSupplies() {
        for (Pos position : KuudraArena.SUPPLY_PILES) piles.add(new Pile(position));
        dropCrates(KuudraArena.SUPPLY_PILES.size(), false);
    }

    void dropFuel() {
        fuel = 0;
        dropCrates(FUEL_CELLS, true);
    }

    private void dropCrates(int amount, boolean fuelCells) {
        List<Pos> spots = new ArrayList<>(KuudraArena.CRATE_SPOTS);
        Collections.shuffle(spots, run.random());
        for (int index = 0; index < amount; index++) {
            crates.add(new KuudraCrate(run.instance(), spots.get(index), fuelCells));
        }
    }

    long recovered() {
        return piles.stream().filter(pile -> pile.received).count();
    }

    /** How far the Ballista is built, in percent. */
    double progress() {
        return piles.stream().mapToDouble(pile -> pile.progress).average().orElse(0);
    }

    // ------------------------------------------------------------------ crates

    void onReelIn(KuudraPlayer player, Pos hook) {
        crates.stream()
                .filter(crate -> crate.getHolder() == null && !crate.isWithinReach())
                .filter(crate -> Math.hypot(crate.position().x() - hook.x(), crate.position().z() - hook.z()) <= HOOK_REACH)
                .findFirst()
                .ifPresent(crate -> {
                    crate.pull(PULL_BLOCKS * (1 + run.member(player).perk(KuudraPerk.STEADY_HANDS) / 100)
                            * (1 + CrimsonEssencePerk.STRONGARM.getValue(player) / 100));
                    run.playSound("entity.generic.splash", 1F);
                });
    }

    boolean onInteract(KuudraMember member, Entity target) {
        for (KuudraCrate crate : crates) {
            if (crate.getHitbox() != target) continue;
            startPicking(member, crate);
            return true;
        }
        for (Pile pile : piles) {
            if (pile.hitbox != target) continue;
            place(member, pile);
            return true;
        }
        return false;
    }

    private void startPicking(KuudraMember member, KuudraCrate crate) {
        if (!crate.isWithinReach() || member.getCarrying() != null || member.getPicking() == crate) return;
        if (crate.getHolder() != null) {
            member.getPlayer().sendMessage("<c>Someone else is currently trying to pick up these supplies!");
            return;
        }
        stopPicking(member);
        crate.setHolder(member);
        member.setPicking(crate);
        member.setPickingFrom(member.getPlayer().getPosition());
        member.setPickingTicks(0);
        member.setPickingNeeded(pickupTicks(member));
    }

    void stopPicking(KuudraMember member) {
        if (member.getPicking() != null) member.getPicking().setHolder(null);
        member.setPicking(null);
    }

    void tick(KuudraMember member) {
        if (member.getPicking() != null) tickPicking(member);
        if (member.getCarrying() == null) return;
        member.setCarryingTicks(member.getCarryingTicks() + 1);
        if (member.getCarryingTicks() > CARRY_LIMIT_TICKS) drop(member);
    }

    private void tickPicking(KuudraMember member) {
        KuudraPlayer player = member.getPlayer();
        if (player.getPosition().distance(member.getPickingFrom()) > MAXIMUM_MOVEMENT) {
            stopPicking(member);
            player.sendMessage("<c>You moved and the Chest slipped out of your hands!");
            return;
        }
        int needed = member.getPickingNeeded();
        int ticks = member.getPickingTicks() + 1;
        member.setPickingTicks(ticks);
        if (ticks % 5 == 1) {
            int percent = 100 * (ticks - 1) / needed;
            int filled = PROGRESS_BARS * percent / 100;
            player.showTitle(Text.of("<8>[<a>{}<f>{}<8>] <b>{}%", "|".repeat(filled), "|".repeat(PROGRESS_BARS - filled), percent),
                    Text.empty(), Title.Times.times(Duration.ZERO, Duration.ofMillis(500), Duration.ZERO));
        }
        if (ticks < needed) return;

        KuudraCrate crate = member.getPicking();
        member.setPicking(null);
        member.setCarrying(crate);
        member.setCarryingTicks(0);
        member.setHurtWhileCarrying(0);
        crate.setVisible(false);
        player.sendMessage(crate.isFuel() ? "<a>You retrieved some of Elle's fuel cells from the Lava!"
                : "<a>You retrieved some of Elle's supplies from the Lava!");
    }

    int pickupTicks(KuudraMember member) {
        double ticks = PICKUP_TICKS[run.getTier().ordinal()] * (1 - organ(member, 0) / 100);
        return (int) (Math.ceil(ticks / 5) * 5 / (1 + member.perk(KuudraPerk.STEADY_HANDS) / 100));
    }

    private static double organ(KuudraMember member, int effect) {
        return ORGANS.entrySet().stream()
                .filter(entry -> member.getPlayer().hasTalisman(entry.getKey()))
                .mapToDouble(entry -> entry.getValue()[effect]).max().orElse(0);
    }

    private void place(KuudraMember member, Pile pile) {
        KuudraCrate crate = member.getCarrying();
        if (crate == null || crate.isFuel() || pile.received) return;
        consume(member, crate);
        pile.receive();
        run.broadcast("{} <a>recovered one of Elle's supplies! <8>({}/{})", member.getPlayer().getFullDisplayName(),
                recovered(), piles.size());
        run.playSound("block.note_block.pling", 1.5F);
        if (recovered() == piles.size()) run.onSuppliesRecovered();
    }

    /** @return whether the player brought a fuel cell */
    boolean loadFuel(KuudraMember member) {
        KuudraCrate crate = member.getCarrying();
        if (crate == null || !crate.isFuel()) return false;
        consume(member, crate);
        fuel++;
        run.broadcast("{} <a>recovered one of Elle's fuel cells! <8>({}/{})", member.getPlayer().getFullDisplayName(), fuel, FUEL_CELLS);
        run.playSound("block.note_block.pling", 1.5F);
        return true;
    }

    private void consume(KuudraMember member, KuudraCrate crate) {
        member.setCarrying(null);
        crates.remove(crate);
        crate.remove();
    }

    void onHurt(KuudraMember member, double amount) {
        if (member.getCarrying() == null) return;
        member.setHurtWhileCarrying(member.getHurtWhileCarrying() + amount);
        if (member.getHurtWhileCarrying() >= member.getPlayer().getMaxHealth() * CARRY_DAMAGE_LIMIT) drop(member);
    }

    void drop(KuudraMember member) {
        KuudraCrate crate = member.getCarrying();
        if (crate == null) return;
        member.setCarrying(null);
        crate.sinkBack();
        run.broadcast(crate.isFuel() ? "{} <c>dropped Elle's fuel back into the lava! Oops!"
                : "{} <c>dropped Elle's supplies back into the lava! Oops!", member.getPlayer().getFullDisplayName());
    }

    // ------------------------------------------------------------------ building

    void startBuilding(int fromTick) {
        buildsFromTick = fromTick;
        piles.forEach(Pile::showProgress);
    }

    boolean onPunch(KuudraMember member, Entity target) {
        Pile pile = piles.stream().filter(candidate -> candidate.hitbox == target).findFirst().orElse(null);
        if (pile == null) return false;
        if (!run.isBuilding() || run.getTick() < buildsFromTick || !member.getPlayer().isSneaking() || pile.progress >= 100
                || run.getTick() - member.getLastPunchTick() < PUNCH_COOLDOWN_TICKS) return true;
        member.setLastPunchTick(run.getTick());
        KuudraPlayer player = member.getPlayer();
        if (run.getTick() >= member.getFreshToolsUntilTick()
                && run.random().nextDouble() * 100 < CrimsonEssencePerk.FRESH_TOOLS.getValue(player)) {
            member.setFreshToolsUntilTick(run.getTick() + FRESH_TOOLS_TICKS);
            player.sendMessage("<a>Your Fresh Tools Perk bonus doubles your building speed for the next {} seconds!", FRESH_TOOLS_TICKS / 20);
        }
        pile.build(PROGRESS_PER_PUNCH * (1 + member.perk(KuudraPerk.BALLISTA_MECHANIC) / 100) * (1 + organ(member, 1) / 100)
                * (run.getTick() < member.getFreshToolsUntilTick() ? 2 : 1));
        run.playSound("block.anvil.use", 1.5F);
        if (progress() >= 100) run.onBallistaBuilt();
        return true;
    }

    void onBallistaSlammed() {
        if (!run.isBuilding()) return;
        damage(SLAM_PROGRESS_LOSS);
        run.elle(SLAM_LINES.get(run.random().nextInt(SLAM_LINES.size())));
    }

    void onBallistaAttacked() {
        if (run.isBuilding()) damage(MOB_PROGRESS_LOSS);
    }

    /** Finished piles stay finished. */
    private void damage(double amount) {
        piles.stream().filter(pile -> pile.progress > 0 && pile.progress < 100).findAny().ifPresent(pile -> pile.build(-amount));
    }

    void remove() {
        crates.forEach(KuudraCrate::remove);
        crates.clear();
        piles.forEach(Pile::remove);
    }

    final class Pile {
        @Getter
        private final Entity hitbox = new Entity(EntityType.INTERACTION);
        private final NameTagStand state = new NameTagStand(Text.of("<b><l>SUPPLY PILE"));
        private final NameTagStand hint = new NameTagStand(Text.of("<e><l>BRING SUPPLY CHEST HERE"));
        private final Pos position;
        private boolean received;
        private double progress;

        private Pile(Pos position) {
            this.position = position.add(0.5, 0, 0.5);
            hitbox.setNoGravity(true);
            hitbox.editEntityMeta(InteractionMeta.class, meta -> {
                meta.setWidth(1.6F);
                meta.setHeight(1.6F);
                meta.setResponse(true);
            });
            hitbox.setInstance(run.instance(), this.position);
            state.setInstance(run.instance(), this.position.add(0, 2.1, 0));
            hint.setInstance(run.instance(), this.position.add(0, 1.8, 0));
        }

        private void receive() {
            received = true;
            run.instance().setBlock(position, Block.CHEST);
            state.setText(Text.empty());
            hint.setText(Text.of("<a><l>SUPPLIES RECEIVED"));
        }

        private void showProgress() {
            state.setText(progress >= 100 ? Text.of("<b>PROGRESS: <a>COMPLETE") : Text.of("<b>PROGRESS: <e>{}%", (int) progress));
            hint.setText(progress >= 100 ? Text.empty() : Text.of("<e><l>SNEAK + PUNCH"));
        }

        private void build(double amount) {
            progress = Math.clamp(progress + amount, 0, 100);
            if (progress >= 100) run.instance().setBlock(position, Block.IRON_BLOCK);
            showProgress();
        }

        private void remove() {
            hitbox.remove();
            state.remove();
            hint.remove();
        }
    }
}
