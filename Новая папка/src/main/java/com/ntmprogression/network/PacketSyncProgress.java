package com.ntmprogression.network;

import com.ntmprogression.capability.CapabilityHandler;
import com.ntmprogression.capability.IPlayerProgress;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketSyncProgress implements IMessage {
    private NBTTagCompound data;

    public PacketSyncProgress() {}

    public PacketSyncProgress(NBTTagCompound data) {
        this.data = data;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.data = ByteBufUtils.readTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeTag(buf, this.data);
    }

    public static class Handler implements IMessageHandler<PacketSyncProgress, IMessage> {
        @Override
        public IMessage onMessage(PacketSyncProgress message, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                EntityPlayer player = Minecraft.getMinecraft().player;
                if (player != null) {
                    IPlayerProgress cap = CapabilityHandler.get(player);
                    if (cap != null) {
                        cap.deserializeNBT(message.data);
                    }
                }
            });
            return null;
        }
    }
}
