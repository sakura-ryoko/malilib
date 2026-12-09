package fi.dy.masa.malilib.gui.wrappers;

import fi.dy.masa.malilib.gui.widgets.WidgetBase;
import fi.dy.masa.malilib.interfaces.IHoverable;
import fi.dy.masa.malilib.render.GuiContext;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.PreeditEvent;

import java.util.List;

public class WidgetAbstractWidgetWrapper<T extends AbstractWidget> extends WidgetBase implements IHoverable
{
	private final T wrapped;

	public WidgetAbstractWidgetWrapper(T toWrap)
	{
		super(toWrap.getX(), toWrap.getY(), toWrap.getWidth(), toWrap.getHeight());
		this.wrapped = toWrap;
	}

	@Override
	public int getX()
	{
		return this.wrapped.getX();
	}

	@Override
	public int getY()
	{
		return this.wrapped.getY();
	}

	@Override
	public void setPosition(int x, int y)
	{
		this.wrapped.setPosition(x, y);
	}

	@Override
	public void setX(int x)
	{
		this.wrapped.setX(x);
	}

	@Override
	public void setY(int y)
	{
		this.wrapped.setY(y);
	}

	@Override
	public int getWidth()
	{
		return this.wrapped.getWidth();
	}

	@Override
	public int getHeight()
	{
		return this.wrapped.getHeight();
	}

	@Override
	public void setWidth(int width)
	{
		this.wrapped.setWidth(width);
	}

	@Override
	public void setHeight(int height)
	{
		this.wrapped.setHeight(height);
	}

	@Override
	public boolean isMouseOver(int mouseX, int mouseY)
	{
		return this.wrapped.isMouseOver(mouseX, mouseY);
	}

	@Override
	public boolean onMouseClicked(MouseButtonEvent click, boolean doubleClick)
	{
		return this.wrapped.mouseClicked(click, doubleClick);
	}

	@Override
	public void onMouseReleased(MouseButtonEvent click)
	{
		this.wrapped.mouseReleased(click);
	}

	@Override
	public boolean onMouseDragged(MouseButtonEvent click, double dragXAmount, double dragYAmount)
	{
		return this.wrapped.mouseDragged(click, dragXAmount, dragYAmount);
	}

	@Override
	public boolean onMouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount)
	{
		return this.wrapped.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	@Override
	public boolean onKeyTyped(KeyEvent input)
	{
		return this.wrapped.keyPressed(input);
	}

	@Override
	public boolean onKeyReleased(KeyEvent input)
	{
		return this.wrapped.keyReleased(input);
	}

	@Override
	public boolean onCharTyped(CharacterEvent input)
	{
		return this.wrapped.charTyped(input);
	}

	@Override
	public boolean onPreeditUpdated(PreeditEvent event)
	{
		return this.wrapped.preeditUpdated(event);
	}

	@Override
	public boolean canSelectAt(MouseButtonEvent click)
	{
		return this.isMouseOver((int) click.x(), (int) click.y());
	}

	@Override
	public void render(GuiContext ctx, boolean selected)
	{
		this.wrapped.extractRenderState(ctx);
	}

	@Override
	public void postRenderHovered(GuiContext ctx, boolean selected)
	{
	}

	// TODO: hover strings

	@Override
	public boolean hasHoverText(int mouseX, int mouseY)
	{
		return false;
	}

	@Override
	public List<String> getHoverStrings(int mouseX, int mouseY)
	{
		return List.of();
	}
}
