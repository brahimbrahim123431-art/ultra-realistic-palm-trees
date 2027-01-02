package com.ultrapalms.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ultrapalms.CrownBlock;
import com.ultrapalms.CrownBlockEntity;
import com.ultrapalms.Species;
import com.ultrapalms.TrunkBlock;
import com.ultrapalms.UltraPalms;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Draws curved, folded, wind-blown fronds around the crown block. */
public class CrownRenderer implements BlockEntityRenderer<CrownBlockEntity> {
    private static final int SEGMENTS = 14;
    private static final ResourceLocation LEAFLET = texture("leaflet");
    private static final ResourceLocation COCONUT = texture("coconut_frond");
    private static final ResourceLocation HEART = texture("crown_heart");
    private static final ResourceLocation SHAFT = texture("shaft");
    private static final ResourceLocation DRY_LEAF = texture("dry_leaf");
    private static final ResourceLocation DOUM_BARK =
            ResourceLocation.fromNamespaceAndPath(UltraPalms.MODID, "textures/block/doum_bark.png");

    public CrownRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(UltraPalms.MODID, "textures/entity/" + name + ".png");
    }

    @Override
    public void render(CrownBlockEntity crown, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (crown.getLevel() == null) {
            return;
        }
        Vec3 offset = TrunkBlock.topOffset(crown.getLevel().getBlockState(crown.getBlockPos().below()));
        pose.pushPose();
        pose.translate(offset.x, offset.y, offset.z);
        draw(crown, partialTick, pose, buffers, light, overlay);
        pose.popPose();
    }

    private void draw(CrownBlockEntity crown, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Level level = crown.getLevel();
        BlockState state = crown.getBlockState();
        if (level == null || !(state.getBlock() instanceof CrownBlock block)) {
            return;
        }
        boolean date = block.species == Species.DATE;
        double scale = 0.45 + 0.183 * state.getValue(CrownBlock.SIZE);
        float wind = Mesh.wind(level, partialTick);
        float time = Mesh.time(level, crown.getBlockPos(), partialTick);
        Vec3 centre = new Vec3(0.5, 0.35, 0.5);
        int skip = Mesh.detail(crown.getBlockPos());
        if (block.species == Species.FOXTAIL || block.species == Species.SPINDLE) {
            Mesh shaft = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(SHAFT)), pose.last(), light, overlay);
            ShaftCrown.shaft(shaft, scale);
            Mesh leaves = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(LEAFLET)), pose.last(), light, overlay);
            if (block.species == Species.FOXTAIL) {
                ShaftCrown.foxtail(leaves, scale, time, wind, skip);
            } else {
                ShaftCrown.spindle(leaves, scale, time, wind, skip);
            }
            return;
        }
        if (block.species == Species.BISMARCK) {
            Mesh head = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(HEART)), pose.last(), light, overlay);
            head.ellipsoid(centre, 0.46 * scale, 0.6 * scale, 0xCFC8B8, 7, 12);
            Mesh fans = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(LEAFLET)), pose.last(), light, overlay);
            FanCrown.crown(fans, centre, 26, 1.5, 2.1, 0xBFDAD6, 0x7E9E9C, scale, time, wind, skip, 1);
            return;
        }
        if (block.species == Species.WINDMILL) {
            Mesh head = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(HEART)), pose.last(), light, overlay);
            head.ellipsoid(centre.add(0, -0.15 * scale, 0), 0.38 * scale, 0.7 * scale, 0x9A7550, 7, 12);
            Mesh fans = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(LEAFLET)), pose.last(), light, overlay);
            FanCrown.crown(fans, centre, 30, 1.15, 1.45, 0x7FA84E, 0x40662F, scale, time, wind, skip, 2);
            if (state.getValue(CrownBlock.SIZE) == 3) {
                FanCrown.skirt(fans, centre.add(0, -0.4, 0), 8, 0.9, 1.0, 0x9C7E4C, scale, time, wind, skip);
            }
            return;
        }
        if (block.species == Species.LICUALA) {
            Mesh head = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(HEART)), pose.last(), light, overlay);
            head.ellipsoid(centre.add(0, -0.1 * scale, 0), 0.24 * scale, 0.5 * scale, 0x9C8A5C, 6, 10);
            Mesh leaves = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(LEAFLET)), pose.last(), light, overlay);
            FanCrown.roundLeaves(leaves, centre, 15, scale, time, wind, skip);
            return;
        }
        if (block.species == Species.PAUROTIS) {
            Mesh head = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(HEART)), pose.last(), light, overlay);
            head.ellipsoid(centre.add(0, -0.15 * scale, 0), 0.2 * scale, 0.55 * scale, 0x9C8258, 6, 10);
            Mesh fans = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(LEAFLET)), pose.last(), light, overlay);
            FanCrown.crown(fans, centre, 16, 0.75, 0.95, 0x9CC266, 0x55804A, scale, time, wind, skip, 3);
            if (state.getValue(CrownBlock.SIZE) == 3) {
                FanCrown.skirt(fans, centre.add(0, -0.35, 0), 4, 0.5, 0.65, 0xA0845A, scale, time, wind, skip);
            }
            return;
        }
        if (block.species == Species.COPERNICIA) {
            int trunk = 0;
            while (level.getBlockState(crown.getBlockPos().below(trunk + 1)).getBlock() instanceof TrunkBlock) {
                trunk++;
            }
            Mesh dead = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(DRY_LEAF)), pose.last(), light, overlay);
            FanCrown.petticoat(dead, centre, trunk, time, wind, skip);
            Mesh fans = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(LEAFLET)), pose.last(), light, overlay);
            FanCrown.stiffFans(fans, centre, 17, scale, time, wind, skip);
            return;
        }
        if (block.species == Species.FALLAENSIS) {
            Mesh head = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(HEART)), pose.last(), light, overlay);
            head.ellipsoid(centre, 0.55 * scale, 0.8 * scale, 0xC4B48C, 7, 12);
            // the pale streaked texture gives the leaves their silver look
            Mesh leaves = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(DRY_LEAF)), pose.last(), light, overlay);
            // many fans pointing every way make a dense, round head
            FanCrown.giantLeaves(leaves, centre, 30, 1.5, 1.9, 5.0, 0.72, 44, 2.5, 0xB4E0DC, 0x6A9490, 0xD2E0B8,
                    scale, time, wind, skip);
            return;
        }
        if (block.species == Species.TAHINA) {
            Mesh head = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(HEART)), pose.last(), light, overlay);
            head.ellipsoid(centre, 0.65 * scale, 1.0 * scale, 0xD8E0A8, 7, 12);
            Mesh leaves = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(LEAFLET)), pose.last(), light, overlay);
            FanCrown.giantLeaves(leaves, centre, 20, 2.5, 3.2, 4.3, 0.55, 46, 1.9, 0xB8E270, 0x5C9238, 0xE2E8B4,
                    scale, time, wind, skip);
            return;
        }
        if (block.species == Species.RAVENALA) {
            Mesh leaves = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(LEAFLET)), pose.last(), light, overlay);
            boolean alongX = Math.floorMod(crown.getBlockPos().getX() + crown.getBlockPos().getZ(), 2) == 0;
            FanCrown.travellerFan(leaves, centre, 21, scale, time, wind, skip, alongX);
            return;
        }
        if (block.species == Species.PSEUDOPHOENIX) {
            Mesh shaft = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(SHAFT)), pose.last(), light, overlay);
            ShaftCrown.shaft(shaft, scale * 0.85, 0xC4E4EE);
            Mesh leaves = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(LEAFLET)), pose.last(), light, overlay);
            ShaftCrown.cacho(leaves, scale, time, wind, skip);
            return;
        }
        if (block.species == Species.DOUM) {
            BlockPos at = crown.getBlockPos();
            Vec3[][] branches = FanCrown.doumBranches(Math.floorMod(at.getX() * 31 + at.getZ() * 17, 628) / 100.0, scale);
            Mesh bark = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(DOUM_BARK)), pose.last(), light, overlay);
            FanCrown.branches(bark, branches, scale);
            Mesh fans = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(LEAFLET)), pose.last(), light, overlay);
            for (int i = 2; i < branches.length; i++) {
                Vec3 end = branches[i][branches[i].length - 1];
                FanCrown.crown(fans, end, 13, 0.75, 1.15, 0xA3C25C, 0x69853C, scale, time, wind, skip, i);
            }
            return;
        }
        if (date) {
            Mesh head = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(HEART)), pose.last(), light, overlay);
            DateCrownModel.heart(head, centre, scale);
            Mesh leaflets = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(LEAFLET)), pose.last(), light, overlay);
            DateCrownModel.fronds(leaflets, centre, scale, time, wind, Mesh.detail(crown.getBlockPos()));
            return;
        }

        Mesh heart = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(HEART)), pose.last(), light, overlay);
        heart.ellipsoid(centre, 0.42 * scale, 0.65 * scale, 0xFFFFFF);

        Mesh leaves = new Mesh(buffers.getBuffer(RenderType.entityCutoutNoCull(COCONUT)), pose.last(), light, overlay);
        // Three tiers: young upright fronds, spreading fronds, old drooping fronds.
        int[] counts = {4, 8, 8};
        double[] elevation = {1.15, 0.55, -0.05};
        double[] droop = {1.2, 1.8, 1.9};
        double length = 4.8 * scale;
        double width = 0.95 * scale;
        for (int tier = 0; tier < 3; tier++) {
            for (int i = 0; i < counts[tier]; i++) {
                int seed = tier * 31 + i;
                double yaw = 2 * Math.PI * i / counts[tier] + tier * 0.4 + jitter(seed) * 0.25;
                double lift = elevation[tier] + jitter(seed + 7) * 0.18;
                double len = length * (1.0 + jitter(seed + 3) * 0.12) * (tier == 0 ? 0.8 : 1.0);
                frond(leaves, centre, yaw, lift, droop[tier], len, width, time, wind, seed, tier == 2 ? 0xD8D09A : 0xFFFFFF);
            }
        }
    }

    private static double jitter(int seed) {
        return Math.sin(seed * 12.9898) % 1.0;
    }

    private void frond(Mesh mesh, Vec3 root, double yaw, double lift, double droop, double length, double width,
                       float time, float wind, int seed, int rgb) {
        double step = length / SEGMENTS;
        Vec3 flat = new Vec3(Math.cos(yaw), 0, Math.sin(yaw));
        Vec3 side = new Vec3(-flat.z, 0, flat.x);
        Vec3 spine = root;
        Vec3 lastLeft = null;
        Vec3 lastRight = null;
        Vec3 lastSpine = null;
        for (int i = 0; i <= SEGMENTS; i++) {
            float t = i / (float) SEGMENTS;
            // Two overlapping waves avoid a mechanical rhythm; tips move most.
            double sway = (Math.sin(time * 0.055 + seed * 1.7 + t * 2.0) * 0.11
                    + Math.sin(time * 0.137 + seed * 0.9) * 0.035) * (0.5 + 0.5 * wind) * t * t;
            double flutter = Math.sin(time * 0.31 + seed + t * 9.0) * 0.05 * wind * t;
            double half = width * (0.25 + 0.75 * Math.sin(Math.PI * Math.min(1.0, t * 0.85 + 0.1)));
            Vec3 out = side.scale(half);
            Vec3 left = spine.add(out).add(0, -half * 0.35 + flutter, 0);
            Vec3 right = spine.subtract(out).add(0, -half * 0.35 - flutter, 0);
            if (lastSpine != null) {
                float v0 = (i - 1) / (float) SEGMENTS;
                mesh.quad(lastLeft, lastSpine, spine, left, 0.0F, v0, 0.5F, t, rgb);
                mesh.quad(lastSpine, lastRight, right, spine, 0.5F, v0, 1.0F, t, rgb);
            }
            lastLeft = left;
            lastRight = right;
            lastSpine = spine;
            double angle = lift - droop * t * t + sway;
            spine = spine.add(flat.scale(Math.cos(angle) * step)).add(0, Math.sin(angle) * step, 0);
            // In rain and storms the whole frond is pushed downwind (towards +X).
            spine = spine.add(0.15 * (wind - 1.0F) * t * step, 0, 0);
        }
    }

    @Override
    public AABB getRenderBoundingBox(CrownBlockEntity crown) {
        return new AABB(crown.getBlockPos()).inflate(9);
    }

    @Override
    public boolean shouldRenderOffScreen(CrownBlockEntity crown) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 192;
    }
}
