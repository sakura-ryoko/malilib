package fi.dy.masa.malilib.util;

import org.lwjgl.glfw.GLFW;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.Window;
import net.minecraft.util.Util;

import fi.dy.masa.malilib.mixin.input.IMixinKeyBinding;

public class InputUtils
{
    public static int getMouseX()
    {
        MinecraftClient mc = MinecraftClient.getInstance();
        Window window = mc.getWindow();
        return (int) (mc.mouse.getX() * (double) window.getScaledWidth() / (double) window.getWidth());
    }

    public static int getMouseY()
    {
        MinecraftClient mc = MinecraftClient.getInstance();
        Window window = mc.getWindow();
        return (int) (mc.mouse.getY() * (double) window.getScaledHeight() / (double) window.getHeight());
    }

	public static double getMouseXDirect()
	{
		return MinecraftClient.getInstance().mouse.getX();
	}

	public static double getMouseYDirect()
	{
		return MinecraftClient.getInstance().mouse.getY();
	}

	public static double getMouseXScaled()
	{
		MinecraftClient mc = MinecraftClient.getInstance();
		Window window = mc.getWindow();
		return (mc.mouse.getX() * ((double) window.getScaledWidth() / window.getWidth()));
	}

	public static double getMouseYScaled()
	{
		MinecraftClient mc = MinecraftClient.getInstance();
		Window window = mc.getWindow();
		return (mc.mouse.getY() * ((double) window.getScaledHeight() / window.getHeight()));
	}

	public static InputUtil.Key getDefaultKey(KeyBinding key)
	{
		return ((IMixinKeyBinding) key).malilib$getDefaultKey();
	}

	public static InputUtil.Key getBoundKey(KeyBinding key)
	{
		return ((IMixinKeyBinding) key).malilib$getBoundKey();
	}

//	public static KeyBinding.Category getCategory(KeyBinding key)
//	{
//		return ((IMixinKeyBinding) key).malilib$getCategory();
//	}

	public static String getCategory(KeyBinding key)
	{
		return ((IMixinKeyBinding) key).malilib$getCategory();
	}

	public static boolean isBound(KeyBinding key)
	{
		return ((IMixinKeyBinding) key).malilib$getBoundKey() != null && !((IMixinKeyBinding) key).malilib$getBoundKey().equals(InputUtil.UNKNOWN_KEY);
	}

	public static void bindKey(KeyBinding key, InputUtil.Key binding)
	{
		key.setBoundKey(binding);
		KeyBinding.updateKeysByCode();
	}

	public static void resetKeybind(KeyBinding key)
	{
		key.setBoundKey(((IMixinKeyBinding) key).malilib$getDefaultKey());
		KeyBinding.updateKeysByCode();
	}

	public static boolean isShiftDown()
	{
		return InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), GLFW.GLFW_KEY_LEFT_SHIFT)
				|| InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_SHIFT);
	}

	public static boolean isCtrlDown()
	{
		return Util.getOperatingSystem() == Util.OperatingSystem.OSX
			   ? InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), GLFW.GLFW_KEY_LEFT_SUPER)
					   || InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_SUPER)
			   : InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), GLFW.GLFW_KEY_LEFT_CONTROL)
					   || InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_CONTROL);
	}

	public static boolean isAltDown()
	{
		return InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), GLFW.GLFW_KEY_LEFT_ALT)
				|| InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_ALT);
	}
}
