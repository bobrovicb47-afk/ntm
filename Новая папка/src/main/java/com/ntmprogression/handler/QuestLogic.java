package com.ntmprogression.handler;

import com.ntmprogression.capability.CapabilityHandler;
import com.ntmprogression.capability.IPlayerProgress;
import com.ntmprogression.data.ProgressionRegistry;
import com.ntmprogression.data.QuestDefinition;
import com.ntmprogression.data.SkillDefinition;
import com.ntmprogression.network.NetworkHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.oredict.OreDictionary;

public class QuestLogic {

    public static boolean prereqsMet(IPlayerProgress cap, QuestDefinition q) {
        for (String pre : q.prerequisites) {
            if (!cap.isQuestClaimed(pre)) return false;
        }
        return true;
    }

    public static boolean skillPrereqsMet(IPlayerProgress cap, SkillDefinition s) {
        for (String pre : s.prerequisites) {
            if (!cap.isSkillUnlocked(pre)) return false;
        }
        return true;
    }

    public static boolean matchesItemTarget(ItemStack stack, String target) {
        if (stack.isEmpty() || target == null || target.isEmpty()) return false;
        if (target.startsWith("ore:")) {
            String oreName = target.substring(4);
            int[] ids = OreDictionary.getOreIDs(stack);
            int targetId = OreDictionary.getOreID(oreName);
            for (int id : ids) {
                if (id == targetId) return true;
            }
            return false;
        }
        ResourceLocation rl = stack.getItem().getRegistryName();
        return rl != null && rl.toString().equalsIgnoreCase(target);
    }

    public static int countInventoryMatches(EntityPlayer player, String target) {
        int count = 0;
        for (ItemStack stack : player.inventory.mainInventory) {
            if (matchesItemTarget(stack, target)) count += stack.getCount();
        }
        return count;
    }

    public static void evaluateAllQuests(EntityPlayerMP player) {
        IPlayerProgress cap = CapabilityHandler.get(player);
        if (cap == null) return;
        boolean changed = false;

        for (QuestDefinition q : ProgressionRegistry.getQuests()) {
            if (cap.isQuestClaimed(q.id) || !prereqsMet(cap, q)) continue;

            boolean allDone = true;
            for (int i = 0; i < q.tasks.size(); i++) {
                QuestDefinition.TaskDef t = q.tasks.get(i);
                int current = cap.getTaskProgress(q.id, i);

                if ("ITEM_HAVE".equalsIgnoreCase(t.type)) {
                    int found = Math.min(t.amount, countInventoryMatches(player, t.target));
                    if (found != current) {
                        cap.setTaskProgress(q.id, i, found);
                        current = found;
                        changed = true;
                    }
                } else if ("EXPERIENCE_LEVEL".equalsIgnoreCase(t.type)) {
                    int lvl = Math.min(t.amount, player.experienceLevel);
                    if (lvl > current) {
                        cap.setTaskProgress(q.id, i, lvl);
                        current = lvl;
                        changed = true;
                    }
                }

                if (current < t.amount) allDone = false;
            }

            if (allDone && !cap.isQuestCompleted(q.id)) {
                cap.markQuestCompleted(q.id);
                changed = true;
                player.sendMessage(new TextComponentTranslation("ntmprog.msg.quest_completed", q.title));
                player.world.playSound(null, player.posX, player.posY, player.posZ,
                        SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.7F, 1.2F);
            }
        }

        if (changed) {
            NetworkHandler.syncToPlayer(player);
        }
    }

    public static void tryClaimQuest(EntityPlayerMP player, String questId) {
        QuestDefinition q = ProgressionRegistry.getQuest(questId);
        IPlayerProgress cap = CapabilityHandler.get(player);
        if (q == null || cap == null) return;

        evaluateAllQuests(player);
        if (cap.isQuestClaimed(questId) || !cap.isQuestCompleted(questId) || !prereqsMet(cap, q)) {
            return;
        }

        // Consume items if requested
        for (QuestDefinition.TaskDef t : q.tasks) {
            if ("ITEM_HAVE".equalsIgnoreCase(t.type) && t.consume) {
                int remaining = t.amount;
                for (int slot = 0; slot < player.inventory.mainInventory.size() && remaining > 0; slot++) {
                    ItemStack stack = player.inventory.mainInventory.get(slot);
                    if (matchesItemTarget(stack, t.target)) {
                        int take = Math.min(remaining, stack.getCount());
                        stack.shrink(take);
                        remaining -= take;
                    }
                }
            }
        }

        cap.markQuestClaimed(questId);
        cap.addSkillPoints(q.rewards.skillPoints);
        if (q.rewards.xpLevels > 0) {
            player.addExperienceLevel(q.rewards.xpLevels);
        }
        for (QuestDefinition.ItemReward r : q.rewards.items) {
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(r.item));
            if (item != null) {
                ItemStack rewardStack = new ItemStack(item, Math.max(1, r.count), r.meta);
                if (!player.inventory.addItemStackToInventory(rewardStack)) {
                    player.dropItem(rewardStack, false);
                }
            }
        }

        player.sendMessage(new TextComponentTranslation("ntmprog.msg.quest_claimed", q.title, q.rewards.skillPoints));
        player.world.playSound(null, player.posX, player.posY, player.posZ,
                SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.8F, 1.0F);
        evaluateAllQuests(player);
        NetworkHandler.syncToPlayer(player);
    }

    public static void tryUnlockSkill(EntityPlayerMP player, String skillId) {
        SkillDefinition s = ProgressionRegistry.getSkill(skillId);
        IPlayerProgress cap = CapabilityHandler.get(player);
        if (s == null || cap == null || cap.isSkillUnlocked(skillId)) return;

        if (!skillPrereqsMet(cap, s)) {
            player.sendMessage(new TextComponentTranslation("ntmprog.msg.prereq_missing"));
            return;
        }
        if (cap.getSkillPoints() < s.cost) {
            player.sendMessage(new TextComponentTranslation("ntmprog.msg.not_enough_sp"));
            return;
        }

        cap.addSkillPoints(-s.cost);
        cap.unlockSkill(skillId);
        SkillEffectManager.applyAttributes(player);
        player.sendMessage(new TextComponentTranslation("ntmprog.msg.skill_unlocked", s.title));
        player.world.playSound(null, player.posX, player.posY, player.posZ,
                SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.6F, 1.4F);
        NetworkHandler.syncToPlayer(player);
    }
}
