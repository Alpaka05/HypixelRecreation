package net.swofty.type.skyblockgeneric.minion;

import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import lombok.Getter;
import lombok.Setter;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.timer.ExecutionType;
import net.minestom.server.timer.Scheduler;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.generic.entity.hologram.ServerHolograms;
import net.swofty.type.generic.utility.MathUtility;
import net.swofty.type.skyblockgeneric.commands.MinionGenerationCommand;
import net.swofty.type.skyblockgeneric.entity.MinionEntityImpl;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.minion.extension.MinionExtensionData;
import net.swofty.type.skyblockgeneric.minion.extension.extensions.MinionShippingExtension;
import org.tinylog.Logger;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.List;

public record MinionHandler(Scheduler scheduler) {
    private static final int STEPS = 7;
    private static final long FAILURE_RETRY_MILLIS = 60_000L;

    public void start() {
        scheduler.submitTask(() -> {
            try {
                minionLoop();
            } catch (ConcurrentModificationException exception) {
                Logger.error(exception, "ConcurrentModificationException occurred during minion loop execution");
            }
            return TaskSchedule.tick(3);
        }, ExecutionType.TICK_END);
    }

    private void minionLoop() {
        MinionEntityImpl.getActiveMinions().forEach(minionEntity -> {
            InternalMinionTags tags = minionEntity.getIslandMinion().getInternalMinionTags();
            if (System.currentTimeMillis() < tags.getRetryAt()) return;

            try {
                tickMinion(minionEntity);
            } catch (RuntimeException exception) {
                handleFailure(minionEntity, tags, exception);
            }
        });
    }

    private void handleFailure(MinionEntityImpl minionEntity, InternalMinionTags tags, RuntimeException exception) {
        tags.setRetryAt(System.currentTimeMillis() + FAILURE_RETRY_MILLIS);
        if (tags.getState() == InternalMinionTags.State.ROTATING) {
            tags.setState(InternalMinionTags.State.IDLE);
        }

        String failure = exception.toString();
        if (failure.equals(tags.getLastFailure())) return;
        tags.setLastFailure(failure);
        Logger.error(exception, "Minion {} failed to tick", minionEntity.getMinion().getClass().getSimpleName());
    }

    private void tickMinion(MinionEntityImpl minionEntity) {
        SkyBlockMinion minion = minionEntity.getMinion();
        IslandMinionData.IslandMinion islandMinion = minionEntity.getIslandMinion();
        InternalMinionTags tags = islandMinion.getInternalMinionTags();
        Instance instance = minionEntity.getInstance();
        MinionAction action = minion.getAction();
        SkyBlockMinion.MinionTier tier = minion.getTiers().get(islandMinion.getTier() - 1);
        long lastAction = islandMinion.getLastAction();
        MinionExtensionData extensionData = islandMinion.getExtensionData();
        long timeBetweenActions = ((long) tier.timeBetweenActions() / MinionGenerationCommand.divisionFactor) * 1000L;

        //Handle percentage speed increase from both fuels and minion upgrades
        double percentageSpeedIncrease = islandMinion.getSpeedPercentage();
        percentageSpeedIncrease += instance.getPlayers().stream()
                .filter(SkyBlockPlayer.class::isInstance)
                .map(SkyBlockPlayer.class::cast)
                .mapToDouble(player -> player.getPetData().dispatch(new PetEvent.MinionSpeed(
                        player, null, islandMinion.getMinion().getItemType(), 0)).percentage())
                .max().orElse(0);
        timeBetweenActions = (long) (timeBetweenActions / (1 + (percentageSpeedIncrease / 100)));

        if (!instance.isChunkLoaded(minionEntity.getPosition().chunkX(), minionEntity.getPosition().chunkZ())) return;

        // Diagnostic trace — enable via tinylog debug level instead of uncommenting prints.
        if (Logger.isDebugEnabled()) {
            Logger.debug("Minion loop tier={} state={} step={} timeBetween={}ms timeSince={}ms",
                    islandMinion.getTier(), tags.getState(), tags.getCurrentStep(),
                    timeBetweenActions, System.currentTimeMillis() - lastAction);
        }

        //Get the extra minion range granted from minion expanders
        int extraMinionRange = islandMinion.getBonusRange();

        // Check if the minion is in a perfect location
        boolean allExpectationsMet = true;
        for (SkyBlockMinion.MinionExpectation expectation : minion.getExpectations()) {
            if (!expectation.meetsExpectation(instance, islandMinion)) {
                allExpectationsMet = false;
                break;
            }
        }

        if (!allExpectationsMet) {
            // To not overload with replacing holograms if not needed
            if (tags.getState() == InternalMinionTags.State.BAD_FULL) return;
            if (tags.getState() == InternalMinionTags.State.BAD_LOCATION) return;

            if (tags.getAssociatedHologram() != null) {
                ServerHolograms.removeExternalHologram(tags.getAssociatedHologram());
            }

            ServerHolograms.ExternalHologram hologram = ServerHolograms.ExternalHologram.builder()
                    .pos(minionEntity.getPosition())
                    .instance(instance)
                    .text(new String[]{"<c>>!\\<", "<c>This location isn't perfect! :("})
                    .build();

            tags.setState(InternalMinionTags.State.BAD_LOCATION);
            tags.setAssociatedHologram(hologram);
            ServerHolograms.addExternalHologram(hologram);
            return;
        }

        // Check if the minion is full
        if (tags.getState() != InternalMinionTags.State.ROTATING && islandMinion.isStorageFull()
                && extensionData.getOfType(MinionShippingExtension.class).getItemTypePassedIn() == null) {
            // To not overload with replacing holograms if not needed
            if (tags.getState() == InternalMinionTags.State.BAD_FULL) return;

            if (tags.getAssociatedHologram() != null) {
                ServerHolograms.removeExternalHologram(tags.getAssociatedHologram());
            }

            ServerHolograms.ExternalHologram hologram = ServerHolograms.ExternalHologram.builder()
                    .pos(minionEntity.getPosition())
                    .instance(instance)
                    .text(new String[]{"<c>>!\\<", "<c>My storage is full! :("})
                    .build();

            tags.setState(InternalMinionTags.State.BAD_FULL);
            tags.setAssociatedHologram(hologram);
            ServerHolograms.addExternalHologram(hologram);
            return;
        }

        // If the minion is in a perfect location, remove any previous not perfect holograms
        if (tags.getState() == InternalMinionTags.State.BAD_LOCATION ||
                tags.getState() == InternalMinionTags.State.BAD_FULL) {
            ServerHolograms.removeExternalHologram(tags.getAssociatedHologram());
            tags.setState(InternalMinionTags.State.IDLE);
        }

        // Handle if minion should be rotating
        if (tags.getState() == InternalMinionTags.State.ROTATING) {
            if (tags.getCurrentStep() == STEPS) {
                tags.setCurrentStep(0);
                tags.setState(InternalMinionTags.State.IDLE);
                islandMinion.setLastAction(System.currentTimeMillis());
                tags.getAction().run();
                return;
            }

            Pos point = tags.getPoints().get(tags.getCurrentStep());
            minionEntity.lookAt(point);

            tags.setCurrentStep(tags.getCurrentStep() + 1);
            return;
        }

        if (System.currentTimeMillis() - lastAction < timeBetweenActions) return;

        // Start working
        MinionAction.MinionActionEvent event = new MinionAction.MinionActionEvent();
        tags.setState(InternalMinionTags.State.ROTATING);

        List<SkyBlockItem> items = action.onAction(event, islandMinion, instance);

        Pos toLook = event.getToLook();
        List<Pos> points = MathUtility.lookSteps(minionEntity.getPosition(), toLook, STEPS);

        tags.setPoints(points);
        tags.setCurrentStep(0);
        tags.setAction(event.getAction());

        if (!items.isEmpty())
            MinionAction.onMinionIteration(islandMinion, minion, items);
    }

    @Getter
    @Setter
    public static class InternalMinionTags {
        private ServerHolograms.ExternalHologram associatedHologram;
        private State state = State.IDLE;
        private int currentStep = 0;
        private List<Pos> points = new ArrayList<>();
        private Runnable action;
        private long retryAt;
        private String lastFailure;

        public void onMinionDespawn(IslandMinionData.IslandMinion minion) {
            if (associatedHologram != null)
                ServerHolograms.removeExternalHologram(associatedHologram);
        }

        public enum State {
            IDLE,
            BAD_FULL,
            BAD_LOCATION,
            ROTATING
        }
    }
}
