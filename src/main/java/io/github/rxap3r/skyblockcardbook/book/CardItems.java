package io.github.rxap3r.skyblockcardbook.book;

import com.google.common.collect.ImmutableMultimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import io.github.rxap3r.skyblockcardbook.cards.Card;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.MissingItemModel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ResolvableProfile;

/** Makes the item shown on a card. All pictures come from the game, its resource packs or Mojang's servers. */
public final class CardItems {
	private final Map<String, ItemStack> stacks = new HashMap<>();

	public ItemStack of(Card card) {
		return stacks.computeIfAbsent(card.id(), id -> create(card));
	}

	public static ItemStack vanilla(String item) {
		return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(item)));
	}

	private static ItemStack create(Card card) {
		ItemStack stack = vanilla(card.item());
		if (card.skin() != null) {
			stack.set(DataComponents.PROFILE, headWith(card.skin()));
		}
		if (card.dye() != null) {
			stack.set(DataComponents.DYED_COLOR, new DyedItemColor(Integer.parseInt(card.dye(), 16)));
		}
		if (card.model() != null) {
			Identifier model = Identifier.parse(card.model());
			// Hypixel's resource pack is only there while playing on Hypixel.
			if (!(Minecraft.getInstance().getModelManager().getItemModel(model) instanceof MissingItemModel)) {
				stack.set(DataComponents.ITEM_MODEL, model);
			}
		}
		return stack;
	}

	private static ResolvableProfile headWith(String skin) {
		String json = "{\"textures\":{\"SKIN\":{\"url\":\"https://textures.minecraft.net/texture/" + skin + "\"}}}";
		String encoded = Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
		UUID id = UUID.nameUUIDFromBytes(skin.getBytes(StandardCharsets.UTF_8));
		return ResolvableProfile.createResolved(new GameProfile(id, "",
				new PropertyMap(ImmutableMultimap.of("textures", new Property("textures", encoded)))));
	}
}
