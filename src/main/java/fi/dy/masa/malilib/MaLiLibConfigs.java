package fi.dy.masa.malilib;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import com.google.common.collect.ImmutableList;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.world.level.block.Blocks;

import fi.dy.masa.malilib.config.*;
import fi.dy.masa.malilib.config.options.*;
import fi.dy.masa.malilib.config.options.table.ConfigTable;
import fi.dy.masa.malilib.config.options.table.Label;
import fi.dy.masa.malilib.config.options.table.TableRow;
import fi.dy.masa.malilib.config.value.FileWriteType;
import fi.dy.masa.malilib.hotkeys.IHotkey;
import fi.dy.masa.malilib.registry.Registry;
import fi.dy.masa.malilib.test.config.ConfigTestEnum;
import fi.dy.masa.malilib.test.config.ConfigTestLockedList;
import fi.dy.masa.malilib.test.config.ConfigTestOptList;
import fi.dy.masa.malilib.test.config.TestHotkeys;
import fi.dy.masa.malilib.test.config.value.TestOptions;
import fi.dy.masa.malilib.util.FileUtils;
import fi.dy.masa.malilib.util.data.Color4f;
import fi.dy.masa.malilib.util.data.json.JsonUtils;
import fi.dy.masa.malilib.util.i18n.*;
import fi.dy.masa.malilib.util.input.InputUtils;
import fi.dy.masa.malilib.util.input.KeyboardType;
import fi.dy.masa.malilib.util.time.DurationFormat;
import fi.dy.masa.malilib.util.time.TimeFormat;

import static fi.dy.masa.malilib.config.options.table.type.EntryTypes.*;

public class MaLiLibConfigs implements IConfigHandler
{
    private static final String CONFIG_FILE_NAME = MaLiLibReference.MOD_ID + ".json";
    public static final Optional<i18nManager> LANG = Optional.ofNullable(i18nManager.create(MaLiLibReference.MOD_ID));

	private static final String GENERIC_KEY = MaLiLibReference.MOD_ID+".config.generic";
    public static class Generic
    {
        public static final ConfigInteger           ACTIONBAR_HUD_TICKS             = new ConfigInteger           ("actionbarHudTicks",             60, 1, 240).apply(GENERIC_KEY);
        public static final ConfigOptionValues<FileWriteType> CONFIG_WRITE_METHOD   = new ConfigOptionValues<>    ("configWriteMethod",             FileWriteType.TEMP_AND_RENAME, FileWriteType.VALUES).apply(GENERIC_KEY);
        public static final ConfigBooleanHotkeyed   ENABLE_ACTIONBAR_MESSAGES       = new ConfigBooleanHotkeyed   ("enableActionbarMessages",       true, "").apply(GENERIC_KEY);
        public static final ConfigBooleanHotkeyed   ENABLE_CHEST_DATA_TRACKER       = new ConfigBooleanHotkeyed   ("enableChestDataTracker",        false, "").apply(GENERIC_KEY);
        public static final ConfigBooleanHotkeyed   ENABLE_CONFIG_SWITCHER          = new ConfigBooleanHotkeyed   ("enableConfigSwitcher",          true, "").apply(GENERIC_KEY);
        public static final ConfigBooleanHotkeyed   ENABLE_DATA_TAG_ERROR_MESSAGES  = new ConfigBooleanHotkeyed   ("enableDataTagErrorMessages",    true, "").apply(GENERIC_KEY);
        public static final ConfigBooleanHotkeyed   ENABLE_NETWORK_STATUS_MESSAGES  = new ConfigBooleanHotkeyed   ("enableNetworkStatusMessages",   false, "").apply(GENERIC_KEY);
        public static final ConfigBooleanHotkeyed   ENABLE_LARGE_BARREL_PREVIEW     = new ConfigBooleanHotkeyed   ("enableLargeBarrelPreview",      false, "").apply(GENERIC_KEY);
        public static final ConfigOptionList        KEYBOARD_TYPE                   = new ConfigOptionList        ("keyboardType",                  KeyboardType.QWERTY).apply(GENERIC_KEY);
        public static final ConfigHotkey            IGNORED_KEYS                    = new ConfigHotkey            ("ignoredKeys",                   "").apply(GENERIC_KEY);
        public static final ConfigFloat             IN_GAME_MESSAGE_TIMEOUT         = new ConfigFloat             ("inGameMessageTimeout",          5.0f, 0.5f, 15.0f).apply(GENERIC_KEY);
        public static final ConfigHotkey            OPEN_GUI_CONFIGS                = new ConfigHotkey            ("openGuiConfigs",                "A,C").apply(GENERIC_KEY);
        public static final ConfigBoolean           REALMS_COMMON_CONFIG            = new ConfigBoolean           ("realmsCommonConfig",            true).apply(GENERIC_KEY);
        public static final ConfigOptionList        TRANSLATION_LANGUAGE            = new ConfigOptionList        ("translationLanguage",           new i18nConfig(LANG.orElseThrow())).apply(GENERIC_KEY);
        public static final ConfigOptionList        TRANSLATION_MODE                = new ConfigOptionList        ("translationMode",               i18nMode.FOLLOW_VANILLA).apply(GENERIC_KEY);
        public static final ConfigBooleanHotkeyed   TRANSLATION_OVERRIDES           = new ConfigBooleanHotkeyed   ("translationOverrides",          true, "").apply(GENERIC_KEY);

        public static final ImmutableList<IConfigBase> OPTIONS = ImmutableList.of(
                ACTIONBAR_HUD_TICKS,
                CONFIG_WRITE_METHOD,
                ENABLE_ACTIONBAR_MESSAGES,
                ENABLE_CHEST_DATA_TRACKER,
                ENABLE_CONFIG_SWITCHER,
                ENABLE_DATA_TAG_ERROR_MESSAGES,
                ENABLE_NETWORK_STATUS_MESSAGES,
                ENABLE_LARGE_BARREL_PREVIEW,
                KEYBOARD_TYPE,
                IGNORED_KEYS,
                IN_GAME_MESSAGE_TIMEOUT,
                OPEN_GUI_CONFIGS,
                REALMS_COMMON_CONFIG,
                TRANSLATION_LANGUAGE,
                TRANSLATION_MODE,
                TRANSLATION_OVERRIDES
        );

        // Can't add OPEN_GUI_CONFIGS here, because things will break
        public static final List<IHotkey> HOTKEY_LIST = ImmutableList.of(
                ENABLE_ACTIONBAR_MESSAGES,
                ENABLE_CHEST_DATA_TRACKER,
                ENABLE_CONFIG_SWITCHER,
                ENABLE_DATA_TAG_ERROR_MESSAGES,
                ENABLE_NETWORK_STATUS_MESSAGES,
                ENABLE_LARGE_BARREL_PREVIEW,
                OPEN_GUI_CONFIGS,
                TRANSLATION_OVERRIDES
        );
    }

    private static final String DEBUG_KEY = MaLiLibReference.MOD_ID+".config.debug";
    public static class Debug
    {
        public static final ConfigBoolean DEBUG_MESSAGES            = new ConfigBoolean("debugMessages",false).apply(DEBUG_KEY);
        public static final ConfigBoolean CONFIG_ELEMENT_DEBUG      = new ConfigBoolean("configElementDebug", false).apply(DEBUG_KEY);
        public static final ConfigBoolean INPUT_CANCELLATION_DEBUG  = new ConfigBoolean("inputCancellationDebugging", false).apply(DEBUG_KEY);
        public static final ConfigBoolean KEYBIND_DEBUG             = new ConfigBoolean("keybindDebugging", false).apply(DEBUG_KEY);
        public static final ConfigBoolean KEYBIND_DEBUG_ACTIONBAR   = new ConfigBoolean("keybindDebuggingIngame", false).apply(DEBUG_KEY);
        public static final ConfigBoolean MOUSE_SCROLL_DEBUG        = new ConfigBoolean("mouseScrollDebug", false).apply(DEBUG_KEY);
        public static final ConfigBoolean PRINT_TRANSLATION_KEYS    = new ConfigBoolean("printTranslationKeys", false).apply(DEBUG_KEY);

        public static final ImmutableList<IConfigValue> OPTIONS = ImmutableList.of(
                DEBUG_MESSAGES,
                CONFIG_ELEMENT_DEBUG,
                INPUT_CANCELLATION_DEBUG,
                KEYBIND_DEBUG,
                KEYBIND_DEBUG_ACTIONBAR,
                MOUSE_SCROLL_DEBUG,
                PRINT_TRANSLATION_KEYS
        );

        public static final List<IHotkey> HOTKEY_LIST = ImmutableList.of(
        );
    }

    private static final String TEST_KEY = MaLiLibReference.MOD_ID+".config.test";
    public static class Test
    {
        public static final ConfigBoolean           TEST_CONFIG_BOOLEAN             = new ConfigBoolean("testBoolean", false, "Test Boolean").apply(TEST_KEY);
//        public static final TestConfig              TEST_CONFIG                     = new TestConfig("testConfig");
        public static final ConfigBooleanHotkeyed   TEST_CONFIG_BOOLEAN_HOTKEYED    = new ConfigBooleanHotkeyed("testBooleanHotkeyed", false, "A,K").apply(TEST_KEY);
        public static final ConfigColor             TEST_CONFIG_COLOR               = new ConfigColor("testColor", "0x3022FFFF", "Test Color").apply(TEST_KEY);
        public static final ConfigColorList         TEST_CONFIG_COLOR_LIST          = new ConfigColorList("testColorList", ImmutableList.of(new Color4f(0, 0, 0), new Color4f(255, 255, 255, 255)), "Test Color List").apply(TEST_KEY);
        public static final ConfigBlockState        TEST_CONFIG_BLOCK_STATE         = new ConfigBlockState("testBlockState", Blocks.OBSERVER.defaultBlockState(), "Test Block State").apply(TEST_KEY);
        public static final ConfigBlockStateList    TEST_CONFIG_BLOCK_STATE_LIST    = new ConfigBlockStateList("testBlockStateList", ImmutableList.of(Blocks.STONE.defaultBlockState(), Blocks.BEEHIVE.defaultBlockState(), Blocks.COPPER_GOLEM_STATUE.weathering().exposed().defaultBlockState()), "Test Block State List").apply(TEST_KEY);
        public static final ConfigDouble            TEST_CONFIG_DOUBLE              = new ConfigDouble("testDouble", 0.5d, 0.0d, 15.0d, true, "Test Double").apply(TEST_KEY);
        public static final ConfigFloat             TEST_CONFIG_FLOAT               = new ConfigFloat("testFloat", 0.5f, 0.0f, 15.0f, true, "Test Float").apply(TEST_KEY);
        public static final ConfigInteger           TEST_CONFIG_INTEGER             = new ConfigInteger("testInteger", 5, 1, 10, "Test Integer").apply(TEST_KEY);
        public static final ConfigOptionList        TEST_CONFIG_OPTIONS_LIST        = new ConfigOptionList("testOptionList", ConfigTestOptList.TEST1, "Test Option List").apply(TEST_KEY);
        public static final ConfigOptionValues<TestOptions> TEST_CONFIG_OPTION_VALUES = new ConfigOptionValues<>("testConfigOptionValues", TestOptions.TEST_OPT_1, TestOptions.VALUES, "Test Option Values").apply(TEST_KEY);
        public static final ConfigString            TEST_CONFIG_STRING              = new ConfigString("testString", "testString", "Test String").apply(TEST_KEY);
        public static final ConfigStringList        TEST_CONFIG_STRING_LIST         = new ConfigStringList("testStringList", ImmutableList.of("testString1", "testString2"), "Test String List").apply(TEST_KEY);
        public static final ConfigLockedList        TEST_CONFIG_LOCKED_LIST         = new ConfigLockedList("testLockedConfigList", ConfigTestLockedList.INSTANCE, "Test Locked List").apply(TEST_KEY);
        public static final ConfigTable             TEST_CONFIG_TABLE_1             =
                new ConfigTable.Builder("testTable1", STRING, INTEGER, BOOLEAN, LABEL, DOUBLE)
                        .build(true).apply(TEST_KEY);
        public static final ConfigTable             TEST_CONFIG_TABLE_2             =
                new ConfigTable.Builder("testTable2", LABEL, DOUBLE, DOUBLE, DOUBLE)
                        .setEntryCount(4)
                        .setDefaultValue(
                                T(L("cat:"), 0.0, 0.0, 0.0),
                                T(L("dog:"), 0.0, 0.0, 0.0),
                                T(L("cow:"), 0.0, 0.0, 0.0),
                                T(L("fox:"), 0.0, 0.0, 0.0)
                        )
                        .setAllowAddNewEntry(false)
                        .setDisplayString("Display Str (Open)")
                        .setLabels("", "X position", "Y position", "Z position")
                        .build().apply(TEST_KEY);
        public static final ConfigTable             TEST_CONFIG_TABLE_3             =
                new ConfigTable.Builder("testTable3", STRING, INTEGER, INTEGER)
                        .setShowEntryNumbers(false)
                        .build().apply(TEST_KEY);
        public static final ConfigTable             TEST_CONFIG_TABLE_4             =
                new ConfigTable.Builder("testTable4", DOUBLE, INTEGER, STRING, BOOLEAN)
                        .setDefaultValue(T(0.0, 1, "2", true), T(1.0, 3, "5", false))
                        .setLabels("Label 1", L("Label 2", "With a comment!"), L("Label 3", "With a big\n\nand scary\n\ncomment >:3"))
                        .setComment("Comment")
                        .build().apply(TEST_KEY);
        public static final ConfigTable             TEST_CONFIG_TABLE_5             =
                new ConfigTable.Builder("testTable5", LABEL, DOUBLE, INTEGER, STRING)
                        .setComment("Another comment")
                        .setDefaultValue(T(L("Horizontal label!", "With comments too!"), 213.0, 43, "22"))
                        .setEntryCount(5)
                        .setAllowAddNewEntry(false)
                        .setLabels(List.of("Label 1", "Label 2"))
                        .build().apply(TEST_KEY);

        private static TableRow T(Object... objects)
        {
            return TableRow.of(objects);
        }

        private static Label L(String... strings)
        {
            return switch (strings.length)
            {
                case 0 -> Label.of();
                case 1 -> Label.of(strings[0]);
                case 2 -> Label.of(strings[0], strings[1]);
                default -> throw new IllegalArgumentException("Must be < 2 entries");
            };
        }

        public static final ConfigInteger           TEST_BUNDLE_PREVIEW_WIDTH       = new ConfigInteger("testBundlePreviewWidth", 9, 6, 9, "Test Bundle Preview Width").apply(TEST_KEY);
        public static final ConfigBooleanHotkeyed   TEST_INVENTORY_OVERLAY          = new ConfigBooleanHotkeyed("testInventoryOverlay", false, "LEFT_ALT").apply(TEST_KEY);
        public static final ConfigBooleanHotkeyed   TEST_INVENTORY_OVERLAY_OG       = new ConfigBooleanHotkeyed("testInventoryOverlayOG", false, "").apply(TEST_KEY);
        public static final ConfigOptionList        TEST_DATE_TIME_OPTION           = new ConfigOptionList("testDateTimeList", TimeFormat.RFC1123).apply(TEST_KEY);
        public static final ConfigOptionList        TEST_DURATION_OPTION            = new ConfigOptionList("testDurationList", DurationFormat.PRETTY).apply(TEST_KEY);
        public static final ConfigOptionList        TEST_TEXT_ALIGNMENT             = new ConfigOptionList("testTextAlignment", HudAlignment.TOP_LEFT).apply(TEST_KEY);

        public static final ImmutableList<IConfigBase> OPTIONS = ImmutableList.of(
                TEST_CONFIG_BOOLEAN,
//                TEST_CONFIG,
                TEST_CONFIG_BOOLEAN_HOTKEYED,
                TEST_CONFIG_COLOR,
                TEST_CONFIG_COLOR_LIST,
                TEST_CONFIG_BLOCK_STATE,
                TEST_CONFIG_BLOCK_STATE_LIST,
                TEST_CONFIG_DOUBLE,
                TEST_CONFIG_FLOAT,
                TEST_CONFIG_INTEGER,
                TEST_CONFIG_OPTIONS_LIST,
                TEST_CONFIG_OPTION_VALUES,
                TEST_CONFIG_STRING,
                TEST_CONFIG_STRING_LIST,
                TEST_CONFIG_LOCKED_LIST,
                TEST_CONFIG_TABLE_1,
                TEST_CONFIG_TABLE_2,
                TEST_CONFIG_TABLE_3,
                TEST_CONFIG_TABLE_4,
                TEST_CONFIG_TABLE_5,
                TEST_BUNDLE_PREVIEW_WIDTH,
                TEST_INVENTORY_OVERLAY,
                TEST_INVENTORY_OVERLAY_OG,
                TEST_DATE_TIME_OPTION,
                TEST_DURATION_OPTION,
                TEST_TEXT_ALIGNMENT
        );

        public static final List<IHotkey> HOTKEY_LIST = ImmutableList.of(
                TEST_CONFIG_BOOLEAN_HOTKEYED,
                TEST_INVENTORY_OVERLAY,
                TEST_INVENTORY_OVERLAY_OG
        );
    }

    // Stuff used by any Post-Rewrite Code
    private static final String EXPERIMENTAL_KEY = MaLiLibReference.MOD_ID+".config.experimental";
    public static class Experimental
    {
        // Generic
        public static final ConfigBoolean           SORT_CONFIGS_BY_NAME            = new ConfigBoolean("sortConfigsByName", false).apply(EXPERIMENTAL_KEY);
        public static final ConfigBoolean           SORT_EXTENSION_MOD_OPTIONS      = new ConfigBoolean("sortExtensionModOptions", false).apply(EXPERIMENTAL_KEY);

        // Internal
        public static final ConfigString            ACTIVE_CONFIG_PROFILE           = new ConfigString("activeConfigProfile", "").apply(EXPERIMENTAL_KEY);

        public static final ImmutableList<IConfigBase> OPTIONS = ImmutableList.of(
                // Generic
                SORT_CONFIGS_BY_NAME,
                SORT_EXTENSION_MOD_OPTIONS,

                // Internal
                ACTIVE_CONFIG_PROFILE
        );
    }

    public static void loadFromFile()
    {
        Path configFile = FileUtils.getConfigDirectory().resolve(CONFIG_FILE_NAME);

        if (Files.exists(configFile) && Files.isReadable(configFile))
        {
            JsonElement element = JsonUtils.parseJsonFile(configFile);

            if (element != null && element.isJsonObject())
            {
                JsonObject root = element.getAsJsonObject();

                ConfigUtils.readConfigBase(root, "Generic", Generic.OPTIONS);
                ConfigUtils.readConfigBase(root, "Debug", Debug.OPTIONS);

                if (MaLiLibReference.DEBUG_MODE)
                {
                    ConfigUtils.readConfigBase(root, "TestOptions", Test.OPTIONS);
                    ConfigUtils.readConfigBase(root, "TestHotkeys", TestHotkeys.HOTKEY_LIST);
                    ConfigUtils.readHotkeyToggleOptions(root, "TestEnumHotkeys", "TestEnumToggles", ConfigTestEnum.VALUES);

                    if (MaLiLibReference.EXPERIMENTAL_MODE)
                    {
                        ConfigUtils.readConfigBase(root, "Experimental", Experimental.OPTIONS);
                    }

                    MaLiLib.LOGGER.warn("loadFromFile(): Successfully loaded config file '{}'.", configFile.toAbsolutePath());
                }
            }
            else
            {
                MaLiLib.LOGGER.error("loadFromFile(): Failed to parse config file '{}' as a JSON element.", configFile.toAbsolutePath());
            }
        }
        else if (Files.notExists(configFile))
        {
            MaLiLib.debugLog(
                    "loadFromFile(): Config file '{}' does not exist; keeping current settings.",
                    configFile.toAbsolutePath());
        }
        else
        {
            MaLiLib.LOGGER.error("loadFromFile(): Failed to load config file '{}'", configFile.toAbsolutePath());
        }

        if (MaLiLibReference.EXPERIMENTAL_MODE)
        {
            // Attempt AZERTY Detection
            boolean isAzerty = InputUtils.isAzertyLayout();

            if (isAzerty && Generic.KEYBOARD_TYPE.getOptionListValue() != KeyboardType.AZERTY)
            {
                Generic.KEYBOARD_TYPE.setOptionListValue(KeyboardType.AZERTY);
                MaLiLib.LOGGER.warn("loadFromFile(): KEYBOARD_TYPE --> AZERTY");
            }
            else if (!isAzerty && Generic.KEYBOARD_TYPE.getOptionListValue() != KeyboardType.QWERTY)
            {
                Generic.KEYBOARD_TYPE.setOptionListValue(KeyboardType.QWERTY);
                MaLiLib.LOGGER.warn("loadFromFile(): KEYBOARD_TYPE --> QWERTY");
            }
        }

        checkBaseLanguage();
    }

    public static void saveToFile()
    {
        Path dir = FileUtils.getConfigDirectory();

        if (!Files.exists(dir))
        {
            FileUtils.createDirectoriesIfMissing(dir);

            if (MaLiLibReference.DEBUG_MODE)
            {
                MaLiLib.LOGGER.warn("saveToFile(): Creating directory '{}'.", dir.toAbsolutePath());
            }
        }

        if (Files.isDirectory(dir))
        {
            JsonObject root = new JsonObject();

            ConfigUtils.writeConfigBase(root, "Generic", Generic.OPTIONS);
            ConfigUtils.writeConfigBase(root, "Debug", Debug.OPTIONS);

            if (MaLiLibReference.DEBUG_MODE)
            {
                ConfigUtils.writeConfigBase(root, "TestOptions", Test.OPTIONS);
                ConfigUtils.writeConfigBase(root, "TestHotkeys", TestHotkeys.HOTKEY_LIST);
                ConfigUtils.writeHotkeyToggleOptions(root, "TestEnumHotkeys", "TestEnumToggles", ConfigTestEnum.VALUES);

                if (MaLiLibReference.EXPERIMENTAL_MODE)
                {
                    ConfigUtils.writeConfigBase(root, "Experimental", Experimental.OPTIONS);
                }
            }

            Path config = dir.resolve(CONFIG_FILE_NAME);

            if (JsonUtils.writeJsonToFile(root, config))
            {
                if (MaLiLibReference.DEBUG_MODE)
                {
                    MaLiLib.LOGGER.warn("saveToFile(): Successfully saved config file '{}'.", config.toAbsolutePath());
                }
            }
            else
            {
                MaLiLib.LOGGER.error("saveToFile(): Failed to save config file '{}'.", config.toAbsolutePath());
            }
        }
        else
        {
            MaLiLib.LOGGER.error("saveToFile(): Config Folder '{}' does not exist!", dir.toAbsolutePath());
        }
    }

    @Override
    public void onConfigsChanged()
    {
        saveToFile();
        loadFromFile();
    }

    @Override
    public void load()
    {
        loadFromFile();
    }

    @Override
    public void save()
    {
        saveToFile();
    }

    @Override
    public void onLanguageChanged(String newLang)
    {
        checkBaseLanguage();
    }

    public static void checkBaseLanguage()
    {
        i18nMode mode = (i18nMode) Generic.TRANSLATION_MODE.getOptionListValue();

        if (mode == i18nMode.FOLLOW_MALILIB)
        {
            LANG.ifPresent(
                    i18nManager ->
                    {
                        String baseKey = Registry.TRANSLATION_OVERRIDE_MANAGER.getBaseLanguageCode();

                        // Try setting language if it doesn't match
                        if (!i18nManager.getLang().getLangCode().equalsIgnoreCase(baseKey))
                        {
                            List<i18nOption> list = i18nManager.getLanguageOptions();
                            boolean found = false;

                            for (i18nOption entry : list)
                            {
                                if (entry.getKey().equalsIgnoreCase(baseKey))
                                {
                                    i18nManager.setLang(baseKey);
                                    i18nConfig newConfig = new i18nConfig(i18nManager).fromString(baseKey);
                                    Generic.TRANSLATION_LANGUAGE.setOptionListValue(newConfig);
                                    found = true;
                                    break;
                                }
                            }

                            if (!found)
                            {
                                i18nManager.resetLangToDefault();
                                Generic.TRANSLATION_LANGUAGE.resetToDefault();
                            }
                        }
                    }
            );
        }
        else if (mode == i18nMode.FOLLOW_VANILLA)
        {
            LANG.ifPresent(
                    i18nManager ->
                    {
                        String vanCode = Registry.TRANSLATION_OVERRIDE_MANAGER.getVanillaLanguageCode();

                        // Try setting language if it doesn't match
                        if (!i18nManager.getLang().getLangCode().equalsIgnoreCase(vanCode))
                        {
                            List<i18nOption> list = i18nManager.getLanguageOptions();
                            boolean found = false;

                            for (i18nOption entry : list)
                            {
                                if (entry.getKey().equalsIgnoreCase(vanCode))
                                {
                                    i18nManager.setLang(vanCode);
                                    i18nConfig newConfig = new i18nConfig(i18nManager).fromString(vanCode);
                                    Generic.TRANSLATION_LANGUAGE.setOptionListValue(newConfig);
                                    found = true;
                                    break;
                                }
                            }

                            if (!found)
                            {
                                i18nManager.resetLangToDefault();
                                Generic.TRANSLATION_LANGUAGE.resetToDefault();
                            }
                        }
                    }
            );
        }
    }
}
