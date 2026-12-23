package io.github.rxap3r.skyblockcardbook.settings;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import io.github.rxap3r.skyblockcardbook.SkyBlockCardBook;
import io.github.rxap3r.skyblockcardbook.storage.Migrations;
import io.github.rxap3r.skyblockcardbook.storage.SafeFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

/** Loads and saves the settings file. */
public final class SettingsStore {
	private static final Migrations MIGRATIONS = new Migrations(List.of(SettingsStore::addRevealSounds,
			SettingsStore::addPositionAndVolume));
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private final Path file;
	private final Consumer<String> warnPlayer;
	private boolean readOnly;
	private Settings settings;

	/** @param warnPlayer shows a message to the player when something is wrong with their settings */
	public SettingsStore(Path file, Consumer<String> warnPlayer) {
		this.file = file;
		this.warnPlayer = warnPlayer;
		this.settings = load();
	}

	public Settings get() {
		return settings;
	}

	public void set(Settings changed) {
		change(changed);
		save();
	}

	/** Counts at once, but is only kept after {@link #save}. */
	void change(Settings changed) {
		settings = changed;
	}

	/** Version 1 to 2: reveals got sounds. */
	private static JsonObject addRevealSounds(JsonObject json) {
		json.addProperty("reveal_sounds", true);
		return json;
	}

	/** Version 2 to 3: the place of the popup and the volume can be chosen. The values are how it was before. */
	private static JsonObject addPositionAndVolume(JsonObject json) {
		json.addProperty("reveal_position", "left");
		json.addProperty("reveal_volume", 100);
		return json;
	}

	private Settings load() {
		if (!Files.exists(file)) {
			// Written right away, so a later version with other defaults doesn't change this player's settings.
			settings = Settings.DEFAULTS;
			save();
			return settings;
		}
		try {
			Settings saved = GSON.fromJson(MIGRATIONS.read(Files.readString(file)), Settings.class);
			return saved.withoutGaps();
		} catch (Migrations.NewerVersionException e) {
			readOnly = true;
			SkyBlockCardBook.LOGGER.error("Can't open {}", file, e);
			warnPlayer.accept("Your settings were saved by a newer version of the mod. The standard settings are used"
					+ " until you update SkyBlock Card Book.");
		} catch (JsonParseException e) {
			SkyBlockCardBook.LOGGER.error("{} is damaged", file, e);
			putAside();
		} catch (IOException e) {
			readOnly = true;
			SkyBlockCardBook.LOGGER.error("Can't read {}", file, e);
			warnPlayer.accept("Your settings can't be opened, so the standard settings are used. Restart the game to"
					+ " try again.");
		}
		return Settings.DEFAULTS;
	}

	private void putAside() {
		try {
			SafeFile.putAside(file);
		} catch (IOException e) {
			readOnly = true;
			SkyBlockCardBook.LOGGER.error("Can't put the damaged file {} aside", file, e);
		}
		warnPlayer.accept("Your settings file was damaged, so the standard settings are used.");
	}

	void save() {
		if (readOnly) {
			return;
		}
		JsonObject json = new JsonObject();
		json.addProperty("version", MIGRATIONS.version());
		GSON.toJsonTree(settings).getAsJsonObject().entrySet().forEach(entry -> json.add(entry.getKey(), entry.getValue()));
		try {
			SafeFile.write(file, GSON.toJson(json));
		} catch (IOException e) {
			SkyBlockCardBook.LOGGER.error("Can't save {}", file, e);
			warnPlayer.accept("Your settings can't be saved. Check that there is free space on your disk.");
		}
	}
}
