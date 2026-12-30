package net.swofty.type.hub.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.data.datapoints.DatapointToggles;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.hub.gui.kat.GUIKat;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.KatComponent;
import net.swofty.type.skyblockgeneric.item.components.PetComponent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.KatService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class NPCKat extends HypixelNPC {

    public NPCKat() {
        super(new HumanConfiguration() {
            @Override
            public String[] holograms(HypixelPlayer player) {
                return new String[]{"<b>Kat", "<e><l>CLICK"};
            }

            @Override
            public String signature(HypixelPlayer player) {
                return "vPok0YXlbGxwdgMYI8WExOL1dfYlF47ISzPRMUr5g9nvtiHdTktB45gT7hTB45VwsAScDIgKOHl2fo/jlLCW01xtsHlczuvjurLvtyrQj8ipjfFr/RZTWUF1ZdXM2C5fRWa0etz4UQeQwcmKOnD+NUOKux3GJfhN7el7xYI2fp6nRDCqIcyAW/MIL7UhqdoRCUDIFgymYBQ04AVDIZ59nZjaqdBS+5oUQ8AkJkcZSThx0CpCdj24/xeyNlTgx9I0jwvIrf9AP+cc8hxrEIVhy9sMH9lHmIhbsdiGYlgMBFjfvdp9KOrFyWSjUyeqHstNXZ8C5v2ieWDy4u+FYtG485vylOQPo5CRitRdNBBbiMsL5rroVumLKroh0gyZGLlYHYAq0CmWST6wbizPpcE3tAAvYdiPCEMHpTYWiPAuKckBeSWaVL3t1MZuQoRM5aV8QeDGoe6QhYBsXVxrPDxRX05nZ5sDII8Uht6r8u0uk21ejvswnSGXH9Rpjoy85YKTDLtSzXYmzk/YmpfPUWB9YnXeARCJYO+kNN6QciDFTt+e5XtSKz4o9ejbvWu3Y74CXnWYcEs6Vqu/zztYfq47roCdTP/TVGD311pRxZvjS5PaQdEbrkLCFblOhGOcxg0IFbs/zlz8bemBdQZyJIzR3IwgIH1tcv4GEMs20rTrP9k=";
            }

            @Override
            public String texture(HypixelPlayer player) {
                return "ewogICJ0aW1lc3RhbXAiIDogMTU4ODcyMTU5ODM4OCwKICAicHJvZmlsZUlkIiA6ICI5ZThiODc0N2EzMTc0NGU2OGE0ODcxMzM0MDNiNGQzNSIsCiAgInByb2ZpbGVOYW1lIiA6ICJFdmlsRGN0ciIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9lYWFlODEyNzc1NzA2YjU2NTk2NjgzNDg2YWJlYWY4NTdlYTFjMDY4Y2IzNGE4YmMxZGU5YTU3YzYzOGNmNDExIgogICAgfQogIH0KfQ==";
            }

            @Override
            public Pos position(HypixelPlayer player) {
                return new Pos(10.5, 72, -53.5, 45, 0);
            }

            @Override
            public boolean looking(HypixelPlayer player) {
                return true;
            }
        });
    }

    @Override
    public void onClick(NPCInteractEvent e) {
        SkyBlockPlayer player = (SkyBlockPlayer) e.player();
        if (isInDialogue(player)) return;
        if (player.getKatData().getPet() == null) {
            DatapointToggles.Toggles toggles = player.getToggles();
            if (toggles.get(DatapointToggles.Toggles.ToggleType.HAS_SPOKEN_TO_KAT)) {
                player.openView(new GUIKat(this));
                return;
            }
            toggles.set(DatapointToggles.Toggles.ToggleType.HAS_SPOKEN_TO_KAT, true);
            setDialogue(player, "hello");
            return;
        }

        if (KatService.timeLeft(player) == 0) {
            sendNPCMessage(player, "Oh, hey!");
            returnPet(player);
            return;
        }
        SkyBlockItem heldItem = new SkyBlockItem(player.getItemInMainHand());
        if (heldItem.hasComponent(KatComponent.class)) {
            receiveGift(player, heldItem);
            return;
        }
        sendNPCMessage(player, "I'm currently taking care of your {}<f>!", petName(player.getKatData().getPet()));
        sendNPCMessage(player, "You can pick it up in <a>{}<f>.",
                StringUtility.formatTimeLeftWrittenOut(KatService.timeLeft(player)));
    }

    public void onHired(SkyBlockPlayer player, SkyBlockItem pet) {
        sendNPCMessage(player, "I'll get your {} <f>upgraded to {} <f>in no time!", petName(pet),
                pet.getAttributeHandler().getRarity().upgrade().getDisplay());
        sendNPCMessage(player, "Come back in <a>{} <f>to pick it up!",
                StringUtility.formatTimeLeftWrittenOut(KatService.timeLeft(player)));
    }

    private void receiveGift(SkyBlockPlayer player, SkyBlockItem gift) {
        KatService.skipTime(player, gift.getComponent(KatComponent.class));
        gift.setAmount(gift.getAmount() - 1);
        player.setItemInHand(gift.getAmount() == 0 ? null : gift);
        sendNPCMessage(player, "A {}? For me? How sweet!",
                gift.getAttributeHandler().getPotentialType() == ItemType.KAT_BOUQUET ? "bouquet" : "flower");
        if (KatService.timeLeft(player) == 0) returnPet(player);
    }

    private void returnPet(SkyBlockPlayer player) {
        SkyBlockItem pet = KatService.collect(player);
        sendNPCMessage(player, "I was able to upgrade your pet {} <f>to {}<f>.", petName(pet),
                pet.getAttributeHandler().getRarity().getDisplay());
        sendNPCMessage(player, "Come back any time if you have more pets for me!");
    }

    private static Text petName(SkyBlockItem pet) {
        return Text.of("<color:{}>{}", pet.getAttributeHandler().getRarity().getColor(),
                pet.getComponent(PetComponent.class).getPetName());
    }

    @Override
    public DialogueSet[] dialogues(HypixelPlayer player) {
        return new DialogueSet[]{DialogueSet.builder().key("hello").lines(
                "Hey! I'm Kat the Pet Sitter!",
                "I can take care of your pets while you're away!",
                "I might even be able to train them to become stronger!"
        ).build()};
    }
}
