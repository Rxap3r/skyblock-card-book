package io.github.rxap3r.skyblockcardbook.book;

import java.util.Optional;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

/** A leather button that fits the book. It can stay golden while something is switched on. */
final class BookButton extends AbstractButton {
	private static final int LABEL = 0xFFF3DFB0;

	private final Runnable action;
	private final BooleanSupplier isOn;
	private Component description;

	BookButton(int x, int y, int width, int height, Component label, Runnable action, BooleanSupplier isOn) {
		super(x, y, width, height, label);
		this.action = action;
		this.isOn = isOn;
	}

	/** Shown as a tooltip by the book, because the game would put it in the wrong place when the book is smaller. */
	BookButton describe(Component description) {
		this.description = description;
		return this;
	}

	Optional<Component> hoveredDescription() {
		return isHovered() && visible ? Optional.ofNullable(description) : Optional.empty();
	}

	@Override
	public void onPress(InputWithModifiers input) {
		action.run();
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		String state = isHoveredOrFocused() ? "_highlighted" : isOn.getAsBoolean() ? "_on" : "";
		Sprites.draw(graphics, "book/button" + state, getX(), getY(), getWidth(), getHeight());
		Font font = Minecraft.getInstance().font;
		graphics.text(font, getMessage(), getX() + (getWidth() - font.width(getMessage())) / 2,
				getY() + (getHeight() - 8) / 2, LABEL);
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
		defaultButtonNarrationText(output);
		if (description != null) {
			output.add(NarratedElementType.HINT, description);
		}
	}
}
