package net.swofty.type.skyblockgeneric.autopet;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.PetComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public record AutopetRule(ItemType pet, AutopetTrigger trigger, @Nullable String option, List<Except> exceptions) {
    public static final int MAX_EXCEPTIONS = 5;

    public AutopetRule {
        exceptions = List.copyOf(exceptions);
    }

    boolean isTriggeredBy(AutopetTrigger fired, String[] options) {
        return trigger == fired && (trigger.getOptions() == null || Arrays.asList(options).contains(option));
    }

    boolean isExcepted(SkyBlockPlayer player) {
        for (Except except : exceptions) {
            if (except.type().applies(player, except.option())) return true;
        }
        return false;
    }

    public AutopetRule withPet(ItemType newPet) {
        return new AutopetRule(newPet, trigger, option, exceptions);
    }

    public AutopetRule withException(Except except) {
        if (exceptions.size() >= MAX_EXCEPTIONS) return this;
        List<Except> added = new ArrayList<>(exceptions);
        added.add(except);
        return new AutopetRule(pet, trigger, option, added);
    }

    public AutopetRule withoutException(int index) {
        List<Except> remaining = new ArrayList<>(exceptions);
        remaining.remove(index);
        return new AutopetRule(pet, trigger, option, remaining);
    }

    /** The lines shown in the menu and when hovering over the chat message. */
    public List<Text> describe(SkyBlockPlayer player) {
        List<Text> lines = new ArrayList<>();
        lines.add(Text.of("<7>When:"));
        lines.add(trigger.describe(player, option));
        lines.add(Text.empty());
        SkyBlockItem owned = player.getPetData().getPet(pet);
        if (owned == null) {
            lines.add(Text.of("<7>Equip: <c>{}", new SkyBlockItem(pet).getComponent(PetComponent.class).getPetName()));
        } else {
            lines.add(Text.of("<7>Equip: {}", owned.getDisplayNameText()));
            ItemType heldItem = owned.getAttributeHandler().getPetData().getHeldItem();
            if (heldItem != null) lines.add(Text.of("<7>Held Item: {}", new SkyBlockItem(heldItem).getDisplayNameText()));
        }
        if (!exceptions.isEmpty()) {
            lines.add(Text.empty());
            lines.add(Text.of("<7>Except:"));
            for (Except except : exceptions) lines.add(except.type().describe(player, except.option()));
        }
        return lines;
    }

    public record Except(AutopetException type, @Nullable String option) {
    }
}
