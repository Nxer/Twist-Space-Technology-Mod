@file:Suppress("ktlint:standard:no-wildcard-imports")

import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.ProjectLayout
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.*
import java.io.File
import javax.inject.Inject
import kotlin.time.measureTime

// matching "# [optional language code, English by default] <translation>"
internal val translationMatcher = Regex("""//\s*#(?<lang>[a-z]{2}_[A-Z]{2})?\s+(?<data>.+)""")

internal val implicitTranslation = Regex("""\s*//\s*#tr\s*""")

private val COLORS =
    mapOf(
        "BLACK" to "\u00a70",
        "DARK_BLUE" to "\u00a71",
        "DARK_GREEN" to "\u00a72",
        "DARK_AQUA" to "\u00a73",
        "DARK_RED" to "\u00a74",
        "DARK_PURPLE" to "\u00a75",
        "GOLD" to "\u00a76",
        "GRAY" to "\u00a77",
        "DARK_GRAY" to "\u00a78",
        "BLUE" to "\u00a79",
        "GREEN" to "\u00a7a",
        "AQUA" to "\u00a7b",
        "RED" to "\u00a7c",
        "LIGHT_PURPLE" to "\u00a7d",
        "YELLOW" to "\u00a7e",
        "WHITE" to "\u00a7f",
        "OBFUSCATED" to "\u00a7k",
        "BOLD" to "\u00a7l",
        "STRIKETHROUGH" to "\u00a7m",
        "UNDERLINE" to "\u00a7n",
        "ITALIC" to "\u00a7o",
        "RESET" to "\u00a7r",
        "SPACE" to " ",
        "NULL" to "",
    )

abstract class GenerateLanguageTask @Inject constructor(layout: ProjectLayout) : DefaultTask() {
    private val projectDir = layout.projectDirectory.asFile

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val languageIndex: RegularFileProperty

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val sources: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun execute() {
        // the language maps associates the language code to their key-value maps
        val languageMaps = mutableMapOf<String, MutableMap<String, String>>()
        // the fallback language, which is US English
        val englishMap = languageMaps.getOrPut("en_US") { mutableMapOf() }
        // traverse the codebase, find the structures and record them to the map
        collectLanguageData(sources, englishMap, languageMaps)
        // display statistics
        logger.info(
            "Collected {} languages: {}",
            languageMaps.size,
            languageMaps.entries.joinToString { (key, value) -> "$key (${value.size} entries)" },
        )
        // collect all keys of translations in the codebase
        val allKeys = languageMaps.values.flatMapTo(mutableSetOf()) { it.keys }

        // check if the key is missing in other languages
        englishMap.forEach { (key, untranslated) ->
            languageMaps.forEach { (languageCode, map) ->
                if (!map.containsKey(key)) {
                    logger.warn("Key {} is missing in language {} (EN: {})", key, languageCode, untranslated)
                }
            }
        }

        // the keys in order in the language file
        val englishKeys = mutableSetOf<String>()
        // load the translations in the language files
        collectLanguageDataLanguageFiles(outputDirectory, englishKeys, languageMaps)

        // warning the keys that only exist in language files
        val keysOnlyInLanguageFiles = englishKeys - allKeys
        keysOnlyInLanguageFiles.forEach { key ->
            logger.warn(
                "Key {} only exists in language files (EN: {}, ZH: {})",
                key,
                languageMaps["en_US"]?.get(key),
                languageMaps["zh_CN"]?.get(key),
            )
        }

        allKeys.removeAll(englishKeys)
        englishKeys.addAll(allKeys)

        // All live translations are declared in source; discard legacy keys that only remain in .lang files.
        writeLanguageFiles(outputDirectory, englishKeys, languageMaps, true, keysOnlyInLanguageFiles, englishMap)
        sortLanguageFiles(outputDirectory)
    }

    // matching "#tr <key> [optional English translation]"
    private val trHeadMatcher = Regex("""//\s*#tr\s+(?<key>[a-zA-Z0-9._-]+)\s*(?<data>.+)?\s*""")

    // Only numbered info/structure lines are shorthand for tooltip entries.
    private val numberedTooltip = Regex("(info|structure)[.][0-9]+")
    private val machineGroups = setOf("tooltip", "mode", "tier", "message", "waila", "result", "gui", "info", "structure")

    private fun machineSuffix(raw: String): String? = when {
        raw.startsWith('.') -> raw.drop(1)
        numberedTooltip.matches(raw) -> "tooltip.$raw"
        raw == "name" || raw.substringBefore('.') in machineGroups -> raw
        else -> null
    }

    private fun collectLanguageData(
        sources: ConfigurableFileCollection,
        englishMap: MutableMap<String, String>,
        languageMaps: MutableMap<String, MutableMap<String, String>>,
    ) {
        val machineIds = mutableMapOf<File, String>()
        val inferredKeys = mutableMapOf<File, Map<Int, String>>()
        val scannerLabels = mutableSetOf<String>()
        languageIndex.get().asFile.forEachLine { entry ->
            val fields = entry.split('\t')
            val file = projectDir.resolve(fields[0])
            machineIds[file] = fields[1]
            val (scans, keys) = fields.drop(2).partition { it.startsWith("scan:") }
            scans.mapTo(scannerLabels) { "tst.machine." + fields[1] + "." + it.substringAfter(':') }
            inferredKeys[file] = keys.associate {
                it.substringBefore(':').toInt() to it.substringAfter(':')
            }
        }
        val declarations = mutableMapOf<String, String>()
        val relativeKeys = mutableSetOf<String>()

        sources.forEach { source ->
            var currentKey: String? = null
            val machineId = machineIds[source]
            val inferred = inferredKeys[source].orEmpty()
            // common logic for check key duplication and confliction
            fun MutableMap<String, String>.putTranslation(
                key: String,
                value: String,
            ) {
                val existingValue = this[key]
                if (existingValue != null) {
                    if (existingValue == value) {
                        logger.warn("Key {} duplicated from file {}", key, source.path)
                    } else {
                        logger.warn(
                            "Key {} is existent {} from file {}",
                            key,
                            existingValue,
                            source.path,
                        )
                    }
                } else {
                    this[key] = value
                }
            }

            val elapsedTime =
                measureTime {
                    source.useLines(Charsets.UTF_8) { lines ->
                        lines.forEachIndexed { index, line ->
                            val header = trHeadMatcher.find(line)
                            if (header != null || implicitTranslation.matches(line)) {
                                val raw = requireNotNull(inferred[index + 1] ?: header?.groups?.get("key")?.value) {
                                    "$source:${index + 1}: cannot infer #tr from this declaration or tooltip call. Specify the key explicitly."
                                }
                                val suffix = machineSuffix(raw)
                                val key = if (suffix != null) {
                                    require(machineId != null) { "$source: #tr $raw requires MACHINE_ID" }
                                    require(suffix.isNotEmpty() && !suffix.startsWith('.') &&
                                        !suffix.endsWith('.') && ".." !in suffix) { "$source: invalid #tr $raw" }
                                    "tst.machine.$machineId.$suffix".also { relativeKeys.add(it) }
                                } else {
                                    raw
                                }
                                val location = "$source:${index + 1}"
                                val previous = declarations.putIfAbsent(key, location)
                                require(previous == null || key !in relativeKeys) {
                                    "Duplicate machine translation $key in $previous and $location"
                                }
                                currentKey = key
                                header?.groups?.get("data")?.value?.let { englishMap.putTranslation(key, it.replaceColor()) }
                            } else if (currentKey != null) {
                                val translation = translationMatcher.find(line)
                                if (translation == null) {
                                    currentKey = null
                                } else {
                                    val lang = translation.groups["lang"]?.value
                                    val map = lang?.let { languageMaps.getOrPut(it) { mutableMapOf() } } ?: englishMap
                                    val data = checkNotNull(translation.groups["data"]?.value)
                                    map.putTranslation(checkNotNull(currentKey), data.replaceColor())
                                }
                            }
                        }
                    }
                }
            logger.info("{} elapsed for {}", elapsedTime, source.path)
        }

        // Chat resets formatting between components. Keep the color, label and separator in one literal.
        for (key in scannerLabels) {
            require(key in englishMap) { "Missing scanner label $key" }
            for ((locale, map) in languageMaps) {
                val label = map[key] ?: continue
                val colon = map["tst.shared.structure.text_colon"] ?: englishMap.getValue("tst.shared.structure.text_colon")
                val template = COLORS.getValue("AQUA") + label.replace("%", "%%") + colon + "%s"
                require(map.putIfAbsent("$key.scan", template) == null) { "Duplicate scanner key $key.scan ($locale)" }
            }
        }
    }

    private fun collectLanguageDataLanguageFiles(
        outputDirectory: DirectoryProperty,
        englishKeys: MutableSet<String>,
        languageMap: MutableMap<String, MutableMap<String, String>>,
    ) {
        // select *.lang under the output directory
        outputDirectory.asFileTree.matching { include("*.lang") }.forEach { file ->
            val languageCode = file.nameWithoutExtension
            val needSort = languageCode == "en_US"

            val languageMap = languageMap.getOrPut(languageCode) { mutableMapOf() }
            file.useLines(Charsets.UTF_8) { lines ->
                lines.forEach { line ->
                    if (line.startsWith("#") || line.trim().isEmpty()) {
                        if (needSort) englishKeys.add("//$line")
                    } else {
                        val parts = line.split("=", limit = 2)
                        if (parts.size == 2) {
                            val key = parts[0].trim()
                            val value = parts[1]
                            if (needSort) englishKeys += key
                            val existingValue = languageMap[key]
                            if (existingValue != null) {
                                if (value != existingValue) {
                                    logger.info("Key {} has been defined in the code. Values will be overwritten!", key)
                                    logger.info("Code {}, Language {}", existingValue, value)
                                }
                            } else {
                                languageMap[key] = value
                            }
                        }
                    }
                }
            }
        }
    }

    private fun writeLanguageFiles(
        outputDirectory: DirectoryProperty,
        englishKeys: Set<String>,
        languageMaps: MutableMap<String, MutableMap<String, String>>,
        ignoreKeyInFile: Boolean,
        keysOnlyInLanguageFiles: Set<String>,
        englishMap: Map<String, String>,
    ) {
        languageMaps.forEach { (languageCode, languageMap) ->
            val outputFile = outputDirectory.asFile.get().resolve("$languageCode.lang")
            outputFile.bufferedWriter(Charsets.UTF_8).use { w ->
                if (englishKeys.isNotEmpty()) { // follow the same order as the english
                    englishKeys.forEach { key ->
                        if (key.startsWith("//")) {
                            w.write(key.substring(2) + "\n")
                        } else {
                            val value = languageMap[key]
                            if (value != null) {
                                if (ignoreKeyInFile && key in keysOnlyInLanguageFiles) {
                                    logger.info("Line {} ignored, because it only exists in the language file!", key)
                                } else {
                                    w.write("$key=$value\n")
                                }
                            } else {
                                logger.warn("$languageCode doesn't contain $key")
                                w.write("$key=${englishMap[key]}\n")
                            }
                        }
                    }
                } else { // or ignore the order
                    languageMaps.forEach { (key, value) ->
                        w.write("$key=$value\n")
                    }
                }
            }
        }
    }

    private fun sortLanguageFiles(outputDirectory: DirectoryProperty) {
        outputDirectory.asFileTree.matching { include("*.lang") }.forEach { file ->
            val (comments, translations) = file.readLines(Charsets.UTF_8).partition { it.startsWith("#") || it.isBlank() }
            val sortedTranslations = translations.sortedWith { first, second ->
                val firstKey = first.substringBefore('=')
                val secondKey = second.substringBefore('=')
                compareNaturally(firstKey, secondKey).takeIf { it != 0 } ?: firstKey.compareTo(secondKey)
            }
            file.bufferedWriter(Charsets.UTF_8).use { writer ->
                (comments + sortedTranslations).forEach { line ->
                    writer.write("$line\n")
                }
            }
        }
    }
}

private val naturalParts = Regex("""\d+|\D+""")

private fun compareNaturally(first: String, second: String): Int {
    val left = naturalParts.findAll(first).map { it.value }.toList()
    val right = naturalParts.findAll(second).map { it.value }.toList()
    for (index in 0 until minOf(left.size, right.size)) {
        val a = left[index]
        val b = right[index]
        val comparison = if (a[0].isDigit() && b[0].isDigit()) {
            val numberA = a.trimStart('0').ifEmpty { "0" }
            val numberB = b.trimStart('0').ifEmpty { "0" }
            numberA.length.compareTo(numberB.length).takeIf { it != 0 } ?: numberA.compareTo(numberB)
        } else {
            a.compareTo(b, ignoreCase = true)
        }
        if (comparison != 0) return comparison
    }
    return left.size.compareTo(right.size)
}

/**
 * Replace color blocks like `{GOLD}` will be replaced with `§6`.
 */
private fun String.replaceColor(): String =
    replace(Regex("""\{\\([A-Z_]+)\}""")) { match ->
        val color = match.groupValues[1]
        COLORS[color] ?: color
    }
