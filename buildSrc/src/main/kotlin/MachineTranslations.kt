import com.sun.source.tree.ClassTree
import com.sun.source.tree.CompilationUnitTree
import com.sun.source.tree.LiteralTree
import com.sun.source.tree.MemberSelectTree
import com.sun.source.tree.MethodInvocationTree
import com.sun.source.tree.MethodTree
import com.sun.source.tree.NewClassTree
import com.sun.source.tree.VariableTree
import com.sun.source.util.SourcePositions
import com.sun.source.util.TreeScanner
import java.io.File

/** Bind bare #tr blocks to the Java declaration or call immediately below them. */
internal class MachineTranslations(
    private val unit: CompilationUnitTree,
    private val positions: SourcePositions,
    private val source: File,
) {
    private val lines = source.readLines()
    val keys = sortedMapOf<Int, String>()

    private fun headerAbove(line: Int): Int? {
        var header = line - 2
        while (header >= 0 && translationMatcher.matches(lines[header].trimStart())) header--
        if (header < 0 || !implicitTranslation.matches(lines[header])) return null
        require(header < line - 2) { "$source:$line: missing translations after #tr" }
        return header + 1
    }

    fun readMessages(messageType: ClassTree, register: (String, String) -> Unit) {
        for (member in messageType.members.filterIsInstance<VariableTree>()) {
            if (member.type.toString() != "Message" || member.initializer !is NewClassTree) continue
            val start = positions.getStartPosition(unit, member)
            val line = unit.lineMap.getLineNumber(start).toInt()
            val name = member.name.toString()
            val header = requireNotNull(headerAbove(line)) {
                "$source:$line: Message.$name requires a bare #tr and translations directly above it"
            }
            require(name.matches(Regex("[A-Z][A-Z0-9_]*"))) { "$source:$line: expected an uppercase message name" }
            val suffix = "message." + name.lowercase()
            keys[header] = suffix
            register(name, suffix)
        }
    }

    fun scannerLabels(type: ClassTree): Set<String> {
        val labels = sortedSetOf<String>()
        object : TreeScanner<Unit, Unit>() {
            override fun visitMethodInvocation(call: MethodInvocationTree, unused: Unit) {
                val method = call.methodSelect as? MemberSelectTree
                val field = method?.expression as? MemberSelectTree
                if (method?.identifier?.contentEquals("scan") == true && field?.expression?.toString() == "Message") {
                    labels.add("message." + field.identifier.toString().lowercase())
                }
                super.visitMethodInvocation(call, unused)
            }
        }.scan(type, Unit)
        return labels
    }

    fun readTooltip(type: ClassTree) {
        // Nested variants can override the enclosing machine's description.
        type.members.filterIsInstance<ClassTree>()
            .filter { it.extendsClause?.toString()?.substringAfterLast('.') == type.simpleName.toString() }
            .forEach(::readTooltip)
        val scanner = object : TreeScanner<Unit, MethodInvocationTree?>() {
            override fun visitMethodInvocation(call: MethodInvocationTree, parent: MethodInvocationTree?) {
                val select = call.methodSelect as? MemberSelectTree
                if (select != null) {
                    // A hatch label can be the first argument on the next line of addOtherStructurePart.
                    val outer = parent?.methodSelect as? MemberSelectTree
                    val anchor = if (outer != null && outer.identifier.contentEquals("addOtherStructurePart") &&
                        parent.arguments.firstOrNull() === call && select.identifier.contentEquals("structure")
                    ) outer else select
                    bindTooltip(call, select, anchor)
                }
                super.visitMethodInvocation(call, call)
            }
        }
        for (method in type.members.filterIsInstance<MethodTree>()) {
            if (method.parameters.isEmpty() && method.name.toString() in
                setOf("createTooltip", "createDescription", "getDescription", "getCustomTooltip")
            ) {
                scanner.scan(method.body, null)
            }
        }
    }

    // Accept both TEXT and a settings object's text field, including settings().text.
    private fun MemberSelectTree.isMachineTextCall(): Boolean =
        expression.toString() == "TEXT" || (expression as? MemberSelectTree)?.identifier?.contentEquals("text") == true

    private fun bindTooltip(call: MethodInvocationTree, select: MemberSelectTree, anchor: MemberSelectTree) {
        // All calls in a fluent chain share a start position. Each selector ends on its own method name.
        val end = positions.getEndPosition(unit, anchor)
        if (end <= 0) return
        val line = unit.lineMap.getLineNumber(end - 1).toInt()
        val header = headerAbove(line) ?: return
        val suffix = when (select.identifier.toString()) {
            "addMachineType" -> if (call.arguments.isEmpty()) "tooltip.machine_type" else return
            "addControllerInfo" -> if (call.arguments.isEmpty()) "tooltip.controller" else return
            "addInfo", "addStructureInfo" -> {
                // GT can return the base builder. In addStructureInfo(cfg.text.structure(n)), bind the inner call.
                val group = if (select.identifier.contentEquals("addInfo")) "info" else "structure"
                val argument = call.arguments.firstOrNull() as? MethodInvocationTree
                val nested = argument?.methodSelect as? MemberSelectTree
                if (nested != null && nested.identifier.contentEquals(group) && nested.isMachineTextCall()) return
                numbered(group, call, line)
            }
            "info", "structure" -> if (select.isMachineTextCall()) {
                numbered(select.identifier.toString(), call, line)
            } else return
            else -> return
        }
        require(keys.putIfAbsent(header, suffix) == null) {
            "$source:$line: ambiguous #tr, place each tooltip call on its own line"
        }
    }

    private fun numbered(group: String, call: MethodInvocationTree, line: Int): String {
        val number = (call.arguments.firstOrNull() as? LiteralTree)?.value as? Int
        require(number != null && number > 0) {
            "$source:$line: bare #tr requires a positive integer literal. Specify the key for a dynamic line."
        }
        return "tooltip.$group." + number.toString().padStart(2, '0')
    }
}
