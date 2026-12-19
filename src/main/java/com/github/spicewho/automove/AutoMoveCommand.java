package com.github.spicewho.automove;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.client.Minecraft;
import java.util.Collections;
import java.util.List;

public final class AutoMoveCommand extends CommandBase {
    private final MovementController controller;
    public AutoMoveCommand(MovementController controller) { this.controller = controller; }

    @Override public String getCommandName() { return "automove"; }
    @Override public String getCommandUsage(ICommandSender sender) { return "/automove <start|stop|center|status>"; }
    @Override public int getRequiredPermissionLevel() { return 0; }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;
        if (args.length == 0) {
            sender.addChatMessage(new ChatComponentText("§e" + getCommandUsage(sender)));
            return;
        }
        switch (args[0].toLowerCase(java.util.Locale.ROOT)) {
            case "start":
                controller.setCenter(mc.thePlayer.posX, mc.thePlayer.posZ);
                AutoMoveConfig.enabled = true;
                sender.addChatMessage(new ChatComponentText("§a[AutoMove] Enabled at current center."));
                break;
            case "stop":
                AutoMoveConfig.enabled = false;
                controller.stop();
                sender.addChatMessage(new ChatComponentText("§e[AutoMove] Stopped."));
                break;
            case "center":
                controller.setCenter(mc.thePlayer.posX, mc.thePlayer.posZ);
                sender.addChatMessage(new ChatComponentText("§a[AutoMove] Center set to current block."));
                break;
            case "status":
                sender.addChatMessage(new ChatComponentText("§e[AutoMove] " + (AutoMoveConfig.enabled ? "enabled" : "disabled") +
                    ", radius " + AutoMoveConfig.radius + " blocks."));
                break;
            default:
                sender.addChatMessage(new ChatComponentText("§e" + getCommandUsage(sender)));
        }
    }

    @Override public List<String> addTabCompletionOptions(ICommandSender sender, String[] args, BlockPos pos) {
        return args.length == 1 ? getListOfStringsMatchingLastWord(args, "start", "stop", "center", "status") : Collections.<String>emptyList();
    }
}
