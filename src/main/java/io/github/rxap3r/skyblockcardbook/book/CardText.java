package io.github.rxap3r.skyblockcardbook.book;

import io.github.rxap3r.skyblockcardbook.cards.Card;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;

/** Texts about a card in the colours the game uses. */
public final class CardText {
	private CardText() {
	}

	/** The name in the colour of the item's rarity. */
	public static Component name(Card card) {
		TextColor color = TextColor.parseColor(card.color()).result().orElse(TextColor.fromRgb(0xFFFFFF));
		return Component.literal(card.name()).withStyle(style -> style.withColor(color));
	}

	public static Component tier(Card card) {
		return Component.literal(card.tier().label())
				.withStyle(style -> style.withColor(TextColor.fromRgb(card.tier().rgb())).withBold(true));
	}
}
