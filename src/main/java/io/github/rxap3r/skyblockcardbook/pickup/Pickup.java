package io.github.rxap3r.skyblockcardbook.pickup;

/**
 * An item that is new in the inventory.
 *
 * @param isSure true if it can be told apart from items the player had before. A stack can't
 */
public record Pickup(String item, boolean isSure) {
}
