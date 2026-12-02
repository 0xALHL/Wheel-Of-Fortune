package org.wheeloffortune.backend.model;

import java.util.List;
import java.util.Objects;
import java.util.Random;

public class Wheel {

    public static final String BANKRUPT = "BANKRUPT";
    public static final String LOSE_A_TURN = "LOSE A TURN";

    private static final List<String> SEGMENTS = List.of(
            "$2500", "WILD CARD", "$900", "$700", "$600", "$650",
            "PRIZE", "$700", "MILLION DOLLAR", "$600", "$550", "$500",
            "$600", BANKRUPT, "$650", "$850", "$700", LOSE_A_TURN,
            "$800", "$500", "$650", "$500", "$900", BANKRUPT
    );

    private final Random random;

    public Wheel() {
        this(new Random());
    }

    public Wheel(Random random) {
        this.random = Objects.requireNonNull(random, "random must not be null");
    }

    public int spin() {
        return random.nextInt(SEGMENTS.size());
    }

    public String getOutcome(int index) {
        if (index < 0 || index >= SEGMENTS.size()) {
            throw new IllegalArgumentException(
                    "Segment index must be between 0 and " + (SEGMENTS.size() - 1));
        }
        return SEGMENTS.get(index);
    }

    public List<String> getSegments() {
        return SEGMENTS;
    }
}