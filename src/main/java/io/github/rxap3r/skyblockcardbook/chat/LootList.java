package io.github.rxap3r.skyblockcardbook.chat;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Follows loot that comes as a list of several messages: a heading, one indented line for each item, and
 * a line across the chat at the end. All formats are listed in docs/ARCHITECTURE.md.
 */
public final class LootList {
	private static final Pattern HEADING = Pattern.compile(
			"(CRYSTAL NUCLEUS LOOT BUNDLE|\\w+ CORPSE LOOT|TREE GIFT|BONUS GIFT|[\\w ]+ CHEST REWARDS)!?");
	private static final Pattern END = Pattern.compile("[▬-]{10,}");
	/** An item can have an amount behind it, or its chance in brackets. */
	private static final Pattern ITEM = Pattern.compile("(.+?)(?: x([\\d,]+))?(?: \\([\\d.]+%\\))?");
	private static final int INDENT = 4;
	/** If the end is missed, everything after this many lines no longer belongs to the list. */
	private static final int LONGEST = 60;

	private String heading;
	private int lines;

	/** @param message without colours, but with the spaces in front */
	public Optional<DropMessage> read(String message) {
		String text = message.strip();
		Matcher newHeading = HEADING.matcher(text);
		if (newHeading.matches()) {
			heading = newHeading.group(1);
			lines = 0;
			return Optional.empty();
		}
		if (heading == null) {
			return Optional.empty();
		}
		lines++;
		if (END.matcher(text).matches() || lines > LONGEST) {
			heading = null;
			return Optional.empty();
		}
		Matcher item = ITEM.matcher(text);
		if (!message.startsWith(" ".repeat(INDENT)) || !item.matches()) {
			return Optional.empty();
		}
		int amount = item.group(2) == null ? 1 : (int) ChatParser.number(item.group(2));
		return Optional.of(new DropMessage(heading, ChatParser.bookName(item.group(1)), amount, null, true));
	}

	public void stop() {
		heading = null;
	}
}
