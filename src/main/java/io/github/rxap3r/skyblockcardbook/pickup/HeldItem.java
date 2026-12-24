package io.github.rxap3r.skyblockcardbook.pickup;

/**
 * A SkyBlock item in the player's inventory.
 *
 * @param name item name the way chat writes it
 * @param uuid the game's own id of this one item, or null for items that stack
 */
public record HeldItem(String name, String uuid, int count) {
}
