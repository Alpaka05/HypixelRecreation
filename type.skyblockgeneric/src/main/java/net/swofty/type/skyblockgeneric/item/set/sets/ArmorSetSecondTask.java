package net.swofty.type.skyblockgeneric.item.set.sets;

import net.minestom.server.timer.Scheduler;
import net.minestom.server.timer.Task;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.generic.utility.ScheduleUtility;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetEffectDispatcher;
import net.swofty.type.skyblockgeneric.item.set.impl.SetRepeatable;

public final class ArmorSetSecondTask implements SetRepeatable {
    @Override
    public Task getTask(Scheduler scheduler) {
        return scheduler.submitTask(() -> {
            ScheduleUtility.forEachIsolated("armor set effects", SkyBlockGenericLoader.getLoadedPlayers(), player -> {
                if (player.getInstance() != null && !player.isGhost()) ArmorSetEffectDispatcher.onSecond(player);
            });
            return TaskSchedule.seconds(1);
        });
    }
}
