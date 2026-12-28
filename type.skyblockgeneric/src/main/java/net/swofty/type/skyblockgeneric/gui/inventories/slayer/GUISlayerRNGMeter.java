package net.swofty.type.skyblockgeneric.gui.inventories.slayer;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.gui.inventories.experiments.RNGMeterView;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.rngmeter.RNGMeterDefinition;
import net.swofty.type.skyblockgeneric.rngmeter.RNGMeterReward;
import net.swofty.type.skyblockgeneric.slayer.SlayerRNGMeter;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** Titled "Revenant Horror RNG Meter": client mods read the selected drop out of a menu with that name. */
public final class GUISlayerRNGMeter extends RNGMeterView {
    private final SlayerRNGMeter meter;

    public GUISlayerRNGMeter(SlayerRNGMeter meter) {
        this.meter = meter;
    }

    @Override
    protected RNGMeterDefinition definition() {
        return meter;
    }

    @Override
    public ViewConfiguration<State> configuration() {
        return new ViewConfiguration<>(meter.slayer().displayName() + " RNG Meter", InventoryType.CHEST_6_ROW);
    }

    @Override
    protected ItemStack.Builder rewardItem(RNGMeterReward reward, SkyBlockPlayer player) {
        return PlayerItemUpdater.playerUpdate(player,
            ((SlayerRNGMeter.Reward) reward).drop().createItem(1).getItemStack());
    }

    @Override
    protected void onItemClick(ClickContext<State> click, ViewContext ctx, RNGMeterReward reward, int index) {
        super.onItemClick(click, ctx, reward, index);
        ((SkyBlockPlayer) ctx.player()).sendMessage(Text.of("<a>You set your <d>{} RNG Meter <a>to drop {}<a>!",
            meter.slayer().displayName(), reward.displayName()));
    }
}
