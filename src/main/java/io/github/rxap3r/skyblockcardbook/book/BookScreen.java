package io.github.rxap3r.skyblockcardbook.book;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.rxap3r.skyblockcardbook.cards.AllCards;
import io.github.rxap3r.skyblockcardbook.cards.Card;
import io.github.rxap3r.skyblockcardbook.cards.CardPage;
import io.github.rxap3r.skyblockcardbook.collection.Drop;
import io.github.rxap3r.skyblockcardbook.collection.ProfileCollection;
import io.github.rxap3r.skyblockcardbook.effect.Tilt;
import io.github.rxap3r.skyblockcardbook.settings.SettingsScreen;
import io.github.rxap3r.skyblockcardbook.settings.SettingsStore;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;

/** The collection book: a tab per activity, a page per boss, the cards on the left and one large card on the right. */
public final class BookScreen extends Screen {
	public static final int WIDTH = 304;
	private static final int HEIGHT = 200;
	private static final int COLUMNS = 6;
	private static final int GAP = 3;
	private static final int GRID_X = 9;
	private static final int GRID_Y = 30;
	private static final int DETAILS_X = 192;
	private static final int DETAILS_WIDTH = 104;
	private static final int LARGE_CARD_Y = 8;
	private static final int LINE = 10;

	private static final int PANEL = 0xFFC6C6C6;
	private static final int PANEL_LIGHT = 0xFFFFFFFF;
	private static final int PANEL_DARK = 0xFF555555;
	private static final int TEXT = 0xFF404040;

	private static final WidgetSprites BACK = arrows("backward");
	private static final WidgetSprites FORWARD = arrows("forward");

	/** The tab and page opened last, so the book opens where the player left it. */
	private static int tabNumber;
	private static int pageNumber;

	private final AllCards allCards;
	private final BookTabs tabs;
	private final ProfileCollection collection;
	private final KeyMapping openKey;
	private final SettingsStore settings;
	private final CardItems items = new CardItems();
	private final CardStyle style = new InGameCardStyle();
	private Card selected;
	private Tilt tilt = Tilt.NONE;
	private long tiltedAt;
	private int left;
	private int top;

	public BookScreen(AllCards allCards, ProfileCollection collection, KeyMapping openKey,
			SettingsStore settings) {
		super(Component.translatable("skyblock-card-book.book.title"));
		this.allCards = allCards;
		this.tabs = new BookTabs(allCards.activities());
		this.collection = collection;
		this.openKey = openKey;
		this.settings = settings;
		selectFirst();
	}

	private static WidgetSprites arrows(String direction) {
		return new WidgetSprites(Identifier.withDefaultNamespace("recipe_book/page_" + direction),
				Identifier.withDefaultNamespace("recipe_book/page_" + direction + "_highlighted"));
	}

	@Override
	protected void init() {
		left = (width - WIDTH) / 2;
		top = (height - HEIGHT - BookTabs.HEIGHT) / 2 + BookTabs.HEIGHT - BookTabs.OVERLAP;
		addRenderableWidget(new ImageButton(left + 9, top + 7, 12, 17, BACK, button -> turnPage(-1),
				Component.translatable("skyblock-card-book.book.previous_page")));
		addRenderableWidget(new ImageButton(left + DETAILS_X - 24, top + 7, 12, 17, FORWARD, button -> turnPage(1),
				Component.translatable("skyblock-card-book.book.next_page")));
		addRenderableWidget(Button.builder(Component.translatable("skyblock-card-book.book.settings"),
				button -> minecraft.gui.setScreen(new SettingsScreen(this, settings)))
				.bounds(left + WIDTH - 60, top - 22, 60, 20).build());
	}

	/** For the game test. */
	public int top() {
		return top;
	}

	/** The card shown large on the right. */
	public Card selected() {
		return selected;
	}

	private CardPage page() {
		return pages().get(pageNumber);
	}

	private List<CardPage> pages() {
		return allCards.activities().get(tabNumber).pages();
	}

	private void openTab(int number) {
		tabNumber = number;
		pageNumber = 0;
		selectFirst();
	}

	private void turnPage(int step) {
		pageNumber = Math.floorMod(pageNumber + step, pages().size());
		selectFirst();
	}

	/** Shows the best collected card of the page, or its first card if there is none. */
	private void selectFirst() {
		List<Card> cards = page().cards();
		selected = cards.reversed().stream().filter(card -> collection.has(card.id())).findFirst()
				.orElse(cards.getFirst());
	}

	private int cardX(int index) {
		return left + GRID_X + index % COLUMNS * (CardStyle.SMALL_WIDTH + GAP);
	}

	private int cardY(int index) {
		return top + GRID_Y + index / COLUMNS * (CardStyle.SMALL_HEIGHT + GAP);
	}

	private Optional<Card> cardAt(double mouseX, double mouseY) {
		List<Card> cards = page().cards();
		for (int i = 0; i < cards.size(); i++) {
			if (mouseX >= cardX(i) && mouseX < cardX(i) + CardStyle.SMALL_WIDTH
					&& mouseY >= cardY(i) && mouseY < cardY(i) + CardStyle.SMALL_HEIGHT) {
				return Optional.of(cards.get(i));
			}
		}
		return Optional.empty();
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractBackground(graphics, mouseX, mouseY, delta);
		tabs.drawUnselected(graphics, left, top, tabNumber);
		drawPanel(graphics);
		tabs.drawSelected(graphics, left, top, tabNumber);
	}

	/** The same edges as Minecraft's own windows, which only come in one fixed size. */
	private void drawPanel(GuiGraphicsExtractor graphics) {
		int right = left + WIDTH;
		int bottom = top + HEIGHT;
		graphics.fill(left + 1, top, right - 1, bottom, 0xFF000000);
		graphics.fill(left, top + 1, right, bottom - 1, 0xFF000000);
		graphics.fill(left + 1, top + 1, right - 1, bottom - 1, PANEL_DARK);
		graphics.fill(left + 1, top + 1, right - 3, bottom - 3, PANEL_LIGHT);
		graphics.fill(left + 3, top + 3, right - 3, bottom - 3, PANEL);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		drawHeadings(graphics);
		Optional<Card> hovered = cardAt(mouseX, mouseY);
		List<Card> cards = page().cards();
		for (int i = 0; i < cards.size(); i++) {
			Card card = cards.get(i);
			style.drawSmall(graphics, card, items.of(card), cardX(i), cardY(i), collection.has(card.id()),
					hovered.filter(card::equals).isPresent(), card == selected);
		}
		tilt(mouseX, mouseY);
		drawDetails(graphics);
		hovered.ifPresent(card -> graphics.setComponentTooltipForNextFrame(font, tooltip(card), mouseX, mouseY));
		tabs.at(mouseX, mouseY, left, top).ifPresent(tab -> graphics.setComponentTooltipForNextFrame(font,
				tabs.tooltip(tab, collection), mouseX, mouseY));
	}

	/** The large card leans towards the mouse while the mouse is on it. */
	private void tilt(int mouseX, int mouseY) {
		int x = mouseX - (left + DETAILS_X + DETAILS_WIDTH / 2);
		int y = mouseY - (top + LARGE_CARD_Y + CardStyle.LARGE_HEIGHT / 2);
		boolean touched = collection.has(selected.id()) && Math.abs(x) <= CardStyle.LARGE_WIDTH / 2
				&& Math.abs(y) <= CardStyle.LARGE_HEIGHT / 2;
		long now = Util.getMillis();
		tilt = tilt.follow(touched ? Tilt.towards(x, y, CardStyle.LARGE_WIDTH, CardStyle.LARGE_HEIGHT) : Tilt.NONE,
				now - tiltedAt);
		tiltedAt = now;
	}

	private void drawHeadings(GuiGraphicsExtractor graphics) {
		CardPage page = page();
		int middle = left + (DETAILS_X - 3) / 2;
		centered(graphics, Component.literal(page.name()), middle, top + 7);
		long found = page.cards().stream().filter(card -> collection.has(card.id())).count();
		centered(graphics, Component.translatable("skyblock-card-book.book.progress", found, page.cards().size()),
				middle, top + 17);
		Component profile = collection.profileName() == null
				? Component.translatable("skyblock-card-book.book.no_profile")
				: Component.translatable("skyblock-card-book.book.profile", collection.profileName());
		graphics.text(font, profile, left + GRID_X, top + HEIGHT - 14, TEXT, false);
	}

	private void centered(GuiGraphicsExtractor graphics, Component text, int x, int y) {
		graphics.text(font, text, x - font.width(text) / 2, y, TEXT, false);
	}

	private void drawDetails(GuiGraphicsExtractor graphics) {
		int x = left + DETAILS_X;
		int middle = x + DETAILS_WIDTH / 2;
		boolean owned = collection.has(selected.id());
		style.drawLarge(graphics, selected, items.of(selected), middle - CardStyle.LARGE_WIDTH / 2, top + LARGE_CARD_Y,
				owned, tilt);
		int y = top + LARGE_CARD_Y + CardStyle.LARGE_HEIGHT + 5;
		for (FormattedCharSequence line : font.split(Component.literal(selected.name()), DETAILS_WIDTH)) {
			graphics.text(font, line, middle - font.width(line) / 2, y, TEXT, false);
			y += LINE;
		}
		y += 2;
		for (Component detail : details(owned)) {
			for (FormattedCharSequence line : font.split(detail, DETAILS_WIDTH)) {
				graphics.text(font, line, x, y, TEXT, false);
				y += LINE;
			}
		}
	}

	private List<Component> details(boolean owned) {
		Component chance = Component.translatable("skyblock-card-book.card.chance", selected.oddsText());
		if (!owned) {
			return List.of(Component.translatable("skyblock-card-book.card.missing"), chance);
		}
		List<Drop> drops = collection.dropsOf(selected.id());
		List<Component> lines = new ArrayList<>();
		lines.add(Component.translatable("skyblock-card-book.card.first_found", date(drops.getFirst().time())));
		lines.add(Component.translatable("skyblock-card-book.card.times_dropped", drops.size()));
		OptionalDouble magicFind = collection.bestMagicFind(selected.id());
		if (magicFind.isPresent()) {
			lines.add(Component.translatable("skyblock-card-book.card.best_magic_find",
					Math.round(magicFind.getAsDouble())));
		}
		lines.add(chance);
		return lines;
	}

	private static String date(String time) {
		try {
			return DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT).withZone(ZoneId.systemDefault())
					.format(Instant.parse(time));
		} catch (DateTimeParseException e) {
			return time;
		}
	}

	private MutableComponent source(Card card) {
		return card.source() == null
				? Component.translatable("skyblock-card-book.card.source", page().name(), card.bossTiers())
				: Component.translatable("skyblock-card-book.card.other_source", card.source());
	}

	private List<Component> tooltip(Card card) {
		return List.of(
				CardText.name(card),
				source(card).withStyle(ChatFormatting.GRAY),
				Component.translatable("skyblock-card-book.card.chance", card.chanceText())
						.withStyle(ChatFormatting.GRAY),
				CardText.tier(card));
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		Optional<Card> clicked = cardAt(event.x(), event.y());
		OptionalInt tab = tabs.at(event.x(), event.y(), left, top);
		if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && (clicked.isPresent() || tab.isPresent())) {
			clicked.ifPresent(card -> selected = card);
			tab.ifPresent(this::openTab);
			minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (scrollY != 0) {
			turnPage(scrollY > 0 ? -1 : 1);
		}
		return true;
	}

	/** The key that opens the book closes it too, like the inventory. */
	@Override
	public boolean keyPressed(KeyEvent event) {
		if (openKey.matches(event)) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
