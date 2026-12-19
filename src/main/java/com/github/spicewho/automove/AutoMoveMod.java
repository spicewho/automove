package com.github.spicewho.automove;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = "automove", name = "AutoMove", version = "1.0.0", clientSideOnly = true)
public final class AutoMoveMod {
    private static final Minecraft MC = Minecraft.getMinecraft();
    private final MovementController controller = new MovementController();
    private boolean previousEnabled = false;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        new AutoMoveConfig();
        MinecraftForge.EVENT_BUS.register(this);
        ClientCommandHandler.instance.registerCommand(new AutoMoveCommand(controller));
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (MC.thePlayer == null || MC.theWorld == null) {
            controller.stop();
            AutoMoveConfig.enabled = false;
            previousEnabled = false;
            return;
        }
        if (!AutoMoveConfig.enabled) {
            if (previousEnabled) controller.stop();
            previousEnabled = false;
            return;
        }
        if (!previousEnabled) {
            controller.setCenter(MC.thePlayer.posX, MC.thePlayer.posZ);
            controller.start();
        }
        previousEnabled = true;
        controller.tick();
        if (!controller.isRunning()) {
            AutoMoveConfig.enabled = false;
            previousEnabled = false;
        }
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (!AutoMoveConfig.enabled || MC.currentScreen != null) return;
        if (isPhysicalDown(MC.gameSettings.keyBindForward) ||
            isPhysicalDown(MC.gameSettings.keyBindBack) ||
            isPhysicalDown(MC.gameSettings.keyBindLeft) ||
            isPhysicalDown(MC.gameSettings.keyBindRight) ||
            isPhysicalDown(MC.gameSettings.keyBindJump)) {
            AutoMoveConfig.enabled = false;
            controller.stop();
            previousEnabled = false;
            if (MC.thePlayer != null) MC.thePlayer.addChatMessage(new ChatComponentText("§e[AutoMove] Manual control detected; stopped."));
        }
    }

    private static boolean isPhysicalDown(KeyBinding binding) {
        int code = binding.getKeyCode();
        return code >= 0 && Keyboard.isKeyDown(code);
    }
}
