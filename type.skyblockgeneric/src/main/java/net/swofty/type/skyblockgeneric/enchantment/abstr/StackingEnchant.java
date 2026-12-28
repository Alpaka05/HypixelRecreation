package net.swofty.type.skyblockgeneric.enchantment.abstr;

/** Levels up through use instead of being combined. The progress is stored on the item. */
public interface StackingEnchant extends Ench {

    /** Total progress every level needs, starting with level I. */
    long[] getLevelRequirements();

    String getProgressDescription(String amount);

    default int levelFor(long progress) {
        long[] requirements = getLevelRequirements();
        int level = 1;
        while (level < requirements.length && progress >= requirements[level]) level++;
        return level;
    }
}
