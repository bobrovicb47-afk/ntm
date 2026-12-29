package com.ntmprogression.network;

import com.ntmprogression.handler.QuestLogic;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketUnlockSkill implements IMessage {
    private String skillId;

    public PacketUnlockSkill() {}

    public PacketUnlockSkill(String skillId) {
        this.skillId = skillId;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.skillId = ByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeUTF8String(buf, this.skillId);
    }

    public static class Handler implements IMessageHandler<PacketUnlockSkill, IMessage> {
        @Override
        public IMessage onMessage(PacketUnlockSkill message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> QuestLogic.tryUnlockSkill(player, message.skillId));
            return null;
        }
    }
}
