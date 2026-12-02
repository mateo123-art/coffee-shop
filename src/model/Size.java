package model;

/**
 * The three possible drink sizes (rule M4).
 * Which sizes a drink has, and their prices, are stored in each MenuItem.
 * The order matters: ordinal() gives SMALL = 0, MEDIUM = 1, LARGE = 2,
 * which is the index into MenuItem's sizePrices and sizeOn arrays.
 */
public enum Size {
    SMALL,
    MEDIUM,
    LARGE;

    /**
     * The name for messages and the screen: MEDIUM -> "Medium".
     * (name() stays "MEDIUM", which is what the save file uses.)
     */
    public String getLabel() {
        return name().charAt(0) + name().substring(1).toLowerCase();
    }
}
