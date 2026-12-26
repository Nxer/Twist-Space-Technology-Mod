package com.Nxer.TwistSpaceTechnology.common.machine.UI.MUI2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.IllegalFormatException;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * The labels of the dynamic structure settings panel. They are drawn through {@code IKey.lang}, which always runs the
 * translated text through {@code String.format} (vanilla {@code Locale.formatMessage}), arguments or not. A lone
 * percent sign therefore shows up as "Format error: ..." in game, and has to be written {@code %%} in the lang files.
 */
class TST_Gui_MiracleTopExpLangTest {

    private static final String LABEL_PREFIX = "tst.miracle_top_exp.render.";
    private static final String[] LANGUAGES = { "en_US", "zh_CN" };
    private static final Path LANG_DIRECTORY = Paths.get("src/main/resources/assets/gtnhcommunitymod/lang");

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

    /** What vanilla {@code Locale.formatMessage} returns for a label: the formatted text, or its "Format error". */
    private static String render(String key, String template) {
        try {
            return String.format(template, (Object[]) null);
        } catch (IllegalFormatException exception) {
            return "Format error: " + template;
        }
    }
}
