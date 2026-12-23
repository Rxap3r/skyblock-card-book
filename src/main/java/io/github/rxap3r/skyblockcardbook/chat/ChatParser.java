package io.github.rxap3r.skyblockcardbook.chat;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads Hypixel's chat messages. All formats are listed in docs/ARCHITECTURE.md, because Hypixel
 * can change them at any time.
 */
public final class ChatParser {
	private static final Pattern FORMATTING = Pattern.compile("§.");
	/** Everything before the item is anchored, so a player writing "RARE DROP!" in chat never matches. */
	private static final Pattern DROP = Pattern.compile(
			"((?:(?:VERY|CRAZY|INSANE) )?RARE DROP|INSANE DROP)! +(?!You )(.+?)(?: \\(\\+([\\d,.]+)%?[^()]*Magic Find\\))?");
	/** Pets have a bracket for Magic Find, for luck, or none. */
	private static final Pattern PET = Pattern.compile("PET DROP! +([^(\\[]+?)(?: \\(\\+([\\d,.]+)([^)]*)\\))?");
	/** Sent to everyone nearby, so the name of the player matters. */
	private static final Pattern PET_OBTAINED = Pattern.compile(
			"(?:\\[[^]]+] )?(\\w+) has obtained (?:an? )?\\[Lvl 1] ([\\w' ]+)!");
	/** Rare finds in a chest of the Catacombs or Kuudra. Sent to the whole party. */
	private static final Pattern CHEST = Pattern.compile(
			"RARE REWARD! (?:\\[[^]]+] )?(\\w+) found an? (.+) in their ([\\w ]+) Chest!");
	private static final Pattern DUG_OUT = Pattern.compile("RARE DROP! You dug out an? (.+)!");
	private static final Pattern CATCH = Pattern.compile(
			"(GOOD|GREAT|OUTSTANDING) CATCH! You caught an? (\\[Lvl 1] )?(.+)!");
	private static final Pattern GIFT = Pattern.compile(
			"(COMMON|SWEET|RARE|SANTA TIER|PARTY TIER)! (?!\\+)(.+) gift with .+!");
	/** Enchanted books in lists: the enchantment is in brackets. */
	private static final Pattern BOOK = Pattern.compile("Enchanted Book \\((.+)\\)");
	private static final Pattern AMOUNT = Pattern.compile("([\\d,]+)x (.+)");
	private static final Pattern AMOUNT_BEHIND = Pattern.compile("(.+) x([\\d,]+)");
	/** Farming drops end with the luck that helped, or with the pest that dropped them. */
	private static final Pattern SUFFIX = Pattern.compile(" \\((?:\\+[^)]*|[\\w ]+)\\)$");
	private static final Pattern DYE = Pattern.compile(
			"WOW! (?:\\[[^]]+] )?(\\w+) found (?:an? )?([\\w' ]+ Dye)(?: #[\\d,]+)?!");
	private static final Pattern PROFILE_NAME = Pattern.compile(
			"(?:You are playing on profile|Your profile was changed to): ([\\w ]+?)(?: \\(Co-op\\))?");
	private static final Pattern PROFILE_ID = Pattern.compile("Profile ID: ([0-9a-fA-F-]{32,36})");

	private ChatParser() {
	}

	public static String withoutFormatting(String message) {
		return withoutColors(message).strip();
	}

	/** Keeps the spaces in front, which mark the lines of a loot list. */
	public static String withoutColors(String message) {
		return FORMATTING.matcher(message).replaceAll("");
	}

	/** @param playerName dyes are announced to everyone, so only this player's own ones count */
	public static Optional<DropMessage> drop(String message, String playerName) {
		Matcher dye = DYE.matcher(message);
		if (dye.matches()) {
			return dye.group(1).equalsIgnoreCase(playerName)
					? Optional.of(new DropMessage("DYE", dye.group(2), 1, null, false))
					: Optional.empty();
		}
		Matcher drop = DROP.matcher(message);
		if (!drop.matches()) {
			return petDrop(message, playerName).or(() -> reward(message, playerName));
		}
		String item = drop.group(2).strip();
		if (item.startsWith("(") && item.endsWith(")")) {
			item = item.substring(1, item.length() - 1).strip();
		}
		int amount = 1;
		Matcher counted = AMOUNT.matcher(item);
		if (counted.matches()) {
			amount = (int) number(counted.group(1));
			item = counted.group(2).strip();
		}
		item = SUFFIX.matcher(bookName(item)).replaceFirst("");
		Matcher countedBehind = AMOUNT_BEHIND.matcher(item);
		if (countedBehind.matches()) {
			amount = (int) number(countedBehind.group(2));
			item = countedBehind.group(1);
		}
		Double magicFind = drop.group(3) == null ? null : number(drop.group(3));
		return Optional.of(new DropMessage(drop.group(1), item, amount, magicFind, false));
	}

	/** The card of a pet has "Pet" in its name, because some items and mobs share the pet's name. */
	private static Optional<DropMessage> petDrop(String message, String playerName) {
		Matcher pet = PET.matcher(message);
		if (pet.matches()) {
			boolean isMagicFind = pet.group(3) != null && pet.group(3).contains("Magic Find");
			return Optional.of(new DropMessage("PET DROP", pet.group(1).strip() + " Pet", 1,
					isMagicFind ? number(pet.group(2)) : null, false));
		}
		Matcher obtained = PET_OBTAINED.matcher(message);
		return obtained.matches() && obtained.group(1).equalsIgnoreCase(playerName)
				? Optional.of(new DropMessage("PET DROP", obtained.group(2).strip() + " Pet", 1, null, false))
				: Optional.empty();
	}

	private static Optional<DropMessage> reward(String message, String playerName) {
		Matcher chest = CHEST.matcher(message);
		if (chest.matches()) {
			return chest.group(1).equalsIgnoreCase(playerName)
					? Optional.of(new DropMessage("RARE REWARD", bookName(chest.group(2)), 1, null, false))
					: Optional.empty();
		}
		Matcher dugOut = DUG_OUT.matcher(message);
		if (dugOut.matches()) {
			return Optional.of(new DropMessage("RARE DROP", dugOut.group(1), 1, null, false));
		}
		Matcher caught = CATCH.matcher(message);
		if (caught.matches()) {
			String item = caught.group(3) + (caught.group(2) == null ? "" : " Pet");
			return Optional.of(new DropMessage(caught.group(1) + " CATCH", bookName(item), 1, null, true));
		}
		Matcher gift = GIFT.matcher(message);
		return gift.matches()
				? Optional.of(new DropMessage(gift.group(1) + " GIFT", bookName(gift.group(2)), 1, null, true))
				: Optional.empty();
	}

	static String bookName(String item) {
		Matcher book = BOOK.matcher(item);
		return book.matches() ? book.group(1).strip() : item;
	}

	public static Optional<String> profileName(String message) {
		return firstGroup(PROFILE_NAME, message);
	}

	public static Optional<String> profileId(String message) {
		return firstGroup(PROFILE_ID, message).map(id -> id.toLowerCase(Locale.ROOT));
	}

	private static Optional<String> firstGroup(Pattern pattern, String message) {
		Matcher matcher = pattern.matcher(message);
		return matcher.matches() ? Optional.of(matcher.group(1)) : Optional.empty();
	}

	/** A number the patterns let through but Java can't read counts as 0 instead of losing the drop. */
	static double number(String text) {
		try {
			return Double.parseDouble(text.replace(",", ""));
		} catch (NumberFormatException e) {
			return 0;
		}
	}
}
