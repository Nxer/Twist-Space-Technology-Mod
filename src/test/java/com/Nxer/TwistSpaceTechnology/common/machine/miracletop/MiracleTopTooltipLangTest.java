package com.Nxer.TwistSpaceTechnology.common.machine.miracletop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

/**
 * The tooltip lines of the Miracle Top. They are generated from {@code // #tr} comments in the
 * controller's source and filled in with {@code String.format}, one argument per placeholder. A key asked for in the
 * source and missing from a language shows up in game as the raw key; a placeholder without an argument, or a lone
 * percent sign, as an exception in place of the tooltip, and nothing at build time says so.
 * <p>
 * Chinese lines write a comma as a comma and a space: Nxer's rule of 2026-12-29.
 */
class MiracleTopTooltipLangTest {

    private static final String KEY_PREFIX = "tst.machine.MiracleTop.tooltip.";
    private static final String[] LANGUAGES = { "en_US", "zh_CN" };
    private static final Path LANG_DIRECTORY = Paths.get("src/main/resources/assets/gtnhcommunitymod/lang");
    private static final Path MACHINE_SOURCE = Paths
        .get("src/main/java/com/Nxer/TwistSpaceTechnology/common/machine/GT_TileEntity_MiracleTop.java");
    private static final Pattern ASKED = Pattern.compile(
        "\\.(addInfo|addStructureInfo|info|structure)\\((\\d+)|\\.(addMachineType|addControllerInfo)\\(\\)|\\.text\\.tr\\(\"tooltip\\.([a-z_]+)\"");

    private static final Pattern PLACEHOLDER = Pattern.compile("%(?:\\d+\\$)?s");

    @Test
    void everyLineTheControllerAsksForIsTranslatedInEveryLanguage() throws IOException {
        Map<String, Integer> asked = askedArguments();
        assertFalse(asked.isEmpty(), "no tooltip line found in " + MACHINE_SOURCE);

        for (String language : LANGUAGES) {
            Map<String, String> lines = linesOf(language);
            assertEquals(asked.keySet(), lines.keySet(), language);
        }
    }

    @Test
    void everyLineTakesAsManyArgumentsAsItsTemplateHasPlaceholders() throws IOException {
        Map<String, Integer> asked = askedArguments();
        assertFalse(asked.isEmpty(), "no tooltip line found in " + MACHINE_SOURCE);

        for (String language : LANGUAGES) {
            Map<String, String> lines = linesOf(language);
            for (Map.Entry<String, Integer> entry : asked.entrySet()) {
                String key = entry.getKey();
                String template = lines.get(key);
                if (template == null) continue; // the other test says so
                int arguments = entry.getValue();
                int placeholders = placeholdersOf(template);
                assertEquals(
                    arguments,
                    placeholders,
                    key + " in " + language + ".lang: the controller passes " + arguments + " argument(s)");
                // The way the controller fills the line in. An exception here would be an exception in place of the
                // tooltip in game.
                Object[] values = new Object[placeholders];
                for (int i = 0; i < values.length; i++) values[i] = "1";
                try {
                    String.format(template, values);
                } catch (RuntimeException exception) {
                    fail(key + " in " + language + ".lang does not take its arguments: " + exception);
                }
            }
        }
    }

    @Test
    void chineseLinesWriteACommaAsACommaAndASpace() throws IOException {
        for (Map.Entry<String, String> line : linesOf("zh_CN").entrySet()) {
            String text = line.getValue();
            for (int i = 0; i < text.length(); i++) {
                assertFalse(text.charAt(i) == '，', line.getKey() + " holds a full-width comma: " + text);
                if (text.charAt(i) == ',') {
                    assertTrue(
                        i + 1 < text.length() && text.charAt(i + 1) == ' ',
                        line.getKey() + " has a comma without the space after it: " + text);
                }
            }
        }
    }

    /** How many placeholders a template has, an escaped percent sign being a percent sign and nothing else. */
    private static int placeholdersOf(String template) {
        Matcher matcher = PLACEHOLDER.matcher(template.replace("%%", ""));
        int count = 0;
        while (matcher.find()) {
            count++;
        }
        return count;
    }

    /**
     * Every tooltip key asked for in the controller's source, with the number of arguments the call passes. A key
     * asked for twice with different numbers is a fault of the source and fails right here.
     */
    private static Map<String, Integer> askedArguments() throws IOException {
        String source = new String(Files.readAllBytes(MACHINE_SOURCE), StandardCharsets.UTF_8);
        Map<String, Integer> arguments = new LinkedHashMap<>();
        Matcher asked = ASKED.matcher(source);
        while (asked.find()) {
            String key;
            int count = 0;
            if (asked.group(1) != null) {
                String method = asked.group(1);
                String group = method.equals("addInfo") || method.equals("info") ? "info" : "structure";
                key = KEY_PREFIX + group + "." + String.format(Locale.ROOT, "%02d", Integer.parseInt(asked.group(2)));
                count = argumentsOfCall(source, asked.end());
            } else if (asked.group(3) != null) {
                key = KEY_PREFIX + (asked.group(3)
                    .equals("addMachineType") ? "machine_type" : "controller");
            } else {
                key = KEY_PREFIX + asked.group(4);
                count = argumentsOfCall(source, asked.end());
            }
            Integer before = arguments.get(key);
            if (before != null && before.intValue() != count) {
                fail(key + " is asked for with " + before + " and with " + count + " arguments");
            }
            arguments.put(key, count);
        }
        return arguments;
    }

    /**
     * Arguments after the key or line number at {@code afterKey}. The
     * list opened before the key. Top-level commas are counted, those inside brackets or strings are not.
     */
    private static int argumentsOfCall(String source, int afterKey) {
        int depth = 1;
        int commas = 0;
        boolean inString = false;
        for (int i = afterKey; i < source.length(); i++) {
            char c = source.charAt(i);
            if (inString) {
                if (c == '"') inString = false;
                continue;
            }
            if (c == '"') {
                inString = true;
            } else if (c == '(' || c == '[' || c == '{') {
                depth++;
            } else if (c == ')' || c == ']' || c == '}') {
                depth--;
                if (depth == 0) return commas;
            } else if (c == ',' && depth == 1) {
                commas++;
            }
        }
        fail("the tooltip argument list at offset " + afterKey + " never closes");
        return -1;
    }

    /** Reads the generated lang file the way vanilla {@code Locale.loadLocaleData} does. */
    private static Map<String, String> linesOf(String language) throws IOException {
        Map<String, String> lines = new LinkedHashMap<>();
        Path file = LANG_DIRECTORY.resolve(language + ".lang");
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (!line.startsWith(KEY_PREFIX) || !line.contains("=")) continue;
            int separator = line.indexOf('=');
            lines.put(line.substring(0, separator), line.substring(separator + 1));
        }
        return lines;
    }
}
