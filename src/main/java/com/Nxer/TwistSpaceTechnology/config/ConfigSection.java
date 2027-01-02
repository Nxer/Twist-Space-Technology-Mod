package com.Nxer.TwistSpaceTechnology.config;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

import net.minecraftforge.common.config.Property;
import net.minecraftforge.common.config.Property.Type;

/** Declare final fields in read order. Forge access ends before the settings are published. */
public abstract class ConfigSection {

    private final ConfigReader reader;
    private final String category;
    final boolean startsCategory;
    private String heading;

    protected ConfigSection(ConfigReader reader, String category, String heading) {
        this.reader = reader;
        this.category = category.toLowerCase(Locale.ROOT);
        this.heading = heading;
        startsCategory = reader.supportsCategoryTitles() && !heading.isEmpty();
    }

    protected final boolean declares(String key) {
        return reader.declaredBy(category, key) == this;
    }

    protected final boolean hasOverride(String key) {
        return reader.hasOverride(category, key);
    }

    protected final void title(String text) {
        reader.title(category, text);
    }

    protected final void section(String text) {
        heading = text;
    }

    // Put the heading on the first property of each group.
    private String describe(String comment) {
        // Only split the bilingual description. A following line can contain a shared format hint.
        comment = comment.replaceFirst(" \\| ", "\n");
        if (heading.isEmpty()) return comment;
        String result = "[" + heading + "]" + (reader.supportsCategoryTitles() ? "\n\n" : "\n") + comment;
        heading = "";
        return result;
    }

    protected final boolean bool(String key, boolean fallback, String comment) {
        return scalar(key, fallback, Type.BOOLEAN, comment, "true or false", value -> {
            if (!"true".equalsIgnoreCase(value) && !"false".equalsIgnoreCase(value)) {
                throw new IllegalArgumentException();
            }
            return Boolean.parseBoolean(value);
        });
    }

    protected final int integer(String key, int fallback, int min, int max, String comment) {
        return scalar(key, fallback, Type.INTEGER, comment, min + " to " + max, raw -> {
            int value = Integer.parseInt(raw);
            if (value < min || value > max) throw new IllegalArgumentException();
            return value;
        });
    }

    private static String withUnit(String comment, String english, String chinese) {
        if (!comment.contains(" | ")) return comment + english;
        return comment.replace(" | ", english + " | ") + chinese;
    }

    protected final int ticks(String key, int fallback, int min, int max, String comment) {
        return integer(key, fallback, min, max, withUnit(comment, " (ticks)", "（tick）"));
    }

    protected final int seconds(String key, int fallback, int min, int max, String comment) {
        return integer(key, fallback, min, max, withUnit(comment, " (seconds)", "（秒）"));
    }

    protected final long longValue(String key, long fallback, long min, long max, String comment) {
        return scalar(key, fallback, Type.STRING, comment, min + " to " + max, raw -> {
            long value = Long.parseLong(raw);
            if (value < min || value > max) throw new IllegalArgumentException();
            return value;
        });
    }

    protected final double decimal(String key, double fallback, String comment) {
        return scalar(key, fallback, Type.DOUBLE, comment, "finite double", raw -> {
            double value = Double.parseDouble(raw);
            if (!Double.isFinite(value)) throw new IllegalArgumentException();
            return value;
        });
    }

    protected final double decimal(String key, double fallback, double min, double max, String comment) {
        String range = BigDecimal.valueOf(min)
            .toPlainString() + " to "
            + BigDecimal.valueOf(max)
                .toPlainString();
        return scalar(key, fallback, Type.DOUBLE, comment, range, raw -> {
            double value = Double.parseDouble(raw);
            if (!Double.isFinite(value) || value < min || value > max) throw new IllegalArgumentException();
            return value;
        });
    }

    protected final float floating(String key, float fallback, String comment) {
        return scalar(key, fallback, Type.DOUBLE, comment, "finite float", raw -> {
            float value = Float.parseFloat(raw);
            if (!Float.isFinite(value)) throw new IllegalArgumentException();
            return value;
        });
    }

    protected final float floating(String key, float fallback, float min, float max, String comment) {
        return scalar(key, fallback, Type.DOUBLE, comment, min + " to " + max, raw -> {
            float value = Float.parseFloat(raw);
            if (!Float.isFinite(value) || value < min || value > max) throw new IllegalArgumentException();
            return value;
        });
    }

    protected final float nonNegativeFloat(String key, float fallback, String comment) {
        return scalar(key, fallback, Type.DOUBLE, comment, "a non-negative finite float", raw -> {
            float value = Float.parseFloat(raw);
            if (!Float.isFinite(value) || value < 0) throw new IllegalArgumentException();
            return value;
        });
    }

    protected final float positiveMultiplier(String key, float fallback, String comment) {
        return scalar(key, fallback, Type.DOUBLE, comment, "a positive finite multiplier", raw -> {
            float value = Float.parseFloat(raw);
            if (value <= 0 || !Float.isFinite(value) || !Float.isFinite(1f / value)) {
                throw new IllegalArgumentException();
            }
            return value;
        });
    }

    protected final double positiveDecimal(String key, double fallback, String comment) {
        return scalar(key, fallback, Type.DOUBLE, comment, "a positive finite number", raw -> {
            double value = Double.parseDouble(raw);
            if (value <= 0 || !Double.isFinite(value) || !Double.isFinite(1d / value)) {
                throw new IllegalArgumentException();
            }
            return value;
        });
    }

    protected final double speedLimit(String key, double fallback, String comment) {
        return scalar(key, fallback, Type.DOUBLE, comment, "a finite multiplier of at least 1", raw -> {
            double value = Double.parseDouble(raw);
            if (value < 1 || !Float.isFinite((float) value)) throw new IllegalArgumentException();
            return value;
        });
    }

    protected final double probability(String key, double fallback, String comment) {
        return decimal(key, fallback, 0, 1, comment);
    }

    protected final <E extends Enum<E>> E enumValue(String key, E fallback, String comment) {
        Class<E> type = fallback.getDeclaringClass();
        return scalar(
            key,
            fallback,
            Type.STRING,
            comment,
            Arrays.toString(type.getEnumConstants()),
            raw -> Enum.valueOf(type, raw));
    }

    private <T> T scalar(String key, T fallback, Type type, String comment, String expected,
        Function<String, T> parse) {
        String initial = fallback instanceof Enum<?> ? ((Enum<?>) fallback).name() : fallback.toString();
        String help;
        if (reader.supportsCategoryTitles()) {
            String range = type == Type.INTEGER || expected.contains(" to ") ? ", range: " + expected : "";
            help = comment + "\n[default: " + initial + range + "]";
        } else {
            help = comment + "\n[default: " + initial + (type == Type.BOOLEAN ? "]" : ", allowed: " + expected + "]");
        }
        // The typed Forge getters may replace malformed values before we can report them.
        Property property = reader.claim(category, key, this)
            .get(category, key, initial, describe(help), type);
        if (!property.isList()) {
            try {
                return parse.apply(property.getString());
            } catch (IllegalArgumentException ignored) {
                // Collect all invalid fields before returning control to the loader.
            }
        }
        String actual = property.isList() ? "a list" : "'" + property.getString() + "'";
        reader.invalid(category, key, "expected " + expected + ", got " + actual);
        return fallback;
    }

    protected final List<String> stringList(String key, String[] fallback, String comment) {
        Property property = reader.claim(category, key, this)
            .get(category, key, fallback, describe(comment), Type.STRING);
        if (!property.isList()) reader.invalid(category, key, "expected a string list");
        String[] values = property.isList() ? property.getStringList() : fallback;
        return Collections.unmodifiableList(new ArrayList<>(Arrays.asList(values)));
    }

    protected final int[] intTable(String key, int[] fallback, int minLength, String comment) {
        int[] values = reader.claim(category, key, this)
            .get(category, key, fallback, describe(comment))
            .getIntList();
        checkLength(key, minLength, values.length);
        return values;
    }

    protected final double[] doubleTable(String key, double[] fallback, int minLength, String comment) {
        double[] values = reader.claim(category, key, this)
            .get(category, key, fallback, describe(comment))
            .getDoubleList();
        checkLength(key, minLength, values.length);
        return values;
    }

    private void checkLength(String key, int minLength, int length) {
        if (length < minLength)
            reader.invalid(category, key, "requires at least " + minLength + " entries, got " + length);
    }

    /** Require all declared tiers, preserving extra entries from existing packs. */
    protected final List<Integer> intArray(String key, int[] fallback, int min, int max, String comment) {
        String[] defaults = Arrays.stream(fallback)
            .mapToObj(Integer::toString)
            .toArray(String[]::new);
        String expected = "at least " + fallback.length + " integers from " + min + " to " + max;
        String help = reader.supportsCategoryTitles()
            ? comment + "\n[default: " + String.join(", ", defaults) + ", range: " + min + " to " + max + "]"
            : comment + "\n[" + expected + "]";
        Property property = reader.claim(category, key, this)
            .get(category, key, defaults, describe(help), Type.INTEGER);
        List<Integer> values = new ArrayList<>();
        if (property.isIntList() && property.getStringList().length >= fallback.length) {
            for (int value : property.getIntList()) {
                if (value < min || value > max) break;
                values.add(value);
            }
            if (values.size() == property.getStringList().length) return Collections.unmodifiableList(values);
        }
        reader.invalid(category, key, "expected " + expected);
        values.clear();
        for (int value : fallback) values.add(value);
        return Collections.unmodifiableList(values);
    }
}
