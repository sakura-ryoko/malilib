package fi.dy.masa.malilib.gui;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.annotation.Nullable;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import com.mojang.blaze3d.platform.cursor.CursorType;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.PreeditEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.gui.Message.MessageType;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.IButtonActionHandler;
import fi.dy.masa.malilib.gui.interfaces.IMessageConsumer;
import fi.dy.masa.malilib.gui.interfaces.ITextFieldListener;
import fi.dy.masa.malilib.gui.interfaces.ITextFieldMultiLineListener;
import fi.dy.masa.malilib.gui.widgets.WidgetBase;
import fi.dy.masa.malilib.gui.widgets.WidgetLabel;
import fi.dy.masa.malilib.gui.wrappers.TextFieldMultiLineWrapper;
import fi.dy.masa.malilib.gui.wrappers.TextFieldType;
import fi.dy.masa.malilib.gui.wrappers.TextFieldWrapper;
import fi.dy.masa.malilib.interfaces.IHoverable;
import fi.dy.masa.malilib.interfaces.IStringConsumer;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.render.MessageRenderer;
import fi.dy.masa.malilib.util.input.InputUtils;
import fi.dy.masa.malilib.util.input.ScanCodes;

public abstract class GuiBase extends Screen implements IMessageConsumer, IStringConsumer
{
    public static final String TXT_AQUA = ChatFormatting.AQUA.toString();
    public static final String TXT_BLACK = ChatFormatting.BLACK.toString();
    public static final String TXT_BLUE = ChatFormatting.BLUE.toString();
    public static final String TXT_GOLD = ChatFormatting.GOLD.toString();
    public static final String TXT_GRAY = ChatFormatting.GRAY.toString();
    public static final String TXT_GREEN = ChatFormatting.GREEN.toString();
    public static final String TXT_RED = ChatFormatting.RED.toString();
    public static final String TXT_WHITE = ChatFormatting.WHITE.toString();
    public static final String TXT_YELLOW = ChatFormatting.YELLOW.toString();

    public static final String TXT_BOLD = ChatFormatting.BOLD.toString();
    public static final String TXT_ITALIC = ChatFormatting.ITALIC.toString();
    public static final String TXT_RST = ChatFormatting.RESET.toString();
    public static final String TXT_STRIKETHROUGH = ChatFormatting.STRIKETHROUGH.toString();
    public static final String TXT_UNDERLINE = ChatFormatting.UNDERLINE.toString();

    public static final String TXT_DARK_AQUA = ChatFormatting.DARK_AQUA.toString();
    public static final String TXT_DARK_BLUE = ChatFormatting.DARK_BLUE.toString();
    public static final String TXT_DARK_GRAY = ChatFormatting.DARK_GRAY.toString();
    public static final String TXT_DARK_GREEN = ChatFormatting.DARK_GREEN.toString();
    public static final String TXT_DARK_PURPLE = ChatFormatting.DARK_PURPLE.toString();
    public static final String TXT_DARK_RED = ChatFormatting.DARK_RED.toString();

    public static final String TXT_LIGHT_PURPLE = ChatFormatting.LIGHT_PURPLE.toString();

    protected static final String BUTTON_LABEL_ADD = TXT_DARK_GREEN + "+" + TXT_RST;
    protected static final String BUTTON_LABEL_REMOVE = TXT_DARK_RED + "-" + TXT_RST;

    public static final Identifier BG_TEXTURE = Identifier.withDefaultNamespace("textures/gui/inworld_menu_list_background.png");

    public static final int COLOR_WHITE          = 0xFFFFFFFF;
    public static final int TOOLTIP_BACKGROUND   = 0xB0000000;
    public static final int COLOR_HORIZONTAL_BAR = 0xFF999999;
    protected static final int LEFT         = 20;
    protected static final int TOP          = 10;
    public final Minecraft mc = Minecraft.getInstance();
    public final Font font = this.mc.font;
    public final int fontHeight = this.font.lineHeight;
    protected final List<WidgetBase> widgets = new ArrayList<>();
    private final MessageRenderer messageRenderer = new MessageRenderer(0xDD000000, COLOR_HORIZONTAL_BAR);
    private long openTime;
    @Nullable
    protected WidgetBase focusedWidget = null;
    protected String title = "";
    protected boolean useTitleHierarchy = true;
    private int keyInputCount;
    private double mouseWheelHorizontalDeltaSum;
    private double mouseWheelVerticalDeltaSum;
    @Nullable
    private Screen parent;

    protected GuiBase()
    {
        super(CommonComponents.EMPTY);
//        this.client = mc;
    }

    public GuiBase setParent(@Nullable Screen parent)
    {
        // Don't allow nesting the GUI with itself...
        if (parent == null || parent.getClass() != this.getClass())
        {
            this.parent = parent;
        }

        return this;
    }

    @Nullable
    public Screen getParent()
    {
        return this.parent;
    }

    public String getTitleString()
    {
        return (this.useTitleHierarchy && this.parent instanceof GuiBase) ? (((GuiBase) this.parent).getTitleString() + " => " + this.title) : this.title;
    }

    @Override
    public @NotNull Component getTitle()
    {
        return Component.nullToEmpty(this.getTitleString());
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    @Override
    public void resize(int width, int height)
    {
        if (this.getParent() != null)
        {
            this.getParent().resize(width, height);
        }

        super.resize(width, height);
    }

    @Override
    public void init()
    {
        super.init();

        this.initGui();
        this.openTime = System.nanoTime();
    }

    public void initGui()
    {
        this.clearElements();
    }

    protected void closeGui(boolean showParent)
    {
        if (showParent)
        {
            this.mc.gui.setScreen(this.parent);
        }
        else
        {
            this.onClose();
        }
    }

    /**
     * For Compat / Crash prevention reasons
     * @return ()
     */
    public int getScreenHeight()
    {
        return this.height;
    }

    /**
     * For Compat / Crash prevention reasons
     * @return ()
     */
    public int getScreenWidth()
    {
        return this.width;
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor extractor)
    {
		GuiContext ctx = GuiContext.fromGuiGraphics(extractor);
//        float partialTicks = extractor.deltaTracker().getGameTimeDeltaPartialTick(false);

        ctx.nextStratum();

        // Draw Background / Title
        this.drawScreenBackground(ctx);
        this.drawTitle(ctx);

        // Draw base widgets
        this.drawWidgets(ctx);
        this.drawContents(ctx);
        this.drawHoveredWidget(ctx);
        this.drawHoverTexts(ctx);
        this.drawGuiMessages(ctx);

        if (extractor.pendingCursor == CursorType.DEFAULT) extractor.pendingCursor = ctx.pendingCursor;
        if (extractor.deferredTooltip == null) extractor.deferredTooltip = ctx.deferredTooltip;
        if (extractor.hoveredTextStyle == null) extractor.hoveredTextStyle = ctx.hoveredTextStyle;
        if (extractor.clickableTextStyle == null) extractor.clickableTextStyle = ctx.clickableTextStyle;
        if (extractor.preeditOverlay == null) extractor.preeditOverlay = ctx.preeditOverlay;
    }

    @Override
    public void extractBackground(@NotNull GuiGraphicsExtractor extractor)
    {
        // NO BLUR / MASKING
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount)
    {
        // Handle focussed widget first
        if (this.focusedWidget != null )
        {
            if (this.focusedWidget.onMouseScrolled(mouseX,  mouseY, horizontalAmount, verticalAmount))
            {
                return true;
            }
        }

        if (this.mouseWheelHorizontalDeltaSum != 0.0 &&
            Math.signum(horizontalAmount) != Math.signum(this.mouseWheelHorizontalDeltaSum))
        {
            this.mouseWheelHorizontalDeltaSum = 0.0;
        }

        if (this.mouseWheelVerticalDeltaSum != 0.0 &&
            Math.signum(verticalAmount) != Math.signum(this.mouseWheelVerticalDeltaSum))
        {
            this.mouseWheelVerticalDeltaSum = 0.0;
        }

        this.mouseWheelHorizontalDeltaSum += horizontalAmount;
        this.mouseWheelVerticalDeltaSum += verticalAmount;

        horizontalAmount = (int) this.mouseWheelHorizontalDeltaSum;
        verticalAmount = (int) this.mouseWheelVerticalDeltaSum;

        if (horizontalAmount != 0.0 || verticalAmount != 0.0)
        {
            this.mouseWheelHorizontalDeltaSum -= horizontalAmount;
            this.mouseWheelVerticalDeltaSum -= verticalAmount;

            if (this.onMouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount))
            {
                return true;
            }
        }

        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean mouseClicked(@NotNull MouseButtonEvent click, boolean doubleClick)
    {
        if (this.onMouseClicked(click, doubleClick) == false)
        {
            return super.mouseClicked(click, doubleClick);
        }

        return false;
    }

    @Override
    public boolean mouseReleased(@NotNull MouseButtonEvent click)
    {
        if (this.onMouseReleased(click) == false)
        {
            return super.mouseReleased(click);
        }

        return false;
    }

    @Override
    public boolean mouseDragged(@NonNull MouseButtonEvent click, double dragX, double dragY)
    {
        if (this.onMouseDragged(click, dragX, dragY) == false)
        {
            return super.mouseDragged(click, dragX, dragY);
        }

        return false;
    }

    @Override
    public void onFilesDrop(final @NonNull List<Path> files)
    {
        if (this.onMouseDropFiles(files) == false)
        {
            super.onFilesDrop(files);
        }
    }

    @Override
    public boolean keyPressed(@NotNull KeyEvent input)
    {
        this.keyInputCount++;

        if (this.onKeyTyped(input))
        {
            return true;
        }

        return super.keyPressed(input);
    }

    @Override
    public boolean keyReleased(@NotNull KeyEvent input)
    {
        if (this.onKeyReleased(input))
        {
            return true;
        }

        return super.keyReleased(input);
    }

    @Override
    public boolean charTyped(@NotNull CharacterEvent input)
    {
        // This is an ugly fix for the issue that the key press from the hotkey that
        // opens a GUI would then also get into any text fields or search bars, as the
        // charTyped() event always fires after the keyPressed() event in any case >_>
        // The 100ms timeout is to not indefinitely block the first character,
        // as otherwise IME methods wouldn't work at all, as they don't trigger a key press.
        if (this.keyInputCount <= 0 && System.nanoTime() - this.openTime <= 100000000)
        {
            this.keyInputCount++;
            return true;
        }

        if (this.onCharTyped(input))
        {
            return true;
        }

        return super.charTyped(input);
    }

    @Override
    public boolean preeditUpdated(PreeditEvent event)
    {
        if (this.onPreeditUpdated(event))
        {
            return true;
        }

        return super.preeditUpdated(event);
    }

    public boolean onMouseClicked(MouseButtonEvent click, boolean doubleClick)
    {
        // Handle focussed widget first
        if (this.focusedWidget != null)
        {
            if (this.focusedWidget.onMouseClicked(click, doubleClick))
            {
                return true;
            }
        }

        boolean handled = false;

        if (handled == false)
        {
            for (WidgetBase widget : this.widgets.stream().toList())
            {
                if (widget.onMouseClicked(click, doubleClick))
                {
                    if (widget.isMouseOver((int) click.x(), (int) click.y()) && this.widgets.contains(widget))
                    {
                        this.setFocusedWidget(widget);
                    }

                    // Don't call super if the button press got handled
                    handled = true;
                }
            }
        }

        if (handled == false)
        {
            this.clearFocusedWidget();
        }

        return handled;
    }

    public boolean onMouseReleased(MouseButtonEvent click)
    {
		for (WidgetBase widget : this.widgets.stream().toList())
        {
            widget.onMouseReleased(click);
        }

        return false;
    }

    public boolean onMouseDragged(@NonNull MouseButtonEvent click, double dragXAmount, double dragYAmount)
    {
        // Handle focussed widget first
        if (this.focusedWidget != null)
        {
            if (this.focusedWidget.onMouseDragged(click, dragXAmount, dragYAmount))
            {
                return true;
            }
        }

        return false;
    }

    public boolean onMouseDropFiles(@NonNull List<Path> files)
    {
        return false;
    }

    public boolean onMouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount)
    {
        for (WidgetBase widget : this.widgets.stream().toList())
        {
            if (widget.onMouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount))
            {
                // Don't call super if the action got handled
                return true;
            }
        }

        return false;
    }

    public boolean onKeyTyped(KeyEvent input)
    {
        boolean handled = false;

        if (this.focusedWidget instanceof TextFieldWrapper<?> wrapper)
        {
            if (input.key() == ScanCodes.SCAN_TAB)
            {
                List<WidgetBase> textFields = this.widgets.stream().filter(it -> it instanceof TextFieldWrapper<?> || it instanceof TextFieldMultiLineWrapper<?>).toList();
                int index = textFields.indexOf(wrapper);
                int direction = InputUtils.isShiftDown() ? -1 : 1;
                int nextIndex = (index + direction) % textFields.size();

                if (nextIndex == -1)
                {
                    nextIndex = textFields.size() - 1;
                }

                this.focusedWidget = textFields.get(nextIndex);
            }
        }

        if (handled == false)
        {
            for (WidgetBase widget : this.widgets.stream().toList())
            {
                if (widget.onKeyTyped(input))
                {
                    // Don't call super if the button press got handled
                    handled = true;
                    break;
                }
            }
        }

        if (handled == false)
        {
            if (input.key() == ScanCodes.SCAN_ESCAPE)
            {
                this.closeGui(input.hasShiftDown() == false);

                return true;
            }
        }

        return handled;
    }

    public boolean onKeyReleased(KeyEvent input)
    {
	    for (WidgetBase widget : this.widgets.stream().toList())
        {
		    if (widget.onKeyReleased(input))
            {
			    // Don't call super if the button press got handled
			    return true;
		    }
	    }

	    return false;
    }

    public boolean onCharTyped(CharacterEvent input)
    {
        boolean handled = false;

        if (handled == false)
        {
            for (WidgetBase widget : this.widgets.stream().toList())
            {
                if (widget.onCharTyped(input))
                {
                    // Don't call super if the button press got handled
                    handled = true;
                    break;
                }
            }
        }

        return handled;
    }

    public boolean onPreeditUpdated(PreeditEvent event)
    {
        for (WidgetBase widget : this.widgets.stream().toList())
        {
            if (widget.onPreeditUpdated(event))
            {
                return true;
            }
        }

        return false;
    }

    @Override
    public void setString(String string)
    {
        this.messageRenderer.addMessage(3000, string);
    }

    @Override
    public void addMessage(MessageType type, String messageKey, Object... args)
    {
        this.addGuiMessage(type, 5000, messageKey, args);
    }

    @Override
    public void addMessage(MessageType type, int lifeTime, String messageKey, Object... args)
    {
        this.addGuiMessage(type, lifeTime, messageKey, args);
    }

    public void addGuiMessage(MessageType type, int displayTimeMs, String messageKey, Object... args)
    {
        this.messageRenderer.addMessage(type, displayTimeMs, messageKey, args);
    }

    public void setNextMessageType(MessageType type)
    {
        this.messageRenderer.setNextMessageType(type);
    }

    protected void drawGuiMessages(GuiContext ctx)
    {
        this.messageRenderer.drawMessages(ctx, this.width / 2, this.height / 2);
    }

    public <T extends ButtonBase> T addButton(T button, @Nullable IButtonActionHandler listener)
    {
        button.setActionListener(listener);
        return this.addWidget(button);
    }

    /**
     * Text Characters are at most 6 pixels wide + 8 padding
     * @param maxTextLength The Text's Max Length
     * @return The adjusted Pixel Width
     */
    protected int calcMaxTextFieldWidth(final int maxTextLength)
    {
        return (maxTextLength * 6) + 8;
    }

    public <T extends GuiTextFieldGeneric> TextFieldWrapper<T> addTextField(T textField, @Nullable ITextFieldListener<T> listener)
    {
        return this.addTextField(textField, listener, TextFieldType.STRING);
    }

    public <T extends GuiTextFieldGeneric> TextFieldWrapper<T> addTextField(T textField, @Nullable ITextFieldListener<T> listener, TextFieldType type)
    {
        TextFieldWrapper<T> wrapper = new TextFieldWrapper<>(textField, listener, type);
        return this.addWidget(wrapper);
    }

    public <T extends GuiTextFieldMultiLine> TextFieldMultiLineWrapper<T> addTextFieldMultiLine(T textField, int lines, @Nullable ITextFieldMultiLineListener<T> listener)
    {
        TextFieldMultiLineWrapper<T> wrapper = new TextFieldMultiLineWrapper<>(textField, lines, listener);
        return this.addWidget(wrapper);
    }

    public <T extends WidgetBase> T addWidget(T widget)
    {
        this.widgets.add(widget);
        return widget;
    }

    public WidgetLabel addLabel(int x, int y, int width, int height, int textColor, String... lines)
    {
        return this.addLabel(x, y, width, height, textColor, Arrays.asList(lines));
    }

    public WidgetLabel addLabel(int x, int y, int width, int height, int textColor, List<String> lines)
    {
        if (lines.size() > 0)
        {
            if (width == -1)
            {
                for (String line : lines)
                {
                    width = Math.max(width, this.getStringWidth(line));
                }
            }
        }

        return this.addWidget(new WidgetLabel(x, y, width, height, textColor, lines));
    }

    protected boolean removeWidget(WidgetBase widget)
    {
        if (widget != null && this.widgets.contains(widget))
        {
            this.widgets.remove(widget);

            if (widget == this.focusedWidget)
            {
                this.clearFocusedWidget();
            }

            return true;
        }

        return false;
    }

    protected void clearElements()
    {
        this.clearWidgets();
    }

    @Override
    protected void clearWidgets()
    {
        this.widgets.clear();
        this.clearFocusedWidget();
    }

    /**
     * Draw a Screen Tooltip Background
     * @param ctx ()
     */
    protected void drawScreenBackground(GuiContext ctx)
    {
        // Draw the dark background
        ctx.drawRect(0, 0, this.width, this.height, TOOLTIP_BACKGROUND);
    }

    /**
     * Draw's a [Optional] blurred out Background, and masking texture the same size as the widget.
     * This helps with sub-menu widgets not displaying correctly, such as with the Advanced keybinds menu.
     *
     * @param ctx ()
     * @param topX ()
     * @param topY ()
     * @param width ()
     * @param height ()
     * @param blur ()
     */
    protected void drawTexturedBG(GuiContext ctx, int topX, int topY, int width, int height, boolean blur)
    {
        if (blur)
        {
            super.extractBlurredBackground(ctx.getGuiGraphics());
        }

//        RenderUtils.drawTexturedRect(ctx, GuiBase.BG_TEXTURE, topX, topY, 0, 0, width, height, true);
        super.extractMenuBackground(ctx.getGuiGraphics(), topX, topY, width, height);
    }

    protected void drawTitle(GuiContext ctx)
    {
        ctx.drawString(this.getTitleString(), LEFT, TOP, COLOR_WHITE);
    }

    protected void drawContents(GuiContext ctx)
    {
    }

    /**
     * @implSpec No longer used
     */
    @Deprecated
    protected void drawButtons(GuiContext ctx)
    {
        for (WidgetBase widget : this.widgets.stream().toList())
        {
            if (widget instanceof ButtonBase)
            {
                widget.render(ctx, widget.isMouseOver(ctx.mouseX(), ctx.mouseY()));
            }
        }
    }

    protected void drawWidgets(GuiContext ctx)
    {
        if (this.widgets.isEmpty() == false)
        {
            for (WidgetBase widget : this.widgets.stream().toList())
            {
                widget.render(ctx, isSelected(widget));
            }
        }
    }

    public boolean isSelected(WidgetBase widget)
    {
        return this.focusedWidget != null && this.focusedWidget.equals(widget);
    }

    protected void drawHoverTexts(GuiContext ctx)
    {
        if (this.shouldRenderHoverStuff() == false)
        {
            return;
        }

        if (this.focusedWidget != null)
        {
            this.focusedWidget.render(ctx, true);
            this.focusedWidget.postRenderHovered(ctx, true);
        }

        for (WidgetBase widget : this.widgets.stream().toList())
        {
            if (widget instanceof IHoverable hoverable)
            {
                if (hoverable.hasHoverText(ctx.mouseX(), ctx.mouseY()) && widget.isMouseOver(ctx.mouseX(), ctx.mouseY()))
                {
                    ctx.drawHoverText(ctx.mouseX(), ctx.mouseY(), hoverable.getHoverStrings(ctx.mouseX(), ctx.mouseY()));
                }
            }

            if (widget.isMouseOver(ctx.mouseX(), ctx.mouseY()))
            {
                widget.postRenderHovered(ctx, widget == this.focusedWidget);
            }
        }
    }

    protected boolean shouldRenderHoverStuff()
    {
        return this.mc.gui.screen() == this;
    }

    protected void drawHoveredWidget(GuiContext ctx)
    {
        if (this.shouldRenderHoverStuff() == false)
        {
            return;
        }

        if (this.focusedWidget != null )
        {
            this.focusedWidget.postRenderHovered(ctx, false);
        }
    }

    public void setFocusedWidget(WidgetBase widget)
    {
        if (this.focusedWidget != widget)
        {
            if (this.focusedWidget != null)
            {
                this.focusedWidget.setFocused(false);
            }

            // Don't set a widget as focused if it's been removed from the widgets
            if (this.widgets.contains(widget))
            {
                this.focusedWidget = widget;

                if (this.focusedWidget != null)
                {
                    this.focusedWidget.setFocused(true);
                }
            }
            else
            {
                this.focusedWidget = null;
            }
        }
    }

    public @Nullable WidgetBase getFocusedWidget()
    {
        return this.focusedWidget;
    }

    public void clearFocusedWidget()
    {
        this.setFocusedWidget(null);
    }

    public static boolean isMouseOver(int mouseX, int mouseY, int x, int y, int width, int height)
    {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    /**
     * @implNote Utilize {@link GuiContext} when possible
     */
    public int getStringWidth(String text)
    {
        return this.font.width(text);
    }

    /**
     * @implNote Utilize {@link GuiContext} when possible
     */
    @Deprecated
    public void drawString(GuiContext ctx, String text, int x, int y, int color)
    {
        ctx.text(ctx.fontRenderer(), text, x, y, color, false);
    }

    /**
     * @implNote Utilize {@link GuiContext} when possible
     */
    @Deprecated
    public void drawStringWithShadow(GuiContext ctx, String text, int x, int y, int color)
    {
        ctx.text(ctx.fontRenderer(), text, x, y, color, true);
    }

    public int getMaxPrettyNameLength(List<? extends IConfigBase> configs)
    {
        int width = 0;

        for (IConfigBase config : configs)
        {
            width = Math.max(width, this.getStringWidth(config.getConfigGuiDisplayName()));
        }

        return width;
    }

    public static void openGui(Screen gui)
    {
        Minecraft.getInstance().gui.setScreen(gui);
    }

    /**
     * Plays the audible "Mouse Click" sound when an action is handled
     */
    public static void playMouseClick()
    {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
    }

    /**
     * @implNote See {@link InputUtils}
     */
    @Deprecated
	public static boolean isShiftDown()
	{
		return InputUtils.isShiftDown();
	}

    /**
     * @implNote See {@link InputUtils}
     */
    @Deprecated
	public static boolean isCtrlDown()
	{
		return InputUtils.isCtrlDown();
	}

    /**
     * @implNote See {@link InputUtils}
     */
    @Deprecated
	public static boolean isAltDown()
	{
        return InputUtils.isAltDown();
	}
}
