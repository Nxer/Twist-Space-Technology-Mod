package com.Nxer.TwistSpaceTechnology.common.machine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.jupiter.api.Test;

/**
 * The controller class cannot be loaded in a plain JVM, its parents needing the game, so the one rule about
 * hollowing out the structure that is written in its source is read from the source: the rings are virtualised at a
 * single place, and only once a structure check made at that very moment says they stand. GregTech runs structure
 * checks only when something sets them going, so the check that last passed may be old; the world may have changed
 * since in a way the controller never heard of, and hollowing the rings out overwrites whatever stands there now.
 *
 * <p>
 * A change to the source that opens a second way in, or that moves the check away from the one there is, is caught
 * here rather than in a world.
 */
class MiracleTopVirtualisationGuardTest {

    private static final Path MACHINE_SOURCE = Paths
        .get("src/main/java/com/Nxer/TwistSpaceTechnology/common/machine/GT_TileEntity_MiracleTop.java");
    private static final String DECLARATION = "private void createRenderer() {";
    /** The call as a statement; a link to the method in a comment does not read this way. */
    private static final String CALL = "createRenderer();";
    private static final String CHECK = "checkStructure(true, ";

    @Test
    void theRingsAreVirtualisedAtOnePlaceOnly() throws IOException {
        String source = source();
        assertEquals(1, count(source, DECLARATION), "createRenderer() is no longer declared the way it was");
        assertEquals(1, count(source, CALL), "createRenderer() is called from more than one place");
    }

    @Test
    void theOneCallIsTheWholeBodyOfAStructureCheckMadeAtThatMoment() throws IOException {
        String source = source();
        int declaration = source.indexOf(DECLARATION);
        assertTrue(declaration >= 0, "createRenderer() is no longer declared the way it was");
        int call = source.indexOf(CALL, declaration + DECLARATION.length());
        assertTrue(call >= 0, "createRenderer() is never called");

        // The call is the first thing in its block, and the statement ends the block.
        int opens = source.lastIndexOf('{', call);
        assertTrue(opens >= 0, "the call is not inside a block");
        assertEquals(
            "",
            withoutLineComments(source.substring(opens + 1, call)).trim(),
            "something runs in the block before the call");
        int afterCall = call + CALL.length();
        int closes = source.indexOf('}', afterCall);
        assertTrue(closes >= 0, "the block holding the call is never closed");
        assertEquals(
            "",
            source.substring(afterCall, closes)
                .trim(),
            "something runs in the block after the call");

        // The block is that of an if whose condition is the structure check, forced.
        String head = withoutLineComments(
            source.substring(Math.max(source.lastIndexOf(';', opens), source.lastIndexOf('{', opens - 1)) + 1, opens))
                .trim();
        assertTrue(head.startsWith("if ("), "the block is not opened by an if: \"" + head + "\"");
        assertTrue(head.endsWith(")"), "the condition does not end where the block begins: \"" + head + "\"");
        assertTrue(head.contains(CHECK), "the if does not force a structure check: \"" + head + "\"");
    }

    /** The text with every line that is only a comment taken out. */
    private static String withoutLineComments(String text) {
        StringBuilder kept = new StringBuilder();
        for (String line : text.split("\n")) {
            if (!line.trim()
                .startsWith("//"))
                kept.append(line)
                    .append('\n');
        }
        return kept.toString();
    }

    private static String source() throws IOException {
        return new String(Files.readAllBytes(MACHINE_SOURCE), StandardCharsets.UTF_8);
    }

    private static int count(String text, String part) {
        int found = 0;
        for (int at = text.indexOf(part); at >= 0; at = text.indexOf(part, at + part.length())) found++;
        return found;
    }
}
