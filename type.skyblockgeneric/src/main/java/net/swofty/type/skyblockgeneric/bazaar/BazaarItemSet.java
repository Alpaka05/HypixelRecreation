package net.swofty.type.skyblockgeneric.bazaar;

import java.util.List;
import java.util.stream.Stream;

public record BazaarItemSet(String displayName, List<BazaarProduct> products, List<BazaarItemSet> groups) {

    public BazaarProduct icon() {
        return products.isEmpty() ? groups.getFirst().icon() : products.getFirst();
    }

    public Stream<BazaarProduct> allProducts() {
        return Stream.concat(products.stream(), groups.stream().flatMap(BazaarItemSet::allProducts));
    }
}
