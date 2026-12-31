package com.ultrapalms.client;

import net.minecraft.world.phys.Vec3;

/** The date palm head: 54 fronds with individual 3D leaflets around a shaggy heart of cut stalks. */
final class DateCrownModel {
    private static final int SEGMENTS = 14;
    private static final int LEAFLETS = 34;
    // count, elevation, droop, length, colour (the last tier is the dry skirt)
    private static final double[][] TIERS = {
            {9, 1.38, 0.55, 3.0}, {12, 1.0, 1.25, 3.9}, {14, 0.62, 1.7, 4.2}, {12, 0.22, 1.8, 3.9}, {7, -0.2, 1.2, 2.7}};
    private static final int[] COLOURS = {0x6F8F38, 0x5C7E31, 0x4B6E2B, 0x46632A, 0x9A7438};

    private DateCrownModel() {
    }

    /** Cut leaf stalks around the head. Drawn with the fibre texture. */
    static void heart(Mesh mesh, Vec3 centre, double scale) {
        mesh.ellipsoid(centre.add(0, -0.05 * scale, 0), 0.46 * scale, 0.72 * scale, 0xFFFFFF, 7, 12);
        for (int n = 0; n < 36; n++) {
            double a = n * 2.39996;
            double y = -0.55 + n / 36.0 * 0.9;
            Vec3 inner = centre.add(Math.cos(a) * 0.3 * scale, y * scale, Math.sin(a) * 0.3 * scale);
            Vec3 outer = centre.add(Math.cos(a) * 0.62 * scale, (y + 0.32) * scale, Math.sin(a) * 0.62 * scale);
            Vec3 w = new Vec3(-Math.sin(a), 0, Math.cos(a)).scale(0.11 * scale);
            mesh.quad(inner.subtract(w), inner.add(w), outer.add(w.scale(0.4)), outer.subtract(w.scale(0.4)),
                    0.0F, 0.0F, 0.25F, 0.25F, 0xD9A066);
        }
    }

    /**
     * @param skip 1 draws every leaflet; 2 or 4 draw fewer, wider ones for distant trees
     */
    static void fronds(Mesh mesh, Vec3 centre, double scale, float time, float wind, int skip) {
        for (int tier = 0; tier < TIERS.length; tier++) {
            int count = (int) TIERS[tier][0];
            for (int i = 0; i < count; i++) {
                int seed = tier * 31 + i;
                double yaw = 2 * Math.PI * i / count + tier * 0.47 + jitter(seed) * 0.2;
                double lift = TIERS[tier][1] + jitter(seed + 7) * 0.13;
                double droop = TIERS[tier][2] + jitter(seed + 9) * 0.15;
                double length = TIERS[tier][3] * 1.15 * (1 + jitter(seed + 3) * 0.1) * scale;
                Vec3 root = centre.add(0, jitter(seed + 5) * 0.12 * scale, 0);
                frond(mesh, root, yaw, lift, droop, length, COLOURS[tier], seed, scale, time, wind, skip);
            }
        }
    }

    private static void frond(Mesh mesh, Vec3 root, double yaw, double lift, double droop, double length, int green,
                              int seed, double scale, float time, float wind, int skip) {
        double step = length / SEGMENTS;
        Vec3 flat = new Vec3(Math.cos(yaw), 0, Math.sin(yaw));
        Vec3 side = new Vec3(-flat.z, 0, flat.x);
        Vec3[] spine = new Vec3[SEGMENTS + 1];
        spine[0] = root.add(flat.scale(0.22 * scale));
        for (int i = 1; i <= SEGMENTS; i++) {
            float t = i / (float) SEGMENTS;
            double sway = (Math.sin(time * 0.055 + seed * 1.7 + t * 2.0) * 0.11
                    + Math.sin(time * 0.137 + seed * 0.9) * 0.035) * (0.5 + 0.5 * wind) * t * t;
            double angle = lift - droop * t * t + sway;
            spine[i] = spine[i - 1].add(flat.scale(Math.cos(angle) * step))
                    .add(0.15 * (wind - 1.0F) * t * step, Math.sin(angle) * step, 0);
        }

        // Three-sided woody midrib, thick and orange at the base.
        for (int i = 0; i < SEGMENTS; i++) {
            Vec3 up = upOf(side, spine[i + 1].subtract(spine[i]).normalize());
            Vec3[] a = ring(spine[i], side, up, i / (double) SEGMENTS, scale);
            Vec3[] b = ring(spine[i + 1], side, up, (i + 1) / (double) SEGMENTS, scale);
            int colour = mix(0xC08A45, green, Math.min(1.0, i / (double) SEGMENTS * 1.6));
            for (int j = 0; j < 3; j++) {
                mesh.quad(a[j], a[(j + 1) % 3], b[(j + 1) % 3], b[j], 0.3F, 0.0F, 0.7F, 1.0F, colour);
            }
        }

        for (int n = 0; n < LEAFLETS; n += skip) {
            double k = 0.13 + 0.87 * n / LEAFLETS;
            double x = k * SEGMENTS;
            int i = Math.min((int) x, SEGMENTS - 1);
            Vec3 along = spine[i + 1].subtract(spine[i]);
            Vec3 base = spine[i].add(along.scale(x - i));
            Vec3 forward = along.normalize();
            Vec3 up = upOf(side, forward);
            double len = 1.05 * (0.35 + 0.65 * Math.sin(Math.PI * Math.min(1.0, k * 0.8 + 0.15))) * scale;
            for (int sign = -1; sign <= 1; sign += 2) {
                int h = seed * 97 + n * 5 + sign + 1;
                double ahead = 0.45 + k * 0.75 + jitter(h) * 0.1;
                double flutter = Math.sin(time * 0.31 + h + k * 9.0) * 0.04 * wind;
                Vec3 dir = side.scale(sign).add(forward.scale(ahead))
                        .add(up.scale(0.28 + jitter(h + 1) * 0.22 + flutter)).normalize();
                Vec3 mid = base.add(dir.scale(len * 0.55));
                Vec3 tip = base.add(dir.scale(len)).add(0, -len * (0.16 + 0.1 * Math.abs(jitter(h + 2))), 0);
                Vec3 w = dir.cross(up).normalize().scale(0.034 * scale * skip);
                int colour = mix(green, 0x9BA04A, Math.max(0, jitter(h + 3)) * 0.35);
                mesh.quad(base.subtract(w.scale(0.35)), base.add(w.scale(0.35)), mid.add(w), mid.subtract(w),
                        0.0F, 0.0F, 1.0F, 0.55F, colour);
                mesh.quad(mid.subtract(w), mid.add(w), tip.add(w.scale(0.08)), tip.subtract(w.scale(0.08)),
                        0.0F, 0.55F, 1.0F, 1.0F, colour);
            }
        }
    }

    private static Vec3 upOf(Vec3 side, Vec3 forward) {
        Vec3 up = side.cross(forward).normalize();
        return up.y < 0 ? up.scale(-1) : up;
    }

    private static Vec3[] ring(Vec3 p, Vec3 side, Vec3 up, double k, double scale) {
        double r = (0.075 * (1 - k) + 0.008) * scale;
        return new Vec3[]{p.add(side.scale(r)), p.add(up.scale(r)), p.subtract(side.scale(r))};
    }

    static double jitter(int n) {
        double x = Math.sin(n * 12.9898) * 43758.5453;
        return (x - Math.floor(x)) * 2 - 1;
    }

    private static int mix(int a, int b, double k) {
        int r = (int) (((a >> 16) & 255) * (1 - k) + ((b >> 16) & 255) * k);
        int g = (int) (((a >> 8) & 255) * (1 - k) + ((b >> 8) & 255) * k);
        int bl = (int) ((a & 255) * (1 - k) + (b & 255) * k);
        return r << 16 | g << 8 | bl;
    }
}
