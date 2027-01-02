package com.ultrapalms.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ultrapalms.FruitBlock;
import com.ultrapalms.FruitBlockEntity;
import com.ultrapalms.Species;
import com.ultrapalms.TrunkBlock;
import com.ultrapalms.UltraPalms;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class FruitRenderer implements BlockEntityRenderer<FruitBlockEntity> {
    private static final ResourceLocation SKIN =
            ResourceLocation.fromNamespaceAndPath(UltraPalms.MODID, "textures/entity/fruit_skin.png");

    public FruitRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(FruitBlockEntity fruit, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BlockState state = fruit.getBlockState();
        if (fruit.getLevel() == null || !(state.getBlock() instanceof FruitBlock)) {
            return;
        }
        BlockPos trunk = fruit.getBlockPos().relative(state.getValue(FruitBlock.FACING).getOpposite());
        Vec3 offset = TrunkBlock.middleOffset(fruit.getLevel().getBlockState(trunk));
        pose.pushPose();
        pose.translate(offset.x, offset.y, offset.z);
        draw(fruit, partialTick, pose, buffers, light, overlay);
        pose.popPose();
    }

    private void draw(FruitBlockEntity fruit, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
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
        if (block.species == Species.DATE) {
            date(mesh, out, side.scale(swing), DATE_COLOURS[age], 0.04 + 0.008 * age, 1.68, Mesh.detail(fruit.getBlockPos()));
            return;
        }
        if (block.species == Species.WINDMILL) {
            // small round drupes: yellow, ripening to blue-black
            date(mesh, out, side.scale(swing), WINDMILL_COLOURS[age], 0.038 + 0.006 * age, 1.05, Mesh.detail(fruit.getBlockPos()));
            return;
        }
        if (block.species == Species.LICUALA) {
            // shiny berries: green, then orange, then bright red
            date(mesh, out, side.scale(swing), LICUALA_COLOURS[age], 0.038 + 0.006 * age, 1.1, Mesh.detail(fruit.getBlockPos()), -0.9, -0.15);
            return;
        }
        if (block.species == Species.PAUROTIS) {
            date(mesh, out, side.scale(swing), PAUROTIS_COLOURS[age], 0.032 + 0.005 * age, 1.0, Mesh.detail(fruit.getBlockPos()), -0.9, -0.15);
            return;
        }
        if (block.species == Species.COCONUT) {
            // how far a curved trunk moves sideways per block of height
            var state0 = level.getBlockState(fruit.getBlockPos().relative(facing.getOpposite()));
            spiral(mesh, out, TrunkBlock.topOffset(state0).subtract(TrunkBlock.middleOffset(state0)).scale(2), swing, age);
            return;
        }
        boolean doum = block.species == Species.DOUM;
        boolean foxtail = block.species == Species.FOXTAIL;
        for (int i = 0; i <= 8; i++) {
            mesh.ellipsoid(anchor.add(bunch.add(0, 0.2, 0).subtract(anchor).scale(i / 8.0)), 0.035, 0.06, 0xA8892F);
        }
        {
            int colour = (foxtail ? new int[]{0x6F9A38, 0xE0861F, 0xD8481A} : new int[]{0x8A9A3A, 0xC9892E, 0xA8561F})[age];
            double size = (foxtail ? 0.065 : 0.085) + 0.035 * age;
            for (int i = 0; i < (foxtail ? 12 : 7); i++) {
                double a = i * Math.PI / 2 + 0.4;
                Vec3 p = bunch.add(Math.cos(a) * 0.16, foxtail ? 0.2 - i * 0.05 : (i % 2) * -0.14, Math.sin(a) * 0.16);
                mesh.ellipsoid(p, size, size * 1.25, colour);
            }
        }
    }

    private static final int[] COCONUT_COLOURS = {0x8DBA45, 0xB3A83C, 0x8A5A2B};

    /**
     * Coconuts winding twice down around the trunk. Each of the four fruit blocks draws the quarter
     * of the spiral on its own side, so together they make one unbroken line.
     */
    private static void spiral(Mesh mesh, Vec3 out, Vec3 slope, double swing, int age) {
        // Middle of the trunk, seen from this fruit block.
        Vec3 trunk = new Vec3(0.5, 0, 0.5).subtract(out);
        int quarter = Math.floorMod((int) Math.round(Math.atan2(out.z, out.x) / (Math.PI / 2)), 4);
        double size = 0.085 + 0.028 * age;
        for (int turn = 0; turn < 2; turn++) {
            for (int j = 0; j < 2; j++) {
                int n = turn * 8 + quarter * 2 + j;
                Vec3 nut = coil(trunk, slope, n, 0.55).add(swing, 0, swing);
                mesh.ellipsoid(nut, size, size * 1.25, COCONUT_COLOURS[age], 6, 9);
                // its short stalk, and the winding stem that joins it to the next one
                Vec3 joint = coil(trunk, slope, n, 0.37).add(0, size * 1.3, 0);
                ribbon(mesh, joint, nut.add(0, size, 0), 0.022);
                if (n < 15) {
                    for (int k = 1; k <= 3; k++) {
                        Vec3 next = coil(trunk, slope, n + k / 3.0, 0.37).add(0, size * 1.3, 0);
                        ribbon(mesh, joint, next, 0.045);
                        joint = next;
                    }
                }
            }
        }
    }

    /** Point number {@code n} of the spiral: an eighth of a turn apart, each a little lower. */
    private static Vec3 coil(Vec3 trunk, Vec3 slope, double n, double radius) {
        double angle = n * Math.PI / 4;
        double y = 0.95 - n * 0.12;
        return trunk.add(slope.scale(y - 0.5)).add(Math.cos(angle) * radius, y, Math.sin(angle) * radius);
    }

    private static void ribbon(Mesh mesh, Vec3 a, Vec3 b, double half) {
        Vec3 w = new Vec3(0, half, 0);
        mesh.quad(a.add(w), b.add(w), b.subtract(w), a.subtract(w), 0.0F, 0.0F, 1.0F, 1.0F, 0xC7B03E);
    }

    private static final int[][] DATE_COLOURS = {
            {0x6E9433, 0x80A53C, 0x5F842C, 0x8CAE45, 0x769A38},
            {0xE0A72E, 0xD08F22, 0xE8BC45, 0xC77F1E, 0xDA9C2A},
            {0xA92F16, 0xC2451A, 0x8E2412, 0x7A3413, 0xD0621F}};

    private static final int[][] WINDMILL_COLOURS = {
            {0x9DAA3C, 0xB0B846, 0x8A9A34, 0xBCC052, 0x93A238},
            {0xE2C23A, 0xD4B030, 0xEDD255, 0xC9A428, 0xDDBB36},
            {0x2C3458, 0x3A4570, 0x1E2440, 0x465078, 0x262C4C}};

    private static final int[][] LICUALA_COLOURS = {
            {0x6F9A38, 0x7DAA40, 0x638A30, 0x89B448, 0x739E3A},
            {0xE8842A, 0xD9701C, 0xF29A35, 0xCC6416, 0xE27C24},
            {0xD81F1F, 0xEE3026, 0xB81418, 0xF2482E, 0xC91A1C}};

    private static final int[][] PAUROTIS_COLOURS = {
            {0x8AA040, 0x97AC48, 0x7C9238, 0xA4B850, 0x859A3E},
            {0xE07A1E, 0xCF6A14, 0xEC8C2A, 0xC05E10, 0xD8721A},
            {0x1E1A1C, 0x2A2428, 0x141214, 0x352C30, 0x1A1618}};

    /** A heavy bunch of individual dates on an arching orange stalk. */
    private static void date(Mesh mesh, Vec3 out, Vec3 swing, int[] colours, double base, double stretch, int skip) {
        date(mesh, out, swing, colours, base, stretch, skip, -0.75, 0.5);
    }

    /** {@code from} and {@code to} place the two ends of the stalk; thin trunks need them closer in. */
    private static void date(Mesh mesh, Vec3 out, Vec3 swing, int[] colours, double base, double stretch, int skip,
                             double from, double to) {
        Vec3 side = new Vec3(-out.z, 0, out.x);
        Vec3 anchor = new Vec3(0.5, 1.3, 0.5).add(out.scale(from));
        Vec3 centre = new Vec3(0.5, 0.9, 0.5).add(out.scale(to)).add(swing);
        Vec3 bend = anchor.add(centre.subtract(anchor).scale(0.5)).add(0, 0.45, 0);
        Vec3 previous = anchor;
        Vec3 w = side.scale(0.035);
        for (int i = 1; i <= 8; i++) {
            double k = i / 8.0;
            Vec3 p = anchor.scale((1 - k) * (1 - k)).add(bend.scale(2 * k * (1 - k))).add(centre.add(0, 0.2, 0).scale(k * k));
            mesh.quad(previous.subtract(w), previous.add(w), p.add(w), p.subtract(w), 0.0F, 0.0F, 1.0F, 1.0F, 0xC9922E);
            previous = p;
        }
        for (int i = 0; i < 130; i += skip) {
            double a = i * 2.39996;
            double d = i / 130.0;
            double r = (0.06 + 0.3 * Math.sin(Math.PI * (d * 0.78 + 0.14))) * (0.55 + 0.45 * Math.abs(DateCrownModel.jitter(i + 2)));
            Vec3 p = centre.add(Math.cos(a) * r, 0.22 - d * 0.85, Math.sin(a) * r);
            double size = base * (skip == 1 ? 1.0 : 1.35);
            mesh.ellipsoid(p, size, size * stretch, colours[i % 5], 4, 6);
        }
    }

    @Override
    public AABB getRenderBoundingBox(FruitBlockEntity fruit) {
        return new AABB(fruit.getBlockPos()).inflate(2.5);
    }

    @Override
    public int getViewDistance() {
        return 128;
    }
}
