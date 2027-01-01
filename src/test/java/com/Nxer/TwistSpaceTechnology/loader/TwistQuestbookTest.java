package com.Nxer.TwistSpaceTechnology.loader;

import static betterquesting.api.utils.NBTConverter.UuidValueType.QUEST;
import static betterquesting.api.utils.NBTConverter.UuidValueType.QUEST_LINE;
import static net.minecraftforge.common.util.Constants.NBT.TAG_COMPOUND;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

import org.junit.jupiter.api.Test;

import betterquesting.api.utils.UuidConverter;
import betterquesting.storage.PropertyContainer;

class TwistQuestbookTest {

    private static final UUID MASS_PROCESSING = new UUID(0, 17);
    private static final UUID POWER = new UUID(0, 9);
    private static final UUID TWIST = UuidConverter.decodeUuid("_-aiEKuQSJy_zPlDW08sDA==");

    @Test
    void readsThePackagedDefinitionsWithBetterQuesting() throws IOException {
        NBTTagCompound bundle = TwistQuestbook.readBundle();
        assertTrue(
            bundle.getString("revision")
                .matches("[0-9a-f]{40}"));
        NBTTagCompound chapter = lines(bundle).getCompoundTagAt(0);
        assertEquals(TWIST, QUEST_LINE.readId(chapter));
        Set<UUID> ids = new HashSet<>();
        for (int i = 0; i < quests(bundle).tagCount(); i++) {
            assertTrue(ids.add(QUEST.readId(quests(bundle).getCompoundTagAt(i))));
        }
        assertFalse(ids.isEmpty());
        NBTTagList layout = chapter.getTagList("quests", TAG_COMPOUND);
        for (int i = 0; i < layout.tagCount(); i++) {
            assertTrue(ids.remove(QUEST.readId(layout.getCompoundTagAt(i))));
        }
        assertTrue(ids.isEmpty());
    }

    @Test
    void insertsOnceInDisplayOrderAndRetainsSettingsAndOtherDefinitions() throws IOException {
        NBTTagCompound database = base();
        NBTTagCompound settings = database.getCompoundTag("questSettings");
        NBTTagCompound original = quests(database).getCompoundTagAt(0);
        NBTTagCompound bundle = TwistQuestbook.readBundle();
        TwistQuestbook.apply(database);
        assertOrder(database, MASS_PROCESSING, TWIST, POWER);
        assertEquals(quests(bundle).tagCount() + 1, quests(database).tagCount());
        assertSame(original, quests(database).getCompoundTagAt(0));
        assertSame(settings, database.getCompoundTag("questSettings"));

        NBTTagCompound installed = lines(database).getCompoundTagAt(1);
        TwistQuestbook.apply(database);
        assertSame(installed, lines(database).getCompoundTagAt(1));
    }

    @Test
    void updatesAnOlderChapterAfterBetterQuestingSavesTheWorld() throws IOException {
        NBTTagCompound database = base();
        NBTTagCompound old = TwistQuestbook.readBundle();
        old.setString("revision", "older");
        UUID obsolete = new UUID(1, 2);
        quests(old).appendTag(QUEST.writeId(obsolete));
        NBTTagCompound chapter = lines(old).getCompoundTagAt(0);
        chapter.getTagList("quests", TAG_COMPOUND)
            .appendTag(QUEST.writeId(obsolete));
        TwistQuestbook.merge(database, old);

        roundTripProperties(lines(database).getCompoundTagAt(1));
        TwistQuestbook.apply(database);
        assertOrder(database, MASS_PROCESSING, TWIST, POWER);
        assertEquals(quests(TwistQuestbook.readBundle()).tagCount() + 1, quests(database).tagCount());
        for (int i = 0; i < quests(database).tagCount(); i++) {
            assertFalse(
                QUEST.readId(quests(database).getCompoundTagAt(i))
                    .equals(obsolete));
        }
    }

    @Test
    void adoptsAnUnversionedChapterOnceAndKeepsSharedQuests() throws IOException {
        NBTTagCompound database = base();
        NBTTagCompound bundle = TwistQuestbook.readBundle();
        NBTTagCompound chapter = lines(bundle).getCompoundTagAt(0);
        NBTTagList layout = chapter.getTagList("quests", TAG_COMPOUND);
        UUID shared = new UUID(0, 10);
        layout.appendTag(QUEST.writeId(shared));
        NBTTagList otherLayout = new NBTTagList();
        otherLayout.appendTag(QUEST.writeId(shared));
        lines(database).getCompoundTagAt(0)
            .setTag("quests", otherLayout);
        lines(database).appendTag(chapter);
        NBTTagCompound original = quests(database).getCompoundTagAt(0);
        NBTTagCompound manual = quests(bundle).getCompoundTagAt(0);
        manual.setString("old", "manual");
        quests(database).appendTag(manual);

        TwistQuestbook.apply(database);
        assertOrder(database, MASS_PROCESSING, TWIST, POWER);
        assertSame(original, quests(database).getCompoundTagAt(0));
        assertEquals(quests(bundle).tagCount() + 1, quests(database).tagCount());
        assertEquals(QUEST.readId(manual), QUEST.readId(quests(database).getCompoundTagAt(1)));
        assertFalse(
            quests(database).getCompoundTagAt(1)
                .hasKey("old"));
        NBTTagCompound installed = lines(database).getCompoundTagAt(1);
        roundTripProperties(installed);
        TwistQuestbook.apply(database);
        assertSame(installed, lines(database).getCompoundTagAt(1));
    }

    @Test
    void appendsIfTheAnchorIsMissing() {
        NBTTagCompound database = base();
        lines(database).removeTag(1);
        TwistQuestbook.apply(database);
        assertOrder(database, POWER, TWIST);
    }

    @Test
    void leavesConflictingQuestIdsOutsideTheChapterUntouched() throws IOException {
        NBTTagCompound conflict = base();
        quests(conflict).appendTag(quests(TwistQuestbook.readBundle()).getCompoundTagAt(0));
        NBTTagCompound before = (NBTTagCompound) conflict.copy();
        TwistQuestbook.apply(conflict);
        assertEquals(before, conflict);
    }

    @Test
    void invalidBundleDoesNotPartiallyReplaceTheDatabase() throws IOException {
        NBTTagCompound database = base();
        NBTTagCompound before = (NBTTagCompound) database.copy();
        NBTTagCompound invalid = TwistQuestbook.readBundle();
        lines(invalid).getCompoundTagAt(0)
            .removeTag("properties");
        assertThrows(IllegalArgumentException.class, () -> TwistQuestbook.merge(database, invalid));
        assertEquals(before, database);
    }

    @Test
    void skipsIncompatibleDatabaseInsteadOfReplacingItsEntries() {
        NBTTagCompound database = base();
        NBTTagList incompatible = new NBTTagList();
        incompatible.appendTag(new NBTTagString("unknown format"));
        database.setTag("questDatabase", incompatible);
        NBTTagCompound before = (NBTTagCompound) database.copy();
        TwistQuestbook.apply(database);
        assertEquals(before, database);
    }

    private static NBTTagCompound base() {
        NBTTagCompound database = new NBTTagCompound();
        database.setTag("questSettings", new NBTTagCompound());
        database.setTag("questDatabase", new NBTTagList());
        database.setTag("questLines", new NBTTagList());
        quests(database).appendTag(QUEST.writeId(new UUID(0, 10)));
        // The file order need not match BQ's display order.
        lines(database).appendTag(line(POWER, 1));
        lines(database).appendTag(line(MASS_PROCESSING, 0));
        return database;
    }

    private static void roundTripProperties(NBTTagCompound entry) {
        PropertyContainer properties = new PropertyContainer();
        properties.readFromNBT(entry.getCompoundTag("properties"));
        entry.setTag("properties", properties.writeToNBT(new NBTTagCompound()));
    }

    private static NBTTagCompound line(UUID id, int order) {
        NBTTagCompound line = QUEST_LINE.writeId(id);
        line.setInteger("order", order);
        return line;
    }

    private static NBTTagList lines(NBTTagCompound database) {
        return database.getTagList("questLines", TAG_COMPOUND);
    }

    private static NBTTagList quests(NBTTagCompound database) {
        return database.getTagList("questDatabase", TAG_COMPOUND);
    }

    private static void assertOrder(NBTTagCompound database, UUID... expected) {
        NBTTagList lines = lines(database);
        assertEquals(expected.length, lines.tagCount());
        for (int i = 0; i < expected.length; i++) {
            NBTTagCompound line = lines.getCompoundTagAt(i);
            assertEquals(expected[i], QUEST_LINE.readId(line));
            assertEquals(i, line.getInteger("order"));
        }
    }
}
