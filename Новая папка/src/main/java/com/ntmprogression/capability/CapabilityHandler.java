package com.ntmprogression.capability;

import com.ntmprogression.NTMProgression;
import com.ntmprogression.handler.SkillEffectManager;
import com.ntmprogression.network.NetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class CapabilityHandler {
    public static final ResourceLocation PROGRESS_ID = new ResourceLocation(NTMProgression.MODID, "progress");

    public static IPlayerProgress get(EntityPlayer player) {
        return player.getCapability(ProgressProvider.PROGRESS_CAP, null);
    }

    @SubscribeEvent
    public void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof EntityPlayer) {
            event.addCapability(PROGRESS_ID, new ProgressProvider());
        }
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        IPlayerProgress oldCap = get(event.getOriginal());
        IPlayerProgress newCap = get(event.getEntityPlayer());
        if (oldCap != null && newCap != null) {
            newCap.deserializeNBT(oldCap.serializeNBT());
        }
        if (event.getEntityPlayer() instanceof EntityPlayerMP) {
            SkillEffectManager.applyAttributes((EntityPlayerMP) event.getEntityPlayer());
            NetworkHandler.syncToPlayer((EntityPlayerMP) event.getEntityPlayer());
        }
    }
}
