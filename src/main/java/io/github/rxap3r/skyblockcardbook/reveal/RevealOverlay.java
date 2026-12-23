package io.github.rxap3r.skyblockcardbook.reveal;

import io.github.rxap3r.skyblockcardbook.cards.FoundCard;
import io.github.rxap3r.skyblockcardbook.settings.Settings;
import java.util.Optional;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.util.Util;

/**
 * Shows found cards over the game. It is only a picture, not a menu: the player can keep moving and
 * clicking while a card is shown.
 */
public final class RevealOverlay implements HudElement {
	private final Supplier<Settings> settings;
	private final RevealQueue queue = new RevealQueue();
	private final BossFight bossFight = new BossFight();
	private Reveal drawn;
	private RevealPainter painter;
	private long heardUntil;

	public RevealOverlay(Supplier<Settings> settings) {
		this.settings = settings;
	}

	public void add(FoundCard found) {
		queue.add(found, Util.getMillis());
	}

	public void clear() {
		queue.clear();
	}

	public Optional<Reveal> current() {
		return queue.current();
	}

	/** How long the current reveal has been on screen, in milliseconds. */
	public long shownFor() {
		return queue.shownFor();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		long now = Util.getMillis();
		Settings chosen = settings.get();
		queue.update(now, chosen.revealSize(), mayShow(Minecraft.getInstance(), chosen, now));
		queue.current().ifPresent(reveal -> {
			if (reveal != drawn) {
				drawn = reveal;
				painter = new RevealPainter(reveal);
				heardUntil = -1;
			}
			if (chosen.revealSounds()) {
				reveal.motion().momentsBetween(heardUntil, queue.shownFor())
						.forEach(moment -> RevealSounds.play(reveal, moment, chosen.revealVolume() / 100F));
			}
			heardUntil = queue.shownFor();
			painter.draw(graphics, queue.shownFor(), chosen.revealPosition());
		});
	}

	/** Open menus would hide the card, except for the chat. */
	private boolean mayShow(Minecraft client, Settings chosen, long now) {
		boolean menuOpen = client.gui.screen() != null && !(client.gui.screen() instanceof ChatScreen);
		return !menuOpen && !(chosen.offDuringBossFights() && bossFight.isOn(client, now));
	}
}
