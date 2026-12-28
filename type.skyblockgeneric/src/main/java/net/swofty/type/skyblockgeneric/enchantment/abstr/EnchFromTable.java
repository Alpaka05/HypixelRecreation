package net.swofty.type.skyblockgeneric.enchantment.abstr;

import lombok.NonNull;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Map;

public interface EnchFromTable {

    TableLevels getLevelsFromTableToApply(@NonNull SkyBlockPlayer player);

    /** Hypixel removed bookshelf power in SkyBlock 0.26.1, nothing reads this any more. */
    default int getRequiredBookshelfPower() {
        return 0;
    }

    record TableLevels(Map<Integer, Integer> levelsFromTableToApply) {
        public int get(int level) {
            return levelsFromTableToApply.get(level);
        }

        public int minimumLevel() {
            return levelsFromTableToApply.keySet().stream().min(Integer::compareTo).orElseThrow();
        }

        public int maximumLevel() {
            return levelsFromTableToApply.keySet().stream().max(Integer::compareTo).orElseThrow();
        }
    }
}
