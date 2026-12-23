package io.github.rxap3r.skyblockcardbook.book;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.rxap3r.skyblockcardbook.cards.AllCards;
import io.github.rxap3r.skyblockcardbook.cards.Card;
import io.github.rxap3r.skyblockcardbook.cards.CardPage;
import io.github.rxap3r.skyblockcardbook.collection.CollectionStore;
import io.github.rxap3r.skyblockcardbook.collection.ProfileCollection;
import io.github.rxap3r.skyblockcardbook.effect.Tilt;
import io.github.rxap3r.skyblockcardbook.settings.SettingsScreen;
import io.github.rxap3r.skyblockcardbook.settings.SettingsStore;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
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
	/** The row at the bottom with the search and the buttons. */
	private static final int TOOLS_Y = 180;
	private static final int TOOLS_HEIGHT = 14;
	private static final int SEARCH_WIDTH = 78;
	private static final int SETTINGS_WIDTH = 54;
	private static final int TOTAL_X = 181;

	private static final int PANEL = 0xFFC6C6C6;
	private static final int PANEL_LIGHT = 0xFFFFFFFF;
	private static final int PANEL_DARK = 0xFF555555;
	private static final int GOLD_LIGHT = 0xFFFFE27A;
	private static final int GOLD_DARK = 0xFFC8860D;
	private static final int TEXT = 0xFF404040;

	private static final WidgetSprites BACK = arrows("backward");
	private static final WidgetSprites FORWARD = arrows("forward");

	private static final BookContents.Place LAST_PLACE = new BookContents.Place();

	private final BookContents contents;
	private final CardDetails details;
	private final BookTabs tabs;
	private final CollectionStore store;
	private final ProfileCollection collection;
	private final KeyMapping openKey;
	private final SettingsStore settings;
	private final CardItems items = new CardItems();
	private final CardStyle style = new InGameCardStyle();
	private EditBox search;
	private Button mark;
	private Card selected;
	private Tilt tilt = Tilt.NONE;
	private long tiltedAt;
	private int left;
	private int top;

	public BookScreen(AllCards allCards, CollectionStore store, ProfileCollection collection,
			KeyMapping openKey, SettingsStore settings) {
		super(Component.translatable("skyblock-card-book.book.title"));
		this.contents = new BookContents(allCards, collection, LAST_PLACE);
		this.details = new CardDetails(allCards, collection);
		this.store = store;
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
				.bounds(left + WIDTH - SETTINGS_WIDTH, top - 22, SETTINGS_WIDTH, 20).build());
		search = new EditBox(font, left + GRID_X, top + TOOLS_Y, SEARCH_WIDTH, TOOLS_HEIGHT,
				Component.translatable("skyblock-card-book.book.search"));
		search.setHint(Component.translatable("skyblock-card-book.book.search").withStyle(ChatFormatting.DARK_GRAY));
		search.setValue(contents.search());
		search.setResponder(text -> {
			contents.setSearch(text);
			selectFirst();
		});
		addRenderableWidget(search);
		addRenderableWidget(CycleButton.onOffBuilder(contents.isMissingOnly())
				.withTooltip(on -> Tooltip.create(Component.translatable("skyblock-card-book.book.missing_only.description")))
				.create(left + GRID_X + SEARCH_WIDTH + GAP, top + TOOLS_Y,
						DETAILS_X - GRID_X - SEARCH_WIDTH - 2 * GAP - 6, TOOLS_HEIGHT,
						Component.translatable("skyblock-card-book.book.missing_only"), (button, on) -> {
							contents.setMissingOnly(on);
							selectFirst();
						}));
		mark = addRenderableWidget(Button.builder(Component.empty(), button -> toggleMark())
				.bounds(left + DETAILS_X, top + TOOLS_Y, DETAILS_WIDTH, TOOLS_HEIGHT).build());
		updateMark();
	}

	/** Without a profile there is no collection to put the card into. Real drops can't be removed. */
	private void updateMark() {
		boolean marked = collection.markOf(selected.id()).isPresent();
		mark.visible = collection.isOfAProfile() && (marked || !collection.has(selected.id()));
		mark.setMessage(Component.translatable("skyblock-card-book.book." + (marked ? "unmark" : "mark")));
		mark.setTooltip(Tooltip.create(Component.translatable(
				"skyblock-card-book.book." + (marked ? "unmark" : "mark") + ".description")));
	}

	private void toggleMark() {
		if (collection.markOf(selected.id()).isPresent()) {
			store.unmark(collection.profileId(), selected.id());
		} else {
			store.mark(collection.profileId(), selected.id());
		}
		updateMark();
	}

	/** For the game test. */
	public int top() {
		return top;
	}

	/** The card shown large on the right. */
	public Card selected() {
		return selected;
	}

	private void openTab(int number) {
		contents.openTab(number);
		// Also shows the first card of the tab.
		search.setValue("");
		selectFirst();
	}

	private void turnPage(int step) {
		contents.turnPage(step);
		selectFirst();
	}

	/** Shows the best collected card of the page, or its first card if there is none. */
	private void selectFirst() {
		List<Card> cards = contents.cards();
		if (!cards.isEmpty()) {
			selected = cards.reversed().stream().filter(card -> collection.has(card.id())).findFirst()
					.orElse(cards.getFirst());
		} else if (selected == null) {
			selected = contents.page().cards().getFirst();
		}
		if (mark != null) {
			updateMark();
		}
	}

	private int cardX(int index) {
		return left + GRID_X + index % COLUMNS * (CardStyle.SMALL_WIDTH + GAP);
	}

	private int cardY(int index) {
		return top + GRID_Y + index / COLUMNS * (CardStyle.SMALL_HEIGHT + GAP);
	}

	private Optional<Card> cardAt(double mouseX, double mouseY) {
		List<Card> cards = contents.cards();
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
		tabs.drawUnselected(graphics, left, top, contents.tab(), collection);
		drawPanel(graphics);
		tabs.drawSelected(graphics, left, top, contents.tab());
	}

	/** The same edges as Minecraft's own windows, which only come in one fixed size. Golden for a complete page. */
	private void drawPanel(GuiGraphicsExtractor graphics) {
		int right = left + WIDTH;
		int bottom = top + HEIGHT;
		graphics.fill(left + 1, top, right - 1, bottom, 0xFF000000);
		graphics.fill(left, top + 1, right, bottom - 1, 0xFF000000);
		boolean golden = contents.isPageComplete();
		graphics.fill(left + 1, top + 1, right - 1, bottom - 1, golden ? GOLD_DARK : PANEL_DARK);
		graphics.fill(left + 1, top + 1, right - 3, bottom - 3, golden ? GOLD_LIGHT : PANEL_LIGHT);
		graphics.fill(left + 3, top + 3, right - 3, bottom - 3, PANEL);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		drawHeadings(graphics);
		Optional<Card> hovered = cardAt(mouseX, mouseY);
		List<Card> cards = contents.cards();
		for (int i = 0; i < cards.size(); i++) {
			Card card = cards.get(i);
			style.drawSmall(graphics, card, items.of(card), cardX(i), cardY(i), CardLook.of(collection, card.id()),
					hovered.filter(card::equals).isPresent(), card == selected);
		}
		tilt(mouseX, mouseY);
		drawDetails(graphics);
		hovered.ifPresent(card -> {
			store.see(collection.profileId(), card.id());
			graphics.setComponentTooltipForNextFrame(font, details.tooltip(card), mouseX, mouseY);
		});
		if (isOnTotal(mouseX, mouseY)) {
			graphics.setComponentTooltipForNextFrame(font, totalTooltip(), mouseX, mouseY);
		}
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
		int middle = left + (DETAILS_X - 3) / 2;
		if (contents.isSearching()) {
			centered(graphics, Component.translatable("skyblock-card-book.book.search_results"), middle, top + 7);
			centered(graphics, Component.translatable("skyblock-card-book.book.results", contents.resultCount()),
					middle, top + 17);
		} else {
			CardPage page = contents.page();
			String star = contents.isPageComplete() ? "★" : "";
			centered(graphics, Component.literal((star + " " + page.name() + " " + star).strip()), middle, top + 7);
			centered(graphics, Component.translatable("skyblock-card-book.book.progress", contents.found(page),
					page.cards().size()), middle, top + 17);
		}
		if (contents.cards().isEmpty()) {
			centered(graphics, Component.translatable("skyblock-card-book.book."
					+ (contents.isSearching() ? "no_results" : "nothing_missing")), middle, top + 80);
		}
		drawTotal(graphics);
	}

	/** Above the window, between the tabs and the settings. */
	private void drawTotal(GuiGraphicsExtractor graphics) {
		int space = WIDTH - SETTINGS_WIDTH - TOTAL_X - 2;
		String profile = collection.profileName() == null
				? Component.translatable("skyblock-card-book.book.no_profile").getString() : collection.profileName();
		graphics.text(font, font.plainSubstrByWidth(profile, space), left + TOTAL_X, top - 21, 0xFFFFFFFF);
		graphics.text(font, Component.translatable("skyblock-card-book.book.total", contents.foundInTotal(),
				contents.total()), left + TOTAL_X, top - 11, 0xFFFFFFFF);
	}

	private boolean isOnTotal(int mouseX, int mouseY) {
		return mouseX >= left + TOTAL_X && mouseX < left + WIDTH - SETTINGS_WIDTH && mouseY >= top - 22
				&& mouseY < top;
	}

	private List<Component> totalTooltip() {
		return List.of(
				collection.profileName() == null
						? Component.translatable("skyblock-card-book.book.no_profile.description")
						: Component.translatable("skyblock-card-book.book.profile", collection.profileName()),
				Component.translatable("skyblock-card-book.book.total.description", contents.foundInTotal(),
						contents.total(), contents.foundInTotal() * 100 / contents.total())
						.withStyle(ChatFormatting.GRAY));
	}

	private void centered(GuiGraphicsExtractor graphics, Component text, int x, int y) {
		graphics.text(font, text, x - font.width(text) / 2, y, TEXT, false);
	}

	private void drawDetails(GuiGraphicsExtractor graphics) {
		int x = left + DETAILS_X;
		int middle = x + DETAILS_WIDTH / 2;
		style.drawLarge(graphics, selected, items.of(selected), middle - CardStyle.LARGE_WIDTH / 2, top + LARGE_CARD_Y,
				CardLook.of(collection, selected.id()), tilt);
		int y = top + LARGE_CARD_Y + CardStyle.LARGE_HEIGHT + 5;
		for (FormattedCharSequence line : font.split(Component.literal(selected.name()), DETAILS_WIDTH)) {
			graphics.text(font, line, middle - font.width(line) / 2, y, TEXT, false);
			y += LINE;
		}
		y += 2;
		for (Component detail : details.of(selected)) {
			for (FormattedCharSequence line : font.split(detail, DETAILS_WIDTH)) {
				graphics.text(font, line, x, y, TEXT, false);
				y += LINE;
			}
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		Optional<Card> clicked = cardAt(event.x(), event.y());
		OptionalInt tab = tabs.at(event.x(), event.y(), left, top);
		if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && (clicked.isPresent() || tab.isPresent())) {
			clicked.ifPresent(card -> {
				selected = card;
				updateMark();
			});
			setFocused(null);
			tab.ifPresent(this::openTab);
			minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
			return true;
		}
		boolean used = super.mouseClicked(event, doubleClick);
		if (!used) {
			// A click beside the search field leaves it.
			setFocused(null);
		}
		return used;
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
		// In the search field the key is a normal letter.
		if (openKey.matches(event) && !search.isFocused()) {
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
