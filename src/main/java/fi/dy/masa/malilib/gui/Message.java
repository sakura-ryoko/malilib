package fi.dy.masa.malilib.gui;

import java.util.ArrayList;
import java.util.List;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.util.StringUtils;

public class Message
{
    private final MessageType type;
    private final long created;
    private final long displayTime;
    private final int maxLineLength;
    private final List<String> messageLines = new ArrayList<>();

    public Message(MessageType type, long displayTimeMs, int maxLineLength, String message, Object... args)
    {
        this.type = type;
        this.created = System.currentTimeMillis();
        this.displayTime = displayTimeMs;
        this.maxLineLength = maxLineLength;

        String result = StringUtils.hasTranslation(message) ? StringUtils.translate(message, args) : String.format(message, args);
        this.setMessage(result);
    }

    public boolean hasExpired(long currentTime)
    {
        return currentTime > (this.created + this.displayTime);
    }

    public int getMessageHeight()
    {
        return this.messageLines.size() * (StringUtils.getFontHeight() + 1) - 1 + 5;
    }

    public void setMessage(String message)
    {
        this.messageLines.clear();
        StringUtils.splitTextToLines(this.messageLines, message, this.maxLineLength);
    }

    public List<String> getMessageLines()
    {
        return this.messageLines;
    }

    /**
     * Renders the lines for this message
     * @return the y coordinate of the next message
     */
    @Deprecated
    public int renderAt(GuiContext ctx, int x, int y, int textColor)
    {
        String format = this.getFormatCode();

        for (String text : this.messageLines)
        {
            ctx.drawString(ctx.fontRenderer(), format + text + GuiBase.TXT_RST, x, y, textColor, false);
            y += ctx.lineHeight() + 1;
        }

        return y + 3;
    }

    public String getFormatCode()
    {
        return this.type.getFormatting();
    }

    public enum MessageType
    {
        INFO        ("malilib.message.formatting_code.info"),
        SUCCESS     ("malilib.message.formatting_code.success"),
        WARNING     ("malilib.message.formatting_code.warning"),
        ERROR       ("malilib.message.formatting_code.error");

        private final String translationKey;

        MessageType(String translationKey)
        {
            this.translationKey = translationKey;
        }

        public String getFormatting()
        {
            return StringUtils.translate(this.translationKey);
        }
    }
}
