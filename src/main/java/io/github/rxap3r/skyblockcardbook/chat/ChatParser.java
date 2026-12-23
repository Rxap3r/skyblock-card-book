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
	private static final Pattern AMOUNT = Pattern.compile("([\\d,]+)x (.+)");
	private static final Pattern DYE = Pattern.compile(
			"WOW! (?:\\[[^]]+] )?(\\w+) found (?:an? )?([\\w' ]+ Dye)(?: #[\\d,]+)?!");
	private static final Pattern PROFILE_NAME = Pattern.compile(
			"(?:You are playing on profile|Your profile was changed to): ([\\w ]+?)(?: \\(Co-op\\))?");
	private static final Pattern PROFILE_ID = Pattern.compile("Profile ID: ([0-9a-fA-F-]{32,36})");

	private ChatParser() {
	}

	public static String withoutFormatting(String message) {
		return FORMATTING.matcher(message).replaceAll("").strip();
	}

	/** @param playerName dyes are announced to everyone, so only this player's own ones count */
	public static Optional<DropMessage> drop(String message, String playerName) {
		Matcher dye = DYE.matcher(message);
		if (dye.matches()) {
			return dye.group(1).equalsIgnoreCase(playerName)
					? Optional.of(new DropMessage("DYE", dye.group(2), 1, null))
					: Optional.empty();
		}
		Matcher drop = DROP.matcher(message);
		if (!drop.matches()) {
			return Optional.empty();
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
		Double magicFind = drop.group(3) == null ? null : number(drop.group(3));
		return Optional.of(new DropMessage(drop.group(1), item, amount, magicFind));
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
	private static double number(String text) {
		try {
			return Double.parseDouble(text.replace(",", ""));
		} catch (NumberFormatException e) {
			return 0;
		}
	}
}
