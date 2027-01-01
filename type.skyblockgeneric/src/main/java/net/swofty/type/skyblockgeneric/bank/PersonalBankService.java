package net.swofty.type.skyblockgeneric.bank;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.data.DataMutexService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointBankData;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public final class PersonalBankService {
    public static final int[] COLLECTION = {15_000, 50_000, 100_000, 250_000};
    public static final double[] COST = {0, 200_000, 1_000_000, 5_000_000};
    public static final long[] COOLDOWN = {3_600_000L, 1_200_000L, 300_000L, 0L};

    public static DatapointBankData.BankData data(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.BANK_DATA, DatapointBankData.class).getValue();
    }

    /** Takes {@code amount} out of the bank if it holds that much. Blocks while a co-op bank is locked elsewhere. */
    public static boolean withdraw(SkyBlockPlayer player, double amount) {
        if (player.isCoop()) {
            return DataMutexService.withSynchronizedData(
                player.getSkyblockDataHandler().getCurrentProfileId(),
                SkyBlockDataHandler.Data.BANK_DATA,
                (DatapointBankData.BankData bank) -> withdraw(bank, amount, player) ? bank : null
            ) == DataMutexService.Outcome.APPLIED;
        }
        DatapointBankData.BankData bank = data(player);
        if (!withdraw(bank, amount, player)) return false;
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.BANK_DATA, DatapointBankData.class).setValue(bank);
        return true;
    }

    private static boolean withdraw(DatapointBankData.BankData bank, double amount, SkyBlockPlayer player) {
        if (amount > bank.getAmount()) return false;
        bank.removeAmount(amount);
        bank.addTransaction(new DatapointBankData.Transaction(System.currentTimeMillis(), -amount, player.getUsername()));
        return true;
    }

    /** Raises the account to its last tier and the balance to at least {@code balance}. Blocks like {@link #withdraw}. */
    public static boolean maximize(SkyBlockPlayer player, double balance) {
        if (player.isCoop()) {
            return DataMutexService.withSynchronizedData(
                player.getSkyblockDataHandler().getCurrentProfileId(),
                SkyBlockDataHandler.Data.BANK_DATA,
                (DatapointBankData.BankData bank) -> maximize(bank, balance)
            ) == DataMutexService.Outcome.APPLIED;
        }
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.BANK_DATA, DatapointBankData.class)
                .setValue(maximize(data(player), balance));
        return true;
    }

    private static DatapointBankData.BankData maximize(DatapointBankData.BankData bank, double balance) {
        bank.setAccountTier(BankAccountTier.PALATIAL);
        bank.setAmount(Math.max(bank.getAmount(), balance));
        return bank;
    }

    public static boolean isUnlocked(SkyBlockPlayer player) {
        return player.getCollection().get(ItemType.EMERALD) >= COLLECTION[0];
    }

    public static long remaining(SkyBlockPlayer player) {
        DatapointBankData.BankData data = data(player);
        long end = data.getLastRemoteBankUse() + COOLDOWN[data.getPersonalBankLevel()];
        return Math.max(0, end - System.currentTimeMillis());
    }

    public static boolean tryUpgrade(SkyBlockPlayer player) {
        DatapointBankData.BankData data = data(player);
        int next = data.getPersonalBankLevel() + 1;
        if (next >= COLLECTION.length || player.getCollection().get(ItemType.EMERALD) < COLLECTION[next]
            || player.getCoins() < COST[next]) return false;
        player.removeCoins(COST[next]);
        data.setPersonalBankLevel(next);
        return true;
    }
}
