package net.swofty.type.dwarvenmines.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.Duration;

@Getter
@RequiredArgsConstructor
public enum MiningEvent {
    DOUBLE_POWDER("2x Powder", "<b>", Duration.ofMinutes(15), true),
    BETTER_TOGETHER("Better Together", "<d>", Duration.ofMinutes(20), true),
    GOBLIN_RAID("Goblin Raid", "<c>", Duration.ofMinutes(5), false);

    private final String displayName;
    private final String color;
    private final Duration duration;
    private final boolean passive;
}
