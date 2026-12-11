package org.mods.gd656motionhud.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.mods.gd656motionhud.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ForgeGui.class)
public class ForgeGuiMixin {
    @Unique
    private double gD656MotionHUD$hudOffsetX = 0.0D;
    @Unique
    private double gD656MotionHUD$hudOffsetY = 0.0D;
    @Unique
    private float gD656MotionHUD$lastYaw = 0.0F;
    @Unique
    private float gD656MotionHUD$lastPitch = 0.0F;
    @Unique
    private boolean gD656MotionHUD$hasLastAngles = false;
    @Unique
    private long gD656MotionHUD$lastRenderTime = 0L;

    @Inject(method = "render", at = @At("HEAD"))
    private void injectRenderHead(GuiGraphics guiGraphics, float partialTick, CallbackInfo ci) {
        PoseStack poseStack = guiGraphics.pose();
        gD656MotionHUD$updateHudOffset(partialTick);
        gD656MotionHUD$applyHudOffset(poseStack);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void injectRenderTail(GuiGraphics guiGraphics, float partialTick, CallbackInfo ci) {
        PoseStack poseStack = guiGraphics.pose();
        poseStack.popPose();
    }

    @Unique
    private void gD656MotionHUD$updateHudOffset(float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            gD656MotionHUD$hasLastAngles = false;
            gD656MotionHUD$hudOffsetX = 0.0D;
            gD656MotionHUD$hudOffsetY = 0.0D;
            gD656MotionHUD$lastRenderTime = 0L;
            return;
        }

        Camera camera = minecraft.gameRenderer.getMainCamera();
        float currentYaw = camera.getYRot();
        float currentPitch = camera.getXRot();
        if (!gD656MotionHUD$hasLastAngles) {
            gD656MotionHUD$lastYaw = currentYaw;
            gD656MotionHUD$lastPitch = currentPitch;
            gD656MotionHUD$hasLastAngles = true;
            gD656MotionHUD$lastRenderTime = net.minecraft.Util.getMillis();
            return;
        }

        float yawDelta = Mth.wrapDegrees(currentYaw - gD656MotionHUD$lastYaw);
        float pitchDelta = currentPitch - gD656MotionHUD$lastPitch;
        
        long currentTime = net.minecraft.Util.getMillis();
        if (gD656MotionHUD$lastRenderTime == 0L) {
            gD656MotionHUD$lastRenderTime = currentTime;
        }
        double deltaMillis = Math.max(1.0, currentTime - gD656MotionHUD$lastRenderTime);
        gD656MotionHUD$lastRenderTime = currentTime;
        
        // Convert milliseconds to ticks scale (50ms per tick) to maintain config compatibility
        double frameScale = deltaMillis / 50.0;

        gD656MotionHUD$hudOffsetX -= yawDelta * Config.sensitivity;
        gD656MotionHUD$hudOffsetY -= pitchDelta * Config.sensitivity;

        // Use frame-time damping to keep motion smooth under variable FPS.
        double frameDamping = Math.pow(Math.max(0.0F, Math.min(0.9999F, Config.damping)), frameScale);
        gD656MotionHUD$hudOffsetX *= frameDamping;
        gD656MotionHUD$hudOffsetY *= frameDamping;

        gD656MotionHUD$hudOffsetX = Math.max(-Config.maxOffset, Math.min(Config.maxOffset, gD656MotionHUD$hudOffsetX));
        gD656MotionHUD$hudOffsetY = Math.max(-Config.maxOffset, Math.min(Config.maxOffset, gD656MotionHUD$hudOffsetY));

        gD656MotionHUD$lastYaw = currentYaw;
        gD656MotionHUD$lastPitch = currentPitch;
    }

    @Unique
    private void gD656MotionHUD$applyHudOffset(PoseStack poseStack) {
        poseStack.pushPose();
        Minecraft minecraft = Minecraft.getInstance();
        double guiScale = minecraft.getWindow() == null ? 1.0D : Math.max(1.0D, minecraft.getWindow().getGuiScale());
        double quantum = 1.0D / guiScale;
        double snappedX = Math.rint(gD656MotionHUD$hudOffsetX / quantum) * quantum;
        double snappedY = Math.rint(gD656MotionHUD$hudOffsetY / quantum) * quantum;
        poseStack.translate(snappedX, snappedY, 0.0D);
    }
}
