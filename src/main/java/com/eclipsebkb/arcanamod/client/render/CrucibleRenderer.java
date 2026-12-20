package com.eclipsebkb.arcanamod.client.render;

import com.eclipsebkb.arcanamod.block.entity.CrucibleBlockEntity;
import com.eclipsebkb.arcanamod.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Draws the ingots lying in the bottom of the crucible: silver on the bottom of the pile, iron on top. */
public class CrucibleRenderer implements BlockEntityRenderer<CrucibleBlockEntity> {
    /** Where each ingot lies, as x, z and turn in degrees, in placement order. */
    private static final float[][] SPOTS = {
            {0.42f, 0.44f, 20}, {0.58f, 0.56f, -35}, {0.56f, 0.40f, 70}, {0.44f, 0.60f, 110},
            {0.50f, 0.50f, 5}, {0.40f, 0.50f, -80}, {0.60f, 0.48f, 145}, {0.50f, 0.42f, 55},
    };

    private final ItemRenderer items;

    public CrucibleRenderer(BlockEntityRendererProvider.Context ctx) {
        this.items = ctx.getItemRenderer();
    }

    @Override
    public void render(CrucibleBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        int silver = be.getSilver();
        int total = Math.min(SPOTS.length * 2, silver + be.getIron());
        ItemStack silverStack = new ItemStack(ModItems.SILVER_INGOT.get());
        ItemStack ironStack = new ItemStack(Items.IRON_INGOT);
        for (int i = 0; i < total; i++) {
            float[] spot = SPOTS[i % SPOTS.length];
            float layer = i / SPOTS.length;
            pose.pushPose();
            pose.translate(spot[0], 4.2f / 16f + i * 0.004f + layer * 0.06f, spot[1]);
            pose.mulPose(Axis.YP.rotationDegrees(spot[2]));
            pose.mulPose(Axis.XP.rotationDegrees(90));
            pose.scale(0.4f, 0.4f, 0.4f);
            items.renderStatic(i < silver ? silverStack : ironStack, ItemDisplayContext.FIXED, light, overlay, pose, buffers,
                    be.getLevel(), (int) be.getBlockPos().asLong() + i);
            pose.popPose();
        }
    }
}
