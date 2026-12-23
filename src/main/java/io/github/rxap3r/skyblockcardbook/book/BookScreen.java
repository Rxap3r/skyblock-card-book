package io.github.rxap3r.skyblockcardbook.book;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import io.github.rxap3r.skyblockcardbook.cards.AllCards;
import io.github.rxap3r.skyblockcardbook.cards.Card;
import io.github.rxap3r.skyblockcardbook.cards.CardPage;
import io.github.rxap3r.skyblockcardbook.collection.CollectionStore;
import io.github.rxap3r.skyblockcardbook.collection.ProfileCollection;
import io.github.rxap3r.skyblockcardbook.settings.SettingsScreen;
import io.github.rxap3r.skyblockcardbook.settings.SettingsStore;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.BooleanSupplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;

/** The collection book: a tab per activity, a page per boss, the cards on the left and one large card on the right. */
public final class BookScreen extends Screen {
	private static final int BACKGROUND = 0x70180C12;
	private static final int BAR_EMPTY = 0xFFCDB07A;
	/** From the upper to the lower line of the bar. */
	private static final int[] BAR = {0xFFF5A05A, 0xFFD2502E, 0xFF96281C};
	private static final int[] BAR_COMPLETE = {0xFFFFF0B0, 0xFFF2C659, 0xFFCF9430};
	private static final int BAR_MARK = 0x804A2C16;
	private static final int HEADING = 0xFF5E1A12;
	private static final int FOOTER_Y = 242;
	private static final int TOOLTIP_WIDTH = 200;

	private static final WidgetSprites BACK = arrows("previous");
	private static final WidgetSprites FORWARD = arrows("next");

	private static final BookContents.Place LAST_PLACE = new BookContents.Place();

	private final BookContents contents;
	private final CardDetails details;
	private final DetailsPage detailsPage;
	private final BookTabs tabs;
	private final CollectionStore store;
	private final ProfileCollection collection;
	private final KeyMapping openKey;
	private final SettingsStore settings;
	private final CardItems items = new CardItems();
	private final CardStyle style = new InGameCardStyle();
	private EditBox search;
	private final List<BookButton> buttons = new ArrayList<>();
	private BookButton mark;
	private Card selected;
	private float scale = 1;
	private int left;
	private int top;

	public BookScreen(AllCards allCards, CollectionStore store, ProfileCollection collection,
			KeyMapping openKey, SettingsStore settings) {
		super(Component.translatable("skyblock-card-book.book.title"));
		this.contents = new BookContents(allCards, collection, LAST_PLACE);
		this.details = new CardDetails(allCards, collection);
		this.detailsPage = new DetailsPage(details, collection, style);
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
		Window window = minecraft.getWindow();
		scale = BookLayout.scale(window.getWidth(), window.getHeight(), window.getGuiScale());
		left = Math.round((width / scale - BookLayout.WIDTH) / 2);
		top = Math.round((height / scale - BookLayout.HEIGHT) / 2);
		buttons.clear();
		addRenderableWidget(pageCorner(BookLayout.PREVIOUS_X, BACK, -1, "previous_page"));
		addRenderableWidget(pageCorner(BookLayout.NEXT_X, FORWARD, 1, "next_page"));
		addButton(BookLayout.SETTINGS_X, BookLayout.TOOLS_Y, BookLayout.SETTINGS_WIDTH, "settings",
				() -> minecraft.gui.setScreen(new SettingsScreen(this, settings)), () -> false);
		addButton(BookLayout.MISSING_X, BookLayout.TOOLS_Y, BookLayout.MISSING_WIDTH, "missing_only", () -> {
			contents.setMissingOnly(!contents.isMissingOnly());
			selectFirst();
		}, contents::isMissingOnly).describe(Component.translatable("skyblock-card-book.book.missing_only.description"));
		search = new EditBox(font, left + BookLayout.SEARCH_X + 14, top + BookLayout.TOOLS_Y + 4,
				BookLayout.SEARCH_WIDTH - 18, 8, Component.translatable("skyblock-card-book.book.search"));
		// The field around it is drawn in the look of the book.
		search.setBordered(false);
		search.setTextShadow(false);
		search.setTextColor(BookText.INK);
		search.setValue(contents.search());
		search.setResponder(text -> {
			contents.setSearch(text);
			selectFirst();
		});
		addRenderableWidget(search);
		mark = addButton(BookLayout.RIGHT_PAGE_MIDDLE - DetailsPage.BUTTON_WIDTH / 2, 0, DetailsPage.BUTTON_WIDTH, "mark",
				this::toggleMark, () -> false);
		updateMark();
	}

	private ImageButton pageCorner(int x, WidgetSprites sprites, int step, String name) {
		return new ImageButton(left + x, top + BookLayout.PAGE_CORNER_Y, BookLayout.PAGE_CORNER, BookLayout.PAGE_CORNER,
				sprites, button -> turnPage(step), Component.translatable("skyblock-card-book.book." + name));
	}

	private BookButton addButton(int x, int y, int width, String name, Runnable action, BooleanSupplier isOn) {
		BookButton button = new BookButton(left + x, top + y, width, BookLayout.TOOLS_HEIGHT,
				Component.translatable("skyblock-card-book.book." + name), action, isOn);
		buttons.add(button);
		return addRenderableWidget(button);
	}

	/** Without a profile there is no collection to put the card into. Real drops can't be removed. */
	private void updateMark() {
		boolean marked = collection.markOf(selected.id()).isPresent();
		mark.visible = collection.isOfAProfile() && (marked || !collection.has(selected.id()));
		mark.setMessage(Component.translatable("skyblock-card-book.book." + (marked ? "unmark" : "mark")));
		mark.describe(Component.translatable(
				"skyblock-card-book.book." + (marked ? "unmark" : "mark") + ".description"));
		mark.setY(top + detailsPage.buttonY(selected));
	}

	private void toggleMark() {
		if (collection.markOf(selected.id()).isPresent()) {
			store.unmark(collection.profileId(), selected.id());
		} else {
			store.mark(collection.profileId(), selected.id());
		}
		updateMark();
	}

	/** For the game test: where a point of the book is in the window, in real pixels. */
	public double windowX(int x) {
		return (left + x) * scale * minecraft.getWindow().getGuiScale();
	}

	public double windowY(int y) {
		return (top + y) * scale * minecraft.getWindow().getGuiScale();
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

	private Optional<Card> cardAt(double mouseX, double mouseY) {
		List<Card> cards = contents.cards();
		for (int i = 0; i < cards.size(); i++) {
			if (BookLayout.isInside(mouseX, mouseY, left + BookLayout.cardX(i), top + BookLayout.cardY(i),
					CardStyle.SMALL_WIDTH, CardStyle.SMALL_HEIGHT)) {
				return Optional.of(cards.get(i));
			}
		}
		return Optional.empty();
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractBackground(graphics, mouseX, mouseY, delta);
		graphics.fill(0, 0, width, height, BACKGROUND);
		graphics.pose().pushMatrix();
		graphics.pose().scale(scale, scale);
		tabs.drawUnselected(graphics, left + BookLayout.TABS_X, top, contents.tab(), collection);
		Sprites.draw(graphics, contents.isPageComplete() ? "book/cover_complete" : "book/cover", left,
				top + BookLayout.COVER_Y, BookLayout.WIDTH, BookLayout.COVER_HEIGHT);
		tabs.drawSelected(graphics, left + BookLayout.TABS_X, top, contents.tab());
		int searchX = left + BookLayout.SEARCH_X;
		int toolsY = top + BookLayout.TOOLS_Y;
		Sprites.draw(graphics, search.isFocused() ? "book/field_focused" : "book/field", searchX, toolsY,
				BookLayout.SEARCH_WIDTH, BookLayout.TOOLS_HEIGHT);
		Sprites.draw(graphics, "book/search", searchX + 5, toolsY + 4, 7, 7);
		if (search.getValue().isEmpty() && !search.isFocused()) {
			// Minecraft's own hint always has a shadow, which is hard to read on paper.
			graphics.text(font, search.getMessage(), search.getX(), search.getY(), BookText.INK_LIGHT, false);
		}
		graphics.pose().popMatrix();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		// Everything in the book is drawn in its own size, but tooltips are as large as everywhere else.
		int bookX = (int) (mouseX / scale);
		int bookY = (int) (mouseY / scale);
		graphics.pose().pushMatrix();
		graphics.pose().scale(scale, scale);
		super.extractRenderState(graphics, bookX, bookY, delta);
		drawLeftPage(graphics);
		Optional<Card> hovered = cardAt(bookX, bookY);
		List<Card> cards = contents.cards();
		for (int i = 0; i < cards.size(); i++) {
			Card card = cards.get(i);
			style.drawSmall(graphics, card, items.of(card), left + BookLayout.cardX(i), top + BookLayout.cardY(i),
					CardLook.of(collection, card.id()), hovered.filter(card::equals).isPresent(), card == selected);
		}
		detailsPage.draw(graphics, selected, items.of(selected), left, top, bookX, bookY, mark.visible);
		BookText.line(graphics, total(), left + BookLayout.RIGHT_PAGE_MIDDLE, top + FOOTER_Y, 0.5F, 170,
				BookText.INK_LIGHT);
		graphics.pose().popMatrix();

		hovered.ifPresent(card -> store.see(collection.profileId(), card.id()));
		tooltip(hovered, bookX, bookY).ifPresent(lines -> graphics.setTooltipForNextFrame(font,
				lines.stream().flatMap(line -> font.split(line, TOOLTIP_WIDTH).stream()).toList(), mouseX, mouseY));
	}

	private Optional<List<Component>> tooltip(Optional<Card> hovered, int x, int y) {
		if (hovered.isPresent()) {
			return hovered.map(details::tooltip);
		}
		if (BookLayout.isInside(x, y, left + BookLayout.RIGHT_PAGE_MIDDLE - 85, top + FOOTER_Y - 1, 170, 10)) {
			return Optional.of(totalTooltip());
		}
		OptionalInt tab = tabs.at(x, y, left + BookLayout.TABS_X, top);
		if (tab.isPresent()) {
			return Optional.of(tabs.tooltip(tab.getAsInt(), collection));
		}
		return buttons.stream().flatMap(button -> button.hoveredDescription().stream()).findFirst().map(List::of);
	}

	private void drawLeftPage(GuiGraphicsExtractor graphics) {
		int x = left + BookLayout.LEFT_PAGE_X;
		int right = x + BookLayout.LEFT_PAGE_WIDTH;
		int y = top + BookLayout.HEADING_Y;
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
			drawBar(graphics, x, top + BookLayout.BAR_Y, found, all);
		}
		graphics.text(font, heading, x, y, HEADING, false);
		if (contents.sheets() > 1) {
			graphics.text(font, "(" + (contents.sheet() + 1) + "/" + contents.sheets() + ")",
					x + font.width(heading) + 5, y, BookText.INK_LIGHT, false);
		}
		graphics.text(font, count, right - font.width(count), y, BookText.INK_LIGHT, false);
		if (contents.cards().isEmpty()) {
			BookText.line(graphics, Component.translatable("skyblock-card-book.book."
					+ (contents.isSearching() ? "no_results" : "nothing_missing")), (x + right) / 2F, top + 140, 0.5F,
					BookLayout.LEFT_PAGE_WIDTH, BookText.INK_LIGHT);
		}
	}

	/** How much of the page is found, with a mark for each card. */
	private static void drawBar(GuiGraphicsExtractor graphics, int x, int y, int found, int all) {
		int width = BookLayout.LEFT_PAGE_WIDTH - 2;
		graphics.fill(x, y, x + width + 2, y + 5, BookText.INK);
		graphics.fill(x + 1, y + 1, x + 1 + width, y + 4, BAR_EMPTY);
		int[] colors = found == all ? BAR_COMPLETE : BAR;
		for (int i = 0; i < colors.length; i++) {
			graphics.fill(x + 1, y + 1 + i, x + 1 + width * found / all, y + 2 + i, colors[i]);
		}
		for (int i = 1; i < all; i++) {
			int markX = x + 1 + width * i / all;
			graphics.fill(markX, y + 1, markX + 1, y + 3, BAR_MARK);
		}
	}

	private Component total() {
		Component profile = collection.profileName() == null
				? Component.translatable("skyblock-card-book.book.no_profile") : Component.literal(collection.profileName());
		return Component.translatable("skyblock-card-book.book.profile_total", profile, contents.foundInTotal(),
				contents.total());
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

	/** Where the mouse is in the book, which can be drawn smaller than other menus. */
	private MouseButtonEvent inBook(MouseButtonEvent event) {
		return new MouseButtonEvent(event.x() / scale, event.y() / scale, event.buttonInfo());
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		return super.mouseReleased(inBook(event));
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		return super.mouseDragged(inBook(event), dragX / scale, dragY / scale);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent windowEvent, boolean doubleClick) {
		MouseButtonEvent event = inBook(windowEvent);
		Optional<Card> clicked = cardAt(event.x(), event.y());
		OptionalInt tab = tabs.at(event.x(), event.y(), left + BookLayout.TABS_X, top);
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
		if (!search.isMouseOver(event.x(), event.y())) {
			// A click beside the search field leaves it, and buttons don't stay bright.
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
