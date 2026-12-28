package net.swofty.type.skyblockgeneric.gui.inventories.centauri;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.With;
import net.swofty.commons.skyblock.item.Rarity;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@With
public record CentauriItemFilter(String query, @Nullable CentauriItemCategory category, @Nullable Rarity rarity,
                                 Sort sort, boolean unfinishedHidden) {
    public static final CentauriItemFilter NONE = new CentauriItemFilter("", null, null, Sort.CATEGORY, false);

    /** @param items in category order */
    public List<CentauriItem> apply(List<CentauriItem> items) {
        String[] words = normalize(query).split("[\\s_]+");
        List<CentauriItem> matching = items.stream()
                .filter(item -> category == null || item.categories().contains(category))
                .filter(item -> rarity == null || item.rarity() == rarity)
                .filter(item -> !unfinishedHidden || !item.unfinished())
                .filter(item -> Arrays.stream(words).allMatch(item.searchText()::contains))
                .toList();
        return sort == Sort.CATEGORY ? matching : matching.stream().sorted(sort.getComparator()).toList();
    }

    static String normalize(String text) {
        return text.toLowerCase(Locale.ROOT).replace("'", "").strip();
    }

    @Getter
    @RequiredArgsConstructor
    public enum Sort {
        CATEGORY("Category", Comparator.comparing(CentauriItem::category)
                .thenComparingInt(CentauriItem::group)
                .thenComparing(CentauriItem::family)
                .thenComparingInt(CentauriItem::tier)
                .thenComparing(CentauriItem::rarity)
                .thenComparing(CentauriItem::name)),
        NAME("Name", Comparator.comparing(CentauriItem::name, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(CentauriItem::rarity)),
        RARITY("Rarity", Comparator.comparing(CentauriItem::rarity).reversed()
                .thenComparing(CATEGORY.comparator));

        private final String displayName;
        private final Comparator<CentauriItem> comparator;
    }
}
