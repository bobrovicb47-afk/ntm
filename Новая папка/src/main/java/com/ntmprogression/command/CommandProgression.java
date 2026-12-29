package com.ntmprogression.command;

import com.ntmprogression.NTMProgression;
import com.ntmprogression.capability.CapabilityHandler;
import com.ntmprogression.capability.IPlayerProgress;
import com.ntmprogression.data.ProgressionRegistry;
import com.ntmprogression.handler.SkillEffectManager;
import com.ntmprogression.network.NetworkHandler;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

public class CommandProgression extends CommandBase {
    @Override
    public String getName() { return "ntmprog"; }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/ntmprog <status|reset|addsp|complete|reload>";
    }

    @Override
    public int getRequiredPermissionLevel() { return 0; }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length == 0 || "status".equalsIgnoreCase(args[0])) {
            EntityPlayerMP player = getCommandSenderAsPlayer(sender);
            IPlayerProgress cap = CapabilityHandler.get(player);
            if (cap != null) {
                sender.sendMessage(new TextComponentString(String.format(
                        "§6[NTM Progression] §fSP: §e%d §f| Quests: §a%d/%d §f| Skills: §b%d/%d",
                        cap.getSkillPoints(),
                        cap.getClaimedQuests().size(), ProgressionRegistry.getQuests().size(),
                        cap.getUnlockedSkills().size(), ProgressionRegistry.getSkills().size()
                )));
            }
            return;
        }

        if (!sender.canUseCommand(2, getName())) {
            throw new CommandException("You need OP permission (level 2) for this subcommand.");
        }

        String sub = args[0].toLowerCase();
        if ("reload".equals(sub)) {
            ProgressionRegistry.loadAll(NTMProgression.configDir);
            sender.sendMessage(new TextComponentString("§aReloaded NTM Progression JSON definitions."));
        } else if ("reset".equals(sub)) {
            EntityPlayerMP target = args.length >= 2 ? getPlayer(server, sender, args[1]) : getCommandSenderAsPlayer(sender);
            IPlayerProgress cap = CapabilityHandler.get(target);
            if (cap != null) {
                cap.resetAll();
                SkillEffectManager.applyAttributes(target);
                NetworkHandler.syncToPlayer(target);
                sender.sendMessage(new TextComponentString("§aReset progression for " + target.getName()));
            }
        } else if ("addsp".equals(sub) && args.length >= 2) {
            int amount = parseInt(args[1]);
            EntityPlayerMP target = args.length >= 3 ? getPlayer(server, sender, args[2]) : getCommandSenderAsPlayer(sender);
            IPlayerProgress cap = CapabilityHandler.get(target);
            if (cap != null) {
                cap.addSkillPoints(amount);
                NetworkHandler.syncToPlayer(target);
                sender.sendMessage(new TextComponentString("§aAdded " + amount + " SP to " + target.getName()));
            }
        } else if ("complete".equals(sub) && args.length >= 2) {
            String questId = args[1];
            EntityPlayerMP target = args.length >= 3 ? getPlayer(server, sender, args[2]) : getCommandSenderAsPlayer(sender);
            IPlayerProgress cap = CapabilityHandler.get(target);
            if (cap != null) {
                cap.markQuestCompleted(questId);
                NetworkHandler.syncToPlayer(target);
                sender.sendMessage(new TextComponentString("§aMarked quest '" + questId + "' completed for " + target.getName()));
            }
        } else {
            sender.sendMessage(new TextComponentString("§eUsage: " + getUsage(sender)));
        }
    }
}
