package net.swofty.type.skyblockgeneric.minion.minions.combat;

import net.minestom.server.color.Color;
import net.minestom.server.item.Material;
import net.swofty.type.skyblockgeneric.minion.MinionAction;
import net.swofty.type.skyblockgeneric.minion.SkyBlockMinion;
import net.swofty.type.skyblockgeneric.minion.actions.MinionInfernoAction;

import java.util.List;

public class MinionInferno extends SkyBlockMinion {
    @Override
    public List<MinionTier> getTiers() {
        return List.of(
                new MinionTier(1, 1013, 64,
                        "665c54366f88fb3280b1c3fc500ce2b799c8dd327ab6d41c9bc959488f5cfd92",
                        Material.BLAZE_ROD, true),
                new MinionTier(2, 982, 192,
                        "22104034909623d6094a5060e05af6da5cbf752a18580911368fa36d69492af3",
                        Material.BLAZE_ROD, true),
                new MinionTier(3, 950, 192,
                        "2c01ba652a23b19dbb1d59ebab0b308eb72861d5bcd7d42630316c3e6542e01a",
                        Material.BLAZE_ROD, true),
                new MinionTier(4, 919, 384,
                        "83abec14acbc4938952fb5986cb14583484ccb7de62d1b9c2b41196a9876c3ce",
                        Material.BLAZE_ROD, true),
                new MinionTier(5, 886, 384,
                        "2a6e8184c3299b293af75774918c48722afaf3309da5290e0f258048f2aadf66",
                        Material.BLAZE_ROD, true),
                new MinionTier(6, 855, 576,
                        "1b6665f5be583328d1021f0ae6f973c7d9e728b1ac465c40c87a779af06587bf",
                        Material.BLAZE_ROD, true),
                new MinionTier(7, 823, 576,
                        "6bda967f41e0ea42289abfb661c7c71b28045d488a0f10e13d78b653c25f8f0d",
                        Material.BLAZE_ROD, true),
                new MinionTier(8, 792, 768,
                        "513f8ed44fb2f82ade92bb56a606be3b595cd716b1bbf0950f0866cc6393d25b",
                        Material.BLAZE_ROD, true),
                new MinionTier(9, 760, 768,
                        "86d467092efb156707c254f168ff03b0b763a74fe9f8ac15616ea4c97adfaf69",
                        Material.BLAZE_ROD, true),
                new MinionTier(10, 728, 960,
                        "65c70f90a11c2d47feed7d1317b1c1b7fe93706a192a983af9a81a5170dbe71b",
                        Material.BLAZE_ROD, true),
                new MinionTier(11, 697, 960,
                        "ec7cc5d8dea1eac6aa307b9ad32b79da0af7d16bad0fd8e34cc5735739db9753",
                        Material.BLAZE_ROD, true)
        );
    }

    @Override
    public Color getBootColour() {
        return new Color(244, 203, 36);
    }

    @Override
    public Color getLeggingsColour() {
        return new Color(244, 203, 36);
    }

    @Override
    public Color getChestplateColour() {
        return new Color(244, 203, 36);
    }

    @Override
    public List<MinionExpectation> getExpectations() {
        return List.of(
                new MobGapExpectation(2)
        );
    }

    @Override
    public MinionAction getAction() {
        return new MinionInfernoAction();
    }
}
