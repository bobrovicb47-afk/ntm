package com.ntmprogression.network;

import com.ntmprogression.handler.QuestLogic;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketClaimQuest implements IMessage {
    private String questId;

    public PacketClaimQuest() {}

    public PacketClaimQuest(String questId) {
        this.questId = questId;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.questId = ByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeUTF8String(buf, this.questId);
    }

    public static class Handler implements IMessageHandler<PacketClaimQuest, IMessage> {
        @Override
        public IMessage onMessage(PacketClaimQuest message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> QuestLogic.tryClaimQuest(player, message.questId));
            return null;
        }
    }
}
