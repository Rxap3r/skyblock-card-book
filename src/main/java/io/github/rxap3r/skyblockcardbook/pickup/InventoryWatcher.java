package io.github.rxap3r.skyblockcardbook.pickup;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.github.rxap3r.skyblockcardbook.pickup.PickupDetector.Source;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;

/** Looks at the player's own inventory a few times per second. It only reads, and never moves anything. */
public final class InventoryWatcher {
	/** All times are in ticks, 20 per second. */
	private static final int CHECK_EVERY = 4;
	/** After joining, the server fills the inventory bit by bit. */
	private static final int AFTER_JOINING = 100;
	/** A bought item can arrive after its menu has closed. */
	private static final int AFTER_A_MENU = 20;
	private static final Pattern REWARD_CHEST = Pattern
			.compile("(Wood|Gold|Diamond|Emerald|Obsidian|Bedrock|Free|Paid) Chest( Chest)?");
	private static final Pattern PET = Pattern.compile("\\[Lvl \\d+] (.+)");
	private static final Pattern ENCHANTMENT = Pattern.compile("[A-Z][A-Za-z' -]+ [IVX]+");

	private final PickupDetector detector = new PickupDetector();
	private final Consumer<Pickup> onPickup;
	private ClientLevel level;
	private int ticks;
	private int sourceUntil;
	private Source source = Source.OTHER;

	public InventoryWatcher(Consumer<Pickup> onPickup) {
		this.onPickup = onPickup;
	}

	/** Has to be called on every tick while the player is on Hypixel. */
	public void tick(Minecraft client) {
		if (client.player == null) {
			return;
		}
		ticks++;
		if (client.level != level) {
			level = client.level;
			source = Source.OTHER;
			sourceUntil = ticks + AFTER_JOINING;
		}
		Screen screen = client.gui.screen();
		// The player's own inventory has nothing in it that comes from somewhere else.
		if (screen instanceof AbstractContainerScreen<?> && !(screen instanceof InventoryScreen)) {
			source = isRewardChest(screen.getTitle().getString()) && !isJoining() ? Source.REWARD_CHEST : Source.OTHER;
			sourceUntil = Math.max(sourceUntil, ticks + AFTER_A_MENU);
		}
		if (ticks % CHECK_EVERY == 0) {
			detector.update(items(client.player.getInventory()), ticks < sourceUntil ? source : Source.WORLD)
					.forEach(onPickup);
		}
	}

	private boolean isJoining() {
		return source == Source.OTHER && sourceUntil - ticks > AFTER_A_MENU;
	}

	static boolean isRewardChest(String title) {
		return REWARD_CHEST.matcher(title.strip()).matches();
	}

	private static List<HeldItem> items(Inventory inventory) {
		List<HeldItem> items = new ArrayList<>();
		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			read(inventory.getItem(slot)).ifPresent(items::add);
		}
		return items;
	}

	/** Only items with a SkyBlock id. Menu buttons and items of other games have none. */
	private static Optional<HeldItem> read(ItemStack stack) {
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		if (data == null) {
			return Optional.empty();
		}
		CompoundTag tag = data.copyTag();
		if (tag.getString("id").isEmpty()) {
			return Optional.empty();
		}
		ItemLore lore = stack.get(DataComponents.LORE);
		List<String> lines = lore == null ? List.of() : lore.lines().stream().map(Component::getString).toList();
		return Optional.of(new HeldItem(cardName(stack.getHoverName().getString(), lines),
				tag.getString("uuid").orElse(null), stack.getCount()));
	}

	/** Pets and enchanted books are called differently in the inventory than in chat. */
	static String cardName(String name, List<String> lore) {
		String plain = withoutColors(name);
		Matcher pet = PET.matcher(plain);
		if (pet.matches()) {
			return pet.group(1) + " Pet";
		}
		if (!plain.equals("Enchanted Book")) {
			return plain;
		}
		// Books with several enchantments are made by players.
		List<String> enchantments = lore.stream().map(InventoryWatcher::withoutColors)
				.filter(line -> ENCHANTMENT.matcher(line).matches()).toList();
		return enchantments.size() == 1 ? enchantments.getFirst() : plain;
	}

	private static String withoutColors(String text) {
		return text.replaceAll("§.", "").strip();
	}
}
