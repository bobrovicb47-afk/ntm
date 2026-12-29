package com.ntmprogression.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.ntmprogression.NTMProgression;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

public class ProgressionRegistry {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String, QuestDefinition> QUESTS = new LinkedHashMap<>();
    private static final Map<String, SkillDefinition> SKILLS = new LinkedHashMap<>();

    public static void loadAll(File configDir) {
        if (!configDir.exists() && !configDir.mkdirs()) {
            NTMProgression.logger.warn("Could not create config dir: {}", configDir);
        }

        File questsFile = new File(configDir, "quests.json");
        File skillsFile = new File(configDir, "skills.json");

        copyDefaultIfMissing(questsFile, "/assets/ntmprogression/progression/quests.json");
        copyDefaultIfMissing(skillsFile, "/assets/ntmprogression/progression/skills.json");

        QUESTS.clear();
        SKILLS.clear();

        loadQuests(questsFile);
        loadSkills(skillsFile);
        NTMProgression.logger.info("Loaded {} quests and {} skills.", QUESTS.size(), SKILLS.size());
    }

    private static void copyDefaultIfMissing(File target, String resourcePath) {
        if (target.exists()) return;
        try (InputStream in = ProgressionRegistry.class.getResourceAsStream(resourcePath)) {
            if (in != null) {
                Files.copy(in, target.toPath());
            } else {
                NTMProgression.logger.error("Missing embedded default resource: {}", resourcePath);
            }
        } catch (IOException e) {
            NTMProgression.logger.error("Failed to copy default resource " + resourcePath, e);
        }
    }

    private static void loadQuests(File file) {
        if (!file.exists()) return;
        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            Type listType = new TypeToken<List<QuestDefinition>>() {}.getType();
            List<QuestDefinition> list = GSON.fromJson(reader, listType);
            if (list != null) {
                for (QuestDefinition q : list) {
                    if (q != null && q.id != null && !q.id.isEmpty()) {
                        QUESTS.put(q.id, q);
                    }
                }
            }
        } catch (Exception e) {
            NTMProgression.logger.error("Failed to parse quests.json", e);
        }
    }

    private static void loadSkills(File file) {
        if (!file.exists()) return;
        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            Type listType = new TypeToken<List<SkillDefinition>>() {}.getType();
            List<SkillDefinition> list = GSON.fromJson(reader, listType);
            if (list != null) {
                for (SkillDefinition s : list) {
                    if (s != null && s.id != null && !s.id.isEmpty()) {
                        SKILLS.put(s.id, s);
                    }
                }
            }
        } catch (Exception e) {
            NTMProgression.logger.error("Failed to parse skills.json", e);
        }
    }

    public static Collection<QuestDefinition> getQuests() { return QUESTS.values(); }
    public static QuestDefinition getQuest(String id) { return QUESTS.get(id); }

    public static Collection<SkillDefinition> getSkills() { return SKILLS.values(); }
    public static SkillDefinition getSkill(String id) { return SKILLS.get(id); }
}
