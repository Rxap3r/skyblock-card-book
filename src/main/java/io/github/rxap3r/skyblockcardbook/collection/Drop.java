package io.github.rxap3r.skyblockcardbook.collection;

/**
 * One drop in the history. The names of these fields are the names in the saved file.
 *
 * @param time      when it dropped, in UTC, for example 2026-01-31T18:00:00Z
 * @param item      item name from chat. Kept for drops without a card too, for later card lists
 * @param card      card id, or null if there is no card for it
 * @param label     the game's own words, for example "VERY RARE DROP"
 * @param magicFind Magic Find at that moment, or null if unknown
 */
public record Drop(String time, String item, int amount, String card, String label, Double magicFind) {
}
