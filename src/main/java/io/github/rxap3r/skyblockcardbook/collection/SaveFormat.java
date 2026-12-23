package io.github.rxap3r.skyblockcardbook.collection;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import io.github.rxap3r.skyblockcardbook.storage.Migrations;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/** Turns a collection into the text of its file and back. */
final class SaveFormat {
	static final Migrations MIGRATIONS = new Migrations(List.of(SaveFormat::addMarkedAndUnseen));

	private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();

	private SaveFormat() {
	}

	private record SavedCollection(int version, String profileId, String profileName, List<Drop> drops,
			List<MarkedCard> markedCards, List<String> unseenCards) {
		boolean isComplete() {
			return profileId != null && Stream.of(Optional.ofNullable(drops), Optional.ofNullable(markedCards),
					Optional.ofNullable(unseenCards)).allMatch(list -> list.isPresent() && !list.get().contains(null));
		}
	}

	/** Version 1 to 2: cards can be marked by hand, and new cards glow. Cards from before don't start to glow. */
	private static JsonObject addMarkedAndUnseen(JsonObject json) {
		json.add("markedCards", new JsonArray());
		json.add("unseenCards", new JsonArray());
		return json;
	}

	static String write(ProfileCollection collection) {
		return GSON.toJson(new SavedCollection(MIGRATIONS.version(), collection.profileId(), collection.profileName(),
				collection.drops(), collection.marked(), collection.unseen()));
	}

	/** @throws JsonParseException if the text is damaged */
	static ProfileCollection read(String text) {
		SavedCollection saved = GSON.fromJson(MIGRATIONS.read(text), SavedCollection.class);
		if (!saved.isComplete()) {
			throw new JsonParseException("Parts of the collection are missing");
		}
		return new ProfileCollection(saved.profileId(), saved.profileName(), saved.drops(), saved.markedCards(),
				saved.unseenCards());
	}
}
