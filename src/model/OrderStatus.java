package model;

/**
 * The steps of an order (rule S1).
 * The order matters: ordinal() gives DRAFT = 0, SUBMITTED = 1, PREPARING = 2, READY = 3,
 * so Order.moveTo can compare ordinals to stop "going back" (S4).
 */
public enum OrderStatus {
    DRAFT,
    SUBMITTED,
    PREPARING,
    READY
}
