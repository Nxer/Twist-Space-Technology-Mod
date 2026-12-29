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
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

/**
 * The tooltip lines of the Miracle Top (Experimental). They are generated from {@code // #tr} comments in the
 * controller's source and filled in with {@code String.format}, one argument per placeholder. A key asked for in the
 * source and missing from a language shows up in game as the raw key; a placeholder without an argument, or a lone
 * percent sign, as an exception in place of the tooltip, and nothing at build time says so.
 * <p>
 * Chinese lines write a comma as a comma and a space: Nxer's rule of 2026-12-29.
 */
class MiracleTopTooltipLangTest {

    private static final String KEY_PREFIX = "tst.machine.MiracleTopExp.tooltip.";
    private static final String[] LANGUAGES = { "en_US", "zh_CN" };
    private static final Path LANG_DIRECTORY = Paths.get("src/main/resources/assets/gtnhcommunitymod/lang");
    private static final Path MACHINE_SOURCE = Paths
        .get("src/main/java/com/Nxer/TwistSpaceTechnology/common/machine/TST_MiracleTop_Exp.java");
    /** A tooltip line asked for in the controller's source, with its key in quotes. */
    private static final Pattern ASKED = Pattern
        .compile("TSTUtils\\.tr\\(\"(" + Pattern.quote(KEY_PREFIX) + "[a-z_.0-9]+)\"");
    /** A placeholder of a template, counted once the escaped percent signs are taken out. */
    private static final Pattern PLACEHOLDER = Pattern.compile("%(?:\\d+\\$)?s");

    @Test
    void everyLineTheControllerAsksForIsTranslatedInEveryLanguage() throws IOException {
        Map<String, Integer> asked = askedArguments();
        assertFalse(asked.isEmpty(), "no tooltip line found in " + MACHINE_SOURCE);

        for (String language : LANGUAGES) {
            Map<String, String> lines = linesOf(language);
            for (String key : asked.keySet()) {
                assertTrue(
                    lines.containsKey(key),
                    key + " is asked for by the controller, but " + language + ".lang has no entry for it");
            }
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
            if (!line.getKey()
                .startsWith(KEY_PREFIX)) {
                continue;
            }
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
            String key = asked.group(1);
            int count = argumentsOfCall(source, asked.end());
            Integer before = arguments.get(key);
            if (before != null && before.intValue() != count) {
                fail(key + " is asked for with " + before + " and with " + count + " arguments");
            }
            arguments.put(key, count);
        }
        return arguments;
    }

    /**
     * Arguments the call passes after its key, the closing quote of the key being just before {@code afterKey}: the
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
        fail("the parameter list of TSTUtils.tr at offset " + afterKey + " never closes");
        return -1;
    }

    /** Reads the generated lang file the way vanilla {@code Locale.loadLocaleData} does. */
    private static Map<String, String> linesOf(String language) throws IOException {
        Map<String, String> lines = new LinkedHashMap<>();
        Path file = LANG_DIRECTORY.resolve(language + ".lang");
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) continue;
            int separator = line.indexOf('=');
            lines.put(line.substring(0, separator), line.substring(separator + 1));
        }
        return lines;
    }
}
