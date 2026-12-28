package net.swofty.service.darkauction.loot;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** The book round of the Dark Auction. Every book is equally likely. */
public class DarkAuctionBookPool {
    private static final List<String> BOOKS = List.of(
            "PROSECUTE:6",
            "GIANT_KILLER:6",
            "EXECUTE:6",
            "GROWTH:6",
            "POWER:6",
            "VICIOUS:5"
    );

    /** An item name in the form {@code ENCHANTED_BOOK:EXECUTE:6}. */
    public static String selectRandom() {
        return "ENCHANTED_BOOK:" + BOOKS.get(ThreadLocalRandom.current().nextInt(BOOKS.size()));
    }
}
