package net.swofty.type.dwarvenmines.commission;

import net.swofty.commons.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public record CommissionReward(int hotmXp, int miningXp, int mithrilPowder, boolean isDailyBonus) {
	public static CommissionReward calculate(int hotmTier, boolean isHotmMaxed, boolean isDailyBonus) {
		int hotmXp;
		int miningXp;
		int mithrilPowder;

		if (!isHotmMaxed) {
			if (hotmTier == 1) {
				hotmXp = 100;
			} else if (hotmTier == 2) {
				hotmXp = 200;
			} else {
				hotmXp = 400;
			}
		} else {
			hotmXp = 0;
		}

		miningXp = ThreadLocalRandom.current().nextInt(5_000, 10_001);
		mithrilPowder = isHotmMaxed ? 1_000 : 500;

		int dailyBonusHotmXp = isDailyBonus && !isHotmMaxed ? 900 : 0;
		int dailyBonusPowder = isDailyBonus && isHotmMaxed ? 1_600 : 0;

		return new CommissionReward(
				hotmXp + dailyBonusHotmXp,
				miningXp,
				mithrilPowder + dailyBonusPowder,
				isDailyBonus
		);
	}

	public static List<Text> getRewardLore(int hotmTier, boolean isHotmMaxed, boolean isDailyBonus) {
		List<Text> lore = new ArrayList<>();

		if (!isHotmMaxed) {
			int baseHotmXp;
			if (hotmTier == 1) {
				baseHotmXp = 100;
			} else if (hotmTier == 2) {
				baseHotmXp = 200;
			} else {
				baseHotmXp = 400;
			}

			if (isDailyBonus) {
				lore.add(Text.of("<7>- <5>+{} Heart of the Mountain XP <e>(Daily Bonus)", baseHotmXp + 900));
			} else {
				lore.add(Text.of("<7>- <5>+{} Heart of the Mountain XP", baseHotmXp));
			}
		}

		if (isHotmMaxed && isDailyBonus) {
			lore.add(Text.of("<7>- <2>+{:,} Mithril Powder <e>(Daily Bonus)", 2_600));
		} else {
			lore.add(Text.of("<7>- <2>+{:,} Mithril Powder", isHotmMaxed ? 1_000 : 500));
		}

		lore.add(Text.of("<7>- <3>+7.5k Mining XP"));

		return lore;
	}
}

