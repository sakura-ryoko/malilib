package fi.dy.masa.malilib.render;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.commons.lang3.tuple.Pair;
import org.joml.Matrix3x2f;
import org.joml.Quaternionf;

import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.config.HudAlignment;
import fi.dy.masa.malilib.render.element.MaLiLibBasicRectGuiElement;
import fi.dy.masa.malilib.render.element.MaLiLibGradientRectGuiElement;
import fi.dy.masa.malilib.render.element.MaLiLibTexturedGuiElement;
import fi.dy.masa.malilib.render.element.MaLiLibTexturedRectGuiElement;
import fi.dy.masa.malilib.render.special.MaLiLibBlockStateGuiElement;
import fi.dy.masa.malilib.util.WorldUtils;

/**
 * Wrapper around GuiGraphics to make the AW calls, and @Accessor Mixins easier to manage from one place.
 * It is meant to manage adding GUI Elements and Binding GUI textures;
 * and to reduce the need to be passing around the MC.getInstance() Object as a param.
 * -
 * When you need a GuiGraphics, you can just use this in its place and move on.
 */
@SuppressWarnings({"unused", "resource"})
public class GuiContext extends GuiGraphicsExtractor
{
	private final GuiGraphicsExtractor guiGraphics;

	public GuiContext(GuiGraphicsExtractor from)
	{
		super(from.minecraft, from.guiRenderState, from.mouseX, from.mouseY);

		this.guiGraphics = from;
		this.pendingCursor = from.pendingCursor;
		this.deferredTooltip = from.deferredTooltip;
		this.hoveredTextStyle = from.hoveredTextStyle;
		this.preeditOverlay = from.preeditOverlay;
		this.pose.set(from.pose);
	}

	/**
	 * Create from GuiGraphics
	 */
	public static GuiContext fromGuiGraphics(GuiGraphicsExtractor gui)
	{
		if (gui instanceof GuiContext context)
		{
			return context;
		}

		return new GuiContext(gui);
	}

	/**
	 * Get as GuiGraphics
	 * @return ()
	 */
	public GuiGraphicsExtractor getGuiGraphics()
	{
        return this.guiGraphics;
    }

	public Minecraft mc()
	{
		return Minecraft.getInstance();
	}

	@Override
	public int mouseX()
	{
		return this.mouseX;
	}

	@Override
	public int mouseY()
	{
		return this.mouseY;
	}

	public Font fontRenderer()
	{
		return Minecraft.getInstance().font;
	}

	/**
	 * Bind a GUI Texture
	 * @param id ()
	 * @return ()
	 */
	public Pair<GpuTextureView, GpuSampler> bindTexture(@Nullable Identifier id)
	{
		if (id == null) return null;
		TextureHandle tex = this.mc().getTextureManager().getTexture(id);

		if (tex != null && tex instanceof TextureResources res)
		{
			if (res.textureView() != null)
			{
				return Pair.of(res.textureView(), res.sampler());
			}
		}

		MaLiLib.LOGGER.error("bindTexture: Texture Result is null for texture [{}]", id.toString());
		return null;
	}

	/**
	 * Render Item Tooltips Immediately without a focused screen.
	 * @param stack ()
	 * @return ()
	 */
	public List<Component> itemTooltips(ItemStack stack)
	{
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null) return List.of();
		Item.TooltipContext ctx = Item.TooltipContext.of(WorldUtils.getBestWorld(mc));
		TooltipDisplay displayComp = stack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
		List<Component> list = new ArrayList<>();

		list.add(stack.getStyledHoverName());
		stack.addDetailsToTooltip(ctx, displayComp, mc.player, mc.options.advancedItemTooltips ? TooltipFlag.ADVANCED : TooltipFlag.NORMAL, list::add);

		return list;
	}

	/**
	 * Send 'up()' to GuiRenderState()
	 */
	public void elementUp()
	{
		this.guiRenderState.up();
	}

	/**
	 * Add a Basic GUI Element
	 * @param element ()
	 */
	public void addSimpleElement(GuiElementRenderState element)
	{
		this.guiRenderState.addGuiElement(element);
	}

	/**
	 * Add a Special GUI Element
	 * @param specialElement ()
	 */
	public void addSpecialElement(PictureInPictureRenderState specialElement)
	{
		this.guiRenderState.addPicturesInPictureState(specialElement);
	}

	/**
	 * Add an Item GUI Element
	 * @param itemElement ()
	 */
	public void addItemElement(GuiItemRenderState itemElement)
	{
		this.guiRenderState.addItem(itemElement);
	}

	/**
	 * Add a Text GUI Element
	 * @param textElement ()
	 */
	public void addTextElement(GuiTextRenderState textElement)
	{
		this.guiRenderState.addText(textElement);
	}

	/**
	 * Add a 'prepared' Text Element
	 * @param element ()
	 */
	public void addPreparedTextElement(GuiElementRenderState element)
	{
		this.guiRenderState.addGlyphToCurrentLayer(element);
	}

	/**
	 * Add a Textured Quad GUI Element
	 * @param element ()
	 */
	public void addSimpleElementToCurrentLayer(BlitRenderState element)
	{
		this.guiRenderState.addBlitToCurrentLayer(element);
	}

	/**
	 * Push the Scissor Stack
	 * @param rect ()
	 */
	public void pushScissor(@Nonnull ScreenRectangle rect)
	{
		this.scissorStack.push(rect);
	}

	/**
	 * Return if (X, Y) is contained in a Scissor Stack
	 * @param x ()
	 * @param y ()
	 * @return ()
	 */
	public boolean containsScissor(int x, int y)
	{
		return this.scissorStack.containsPoint(x, y);
	}

	/**
	 * Peek the last Scissor Stack
	 * @return ()
	 */
	public ScreenRectangle peekLastScissor()
	{
		return this.scissorStack.peek();
	}

	/**
	 * Pop the last Scissor Stack
	 */
	public void popScissor()
	{
		this.scissorStack.pop();
	}

	/**
	 * Get a Texture Setup from the Texture/Sampler Pair
	 *
	 * @param pair ()
	 * @return ()
	 */
	public TextureSetup setupTexture(Pair<GpuTextureView, GpuSampler> pair)
	{
		return TextureSetup.singleTexture(pair.getLeft(), pair.getRight());
	}

	/**
	 * Get a Texture Setup from a texture id, or
	 * return an empty instance if the texture bind fails.
	 *
	 * @param texture ()
	 * @return ()
	 */
	public TextureSetup setupTextureOrEmpty(@Nullable Identifier texture)
	{
		Pair<GpuTextureView, GpuSampler> pair = this.bindTexture(texture);
		if (pair == null) return TextureSetup.noTexture();
		return setupTexture(pair);
	}

	public void drawOutlinedBox(int x, int y, int width, int height, int colorBg, int colorBorder)
	{
		// Draw the background
		drawRect(x, y, width, height, colorBg);

		// Draw the fgBorder
		drawOutline(x - 1, y - 1, width + 2, height + 2, colorBorder);
	}

	public void drawOutlinedBox(int x, int y, int width, int height, float scale, int colorBg, int colorBorder)
	{
		// Draw the background
		drawRect(x, y, width, height, colorBg, scale);

		// Draw the fgBorder
		drawOutline(x - 1, y - 1, width + 2, height + 2, scale, colorBorder);
	}

	public void drawOutline(int x, int y, int width, int height, int colorBorder)
	{
		drawOutline(x, y, width, height, 1, colorBorder);
	}

	public void drawOutline(int x, int y, int width, int height, float scale, int colorBorder)
	{
		drawOutline(x, y, width, height, scale, 1, colorBorder);
	}

	@SuppressWarnings("SuspiciousNameCombination")
    public void drawOutline(int x, int y, int width, int height, int borderWidth, int colorBorder)
	{
		drawRect(x, y, borderWidth, height, colorBorder); // left edge
		drawRect(x + width - borderWidth, y, borderWidth, height, colorBorder); // right edge
		drawRect(x + borderWidth, y, width - 2 * borderWidth, borderWidth, colorBorder); // top edge
		drawRect(x + borderWidth, y + height - borderWidth, width - 2 * borderWidth, borderWidth, colorBorder); // bottom edge
	}

	@SuppressWarnings("SuspiciousNameCombination")
	public void drawOutline(int x, int y, int width, int height, float scale, int borderWidth, int colorBorder)
	{
		drawRect(x, y, borderWidth, height, colorBorder, scale); // left edge
		drawRect(x + width - borderWidth, y, borderWidth, height, colorBorder, scale); // right edge
		drawRect(x + borderWidth, y, width - 2 * borderWidth, borderWidth, colorBorder, scale); // top edge
		drawRect(x + borderWidth, y + height - borderWidth, width - 2 * borderWidth, borderWidth, colorBorder, scale); // bottom edge
	}
	
	public void drawRect(int x, int y, int width, int height, int color)
	{
		drawRect(x, y, width, height, color, 1.0f);
	}
	
	public void drawRect(int x, int y, int width, int height, int color, float scale)
	{
		this.addSimpleElement(new MaLiLibBasicRectGuiElement(
				GuiPipeline.DEFAULT,
				TextureSetup.noTexture(),
				new Matrix3x2f(this.pose()),
				x, y,
				width, height,
				scale, color,
				this.peekLastScissor())
		);
	}

	public void drawTexturedRect(Identifier texture, int x, int y, int u, int v, int width, int height)
	{
		drawTexturedRect(texture, x, y, u, v, width, height, -1);
	}

	public void drawTexturedRect(Identifier texture, int x, int y, int u, int v, int width, int height, int argb)
	{
		float pixelWidth = 0.00390625F;
		Pair<GpuTextureView, GpuSampler> pair = this.bindTexture(texture);

		if (pair == null)
		{
			MaLiLib.LOGGER.error("drawTexturedRect(): GpuTextureView for '{}' is null!", texture.toString());
			return;
		}

		this.addSimpleElement(new MaLiLibTexturedGuiElement(
				GuiPipeline.TEXTURED,
				this.setupTexture(pair),
				new Matrix3x2f(this.pose()),
				x, y, x + width, y + height,
				u * pixelWidth, (u + width) * pixelWidth,
				v * pixelWidth, (v + height) * pixelWidth,
				argb,
				this.peekLastScissor())
		);
	}

	/**
	 * New GuiGraphics-based DrawTexturedBatched
	 */
	public void drawTexturedRectBatched(@Nonnull Pair<GpuTextureView, GpuSampler> pair, int x, int y, int u, int v, int width, int height)
	{
		drawTexturedRectBatched(pair, x, y, u, v, width, height, -1);
	}

	/**
	 * New GuiGraphics-based DrawTexturedBatched
	 */
	public void drawTexturedRectBatched(@Nonnull Pair<GpuTextureView, GpuSampler> pair, int x, int y, int u, int v, int width, int height, int argb)
	{
		this.addSimpleElement(new MaLiLibTexturedRectGuiElement(
				GuiPipeline.TEXTURED,
				this.setupTexture(pair),
				new Matrix3x2f(this.pose()),
				x, y, u, v,
				width, height, argb,
				this.peekLastScissor())
		);
	}

	/**
	 * Draw a 'Hover Text' Bubble object, similar to Vanilla.
	 */
	public void drawHoverText(int x, int y, List<String> textLines)
	{
		RenderUtils.drawHoverText(this, x, y, textLines);
	}

	/**
	 * Draw a 'Hover Text' Bubble object, similar to Vanilla.
	 */
	public void drawHoverText(int x, int y, Component text)
	{
		RenderUtils.drawHoverText(this, x, y, text);
	}

	/**
	 * Draw a 'Hover Text' Bubble object, similar to Vanilla.
	 */
	public void drawHoverTextAtMouse(List<String> textLines)
	{
		RenderUtils.drawHoverText(this, this.mouseX(), this.mouseY(), textLines);
	}

	/**
	 * Draw a 'Hover Text' Bubble object, similar to Vanilla.
	 */
	public void drawHoverTextAtMouse(Component text)
	{
		RenderUtils.drawHoverText(this, this.mouseX(), this.mouseY(), text);
	}

	/**
	 * Draw a Gradient Rect Element
	 */
	public void drawGradientRectBatched(float left, float top, float right, float bottom, int startColor, int endColor)
	{
		this.addSimpleElement(new MaLiLibGradientRectGuiElement(
				GuiPipeline.DEFAULT,
				TextureSetup.noTexture(),
				new Matrix3x2f(this.pose()),
				left, top, right, bottom,
				startColor, endColor,
				this.peekLastScissor())
		);
	}

	/**
	 * Render a Centered String (GUI)
	 */
	public void drawCenteredString(int x, int y, int color, String text)
	{
		this.centeredText(mc().font, text, x, y, color);
	}

	/**
	 * Render a Horizontal Line (GUI)
	 */
	public void drawHorizontalLine(int x, int y, int width, int color)
	{
		drawRect(x, y, width, 1, color);
	}

	/**
	 * Render a Vertical Line (GUI)
	 */
	public void drawVerticalLine(int x, int y, int height, int color)
	{
		drawRect(x, y, 1, height, color);
	}

	/**
	 * Render a Texture Atlas Sprite (GUI)
	 */
	public void renderSprite(Identifier atlas, Identifier texture, int x, int y, int width, int height)
	{
		if (texture != null)
		{
			TextureAtlasSprite sprite = mc().getAtlasManager().getAtlasOrThrow(atlas).getSprite(texture);

            this.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, width, height, -1);
        }
	}

	/**
	 * Render Text (GUI)
	 */
	public void renderText(int x, int y, int color, String text)
	{
		String[] parts = text.split("\\\\n");
		Font textRenderer = mc().font;

		for (String line : parts)
		{
			this.text(textRenderer, line, x, y, color, true);
			y += textRenderer.lineHeight + 1;
		}
	}

	/**
	 * Render Text (GUI)
	 */
	public void renderText(int x, int y, int color, Component text)
	{
		this.text(mc().font, text, x, y, color, true);
	}

	/**
	 * Render Text (GUI)
	 */
	public void renderText(int x, int y, int color, List<String> lines)
	{
		if (lines.isEmpty() == false)
		{
			Font textRenderer = mc().font;

			for (String line : lines)
			{
				this.text(textRenderer, line, x, y, color, false);
				y += textRenderer.lineHeight + 2;
			}
		}
	}

	/**
	 * Render Scaled Text with a background (GUI)
	 */
	public int renderText(int xOff, int yOff, double scale,
								 int textColor, int bgColor, HudAlignment alignment,
								 boolean useBackground, boolean useShadow,
								 List<String> lines)
	{
		return RenderUtils.renderText(this, xOff, yOff, scale,
				textColor, bgColor, alignment, useBackground,
				useShadow, lines);
	}

	/**
	 * Render Scaled Text with a background (GUI)
	 */
	public int renderText(
								 int xOff, int yOff, double scale,
								 int textColor, int bgColor, HudAlignment alignment,
								 boolean useBackground, boolean useShadow, boolean useStatusShift,
								 List<String> lines)
	{
		return RenderUtils.renderText(this, xOff, yOff, scale,
				textColor, bgColor, alignment, useBackground,
				useShadow, useStatusShift, lines);
	}

	/**
	 * Render Scaled Text with a background (GUI)
	 */
	public int renderText(int xOff, int yOff, double scale,
								 int textColor, int bgColor, HudAlignment alignment,
								 boolean useBackground, boolean useShadow,
								 Component text)
	{
		return RenderUtils.renderText(this, xOff, yOff, scale,
				textColor, bgColor, alignment,
				useBackground, useShadow, true,
				text);
	}

	/**
	 * Render Scaled Text with a background (GUI)
	 */
	public int renderText(int xOff, int yOff, double scale,
						  int textColor, int bgColor, HudAlignment alignment, 
						  boolean useBackground, boolean useShadow, boolean useStatusShift, 
						  Component text)
	{
		return RenderUtils.renderText(this, xOff, yOff, scale,
				textColor, bgColor, alignment,
				useBackground, useShadow, useStatusShift,
				text);
	}

	public void renderModel(int x, int y, BlockState state)
	{
		renderModel(x, y, 16, state, 0.75F, 0.50F);
		// scale: 0.625f ?
	}

	public void renderModel(int x, int y, BlockState state, float scale)
	{
		renderModel(x, y, 16, state, scale, 0.0F);
		// scale: 0.625f ?
	}

	public void renderModel(int x, int y, int size, BlockState state, float scale, float yOffset)
	{
		renderModel(x, y, size, state, scale, yOffset, 30 * (float) (Math.PI / 180), 225 * (float) (Math.PI / 180), 0);
	}

	public void renderModel(int x, int y, int size, BlockState state, float scale, float yOffset, float angleX, float angleY, float angleZ)
	{
		if (state.getBlock() == Blocks.AIR)
		{
			return;
		}

		this.addSpecialElement(
				new MaLiLibBlockStateGuiElement(
						state,
//						new Vector3f((float) (x + 8.0), (float) (y + 8.0), (float) (z + 100.0)),
						new Quaternionf().rotationXYZ(angleX, angleY, angleZ),
						x, y,
						size,
						scale,
						yOffset,
						this.peekLastScissor()
				)
		);
	}

	/**
	 * ==========================================================================================>>>
	 * WRAPPERS FOR PORTABILITY
	 * ==========================================================================================>>>
	 */

	public int lineHeight()
	{
		return this.fontRenderer().lineHeight;
	}

	public int getStringWidth(final String str)
	{
		return this.fontRenderer().width(str);
	}

	public int getStringWidth(final Component text)
	{
		return this.fontRenderer().width(text);
	}

	public int getStringWidth(final FormattedCharSequence text)
	{
		return this.fontRenderer().width(text);
	}

	public void drawString(@Nullable final String str, final int x, final int y, final int color)
	{
		this.text(this.fontRenderer(), str, x, y, color, true);
	}

	public void drawString(@Nullable final String str, final int x, final int y, final int color, final boolean shadow)
	{
		this.text(this.fontRenderer(), str, x, y, color, shadow);
	}

	public void drawString(final FormattedCharSequence str, final int x, final int y, final int color)
	{
		this.text(this.fontRenderer(), str, x, y, color, true);
	}

	public void drawString(final FormattedCharSequence str, final int x, final int y, final int color, final boolean shadow)
	{
		this.text(this.fontRenderer(), str, x, y, color, shadow);
	}

	public void drawString(final Component str, final int x, final int y, final int color)
	{
		this.text(this.fontRenderer(), str, x, y, color, true);
	}

	public void drawString(final Component str, final int x, final int y, final int color, final boolean shadow)
	{
		this.text(this.fontRenderer(), str, x, y, color, shadow);
	}

	public void drawString(final Font font, @Nullable final String str, final int x, final int y, final int color)
	{
		this.text(font, str, x, y, color, true);
	}

	public void drawString(final Font font, @Nullable final String str, final int x, final int y, final int color, final boolean shadow)
	{
		this.text(font, str, x, y, color, shadow);
	}

	public void drawString(final Font font, final FormattedCharSequence str, final int x, final int y, final int color)
	{
		this.text(font, str, x, y, color, true);
	}

	public void drawString(final Font font, final FormattedCharSequence str, final int x, final int y, final int color, final boolean shadow)
	{
		this.text(font, str, x, y, color, shadow);
	}

	public void drawString(final Font font, final Component str, final int x, final int y, final int color)
	{
		this.text(font, str, x, y, color, true);
	}

	public void drawString(final Font font, final Component str, final int x, final int y, final int color, final boolean shadow)
	{
		this.text(font, str, x, y, color, shadow);
	}

	public void drawStringWithShadow(final String str, final int x, final int y, final int color)
	{
		this.text(this.fontRenderer(), str, x, y, color, true);
	}

	public void drawStringWithShadow(final Component text, final int x, final int y, final int color)
	{
		this.text(this.fontRenderer(), text, x, y, color, true);
	}

	public void drawStringWithShadow(final FormattedCharSequence text, final int x, final int y, final int color)
	{
		this.text(this.fontRenderer(), text, x, y, color, true);
	}

	public void drawStringWithShadow(final Font font, final String str, final int x, final int y, final int color)
	{
		this.text(font, str, x, y, color, true);
	}

	public void drawStringWithShadow(final Font font, final Component text, final int x, final int y, final int color)
	{
		this.text(font, text, x, y, color, true);
	}

	public void drawStringWithShadow(final Font font, final FormattedCharSequence text, final int x, final int y, final int color)
	{
		this.text(font, text, x, y, color, true);
	}

	public void drawCenteredString(final String str, final int x, final int y, final int color)
	{
		this.centeredText(this.fontRenderer(), str, x, y, color);
	}

	public void drawCenteredString(final Component text, final int x, final int y, final int color)
	{
		this.centeredText(this.fontRenderer(), text, x, y, color);
	}

	public void drawCenteredString(final FormattedCharSequence text, final int x, final int y, final int color)
	{
		this.centeredText(this.fontRenderer(), text, x, y, color);
	}

	public void drawCenteredString(final Font font, final String str, final int x, final int y, final int color)
	{
		this.centeredText(font, str, x, y, color);
	}

	public void drawCenteredString(final Font font, final Component text, final int x, final int y, final int color)
	{
		this.centeredText(font, text, x, y, color);
	}

	public void drawCenteredString(final Font font, final FormattedCharSequence text, final int x, final int y, final int color)
	{
		this.centeredText(font, text, x, y, color);
	}

	public void renderItem(final ItemStack stack, final int x, final int y)
	{
		this.item(stack, x, y);
	}

	public void renderItemDecorations(final ItemStack stack, final int x, final int y)
	{
		this.itemDecorations(this.fontRenderer(), stack, x, y);
	}

	public void renderItemDecorations(final Font font, final ItemStack stack, final int x, final int y)
	{
		this.itemDecorations(font, stack, x, y);
	}

	public void renderTooltip(final Component text, final int xo, final int yo)
	{
		this.setTooltipForNextFrame(this.fontRenderer(), text, xo, yo, null);
	}

	public void renderTooltip(final Component text, final int xo, final int yo, @Nullable final Identifier style)
	{
		this.setTooltipForNextFrame(this.fontRenderer(), text, xo, yo, style);
	}

	public void renderTooltip(final List<Component> lines, final int xo, final int yo)
	{
		this.setComponentTooltipForNextFrame(this.fontRenderer(), lines, xo, yo, null);
	}

	public void renderTooltip(final List<Component> lines, final int xo, final int yo, @Nullable final Identifier style)
	{
		this.setComponentTooltipForNextFrame(this.fontRenderer(), lines, xo, yo, style);
	}

	public void renderTooltip(final List<ClientTooltipComponent> lines, final int xo, final int yo, final ClientTooltipPositioner positioner, @Nullable final Identifier style)
	{
		this.tooltip(this.fontRenderer(), lines, xo, yo, positioner, style, 0);
	}

	public void renderTooltip(final List<ClientTooltipComponent> lines, final int xo, final int yo, final ClientTooltipPositioner positioner, @Nullable final Identifier style, int extraSpace)
	{
		this.tooltip(this.fontRenderer(), lines, xo, yo, positioner, style, extraSpace);
	}

	public void renderTooltip(final Font font, final Component text, final int xo, final int yo)
	{
		this.setTooltipForNextFrame(font, text, xo, yo, null);
	}

	public void renderTooltip(final Font font, final Component text, final int xo, final int yo, @Nullable final Identifier style)
	{
		this.setTooltipForNextFrame(font, text, xo, yo, style);
	}

	public void renderTooltip(final Font font, final List<Component> lines, final int xo, final int yo)
	{
		this.setComponentTooltipForNextFrame(font, lines, xo, yo, null);
	}

	public void renderTooltip(final Font font, final List<Component> lines, final int xo, final int yo, @Nullable final Identifier style)
	{
		this.setComponentTooltipForNextFrame(font, lines, xo, yo, style);
	}

	public void renderTooltip(final Font font, final List<ClientTooltipComponent> lines, final int xo, final int yo, final ClientTooltipPositioner positioner, @Nullable final Identifier style)
	{
		this.tooltip(font, lines, xo, yo, positioner, style, 0);
	}

	public void renderTooltip(final Font font, final List<ClientTooltipComponent> lines, final int xo, final int yo, final ClientTooltipPositioner positioner, @Nullable final Identifier style, int extraSpace)
	{
		this.tooltip(font, lines, xo, yo, positioner, style, extraSpace);
	}
}
