package com.ntmprogression.capability;

import net.minecraft.nbt.NBTTagCompound;

import java.util.Map;
import java.util.Set;

public interface IPlayerProgress {
    int getSkillPoints();
    void setSkillPoints(int points);
    void addSkillPoints(int delta);

    Set<String> getCompletedQuests();
    Set<String> getClaimedQuests();
    Set<String> getUnlockedSkills();

    boolean isQuestCompleted(String questId);
    boolean isQuestClaimed(String questId);
    boolean isSkillUnlocked(String skillId);

    void markQuestCompleted(String questId);
    void markQuestClaimed(String questId);
    void unlockSkill(String skillId);

    int getTaskProgress(String questId, int taskIndex);
    void setTaskProgress(String questId, int taskIndex, int value);
    void addTaskProgress(String questId, int taskIndex, int delta);
    Map<String, Integer> getAllTaskProgress();

    void resetAll();

    NBTTagCompound serializeNBT();
    void deserializeNBT(NBTTagCompound nbt);
}
