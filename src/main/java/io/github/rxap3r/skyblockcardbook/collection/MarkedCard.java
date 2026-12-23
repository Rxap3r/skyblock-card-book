package io.github.rxap3r.skyblockcardbook.collection;

/**
 * A card the player marked by hand, for a drop from before the mod was installed. The names of these
 * fields are the names in the saved file.
 *
 * @param card card id
 * @param time when it was marked, in UTC, for example 2026-01-31T18:00:00Z
 */
public record MarkedCard(String card, String time) {
}
