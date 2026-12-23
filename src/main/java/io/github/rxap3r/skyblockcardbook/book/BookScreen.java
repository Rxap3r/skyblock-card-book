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
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;

/** The collection book: a tab per activity, a page per boss, the cards on the left and one large card on the right. */
public final class BookScreen extends Screen {
	public static final int WIDTH = 304;
	private static final int HEIGHT = 200;
	private static final int TABS_X = 7;
	private static final int COLUMNS = 4;
	private static final int COLUMN_GAP = 6;
	private static final int ROW_GAP = 3;
	private static final int GRID_X = 11;
	private static final int GRID_Y = 27;
	private static final int GRID_WIDTH = COLUMNS * (CardStyle.SMALL_WIDTH + COLUMN_GAP) - COLUMN_GAP;
	private static final int HEADING_Y = 10;
	private static final int DETAILS_X = 193;
	private static final int DETAILS_WIDTH = 100;
	private static final int LARGE_CARD_Y = 11;
	private static final int NAME_Y = 112;
	private static final int TABLE_Y = 133;
	private static final int LINE = 11;
	/** The row at the bottom with the search and the buttons. */
	private static final int TOOLS_Y = 177;
	private static final int TOOLS_HEIGHT = 14;
	private static final int ARROW_WIDTH = 14;
	private static final int MISSING_WIDTH = 68;
	private static final int SETTINGS_WIDTH = 52;
	private static final int TOTAL_X = 187;

	private static final int INK = 0xFF4A3520;
	private static final int INK_LIGHT = 0xFF8A6D42;
	private static final int LINE_COLOR = 0x60A08050;
	private static final int BAR_EMPTY = 0xFFC4A872;
	private static final int BAR = 0xFF9A3A2C;
	private static final int BAR_COMPLETE = 0xFFE0A030;

	private static final WidgetSprites BACK = arrows("previous");
	private static final WidgetSprites FORWARD = arrows("next");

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
	private BookButton mark;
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
		return new WidgetSprites(Sprites.of("book/" + direction),
				Sprites.of("book/" + direction + "_highlighted"));
	}

	@Override
	protected void init() {
		left = (width - WIDTH) / 2;
		top = (height - HEIGHT - BookTabs.HEIGHT) / 2 + BookTabs.HEIGHT - BookTabs.OVERLAP;
		int toolsY = top + TOOLS_Y;
		int right = left + GRID_X + GRID_WIDTH;
		addRenderableWidget(new ImageButton(left + GRID_X, toolsY, ARROW_WIDTH, TOOLS_HEIGHT, BACK,
				button -> turnPage(-1), Component.translatable("skyblock-card-book.book.previous_page")));
		addRenderableWidget(new ImageButton(right - ARROW_WIDTH, toolsY, ARROW_WIDTH, TOOLS_HEIGHT, FORWARD,
				button -> turnPage(1), Component.translatable("skyblock-card-book.book.next_page")));
		addRenderableWidget(new BookButton(left + WIDTH - SETTINGS_WIDTH, top - 17, SETTINGS_WIDTH, TOOLS_HEIGHT,
				Component.translatable("skyblock-card-book.book.settings"),
				() -> minecraft.gui.setScreen(new SettingsScreen(this, settings)), () -> false));
		int missingX = right - ARROW_WIDTH - ROW_GAP - MISSING_WIDTH;
		BookButton missingOnly = addRenderableWidget(new BookButton(missingX, toolsY, MISSING_WIDTH, TOOLS_HEIGHT,
				Component.translatable("skyblock-card-book.book.missing_only"), () -> {
					contents.setMissingOnly(!contents.isMissingOnly());
					selectFirst();
				}, contents::isMissingOnly));
		missingOnly.setTooltip(Tooltip.create(
				Component.translatable("skyblock-card-book.book.missing_only.description")));
		int searchX = left + GRID_X + ARROW_WIDTH + ROW_GAP;
		search = new EditBox(font, searchX + 4, toolsY + 3, missingX - ROW_GAP - searchX - 8, 8,
				Component.translatable("skyblock-card-book.book.search"));
		// The field around it is drawn in the look of the book.
		search.setBordered(false);
		search.setTextShadow(false);
		search.setTextColor(INK);
		search.setValue(contents.search());
		search.setResponder(text -> {
			contents.setSearch(text);
			selectFirst();
		});
		addRenderableWidget(search);
		mark = addRenderableWidget(new BookButton(left + DETAILS_X, toolsY, DETAILS_WIDTH, TOOLS_HEIGHT,
				Component.empty(), this::toggleMark, () -> false));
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
		return left + GRID_X + index % COLUMNS * (CardStyle.SMALL_WIDTH + COLUMN_GAP);
	}

	private int cardY(int index) {
		return top + GRID_Y + index / COLUMNS * (CardStyle.SMALL_HEIGHT + ROW_GAP);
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
		tabs.drawUnselected(graphics, left + TABS_X, top, contents.tab(), collection);
		Sprites.draw(graphics, contents.isPageComplete() ? "book/cover_complete" : "book/cover", left, top, WIDTH,
				HEIGHT);
		tabs.drawSelected(graphics, left + TABS_X, top, contents.tab());
		Sprites.draw(graphics, search.isFocused() ? "book/field_focused" : "book/field", search.getX() - 4,
				search.getY() - 3, search.getWidth() + 8, TOOLS_HEIGHT);
		if (search.getValue().isEmpty() && !search.isFocused()) {
			// Minecraft's own hint always has a shadow, which is hard to read on paper.
			graphics.text(font, search.getMessage(), search.getX(), search.getY(), INK_LIGHT, false);
		}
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
		tabs.at(mouseX, mouseY, left + TABS_X, top).ifPresent(tab -> graphics.setComponentTooltipForNextFrame(font,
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
		int x = left + GRID_X;
		int right = x + GRID_WIDTH;
		MutableComponent heading;
		Component count;
		if (contents.isSearching()) {
			heading = Component.translatable("skyblock-card-book.book.search_results");
			count = Component.translatable("skyblock-card-book.book.results", contents.resultCount());
		} else {
			CardPage page = contents.page();
			int found = (int) contents.found(page);
			int all = page.cards().size();
			heading = Component.literal((contents.isPageComplete() ? "★ " : "") + page.name());
			count = Component.translatable("skyblock-card-book.book.total", found, all);
			graphics.fill(x, top + HEADING_Y + 10, right, top + HEADING_Y + 12, BAR_EMPTY);
			graphics.fill(x, top + HEADING_Y + 10, x + GRID_WIDTH * found / all, top + HEADING_Y + 12,
					found == all ? BAR_COMPLETE : BAR);
		}
		graphics.text(font, heading, x, top + HEADING_Y, INK, false);
		if (contents.sheets() > 1) {
			graphics.text(font, "(" + (contents.sheet() + 1) + "/" + contents.sheets() + ")",
					x + font.width(heading) + 5, top + HEADING_Y, INK_LIGHT, false);
		}
		graphics.text(font, count, right - font.width(count), top + HEADING_Y, INK, false);
		if (contents.cards().isEmpty()) {
			Component text = Component.translatable("skyblock-card-book.book."
					+ (contents.isSearching() ? "no_results" : "nothing_missing"));
			graphics.text(font, text, x + (GRID_WIDTH - font.width(text)) / 2, top + 90, INK_LIGHT, false);
		}
		drawTotal(graphics);
	}

	/** Above the window, between the tabs and the settings. */
	private void drawTotal(GuiGraphicsExtractor graphics) {
		int space = WIDTH - SETTINGS_WIDTH - TOTAL_X - 2;
		String profile = collection.profileName() == null
				? Component.translatable("skyblock-card-book.book.no_profile").getString() : collection.profileName();
		graphics.text(font, font.plainSubstrByWidth(profile, space), left + TOTAL_X, top - 20, 0xFFFFFFFF);
		graphics.text(font, Component.translatable("skyblock-card-book.book.total", contents.foundInTotal(),
				contents.total()), left + TOTAL_X, top - 10, 0xFFFFFFFF);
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

	private void drawDetails(GuiGraphicsExtractor graphics) {
		int x = left + DETAILS_X;
		int middle = x + DETAILS_WIDTH / 2;
		style.drawLarge(graphics, selected, items.of(selected), middle - CardStyle.LARGE_WIDTH / 2, top + LARGE_CARD_Y,
				CardLook.of(collection, selected.id()), tilt);
		List<FormattedCharSequence> name = font.split(Component.literal(selected.name()), DETAILS_WIDTH);
		int y = top + NAME_Y + (name.size() == 1 ? 4 : 0);
		for (FormattedCharSequence line : name) {
			graphics.text(font, line, middle - font.width(line) / 2, y, INK, false);
			y += LINE - 2;
		}
		y = top + TABLE_Y;
		for (CardDetails.Line line : details.of(selected)) {
			graphics.text(font, line.label(), x, y, INK_LIGHT, false);
			graphics.text(font, line.value(), x + DETAILS_WIDTH - font.width(line.value()), y, INK, false);
			graphics.fill(x, y + LINE - 2, x + DETAILS_WIDTH, y + LINE - 1, LINE_COLOR);
			y += LINE;
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		Optional<Card> clicked = cardAt(event.x(), event.y());
		OptionalInt tab = tabs.at(event.x(), event.y(), left + TABS_X, top);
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
