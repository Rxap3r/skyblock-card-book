package io.github.rxap3r.skyblockcardbook.cards;

import com.google.gson.annotations.SerializedName;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

/**
 * One collectible drop, as written in the card list files.
 *
 * @param id        stable for ever: saved collections refer to it
 * @param name      item name as the game writes it in chat
 * @param color     Minecraft colour name of the item's rarity
 * @param chance    drop chance in percent at the best boss tier, without Magic Find, or null if nobody knows it
 * @param bossTiers boss tiers that drop it, such as "IV-V", or null if the source says it all
 * @param source    what drops it, such as "Sadan (Floor VI)", or null if it is the boss of the page
 * @param item      vanilla item that is shown when nothing better is available
 * @param model     item model from Hypixel's own resource pack, or null
 * @param skin      id of the player head texture on Mojang's servers, or null
 * @param dye       colour of leather armour as RRGGBB, or null
 * @param aliases   other names the game has used for the item, or null
 */
public record Card(String id, String name, String color, CardTier tier, Double chance,
		@SerializedName("boss_tiers") String bossTiers, String source, String item, String model, String skin, String dye,
		List<String> aliases) {
	public Card {
		aliases = aliases == null ? List.of() : List.copyOf(aliases);
	}

	/** The chance the way the game's wiki writes it, for example "0.02% (1 in 5,000)". */
	public String chanceText() {
		return "%s%% (%s)".formatted(BigDecimal.valueOf(chance).stripTrailingZeros().toPlainString(), oddsText());
	}

	/** For example "1 in 5,000". */
	public String oddsText() {
		return String.format(Locale.ROOT, "1 in %,d", Math.round(100 / chance));
	}
}
