package io.github.rxap3r.skyblockcardbook.reveal;

import io.github.rxap3r.skyblockcardbook.cards.CardTier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/** The sounds of a reveal. All of them are Minecraft's own, so resource packs can change them. */
final class RevealSounds {
	private RevealSounds() {
	}

	static void play(Reveal reveal, RevealMotion.Moment moment) {
		switch (moment) {
			case ARRIVES -> play(SoundEvents.UI_TOAST_IN, 1, 0.6F);
			case FLIPS -> play(SoundEvents.BOOK_PAGE_TURN, 1.2F, 0.7F);
			case IS_REVEALED -> playFor(reveal.bestTier());
			case LEAVES -> {
				if (reveal.fullScreen()) {
					play(SoundEvents.BOOK_PUT, 1, 0.8F);
				} else {
					play(SoundEvents.UI_TOAST_OUT, 1, 0.6F);
				}
			}
		}
	}

	private static void playFor(CardTier tier) {
		switch (tier) {
			case RARE -> play(SoundEvents.EXPERIENCE_ORB_PICKUP, 1, 0.3F);
			case VERY_RARE -> play(SoundEvents.AMETHYST_BLOCK_CHIME, 1, 0.9F);
			case INSANE -> play(SoundEvents.PLAYER_LEVELUP, 1.2F, 0.5F);
			case HOLO -> play(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1, 0.8F);
		}
	}

	private static void play(SoundEvent sound, float pitch, float volume) {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
	}
}
