package fi.dy.masa.malilib.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import javax.annotation.Nullable;
import com.google.common.collect.ImmutableSet;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;

/**
 * Post-ReWrite code
 */
public class FileNameUtils
{
    public static final SimpleDateFormat DATE_TIME_FORMAT = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
    public static final ImmutableSet<@NotNull Character> ILLEGAL_CHARACTERS = ImmutableSet.of('/', '\n', '\r', '\t', '\0', '\f', '`', '?', '*', '\\', '<', '>', '|', '\"', ':');
    public static final String REGEX_SANITIZE = "[\\\\/:*?\"<>|]|\\p{C}|\\p{M}";

    /**
     * Checks if the given filename contains characters or strings that would be invalid in file names.
     * Most of these are just invalid on Windows...
     */
    public static boolean doesFileNameContainIllegalCharacters(String filename)
    {
        for (int i = 0; i < filename.length(); ++i)
        {
            char c = filename.charAt(i);

            if (ILLEGAL_CHARACTERS.contains(c))
            {
                return true;
            }
        }

        return filename.contains("COM") || filename.contains("PRN");
    }

    public static String getDateTimeString()
    {
        return DATE_TIME_FORMAT.format(new Date(System.currentTimeMillis()));
    }

    /**
     * @return The file name extension (if any) after the last dot.
     *         If there are no dots, or there are no characters before or after the last dot,
     *         then an empty string is returned.
     */
    public static String getFileNameExtension(String name)
    {
        int i = name.lastIndexOf(".");
        return i > 0 && name.length() > i + 1 ? name.substring(i + 1) : "";
    }

    /**
     * @return The file name without the extension and the dot (if any).
     *         The last dot and anything after it is removed.
     */
    public static String getFileNameWithoutExtension(String name)
    {
        int i = name.lastIndexOf(".");
        return i > 0 ? name.substring(0, i) : name;
    }

    /**
     * Adds {@param extension} to the end of {@param name},
     * if {@param name} doesn't already end with {@param extension}.
     * Note that dot is not added, it should be part of {@param extension}.
     */
    public static String addExtensionIfNotExists(String name, String extension)
    {
        return name.endsWith(extension) ? name : name + extension;
    }

    public static String generateSimpleSafeFileName(String name)
    {
        boolean endsInUnderscore = name.length() >= 1 && name.charAt(name.length() - 1) == '_';
        String baseName = getFileNameWithoutExtension(name);
        String extension = getFileNameExtension(name);
        baseName = baseName.toLowerCase(Locale.US).replaceAll("[^a-z0-9_.-]", "_").replaceAll("__", "_");
        name = baseName;

        if (StringUtils.isBlank(extension) == false)
        {
            extension = extension.toLowerCase(Locale.US).replaceAll("[^a-z0-9_.-]", "_").replaceAll("__", "_");
            name += "." + extension;
        }

        // Remove the generated trailing underscore, if any
        if (endsInUnderscore == false && name.length() >= 2 && name.charAt(name.length() - 1) == '_')
        {
            name = name.substring(0, name.length() - 1);
        }

        return name;
    }

    public static String generateSimpleUnicodeSafeFileName(String fileIn)
    {
        return fileIn.replaceAll(REGEX_SANITIZE, "");
    }

    public static String generateSafeFileName(String name)
    {
        StringBuilder sb = new StringBuilder(name.length());

        for (int i = 0; i < name.length(); ++i)
        {
            char c = name.charAt(i);

            if (ILLEGAL_CHARACTERS.contains(c) == false)
            {
                sb.append(c);
            }
        }

        // Some weird reserved windows keywords apparently... FFS >_>
        return sb.toString().replaceAll("COM", "").replaceAll("PRN", "");
    }

    /**
     * @return true if the given character can not be used in a file name on at least
     *         one of the platforms that Minecraft runs on (Windows is the strictest one).
     */
    public static boolean isIllegalFileNameChar(int codePoint)
    {
        // The C0 controls, DEL and the C1 controls.
        if (codePoint < 0x20 || (codePoint >= 0x7F && codePoint <= 0x9F))
        {
            return true;
        }

        // (Lone) surrogates can't be encoded into a valid UTF-8 file name on Linux/macOS.
        if (codePoint >= 0xD800 && codePoint <= 0xDFFF)
        {
            return true;
        }

        if (codePoint > 0xFFFF)
        {
            return false;
        }

        return ILLEGAL_CHARACTERS.contains((char) codePoint);
    }

    /**
     * Removes every character that is illegal in a file name on any of the platforms
     * that Minecraft supports.
     *
     * <p>This is the safe replacement for the old behaviour of using a server address
     * as a file name directly. For example the server address
     * {@code spbr.114514.me?_id=spbr23} contains a {@code '?'}, which is an illegal
     * file name character on Windows and would make {@link java.nio.file.Path#resolve(String)}
     * throw an {@link java.nio.file.InvalidPathException} (and thereby crash the game).</p>
     *
     * <p>Note that this <b>deletes</b> the illegal characters instead of replacing them,
     * so {@code a?b} and {@code ab} end up as the same name. That is intentional, it
     * matches the historical behaviour of {@link #generateSafeFileName(String)}.</p>
     *
     * @return the input without any illegal file name characters (may be empty)
     */
    public static String removeIllegalFileNameChars(@Nullable String name)
    {
        if (name == null || name.isEmpty())
        {
            return "";
        }

        StringBuilder sb = new StringBuilder(name.length());

        for (int i = 0; i < name.length(); )
        {
            int cp = name.codePointAt(i);
            i += Character.charCount(cp);

            if (isIllegalFileNameChar(cp) == false)
            {
                sb.appendCodePoint(cp);
            }
        }

        return sb.toString();
    }

    /**
     * Turns an arbitrary (user or server supplied) string into a usable path segment by
     * removing the characters that are illegal in file names on any supported platform.
     *
     * @param name the input, ie. a server address like "example.com?_id=foo"
     * @param fallbackName the name to use if the input is empty or consists only of illegal characters
     * @return a non-null file name that does not contain any illegal character
     */
    public static String sanitizeFileNameSegment(@Nullable String name, @Nullable String fallbackName)
    {
        String cleaned = removeIllegalFileNameChars(name);

        if (cleaned.isEmpty())
        {
            String fallback = removeIllegalFileNameChars(fallbackName);
            return fallback.isEmpty() ? "unnamed" : fallback;
        }

        return cleaned;
    }

    /**
     * Checks whether the given string can be used as a single path segment (file/directory name)
     * on all the platforms that Minecraft supports. This does not touch the file system.
     */
    public static boolean isSafeFileNameSegment(@Nullable String name)
    {
        if (name == null || name.isEmpty() || name.equals(".") || name.equals(".."))
        {
            return false;
        }

        for (int i = 0; i < name.length(); )
        {
            int cp = name.codePointAt(i);
            i += Character.charCount(cp);

            if (isIllegalFileNameChar(cp))
            {
                return false;
            }
        }

        return true;
    }

    /**
     * Builds the storage file name for a per-world/per-server data file.
     *
     * @param worldOrServerName the current world or server name, or null if not known yet
     * @param globalData true if this is the global (per server, not per dimension) file
     * @param dimensionId the current dimension id, or null if unknown/not needed
     * @param prefix a prefix for the file name (usually an empty string)
     * @param suffix the file extension, including the dot (ie. ".json")
     * @param defaultName the fallback name, if the world/server name is not available
     * @return a file name that contains no illegal characters, with the suffix appended exactly once
     */
    public static String composeStorageFileName(@Nullable String worldOrServerName,
                                                boolean globalData,
                                                @Nullable String dimensionId,
                                                String prefix, String suffix, String defaultName)
    {
        String base;

        if (worldOrServerName != null && worldOrServerName.isEmpty() == false)
        {
            base = sanitizeFileNameSegment(worldOrServerName, "world");

            if (globalData == false && dimensionId != null && dimensionId.isEmpty() == false)
            {
                base += "_dim_" + sanitizeFileNameSegment(dimensionId, "unknown_dimension");
            }
        }
        else
        {
            base = sanitizeFileNameSegment(defaultName, "storage");
        }

        String name = sanitizeFileNameSegment(prefix + base, "storage");

        return addExtensionIfNotExists(name, suffix);
    }
}
