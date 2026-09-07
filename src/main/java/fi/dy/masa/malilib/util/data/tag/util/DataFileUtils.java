package fi.dy.masa.malilib.util.data.tag.util;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import java.util.zip.ZipException;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtSizeTracker;

import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.MaLiLibConfigs;
import fi.dy.masa.malilib.gui.Message;
import fi.dy.masa.malilib.util.InfoUtils;
import fi.dy.masa.malilib.util.data.Constants;
import fi.dy.masa.malilib.util.data.tag.BaseData;
import fi.dy.masa.malilib.util.data.tag.CompoundData;
import fi.dy.masa.malilib.util.data.tag.EmptyData;
import fi.dy.masa.malilib.util.data.tag.converter.DataConverterNbt;

public class DataFileUtils
{
    @Nullable
    public static CompoundData readCompoundDataFromNbtFile(Path file)
    {
        if (Files.isReadable(file) == false)
        {
            return null;
        }

        BaseData data = null;

        try (DataInputStream is = new DataInputStream(new BufferedInputStream(new GZIPInputStream(Files.newInputStream(file)))))
        {
            data = readFromNbtStream(is, SizeTracker.FILE_MAX_BYTES);
        }
        catch (ZipException e)
        {
            // Maybe the file is uncompressed, attempt to read it as such
            try (DataInputStream is = new DataInputStream(new BufferedInputStream(Files.newInputStream(file))))
            {
                data = readFromNbtStream(is, SizeTracker.FILE_MAX_BYTES);
            }
            catch (Exception e2)
            {
                MaLiLib.LOGGER.warn("DataFileUtils.readCompoundDataFromNbtFile: Failed to read (assumed uncompressed) NBT data from file '{}'", file.toAbsolutePath(), e2);

                if (MaLiLibConfigs.Generic.ENABLE_DATA_TAG_ERROR_MESSAGES.getBooleanValue())
                {
                    InfoUtils.showGuiOrInGameMessage(Message.MessageType.ERROR, "malilib.message.error.uncompressed_file_read_data_failed", file.toAbsolutePath(), e2.getLocalizedMessage());
                }
            }
        }
        catch (Exception e)
        {
            MaLiLib.LOGGER.warn("DataFileUtils.readCompoundDataFromNbtFile: Failed to read NBT data from file '{}'", file.toAbsolutePath(), e);

            if (MaLiLibConfigs.Generic.ENABLE_DATA_TAG_ERROR_MESSAGES.getBooleanValue())
            {
                InfoUtils.showGuiOrInGameMessage(Message.MessageType.ERROR, "malilib.message.error.compressed_file_read_data_failed", file.toAbsolutePath(), e.getLocalizedMessage());
            }
        }

        if (data instanceof CompoundData)
        {
            return (CompoundData) data;
        }

        return null;
    }

    public static boolean writeCompoundDataToCompressedNbtFile(Path file, BaseData data)
    {
        return writeCompoundDataToCompressedNbtFile(file, data, "");
    }

    public static boolean writeCompoundDataToCompressedNbtFile(Path file, BaseData data, String rootTagName)
    {
        try (DataOutputStream os = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(Files.newOutputStream(file)))))
        {
            return writeToNbtStream(os, data, rootTagName, SizeTracker.FILE_MAX_BYTES);
        }
        catch (Exception e)
        {
            MaLiLib.LOGGER.warn("DataFileUtils.writeCompoundDataToCompressedNbtFile: Failed to write NBT data to file '{}'", file.toAbsolutePath(), e);

            if (MaLiLibConfigs.Generic.ENABLE_DATA_TAG_ERROR_MESSAGES.getBooleanValue())
            {
                InfoUtils.showGuiOrInGameMessage(Message.MessageType.ERROR, "malilib.message.error.write_file_data_failed", file.toAbsolutePath(), e.getLocalizedMessage());
            }
        }

        return false;
    }

	@Nullable
	public static BaseData readFromNbtStream(DataInput input)
	{
		return readFromNbtStream(input, SizeTracker.DEFAULT_MAX_BYTES);
	}

	@Nullable
	public static BaseData readFromNbtStream(DataInput input, long maxBytes)
    {
        try
        {
            byte tagType = input.readByte();

            if (tagType == Constants.NBT.TAG_END)
            {
                return EmptyData.INSTANCE;
            }

            // Discard the name of the root tag
            input.readUTF();

            return BaseData.createTag(Constants.NBT.TAG_COMPOUND, input, 0, new SizeTracker(maxBytes));
        }
        catch (SizeTrackerException e)
        {
	        MaLiLib.LOGGER.warn("DataFileUtils.readFromNbtStream: SizeTrackerException while reading NBT data; {}", e.getLocalizedMessage());

            if (MaLiLibConfigs.Generic.ENABLE_DATA_TAG_ERROR_MESSAGES.getBooleanValue())
            {
                InfoUtils.showGuiOrInGameMessage(Message.MessageType.ERROR, "malilib.message.error.read_data_too_large_failed", e.currentSize(), e.maxSize());
            }
        }
        catch (IOException e)
        {
            MaLiLib.LOGGER.warn("DataFileUtils.readFromNbtStream: IOException while reading NBT data; {}", e.getLocalizedMessage());

            if (MaLiLibConfigs.Generic.ENABLE_DATA_TAG_ERROR_MESSAGES.getBooleanValue())
            {
                InfoUtils.showGuiOrInGameMessage(Message.MessageType.ERROR, "malilib.message.error.read_data_io_failed", e.getLocalizedMessage());
            }
        }

        return null;
    }

	public static boolean writeToNbtStream(DataOutput output, BaseData data, String tagName)
	{
		return writeToNbtStream(output, data, tagName, SizeTracker.DEFAULT_MAX_BYTES);
	}

	public static boolean writeToNbtStream(DataOutput output, BaseData data, String tagName, long maxBytes)
    {
        try
        {
	        DataOutput dost = new DataOutputSizeTracker(output, new SizeTracker(maxBytes));

	        dost.writeByte(data.getType());

            if (data.getType() != Constants.NBT.TAG_END)
            {
	            dost.writeUTF(tagName);
                data.write(dost);
            }

            return true;
        }
        catch (SizeTrackerException e)
        {
	        MaLiLib.LOGGER.warn("DataFileUtils.writeToNbtStream: SizeTrackerException while writing NBT data; {}", e.getLocalizedMessage());

            if (MaLiLibConfigs.Generic.ENABLE_DATA_TAG_ERROR_MESSAGES.getBooleanValue())
            {
                InfoUtils.showGuiOrInGameMessage(Message.MessageType.ERROR, "malilib.message.error.write_data_too_large", e.currentSize(), e.maxSize());
            }
        }
        catch (IOException e)
        {
            MaLiLib.LOGGER.warn("DataFileUtils.writeToNbtStream: IOException while writing NBT data; {}", e.getLocalizedMessage());

            if (MaLiLibConfigs.Generic.ENABLE_DATA_TAG_ERROR_MESSAGES.getBooleanValue())
            {
                InfoUtils.showGuiOrInGameMessage(Message.MessageType.ERROR, "malilib.message.error.write_data_io_failed", e.getLocalizedMessage());
            }
        }

        return false;
    }

	@Deprecated
	public static CompoundData readFromFileUsingNbtIo(@Nonnull Path file)
	{
		return readFromFileUsingNbtIo(file, NbtSizeTracker.ofUnlimitedBytes());
	}

	@Deprecated
	public static CompoundData readFromFileUsingNbtIo(@Nonnull Path file, NbtSizeTracker tracker)
	{
		if (!Files.exists(file) || !Files.isReadable(file))
		{
			return null;
		}

		try
		{
			return DataConverterNbt.fromVanillaCompound(NbtIo.readCompressed(Files.newInputStream(file), tracker));
		}
		catch (Exception e)
		{
			MaLiLib.LOGGER.warn("DataFileUtils.readFromFileUsingNbtIo: Failed to read NBT data from file '{}'", file.toString());
		}

		return null;
	}

	@Deprecated
	public static void writeToFileUsingNbtIo(@Nonnull CompoundData tag, @Nonnull Path file)
	{
		try
		{
			NbtIo.writeCompressed(DataConverterNbt.toVanillaCompound(tag), file);
		}
		catch (Exception err)
		{
			MaLiLib.LOGGER.warn("DataFileUtils.writeToFileUsingNbtIo: Failed to write NBT data to file");
		}
	}
}
