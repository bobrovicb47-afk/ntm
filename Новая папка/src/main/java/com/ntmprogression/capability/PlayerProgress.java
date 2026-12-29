package com.ntmprogression.capability;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraftforge.common.util.Constants;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class PlayerProgress implements IPlayerProgress {
    private int skillPoints = 0;
    private final Set<String> completedQuests = new HashSet<>();
    private final Set<String> claimedQuests = new HashSet<>();
    private final Set<String> unlockedSkills = new HashSet<>();
    private final Map<String, Integer> taskProgress = new HashMap<>();

    private static String key(String questId, int taskIndex) {
        return questId + "#" + taskIndex;
    }

    @Override
    public int getSkillPoints() { return skillPoints; }

    @Override
    public void setSkillPoints(int points) { this.skillPoints = Math.max(0, points); }

    @Override
    public void addSkillPoints(int delta) { setSkillPoints(this.skillPoints + delta); }

    @Override
    public Set<String> getCompletedQuests() { return completedQuests; }

    @Override
    public Set<String> getClaimedQuests() { return claimedQuests; }

    @Override
    public Set<String> getUnlockedSkills() { return unlockedSkills; }

    @Override
    public boolean isQuestCompleted(String questId) { return completedQuests.contains(questId); }

    @Override
    public boolean isQuestClaimed(String questId) { return claimedQuests.contains(questId); }

    @Override
    public boolean isSkillUnlocked(String skillId) { return unlockedSkills.contains(skillId); }

    @Override
    public void markQuestCompleted(String questId) { completedQuests.add(questId); }

    @Override
    public void markQuestClaimed(String questId) {
        completedQuests.add(questId);
        claimedQuests.add(questId);
    }

    @Override
    public void unlockSkill(String skillId) { unlockedSkills.add(skillId); }

    @Override
    public int getTaskProgress(String questId, int taskIndex) {
        return taskProgress.getOrDefault(key(questId, taskIndex), 0);
    }

    @Override
    public void setTaskProgress(String questId, int taskIndex, int value) {
        taskProgress.put(key(questId, taskIndex), Math.max(0, value));
    }

    @Override
    public void addTaskProgress(String questId, int taskIndex, int delta) {
        setTaskProgress(questId, taskIndex, getTaskProgress(questId, taskIndex) + delta);
    }

    @Override
    public Map<String, Integer> getAllTaskProgress() { return taskProgress; }

    @Override
    public void resetAll() {
        skillPoints = 0;
        completedQuests.clear();
        claimedQuests.clear();
        unlockedSkills.clear();
        taskProgress.clear();
    }

    @Override
    public NBTTagCompound serializeNBT() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setInteger("SkillPoints", skillPoints);
        nbt.setTag("CompletedQuests", toStringList(completedQuests));
        nbt.setTag("ClaimedQuests", toStringList(claimedQuests));
        nbt.setTag("UnlockedSkills", toStringList(unlockedSkills));

        NBTTagCompound prog = new NBTTagCompound();
        for (Map.Entry<String, Integer> e : taskProgress.entrySet()) {
            prog.setInteger(e.getKey(), e.getValue());
        }
        nbt.setTag("TaskProgress", prog);
        return nbt;
    }

    @Override
    public void deserializeNBT(NBTTagCompound nbt) {
        resetAll();
        if (nbt == null) return;
        skillPoints = nbt.getInteger("SkillPoints");
        fromStringList(nbt.getTagList("CompletedQuests", Constants.NBT.TAG_STRING), completedQuests);
        fromStringList(nbt.getTagList("ClaimedQuests", Constants.NBT.TAG_STRING), claimedQuests);
        fromStringList(nbt.getTagList("UnlockedSkills", Constants.NBT.TAG_STRING), unlockedSkills);

        NBTTagCompound prog = nbt.getCompoundTag("TaskProgress");
        for (String k : prog.getKeySet()) {
            taskProgress.put(k, prog.getInteger(k));
        }
    }

    private static NBTTagList toStringList(Set<String> set) {
        NBTTagList list = new NBTTagList();
        for (String s : set) list.appendTag(new NBTTagString(s));
        return list;
    }

    private static void fromStringList(NBTTagList list, Set<String> out) {
        for (int i = 0; i < list.tagCount(); i++) {
            out.add(list.getStringTagAt(i));
        }
    }
}
