package com.ultrapalms.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

final class Mesh {
    private final VertexConsumer out;
    private final PoseStack.Pose pose;
    private final int light;
    private final int overlay;

    Mesh(VertexConsumer out, PoseStack.Pose pose, int light, int overlay) {
        this.out = out;
        this.pose = pose;
        this.light = light;
        this.overlay = overlay;
    }

    /** Wind strength: calm, stronger in rain, strongest in thunderstorms. */
    static float wind(Level level, float partialTick) {
        return 1.0F + 1.2F * level.getRainLevel(partialTick) + 1.8F * level.getThunderLevel(partialTick);
    }

    static float time(Level level, BlockPos pos, float partialTick) {
        return (level.getGameTime() % 24000L) + partialTick + (pos.getX() * 7 + pos.getZ() * 13) % 100;
    }

    void quad(Vec3 a, Vec3 b, Vec3 c, Vec3 d, float u0, float v0, float u1, float v1, int rgb) {
        Vec3 n = b.subtract(a).cross(d.subtract(a)).normalize();
        if (n.y < 0) {
            n = n.scale(-1);
        }
        vertex(a, u0, v0, n, rgb);
        vertex(b, u1, v0, n, rgb);
        vertex(c, u1, v1, n, rgb);
        vertex(d, u0, v1, n, rgb);
    }

    private void vertex(Vec3 p, float u, float v, Vec3 n, int rgb) {
        out.addVertex(pose, (float) p.x, (float) p.y, (float) p.z)
                .setColor((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, 255)
                .setUv(u, v)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(pose, (float) n.x, (float) n.y, (float) n.z);
    }

    /** 1 close to the camera, 2 or 4 further away, to keep frame rates up. */
    static int detail(BlockPos pos) {
        double d = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(Vec3.atCenterOf(pos));
        return d < 40 * 40 ? 1 : d < 80 * 80 ? 2 : 4;
    }

    void ellipsoid(Vec3 centre, double radius, double halfHeight, int rgb) {
        ellipsoid(centre, radius, halfHeight, rgb, 5, 8);
    }

    void ellipsoid(Vec3 centre, double radius, double halfHeight, int rgb, int rings, int sides) {
        for (int i = 0; i < rings; i++) {
            for (int j = 0; j < sides; j++) {
                quad(point(centre, radius, halfHeight, i, j, rings, sides),
                        point(centre, radius, halfHeight, i, j + 1, rings, sides),
                        point(centre, radius, halfHeight, i + 1, j + 1, rings, sides),
                        point(centre, radius, halfHeight, i + 1, j, rings, sides),
                        j / (float) sides, i / (float) rings, (j + 1) / (float) sides, (i + 1) / (float) rings, rgb);
            }
        }
    }

    private static Vec3 point(Vec3 c, double r, double h, int i, int j, int rings, int sides) {
        double lat = Math.PI * i / rings;
        double lon = 2 * Math.PI * j / sides;
        return c.add(Math.sin(lat) * Math.cos(lon) * r, Math.cos(lat) * h, Math.sin(lat) * Math.sin(lon) * r);
    }
}
