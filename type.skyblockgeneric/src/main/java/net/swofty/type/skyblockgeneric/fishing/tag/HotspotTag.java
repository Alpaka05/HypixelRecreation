package net.swofty.type.skyblockgeneric.fishing.tag;

import net.swofty.type.skyblockgeneric.fishing.FishingContext;

public record HotspotTag(String id) implements FishingTag {

    public static final HotspotTag HOTSPOT = new HotspotTag("HOTSPOT");

    @Override
    public boolean isAvailable(FishingContext context) {
        return context.hotspotActive();
    }
}
