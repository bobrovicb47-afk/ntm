package com.ntmprogression.handler;

import com.ntmprogression.capability.CapabilityHandler;
import com.ntmprogression.capability.IPlayerProgress;
import com.ntmprogression.data.ProgressionRegistry;
import com.ntmprogression.data.QuestDefinition;
import com.ntmprogression.data.SkillDefinition;
import com.ntmprogression.network.NetworkHandler;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class GameplayEventHandler {

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            EntityPlayerMP mp = (EntityPlayerMP) event.player;
            SkillEffectManager.applyAttributes(mp);
            QuestLogic.evaluateAllQuests(mp);
            NetworkHandler.syncToPlayer(mp);
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP mp = (EntityPlayerMP) event.player;
        if (mp.ticksExisted % 40 == 0) {
            QuestLogic.evaluateAllQuests(mp);
        }
        if (mp.ticksExisted % 100 == 0) {
            SkillEffectManager.applyPeriodicAuras(mp);
        }
    }

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        EntityPlayer player = event.getPlayer();
        if (!(player instanceof EntityPlayerMP)) return;
        EntityPlayerMP mp = (EntityPlayerMP) player;
        IPlayerProgress cap = CapabilityHandler.get(mp);
        if (cap == null) return;

        Block block = event.getState().getBlock();
        ResourceLocation rl = block.getRegistryName();
        String id = rl != null ? rl.toString() : "";

        // Scavenger bonus XP on ore mining
        if (id.contains("ore")) {
            for (SkillDefinition s : ProgressionRegistry.getSkills()) {
                if ("ORE_BONUS_XP".equalsIgnoreCase(s.effectType) && cap.isSkillUnlocked(s.id)) {
                    event.setExpToDrop(event.getExpToDrop() + (int) s.effectValue);
                }
            }
        }

        boolean changed = false;
        for (QuestDefinition q : ProgressionRegistry.getQuests()) {
            if (cap.isQuestClaimed(q.id) || !QuestLogic.prereqsMet(cap, q)) continue;
            for (int i = 0; i < q.tasks.size(); i++) {
                QuestDefinition.TaskDef t = q.tasks.get(i);
                if ("BLOCK_MINE".equalsIgnoreCase(t.type) && id.equalsIgnoreCase(t.target)) {
                    int cur = cap.getTaskProgress(q.id, i);
                    if (cur < t.amount) {
                        cap.setTaskProgress(q.id, i, cur + 1);
                        changed = true;
                    }
                }
            }
        }
        if (changed) QuestLogic.evaluateAllQuests(mp);
    }

    @SubscribeEvent
    public void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP mp = (EntityPlayerMP) event.player;
        IPlayerProgress cap = CapabilityHandler.get(mp);
        if (cap == null) return;

        ItemStack crafted = event.crafting;
        boolean changed = false;
        for (QuestDefinition q : ProgressionRegistry.getQuests()) {
            if (cap.isQuestClaimed(q.id) || !QuestLogic.prereqsMet(cap, q)) continue;
            for (int i = 0; i < q.tasks.size(); i++) {
                QuestDefinition.TaskDef t = q.tasks.get(i);
                if ("ITEM_CRAFT".equalsIgnoreCase(t.type) && QuestLogic.matchesItemTarget(crafted, t.target)) {
                    int cur = cap.getTaskProgress(q.id, i);
                    if (cur < t.amount) {
                        cap.setTaskProgress(q.id, i, Math.min(t.amount, cur + crafted.getCount()));
                        changed = true;
                    }
                }
            }
        }
        if (changed) QuestLogic.evaluateAllQuests(mp);
    }

    @SubscribeEvent
    public void onEntityKill(LivingDeathEvent event) {
        if (!(event.getSource().getTrueSource() instanceof EntityPlayerMP)) return;
        EntityPlayerMP mp = (EntityPlayerMP) event.getSource().getTrueSource();
        IPlayerProgress cap = CapabilityHandler.get(mp);
        if (cap == null) return;

        ResourceLocation rl = EntityList.getKey(event.getEntityLiving());
        String entityId = rl != null ? rl.toString() : "";

        boolean changed = false;
        for (QuestDefinition q : ProgressionRegistry.getQuests()) {
            if (cap.isQuestClaimed(q.id) || !QuestLogic.prereqsMet(cap, q)) continue;
            for (int i = 0; i < q.tasks.size(); i++) {
                QuestDefinition.TaskDef t = q.tasks.get(i);
                if ("ENTITY_KILL".equalsIgnoreCase(t.type) && entityId.equalsIgnoreCase(t.target)) {
                    int cur = cap.getTaskProgress(q.id, i);
                    if (cur < t.amount) {
                        cap.setTaskProgress(q.id, i, cur + 1);
                        changed = true;
                    }
                }
            }
        }
        if (changed) QuestLogic.evaluateAllQuests(mp);
    }

    @SubscribeEvent
    public void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP mp = (EntityPlayerMP) event.player;
        IPlayerProgress cap = CapabilityHandler.get(mp);
        if (cap == null) return;

        String dim = String.valueOf(event.toDim);
        boolean changed = false;
        for (QuestDefinition q : ProgressionRegistry.getQuests()) {
            if (cap.isQuestClaimed(q.id) || !QuestLogic.prereqsMet(cap, q)) continue;
            for (int i = 0; i < q.tasks.size(); i++) {
                QuestDefinition.TaskDef t = q.tasks.get(i);
                if ("DIMENSION_VISIT".equalsIgnoreCase(t.type) && dim.equalsIgnoreCase(t.target)) {
                    cap.setTaskProgress(q.id, i, t.amount);
                    changed = true;
                }
            }
        }
        if (changed) QuestLogic.evaluateAllQuests(mp);
    }
}
