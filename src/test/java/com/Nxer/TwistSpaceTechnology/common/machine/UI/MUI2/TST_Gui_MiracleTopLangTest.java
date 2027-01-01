package com.Nxer.TwistSpaceTechnology.common.machine.UI.MUI2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IllegalFormatException;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_MiracleTop.Message;

/**
 * The labels of the dynamic structure settings panel. They are drawn through {@code IKey.lang}, which always runs the
 * translated text through {@code String.format} (vanilla {@code Locale.formatMessage}), arguments or not. A lone
 * percent sign therefore shows up as "Format error: ..." in game, and has to be written {@code %%} in the lang files.
 *
 * <p>
 * GUI labels are declared by the controller's Message enum and passed to IKey.lang by key.
 */
class TST_Gui_MiracleTopLangTest {

    private static final String LABEL_PREFIX = "tst.machine.MiracleTop.message.gui_";
    private static final String[] LANGUAGES = { "en_US", "zh_CN" };
    private static final Path LANG_DIRECTORY = Paths.get("src/main/resources/assets/gtnhcommunitymod/lang");
    private static final Path GUI_SOURCE = Paths
        .get("src/main/java/com/Nxer/TwistSpaceTechnology/common/machine/UI/MUI2/TST_Gui_MiracleTop.java");
    private static final Pattern NAMED_LABEL = Pattern.compile("Message\\.(GUI_[A-Z_]+)\\.key\\(\\)");

    @Test
    void everySettingsLabelSurvivesTranslationWithoutArguments() throws IOException {
        for (String language : LANGUAGES) {
            List<String[]> labels = labelsOf(language);
            assertFalse(labels.isEmpty(), "no " + LABEL_PREFIX + "* entry found in " + language + ".lang");
            for (String[] label : labels) {
                String key = label[0];
                String template = label[1];
                assertEquals(template.replace("%%", "%"), render(key, template), key + " in " + language + ".lang");
            }
        }
    }

    /** Reads the generated lang file the way vanilla {@code Locale.loadLocaleData} does. */
    private static List<String[]> labelsOf(String language) throws IOException {
        List<String[]> labels = new ArrayList<>();
        Path file = LANG_DIRECTORY.resolve(language + ".lang");
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) continue;
            int separator = line.indexOf('=');
            if (line.startsWith(LABEL_PREFIX)) {
                labels.add(new String[] { line.substring(0, separator), line.substring(separator + 1) });
            }
        }
        return labels;
    }

    /**
     * Every label either settings panel asks for in code has an entry in every language. The ring settings and the
     * sail settings are both in {@link TST_Gui_MiracleTop}; whichever one a controller opens, nothing in it may show
     * its raw key.
     */
    @Test
    void everyLabelTheSettingsPanelsAskForIsTranslatedInEveryLanguage() throws IOException {
        Set<String> asked = new HashSet<>();
        Matcher named = NAMED_LABEL.matcher(new String(Files.readAllBytes(GUI_SOURCE), StandardCharsets.UTF_8));
        while (named.find()) {
            asked.add(
                Message.valueOf(named.group(1))
                    .key());
        }
        assertFalse(asked.isEmpty(), "no label of the settings found in " + GUI_SOURCE);

        for (String language : LANGUAGES) {
            Set<String> translated = new HashSet<>();
            for (String[] label : labelsOf(language)) {
                translated.add(label[0]);
            }
            assertEquals(asked, translated, language);
        }
    }

    /** What vanilla {@code Locale.formatMessage} returns for a label: the formatted text, or its "Format error". */
    private static String render(String key, String template) {
        try {
            return String.format(template, (Object[]) null);
        } catch (IllegalFormatException exception) {
            return "Format error: " + template;
        }
    }
}
