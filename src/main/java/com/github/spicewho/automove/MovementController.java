package com.github.spicewho.automove;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.BlockPos;
import java.util.Random;

/**
 * Uses regular movement key states, never teleportation, velocity changes, or packet edits.
 * Steering is relative to the current camera and does not generate mouse deltas.
 */
public final class MovementController {
    private final Minecraft mc = Minecraft.getMinecraft();
    private final Random random = new Random();
    private double centerX, centerZ;
    private boolean running;
    private int ticks, nextJumpTick, jumpReleaseTick, turnTick;
    private float steeringBias;

    public void setCenter(double x, double z) {
        centerX = Math.floor(x) + 0.5;
        centerZ = Math.floor(z) + 0.5;
    }

    public void start() {
        running = true;
        ticks = 0;
        turnTick = 0;
        jumpReleaseTick = 0;
        steeringBias = 0f;
        scheduleJump();
    }

    public boolean isRunning() { return running; }

    public void stop() {
        running = false;
        releaseAll();
    }

    public void tick() {
        if (!running || mc.thePlayer == null || mc.theWorld == null) {
            stop();
            return;
        }
        if (mc.currentScreen != null) {
            releaseAll();
            return;
        }
        ticks++;
        if (AutoMoveConfig.returnAboveY && mc.thePlayer.posY >= AutoMoveConfig.returnY) {
            returnToCenter();
            return;
        }
        final double r = Math.max(2, AutoMoveConfig.radius);
        final double dx = mc.thePlayer.posX - centerX;
        final double dz = mc.thePlayer.posZ - centerZ;
        final boolean edge = Math.abs(dx) > r - 2.0 || Math.abs(dz) > r - 2.0;
        final boolean outside = Math.abs(dx) > r - 0.7 || Math.abs(dz) > r - 0.7;

        if (!hasFloor(mc.thePlayer.posX, mc.thePlayer.posZ)) {
            releaseAll();
            return;
        }

        if (ticks >= turnTick) {
            steeringBias = (random.nextFloat() * 2f - 1f);
            turnTick = ticks + 35 + random.nextInt(50);
        }
        double targetX = centerX + steeringBias * r * 0.45;
        double targetZ = centerZ;
        if (edge) {
            targetX = centerX - dx * 0.55;
            targetZ = centerZ - dz * 0.55;
        }

        double vx = targetX - mc.thePlayer.posX;
        double vz = targetZ - mc.thePlayer.posZ;
        double yaw = Math.toRadians(mc.thePlayer.rotationYaw);
        double forwardX = -Math.sin(yaw), forwardZ = Math.cos(yaw);
        double sideX = -Math.cos(yaw), sideZ = -Math.sin(yaw);
        double forwardDot = vx * forwardX + vz * forwardZ;
        double sideDot = vx * sideX + vz * sideZ;

        boolean forward = !outside && (!edge || forwardDot > 0);
        boolean left = sideDot < -1.0 && (edge || ticks % 32 < 10);
        boolean right = sideDot > 1.0 && (edge || ticks % 32 < 10);
        if (outside) {
            forward = forwardDot > 0.5;
            left = sideDot < -0.5;
            right = sideDot > 0.5;
        }
        double stepX = forwardX * (forward ? 0.55 : 0) + sideX * ((right ? 0.55 : 0) - (left ? 0.55 : 0));
        double stepZ = forwardZ * (forward ? 0.55 : 0) + sideZ * ((right ? 0.55 : 0) - (left ? 0.55 : 0));
        if (!hasFloor(mc.thePlayer.posX + stepX, mc.thePlayer.posZ + stepZ)) {
            forward = left = right = false;
        }
        set(mc.gameSettings.keyBindForward, forward);
        set(mc.gameSettings.keyBindBack, false);
        set(mc.gameSettings.keyBindLeft, left);
        set(mc.gameSettings.keyBindRight, right);

        boolean jump = false;
        if (AutoMoveConfig.jumping && ticks >= nextJumpTick && mc.thePlayer.onGround && !edge && forward) {
            jump = true;
            jumpReleaseTick = ticks + 2;
            scheduleJump();
        }
        if (ticks < jumpReleaseTick) jump = true;
        set(mc.gameSettings.keyBindJump, jump);
    }

    private void returnToCenter() {
        double dx = centerX - mc.thePlayer.posX;
        double dz = centerZ - mc.thePlayer.posZ;
        double yaw = Math.toRadians(mc.thePlayer.rotationYaw);
        double forward = -Math.sin(yaw) * dx + Math.cos(yaw) * dz;
        double left = Math.cos(yaw) * dx + Math.sin(yaw) * dz;
        boolean moving = Math.hypot(dx, dz) > 0.25;
        double threshold = Math.max(0.1, Math.max(Math.abs(forward), Math.abs(left)) * 0.4);
        set(mc.gameSettings.keyBindForward, moving && forward > threshold);
        set(mc.gameSettings.keyBindBack, moving && forward < -threshold);
        set(mc.gameSettings.keyBindLeft, moving && left > threshold);
        set(mc.gameSettings.keyBindRight, moving && left < -threshold);
        set(mc.gameSettings.keyBindJump, false);
        jumpReleaseTick = 0;
        scheduleJump();
    }

    private void scheduleJump() {
        float seconds = Math.max(1f, AutoMoveConfig.jumpInterval);
        float jitter = Math.max(0f, AutoMoveConfig.jumpRandomness);
        nextJumpTick = ticks + Math.max(5, Math.round((seconds + (random.nextFloat() * 2f - 1f) * jitter) * 20f));
    }

    private boolean hasFloor(double x, double z) {
        if (mc.thePlayer == null || mc.theWorld == null) return false;
        double feet = mc.thePlayer.getEntityBoundingBox().minY;
        BlockPos pos = new BlockPos(Math.floor(x), Math.floor(feet - 0.15), Math.floor(z));
        return mc.theWorld.getBlockState(pos).getBlock().getMaterial().isSolid();
    }

    private void releaseAll() {
        if (mc.gameSettings == null) return;
        set(mc.gameSettings.keyBindForward, false);
        set(mc.gameSettings.keyBindBack, false);
        set(mc.gameSettings.keyBindLeft, false);
        set(mc.gameSettings.keyBindRight, false);
        set(mc.gameSettings.keyBindJump, false);
    }

    private static void set(KeyBinding key, boolean pressed) {
        KeyBinding.setKeyBindState(key.getKeyCode(), pressed);
    }
}
