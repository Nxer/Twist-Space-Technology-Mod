import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.nio.ByteBuffer
import java.util.Base64
import java.util.zip.GZIPOutputStream
import java.util.zip.ZipFile

@CacheableTask
abstract class GenerateQuestbookTask : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val archive: ConfigurableFileCollection

    @get:Input
    abstract val revision: Property<String>

    @get:OutputFile
    abstract val outputFile: RegularFileProperty

    @TaskAction
    fun generate() {
        val commit = revision.get()
        val root = "Twist-Stuff-$commit/2.9 Quests/"
        val data = ZipFile(archive.singleFile).use { zip ->
            val paths = zip.entries().asSequence().map { it.name }.filter { it.startsWith(root) }.sorted().toList()
            val header = paths.singleOrNull { it.startsWith("${root}QuestLines/") && it.endsWith("/QuestLine.json") }
                ?: error("Expected one Twist-Stuff chapter under ${root}QuestLines/")
            val folder = header.substringBeforeLast('/').substringAfterLast('/')
            val chapter = zip.readObject(header)
            val chapterId = chapter.id("questLineID")
            val orderFile = zip.getEntry("${root}QuestLinesOrder.txt") ?: error("Missing ${root}QuestLinesOrder.txt")
            val order = zip.getInputStream(orderFile).bufferedReader().useLines { lines ->
                lines.filter { it.isNotBlank() }.map { it.substringBefore(':').trim() }.toList()
            }
            val position = order.indices.singleOrNull { order[it] == chapterId }
                ?: error("Expected exactly one entry for $chapterId in ${orderFile.name}")
            val previous = order.getOrNull(position - 1)
            require(previous == null || Base64.getUrlDecoder().decode(previous).size == 16) {
                "Invalid chapter UUID before $chapterId in ${orderFile.name}"
            }

            fun readEntries(section: String): Map<String, JsonObject> {
                val entries = linkedMapOf<String, JsonObject>()
                for (path in paths) {
                    if (!path.startsWith("$root$section/$folder/") || !path.endsWith(".json") || path == header) continue
                    val entry = zip.readObject(path)
                    val id = entry.id("questID")
                    require(entries.put(id, entry) == null) { "Duplicate $section UUID $id in $path" }
                }
                return entries
            }

            val quests = readEntries("Quests")
            val layout = readEntries("QuestLines")
            require(quests.isNotEmpty() && quests.keys == layout.keys) {
                "Twist-Stuff quest/layout mismatch: missing layouts ${quests.keys - layout.keys}, missing quests ${layout.keys - quests.keys}"
            }
            logger.lifecycle("Packaging ${quests.size} Twist-Stuff quests from $commit")
            chapter.add("quests:9", layout.values.toTagList())
            JsonObject().apply {
                addProperty("revision:8", commit)
                addProperty("insertAfter:8", previous.orEmpty())
                add("questDatabase:9", quests.values.toTagList())
                add("questLines:9", listOf(chapter).toTagList())
            }
        }

        val output = outputFile.get().asFile
        output.parentFile.mkdirs()
        GZIPOutputStream(output.outputStream()).bufferedWriter().use { Gson().toJson(data, it) }
    }

    private fun ZipFile.readObject(path: String): JsonObject =
        getInputStream(getEntry(path)).bufferedReader().use { JsonParser.parseReader(it).asJsonObject }

    // BQ encodes both halves as signed longs. A floating-point round trip changes the UUID.
    private fun JsonObject.id(key: String): String {
        val bytes = ByteBuffer.allocate(16)
            .putLong(get("${key}High:4").asBigDecimal.longValueExact())
            .putLong(get("${key}Low:4").asBigDecimal.longValueExact())
        return Base64.getUrlEncoder().encodeToString(bytes.array())
    }

    private fun Collection<JsonObject>.toTagList(): JsonObject =
        JsonObject().also { list -> forEachIndexed { index, entry -> list.add("$index:10", entry) } }
}
