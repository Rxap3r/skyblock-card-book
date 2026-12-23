package io.github.rxap3r.skyblockcardbook.chat;

/**
 * A drop the game announced in chat.
 *
 * @param label     the game's own words, for example "VERY RARE DROP"
 * @param item      item name without the amount
 * @param magicFind Magic Find at that moment, or null if the message had none
 */
public record DropMessage(String label, String item, int amount, Double magicFind) {
}
