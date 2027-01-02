import com.sun.source.tree.ClassTree
import com.sun.source.tree.LiteralTree
import com.sun.source.tree.Tree
import com.sun.source.tree.VariableTree
import com.sun.source.util.JavacTask
import com.sun.source.util.Trees
import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.ProjectLayout
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.io.File
import javax.inject.Inject
import javax.lang.model.element.Modifier
import javax.tools.ToolProvider

/** Read declarations without resolving mod dependencies or loading any controller classes. */
abstract class GenerateMachineConfigs @Inject constructor(layout: ProjectLayout) : DefaultTask() {
    private val projectDir = layout.projectDirectory.asFile

    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val javaSources: DirectoryProperty

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @get:OutputFile
    abstract val languageIndex: RegularFileProperty

    @TaskAction
    fun generate() {
        val root = javaSources.get().asFile
        val readers = mapOf(
            "MachineDefaults" to "reader",
            "MachineSettings" to "reader",
            "ModularMachineSettings" to "modular",
            "DysonSphereMachineSettings" to "dsp",
            "ThaumcraftMachineSettings" to "thaumcraft"
        )
        val candidates = root.walkTopDown().filter { file ->
            file.isFile && file.extension == "java" && file.useLines { lines ->
                lines.any { line ->
                    "MACHINE_ID" in line || "MachineMessage" in line || readers.keys.any { it in line }
                }
            }
        }.toList()
        val ids = mutableMapOf<String, String>()
        val owners = sortedMapOf<String, String>()
        val seenIds = mutableMapOf<String, String>()
        val defaults = sortedSetOf<String>()
        val configs = sortedMapOf<String, Pair<String, String>>()
        val messages = sortedMapOf<String, String>()
        val inferredKeys = mutableMapOf<String, Map<Int, String>>()
        val scannerLabels = sortedMapOf<String, Set<String>>()
        val compiler = ToolProvider.getSystemJavaCompiler()
        compiler.getStandardFileManager(null, null, Charsets.UTF_8).use { files ->
            if (candidates.isEmpty()) return@use
            val sources = files.getJavaFileObjectsFromFiles(candidates)
            val task = compiler.getTask(null, files, null, null, null, sources) as JavacTask
            val positions = Trees.instance(task).sourcePositions
            for (unit in task.parse()) {
                val source = File(unit.sourceFile.toUri())
                val path = source.relativeTo(projectDir).invariantSeparatorsPath
                for (type in unit.typeDecls.filterIsInstance<ClassTree>()) {
                    val owner = "${unit.packageName}.${type.simpleName}"
                    val field = type.members.filterIsInstance<VariableTree>()
                        .firstOrNull { it.name.contentEquals("MACHINE_ID") }
                    val declarations = type.members.filterIsInstance<ClassTree>().filter {
                        it.extendsClause?.toString()?.substringAfterLast('.') in readers
                    }
                    require(declarations.size <= 1) { "Multiple machine settings declarations in $path" }
                    val settings = declarations.singleOrNull()
                    val enums = type.members.filterIsInstance<ClassTree>().filter { nested ->
                        nested.implementsClause.any { it.toString().substringAfterLast('.') == "MachineMessage" }
                    }
                    if (field == null && settings == null && enums.isEmpty()) continue
                    val base = settings?.extendsClause?.toString()?.substringAfterLast('.')
                    if (settings != null) {
                        require(settings.simpleName.contentEquals("Settings") &&
                            settings.modifiers.flags.containsAll(listOf(Modifier.PUBLIC, Modifier.STATIC))) {
                            "$path must declare public static class Settings"
                        }
                    }
                    if (base == "MachineDefaults") {
                        require(Modifier.ABSTRACT in type.modifiers.flags && field == null && enums.isEmpty()) {
                            "$path must declare MachineDefaults on an abstract base without a machine identity"
                        }
                        defaults.add(owner)
                        continue
                    }
                    val id = (field?.initializer as? LiteralTree)?.value as? String
                    require(field != null && id != null && id.matches(Regex("[A-Za-z0-9_]+")) &&
                        field.modifiers.flags.containsAll(listOf(Modifier.STATIC, Modifier.FINAL))) {
                        "$path requires a static final String MACHINE_ID with a literal value"
                    }
                    val previous = seenIds.putIfAbsent(id.lowercase(), owner)
                    require(previous == null) { "Duplicate MACHINE_ID $id in $owner and $previous" }
                    ids[owner] = id
                    require(owners.put(path, owner) == null) { "Multiple machine identities in $path" }
                    val translations = MachineTranslations(unit, positions, source)
                    for (messageType in enums) {
                        require(messageType.kind == Tree.Kind.ENUM && messageType.simpleName.contentEquals("Message") &&
                            Modifier.PUBLIC in messageType.modifiers.flags) {
                            "$path must declare public enum Message implements MachineMessage"
                        }
                        translations.readMessages(messageType) { name, suffix ->
                            messages["$owner.Message.$name"] = "tst.machine.$id.$suffix"
                        }
                    }
                    if (enums.isNotEmpty()) scannerLabels[path] = translations.scannerLabels(type)
                    translations.readTooltip(type)
                    inferredKeys[path] = translations.keys
                    if (base != null) configs[id] = owner to readers.getValue(base)
                }
                // Companion files such as GUIs can import their controller's constant.
                for (item in unit.imports) {
                    val name = item.qualifiedIdentifier.toString()
                    if (item.isStatic && name.endsWith(".MACHINE_ID")) {
                        require(owners.put(path, name.removeSuffix(".MACHINE_ID")) == null) {
                            "Ambiguous MACHINE_ID in $path"
                        }
                    }
                }
            }
        }
        val index = owners.map { (path, owner) ->
            val id = requireNotNull(ids[owner]) { "$path imports an unknown machine identity from $owner" }
            val keys = inferredKeys[path].orEmpty().map { (line, suffix) -> "$line:$suffix" }
            val scans = scannerLabels[path].orEmpty().map { "scan:$it" }
            (listOf(path, id) + keys + scans).joinToString("\t")
        }
        languageIndex.get().asFile.writeText(index.joinToString("\n"))

        val pkg = "com.Nxer.TwistSpaceTechnology.config.machine"
        val out = outputDirectory.file(pkg.replace('.', '/') + "/GeneratedMachineConfigs.java").get().asFile
        out.parentFile.mkdirs()
        out.bufferedWriter().use { writer ->
            writer.appendLine("package $pkg;")
            writer.appendLine("import com.Nxer.TwistSpaceTechnology.config.ConfigReader;")
            writer.appendLine("final class GeneratedMachineConfigs {")
            val parameters = readers.values.distinct().joinToString(", ") { "ConfigReader $it" }
            writer.appendLine("    static void load(MachineConfig config, $parameters) {")
            for (owner in defaults) {
                writer.appendLine("        config.register($owner.class, new $owner.Settings(reader));")
            }
            for ((owner, reader) in configs.values) {
                writer.appendLine("        config.register($owner.class, new $owner.Settings($reader));")
            }
            writer.appendLine("    }")
            writer.appendLine("}")
        }
        writeMessages(messages)
    }

    private fun writeMessages(messages: Map<String, String>) {
        val pkg = "com.Nxer.TwistSpaceTechnology.util.text"
        val out = outputDirectory.file(pkg.replace('.', '/') + "/GeneratedMachineMessages.java").get().asFile
        out.parentFile.mkdirs()
        out.bufferedWriter().use { writer ->
            writer.appendLine("package $pkg;")
            writer.appendLine("import java.util.IdentityHashMap;")
            writer.appendLine("final class GeneratedMachineMessages {")
            writer.appendLine("    private static final IdentityHashMap<MachineMessage, String> KEYS = new IdentityHashMap<>();")
            writer.appendLine("    static {")
            for ((constant, key) in messages) {
                writer.appendLine("""        KEYS.put($constant, "$key");""")
            }
            writer.appendLine("    }")
            writer.appendLine("    static String key(MachineMessage message) {")
            writer.appendLine("""        return java.util.Objects.requireNonNull(KEYS.get(message), "Unknown machine message");""")
            writer.appendLine("    }")
            writer.appendLine("}")
        }
    }
}
