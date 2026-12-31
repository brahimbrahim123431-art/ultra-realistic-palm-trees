package com.ultrapalms.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ultrapalms.FruitBlock;
import com.ultrapalms.FruitBlockEntity;
import com.ultrapalms.Species;
import com.ultrapalms.UltraPalms;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class FruitRenderer implements BlockEntityRenderer<FruitBlockEntity> {
    private static final ResourceLocation SKIN =
            ResourceLocation.fromNamespaceAndPath(UltraPalms.MODID, "textures/entity/fruit_skin.png");

    public FruitRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(FruitBlockEntity fruit, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Level level = fruit.getLevel();
        BlockState state = fruit.getBlockState();
        if (level == null || !(state.getBlock() instanceof FruitBlock block)) {
            return;
        }
        int age = state.getValue(FruitBlock.AGE);
        Direction facing = state.getValue(FruitBlock.FACING);
        Vec3 out = new Vec3(facing.getStepX(), 0, facing.getStepZ());
        float time = Mesh.time(level, fruit.getBlockPos(), partialTick);
        double swing = Math.sin(time * 0.06) * 0.03 * Mesh.wind(level, partialTick);
        Vec3 side = new Vec3(-out.z, 0, out.x);
        // The stalk starts inside the trunk surface and the bunch hangs from its end.
        Vec3 anchor = new Vec3(0.5, 0.95, 0.5).subtract(out.scale(0.7));
        Vec3 bunch = new Vec3(0.5, 0.55, 0.5).subtract(out.scale(0.15)).add(side.scale(swing));
        Mesh mesh = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(SKIN)), pose.last(), light, overlay);
        for (int i = 0; i <= 8; i++) {
            mesh.ellipsoid(anchor.add(bunch.add(0, 0.2, 0).subtract(anchor).scale(i / 8.0)), 0.035, 0.06, 0xA8892F);
        }
        if (block.species == Species.DATE) {
            int colour = new int[]{0x7FA23A, 0xE0A72E, 0x7A3A18}[age];
            double size = 0.035 + 0.008 * age;
            for (int i = 0; i < 48; i++) {
                double a = i * 2.39996;
                double depth = (i % 12) / 12.0;
                double r = 0.07 + 0.14 * Math.sin(Math.PI * (depth * 0.8 + 0.15));
                Vec3 p = bunch.add(Math.cos(a) * r, 0.2 - depth * 0.6 - (i / 12) * 0.03, Math.sin(a) * r);
                mesh.ellipsoid(p, size, size * 1.7, colour);
            }
        } else {
            int colour = new int[]{0x8DBA45, 0xB3A83C, 0x8A5A2B}[age];
            double size = 0.11 + 0.035 * age;
            for (int i = 0; i < 4; i++) {
                double a = i * Math.PI / 2 + 0.4;
                Vec3 p = bunch.add(Math.cos(a) * 0.16, (i % 2) * -0.14, Math.sin(a) * 0.16);
                mesh.ellipsoid(p, size, size * 1.25, colour);
            }
        }
    }

    @Override
    public int getViewDistance() {
        return 128;
    }
}
