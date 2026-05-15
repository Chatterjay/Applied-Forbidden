package org.chatterjay.applied_forbidden.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import org.chatterjay.applied_forbidden.block.entity.AutomatedPedestalBlockEntity;

public class AutomatedPedestalRenderer implements BlockEntityRenderer<AutomatedPedestalBlockEntity> {

    public AutomatedPedestalRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(AutomatedPedestalBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        var stack = be.getStack();
        if (stack.isEmpty()) return;

        poseStack.pushPose();
        poseStack.translate(0.5, be.getItemHeight() / 100.0, 0.5);
        poseStack.mulPose(Axis.YP.rotation(be.getItemHover(partialTick)));
        poseStack.scale(0.5f, 0.5f, 0.5f);

        Minecraft.getInstance().getItemRenderer().renderStatic(
                stack, ItemDisplayContext.FIXED, packedLight, packedOverlay,
                poseStack, bufferSource, be.getLevel(), 0
        );

        poseStack.popPose();
    }
}
