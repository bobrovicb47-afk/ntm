package com.ntmprogression.network;

import com.ntmprogression.NTMProgression;
import com.ntmprogression.capability.CapabilityHandler;
import com.ntmprogression.capability.IPlayerProgress;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class NetworkHandler {
    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(NTMProgression.MODID);
    private static int packetId = 0;

    public static void init() {
        CHANNEL.registerMessage(PacketSyncProgress.Handler.class, PacketSyncProgress.class, packetId++, Side.CLIENT);
        CHANNEL.registerMessage(PacketClaimQuest.Handler.class, PacketClaimQuest.class, packetId++, Side.SERVER);
        CHANNEL.registerMessage(PacketUnlockSkill.Handler.class, PacketUnlockSkill.class, packetId++, Side.SERVER);
    }

    public static void syncToPlayer(EntityPlayerMP player) {
        IPlayerProgress cap = CapabilityHandler.get(player);
        if (cap != null) {
            CHANNEL.sendTo(new PacketSyncProgress(cap.serializeNBT()), player);
        }
    }
}
