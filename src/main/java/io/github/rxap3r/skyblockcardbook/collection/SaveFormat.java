package io.github.rxap3r.skyblockcardbook.collection;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import io.github.rxap3r.skyblockcardbook.storage.Migrations;
import java.util.List;

/** Turns a collection into the text of its file and back. */
final class SaveFormat {
	static final Migrations MIGRATIONS = new Migrations(List.of());

	private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();

	private SaveFormat() {
	}

	private record SavedCollection(int version, String profileId, String profileName, List<Drop> drops) {
	}

	static String write(ProfileCollection collection) {
		return GSON.toJson(new SavedCollection(MIGRATIONS.version(), collection.profileId(), collection.profileName(),
				collection.drops()));
	}

	/** @throws JsonParseException if the text is damaged */
	static ProfileCollection read(String text) {
		SavedCollection saved = GSON.fromJson(MIGRATIONS.read(text), SavedCollection.class);
		if (saved.profileId() == null || saved.drops() == null || saved.drops().contains(null)) {
			throw new JsonParseException("Parts of the collection are missing");
		}
		return new ProfileCollection(saved.profileId(), saved.profileName(), saved.drops());
	}
}
