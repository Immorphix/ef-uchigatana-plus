package com.efup;

/**
 * The only three legal positions of the uchigatana. Exactly one value is active per player at any time.
 */
public enum EFUchigatanaState {
    /** Blade inside the scabbard, carried at the hip. */
    SHEATHED(0),
    /** Blade drawn and held in the main hand; the empty scabbard stays at the hip. */
    IN_HAND(1),
    /** Sheathed weapon carried on the character's back (hands free). */
    ON_BACK(2);

    private final int id;

    EFUchigatanaState(int id) {
        this.id = id;
    }

    public int id() {
        return this.id;
    }

    public boolean isSheathed() {
        return this != IN_HAND;
    }

    public static EFUchigatanaState byId(int id) {
        return switch (id) {
            case 1 -> IN_HAND;
            case 2 -> ON_BACK;
            default -> SHEATHED;
        };
    }
}
