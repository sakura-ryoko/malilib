package fi.dy.masa.malilib.test.command;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.MaLiLibFabricData;
import fi.dy.masa.malilib.compat.carpet.CarpetCompat;
import fi.dy.masa.malilib.gui.Message;
import fi.dy.masa.malilib.interfaces.IClientCommandListener;
import fi.dy.masa.malilib.util.FileNameUtils;
import fi.dy.masa.malilib.util.InfoUtils;
import fi.dy.masa.malilib.util.StringUtils;
import fi.dy.masa.malilib.util.time.TimeTestExample;

public class TestCommand implements IClientCommandListener
{
    @Override
    public String getCommand()
    {
        return "#test";
    }

    @Override
    public boolean execute(List<String> args, Minecraft mc)
    {
        MaLiLib.LOGGER.warn("TestCommand - execute with args: {}", args.toString());
        String op = args.get(1);

        if (op.equalsIgnoreCase("date") || op.equalsIgnoreCase("time"))
        {
            this.msg(mc, Component.nullToEmpty(TimeTestExample.runTimeDateTest()));
            return true;
        }
        else if (op.equalsIgnoreCase("duration"))
        {
            this.msg(mc, Component.nullToEmpty(TimeTestExample.runDurationTest()));
            return true;
        }
        else if (op.equalsIgnoreCase("mods"))
        {
            this.msg(mc, Component.nullToEmpty(this.getModList()));
            return true;
        }
        else if (op.equalsIgnoreCase("carpet") && args.size() > 2)
        {
            String carpetRule = args.get(2);
            return this.displayCarpetRule(mc, carpetRule);
        }
        else if (op.equalsIgnoreCase("carpet-tis") && args.size() > 2)
        {
            String carpetRule = args.get(2);
            return this.displayCarpetTisRule(mc, carpetRule);
        }
        else if (op.equalsIgnoreCase("addr") && args.size() > 2)
        {
            String address = args.get(2);
            return this.validateAddress(mc, address);
        }
        else if (op.equalsIgnoreCase("addr"))
        {
            return this.validateAddress(mc);
        }
        else if (op.equalsIgnoreCase("msg") && args.size() > 2)
        {
            return this.sendMessage(args);
        }

        return op.equalsIgnoreCase("cancel");
    }

    private void msg(Minecraft mc, Component text)
    {
        mc.gui.getChat().addMessage(text);
    }

    private String getModList()
    {
        StringBuilder builder = new StringBuilder();
        int count = 0;

        for (String mod : MaLiLibFabricData.ALL_MOD_VERSIONS.keySet())
        {
            String version = MaLiLibFabricData.ALL_MOD_VERSIONS.get(mod);

            builder.append(String.format("§f[§b%03d§f]: §d", count++));
            builder.append(mod).append("§r §f/ §e").append(version).append("§r\n");
        }

        return builder.toString();
    }

    private boolean displayCarpetRule(Minecraft mc, String rule)
    {
        if (CarpetCompat.isCarpetLoaded)
        {
            Object obj = CarpetCompat.getCarpetRuleValue(rule);

            if (obj == null)
            {
                String result = "§6Carpet Rule not found§r";
                this.msg(mc, Component.nullToEmpty(result));
            }
            else
            {
                String result = String.format("Carpet Rule: §b%s§r, Value: §d%s§r", rule, obj);
                this.msg(mc, Component.nullToEmpty(result));
            }
        }
        else
        {
            String result = "§cCarpet not found§r";
            this.msg(mc, Component.nullToEmpty(result));
        }

        return true;
    }

    private boolean displayCarpetTisRule(Minecraft mc, String rule)
    {
        if (CarpetCompat.isCarpetTisLoaded)
        {
            Object obj = CarpetCompat.getCarpetTisRuleValue(rule);

            if (obj == null)
            {
                String result = "§6CarpetTIS Rule not found§r";
                this.msg(mc, Component.nullToEmpty(result));
            }
            else
            {
                String result = String.format("CarpetTIS Rule: §b%s§r, Value: §d%s§r", rule, obj);
                this.msg(mc, Component.nullToEmpty(result));
            }
        }
        else
        {
            String result = "§cCarpetTIS not found§r";
            this.msg(mc, Component.nullToEmpty(result));
        }
        return true;
    }

    private boolean validateAddress(Minecraft mc, String address)
    {
        this.msg(mc, Component.nullToEmpty("Result (Validate): " + FileNameUtils.sanitizeServerAddress(address, true)));
        this.msg(mc, Component.nullToEmpty("Result (Regular): " + FileNameUtils.sanitizeServerAddress(address, false)));

        return true;
    }

    private boolean validateAddress(Minecraft mc)
    {
        String resultA = StringUtils.getStorageFileName(true, "pre", "suff", "def");
        String resultB = StringUtils.getStorageFileName(false, "pre", "suff", "def");
        String resultC = StringUtils.getWorldOrServerName(true);
        String resultD = StringUtils.getWorldOrServerName(false);

        this.msg(mc, Component.nullToEmpty("Result (Global): " + resultA));
        this.msg(mc, Component.nullToEmpty("Result (Dimension): " + resultB));
        this.msg(mc, Component.nullToEmpty("Result (Socket): " + resultC));
        this.msg(mc, Component.nullToEmpty("Result (Regular): " + resultD));

        return true;
    }

    private boolean sendMessage(List<String> msg)
    {
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < msg.size(); i++)
        {
            if (i >= 2)
            {
                String entry = msg.get(i);

                if (!builder.isEmpty())
                {
                    builder.append(' ');
                }

                builder.append(entry);
            }
        }

        InfoUtils.showGuiAndInGameMessage(Message.MessageType.WARNING, builder.toString());
        return true;
    }
}
