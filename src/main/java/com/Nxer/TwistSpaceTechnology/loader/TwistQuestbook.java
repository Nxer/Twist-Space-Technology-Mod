package com.Nxer.TwistSpaceTechnology.loader;

import static betterquesting.api.utils.NBTConverter.UuidValueType.QUEST;
import static betterquesting.api.utils.NBTConverter.UuidValueType.QUEST_LINE;
import static com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology.LOG;
import static net.minecraftforge.common.util.Constants.NBT.TAG_COMPOUND;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.zip.GZIPInputStream;

import javax.annotation.Nullable;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology;
import com.google.gson.JsonParser;

import betterquesting.api.utils.NBTConverter;
import betterquesting.api.utils.UuidConverter;

public class TwistQuestbook {

    private static final String RESOURCE = "/assets/gtnhcommunitymod/betterquesting/twist-stuff.json.gz";
    private static final String DOMAIN = TwistSpaceTechnology.RESOURCE_ROOT_ID;
    private static final String REVISION = "twistStuffRevision";

    public static void apply(NBTTagCompound database, boolean enabled) {
        try {
            merge(database, enabled ? readBundle() : null);
        } catch (IOException | RuntimeException e) {
            LOG.error("Could not load the bundled Twist-Stuff chapter. Keeping the original quest database.", e);
        }
    }

    static NBTTagCompound readBundle() throws IOException {
        try (InputStream stream = TwistQuestbook.class.getResourceAsStream(RESOURCE)) {
            if (stream == null) throw new IOException("Missing " + RESOURCE);
            try (Reader reader = new InputStreamReader(new GZIPInputStream(stream), StandardCharsets.UTF_8)) {
                return NBTConverter.readTypedCompound(
                    new JsonParser().parse(reader)
                        .getAsJsonObject());
            }
        }
    }

    static void merge(NBTTagCompound database, @Nullable NBTTagCompound bundle) {
        NBTTagList lines = database.getTagList("questLines", TAG_COMPOUND);
        NBTTagList quests = database.getTagList("questDatabase", TAG_COMPOUND);
        // getTagList returns a detached empty list for missing or incompatible tags.
        if (database.getTag("questLines") != lines || database.getTag("questDatabase") != quests) return;

        List<NBTTagCompound> ordered = new ArrayList<>();
        String revision = bundle == null ? "" : bundle.getString("revision");
        NBTTagCompound chapter = null;
        NBTTagList additions = new NBTTagList();
        if (bundle != null) {
            NBTTagList chapters = bundle.getTagList("questLines", TAG_COMPOUND);
            additions = bundle.getTagList("questDatabase", TAG_COMPOUND);
            if (revision.isEmpty() || chapters.tagCount() != 1 || additions.tagCount() == 0) {
                throw new IllegalArgumentException("Invalid Twist-Stuff bundle");
            }
            chapter = chapters.getCompoundTagAt(0);
        }

        // BQ persists the definitions in each world. Only replace entries previously installed by TST.
        UUID chapterId = chapter == null ? null : QUEST_LINE.readId(chapter);
        for (int i = 0; i < lines.tagCount(); i++) {
            NBTTagCompound line = lines.getCompoundTagAt(i);
            String source = sourceRevision(line);
            if (!source.isEmpty()) {
                if (source.equals(revision)) return;
                continue;
            }
            if (chapterId != null && chapterId.equals(QUEST_LINE.readId(line))) {
                LOG.info("Keeping the existing, independently installed Twist-Stuff chapter");
                return;
            }
            ordered.add(line);
        }
        if (bundle == null && ordered.size() == lines.tagCount()) return;

        Set<UUID> ids = new HashSet<>();
        for (int i = 0; i < additions.tagCount(); i++) {
            UUID id = QUEST.readId(additions.getCompoundTagAt(i));
            if (!ids.add(id)) throw new IllegalArgumentException("Duplicate Twist-Stuff quest " + id);
        }
        NBTTagList merged = new NBTTagList();
        for (int i = 0; i < quests.tagCount(); i++) {
            NBTTagCompound quest = quests.getCompoundTagAt(i);
            if (!sourceRevision(quest).isEmpty()) continue;
            UUID id = QUEST.readId(quest);
            if (ids.contains(id)) {
                LOG.warn("Skipping Twist-Stuff because quest {} already exists", id);
                return;
            }
            merged.appendTag(quest);
        }

        ordered
            .sort(Comparator.comparingInt(line -> line.hasKey("order") ? line.getInteger("order") : Integer.MAX_VALUE));
        if (chapter != null) {
            for (int i = 0; i < additions.tagCount(); i++) {
                merged.appendTag(markSource(additions.getCompoundTagAt(i), revision));
            }
            ordered.add(insertionIndex(ordered, bundle.getString("insertAfter")), markSource(chapter, revision));
        }

        // BQ orders chapters by the stored order field, not the physical order in the NBT list.
        NBTTagList mergedLines = new NBTTagList();
        for (int i = 0; i < ordered.size(); i++) {
            NBTTagCompound line = ordered.get(i);
            line.setInteger("order", i);
            mergedLines.appendTag(line);
        }
        database.setTag("questDatabase", merged);
        database.setTag("questLines", mergedLines);
        if (bundle != null) LOG.info("Loaded {} Twist-Stuff quests from {}", additions.tagCount(), revision);
    }

    private static int insertionIndex(List<NBTTagCompound> lines, String insertAfter) {
        if (insertAfter.isEmpty()) return 0;
        UUID anchor = UuidConverter.decodeUuid(insertAfter);
        for (int i = 0; i < lines.size(); i++) {
            if (QUEST_LINE.readId(lines.get(i))
                .equals(anchor)) return i + 1;
        }
        return lines.size();
    }

    private static String sourceRevision(NBTTagCompound entry) {
        NBTTagCompound properties = entry.getCompoundTag("properties");
        return properties.hasKey(DOMAIN, TAG_COMPOUND) ? properties.getCompoundTag(DOMAIN)
            .getString(REVISION) : "";
    }

    private static NBTTagCompound markSource(NBTTagCompound entry, String revision) {
        if (!entry.hasKey("properties", TAG_COMPOUND))
            throw new IllegalArgumentException("Missing Twist-Stuff properties");
        NBTTagCompound properties = entry.getCompoundTag("properties");
        NBTTagCompound source = properties.getCompoundTag(DOMAIN);
        source.setString(REVISION, revision);
        properties.setTag(DOMAIN, source);
        return entry;
    }
}
