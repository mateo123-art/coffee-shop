package model;

/**
 * The kind of drink (rule M1).
 * The combination rules use it, for example C2: TEA drinks cannot have Extra Shot.
 */
public enum Category {
    COFFEE,
    ESPRESSO,
    TEA,
    COLD_COFFEE,
    BLENDED,
    REFRESHER,
    OTHER
}
