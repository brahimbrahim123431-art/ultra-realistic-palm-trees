package com.ultrapalms.client;

import net.minecraft.world.phys.Vec3;

/** Palms with a smooth green crownshaft: the foxtail palm and the spindle palm. */
final class ShaftCrown {
    static final double HEIGHT = 1.4;
    private static final int SEGMENTS = 14;

    private ShaftCrown() {
    }

    static void shaft(Mesh mesh, double scale) {
        shaft(mesh, scale, 0xFFFFFF);
    }

    static void shaft(Mesh mesh, double scale, int colour) {
        double[] radius = {0.25, 0.30, 0.29, 0.24, 0.19, 0.14};
        for (int i = 0; i + 1 < radius.length; i++) {
            double y0 = HEIGHT * scale * i / (radius.length - 1);
            double y1 = HEIGHT * scale * (i + 1) / (radius.length - 1);
            tube(mesh, new Vec3(0.5, y0, 0.5), new Vec3(0.5, y1, 0.5), radius[i], radius[i + 1], 12, colour);
        }
    }

    /** Leaflets stick out all around the midrib, so each frond looks like a fox's tail. */
    static void foxtail(Mesh mesh, double scale, float time, float wind, int skip) {
        Vec3 top = new Vec3(0.5, HEIGHT * scale - 0.1, 0.5);
        for (int i = 0; i < 11; i++) {
            double age = i / 10.0;
            Vec3[] spine = spine(top, i * 2.39996, 1.35 - 1.15 * age, 0.7 + 1.1 * age,
                    3.6 * scale * (1 + DateCrownModel.jitter(i) * 0.08), time, wind, i);
            midrib(mesh, spine, scale);
            for (int n = 0; n < 28; n += skip) {
                double t = 0.12 + 0.88 * n / 28.0;
                Vec3[] at = point(spine, t);
                Vec3 forward = at[1];
                Vec3 side = forward.cross(new Vec3(0, 1, 0)).normalize();
                Vec3 up = side.cross(forward).normalize();
                double length = 0.65 * (0.5 + 0.5 * Math.sin(Math.PI * Math.min(1.0, t * 0.8 + 0.15))) * scale;
                for (int j = 0; j < 7; j++) {
                    int h = i * 211 + n * 7 + j;
                    double phi = 2 * Math.PI * j / 7 + n * 0.9 + DateCrownModel.jitter(h) * 0.25;
                    Vec3 radial = side.scale(Math.cos(phi)).add(up.scale(Math.sin(phi)));
                    double flutter = Math.sin(time * 0.31 + h) * 0.05 * wind;
                    Vec3 dir = radial.add(forward.scale(0.7)).add(0, flutter, 0).normalize();
                    int colour = j % 3 == 0 ? 0x5F8F34 : j % 3 == 1 ? 0x74A53E : 0x4F7C2E;
                    leaflet(mesh, at[0], dir, dir.cross(forward).normalize(), length, 0.032 * scale * skip, 0.1, colour);
                }
            }
        }
    }

    /** A few stiff, upward arching fronds with leaflets raised in a V. */
    static void spindle(Mesh mesh, double scale, float time, float wind, int skip) {
        Vec3 top = new Vec3(0.5, HEIGHT * scale - 0.1, 0.5);
        for (int i = 0; i < 9; i++) {
            double age = i / 8.0;
            Vec3[] spine = spine(top, i * 2.39996, 1.4 - 1.0 * age, 0.8 + 0.7 * age,
                    3.5 * scale * (1 + DateCrownModel.jitter(i) * 0.08), time, wind, i);
            midrib(mesh, spine, scale);
            for (int n = 0; n < 34; n += skip) {
                double t = 0.1 + 0.9 * n / 34.0;
                Vec3[] at = point(spine, t);
                Vec3 forward = at[1];
                Vec3 side = forward.cross(new Vec3(0, 1, 0)).normalize();
                Vec3 up = side.cross(forward).normalize();
                double length = 0.95 * (0.4 + 0.6 * Math.sin(Math.PI * Math.min(1.0, t * 0.8 + 0.15))) * scale;
                for (int sign = -1; sign <= 1; sign += 2) {
                    int h = i * 97 + n * 5 + sign + 1;
                    double flutter = Math.sin(time * 0.31 + h) * 0.04 * wind;
                    Vec3 dir = side.scale(sign).add(forward.scale(0.75)).add(up.scale(0.65 + flutter)).normalize();
                    int colour = n % 2 == 0 ? 0x5C8840 : 0x6E9A48;
                    leaflet(mesh, at[0], dir, dir.cross(up).normalize(), length, 0.04 * scale * skip, 0.05, colour);
                }
            }
        }
    }

    /** Cacho palm: arching blue-green feathers with the leaflets held in a shallow V. */
    static void cacho(Mesh mesh, double scale, float time, float wind, int skip) {
        Vec3 top = new Vec3(0.5, HEIGHT * scale - 0.1, 0.5);
        for (int i = 0; i < 13; i++) {
            double age = i / 12.0;
            Vec3[] spine = spine(top, i * 2.39996, 1.3 - 1.05 * age, 1.0 + 0.9 * age,
                    3.1 * scale * (1 + DateCrownModel.jitter(i) * 0.08), time, wind, i);
            midrib(mesh, spine, scale);
            for (int n = 0; n < 32; n += skip) {
                double t = 0.12 + 0.88 * n / 32.0;
                Vec3[] at = point(spine, t);
                Vec3 forward = at[1];
                Vec3 side = forward.cross(new Vec3(0, 1, 0)).normalize();
                Vec3 up = side.cross(forward).normalize();
                double length = 0.8 * (0.45 + 0.55 * Math.sin(Math.PI * Math.min(1.0, t * 0.8 + 0.15))) * scale;
                for (int sign = -1; sign <= 1; sign += 2) {
                    int h = i * 131 + n * 5 + sign + 1;
                    double flutter = Math.sin(time * 0.31 + h) * 0.04 * wind;
                    Vec3 dir = side.scale(sign).add(forward.scale(0.7)).add(up.scale(0.3 + flutter)).normalize();
                    int colour = n % 2 == 0 ? 0x5E9470 : 0x76AA80;
                    leaflet(mesh, at[0], dir, dir.cross(up).normalize(), length, 0.042 * scale * skip, 0.18, colour);
                }
            }
        }
    }

    private static Vec3[] spine(Vec3 root, double yaw, double lift, double droop, double length,
                                float time, float wind, int seed) {
        Vec3 flat = new Vec3(Math.cos(yaw), 0, Math.sin(yaw));
        Vec3[] spine = new Vec3[SEGMENTS + 1];
        spine[0] = root;
        double step = length / SEGMENTS;
        for (int i = 1; i <= SEGMENTS; i++) {
            double t = i / (double) SEGMENTS;
            double sway = (Math.sin(time * 0.055 + seed * 1.7 + t * 2.0) * 0.11
                    + Math.sin(time * 0.137 + seed * 0.9) * 0.035) * (0.5 + 0.5 * wind) * t * t;
            double angle = lift - droop * t * t + sway;
            spine[i] = spine[i - 1].add(flat.scale(Math.cos(angle) * step))
                    .add(0.15 * (wind - 1.0) * t * step, Math.sin(angle) * step, 0);
        }
        return spine;
    }

    /** Position and direction at fraction t of a midrib. */
    private static Vec3[] point(Vec3[] spine, double t) {
        double x = t * SEGMENTS;
        int i = Math.min((int) x, SEGMENTS - 1);
        Vec3 along = spine[i + 1].subtract(spine[i]);
        return new Vec3[]{spine[i].add(along.scale(x - i)), along.normalize()};
    }

    private static void midrib(Mesh mesh, Vec3[] spine, double scale) {
        for (int i = 0; i < SEGMENTS; i++) {
            double r0 = (0.07 * (1 - i / (double) SEGMENTS) + 0.008) * scale;
            double r1 = (0.07 * (1 - (i + 1) / (double) SEGMENTS) + 0.008) * scale;
            tube(mesh, spine[i], spine[i + 1], r0, r1, 3, 0x9CB85A);
        }
    }

    private static void leaflet(Mesh mesh, Vec3 base, Vec3 dir, Vec3 across, double length, double width,
                                double sag, int colour) {
        Vec3 mid = base.add(dir.scale(length * 0.55)).add(0, -length * sag * 0.3, 0);
        Vec3 tip = base.add(dir.scale(length)).add(0, -length * sag, 0);
        Vec3 w = across.scale(width);
        mesh.quad(base.subtract(w.scale(0.4)), base.add(w.scale(0.4)), mid.add(w), mid.subtract(w),
                0.0F, 0.0F, 1.0F, 0.55F, colour);
        mesh.quad(mid.subtract(w), mid.add(w), tip.add(w.scale(0.25)), tip.subtract(w.scale(0.25)),
                0.0F, 0.55F, 1.0F, 1.0F, colour);
    }

    private static void tube(Mesh mesh, Vec3 a, Vec3 b, double ra, double rb, int sides, int colour) {
        Vec3 axis = b.subtract(a).normalize();
        Vec3 x = axis.cross(Math.abs(axis.y) > 0.95 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize();
        Vec3 z = axis.cross(x);
        for (int j = 0; j < sides; j++) {
            double a0 = 2 * Math.PI * j / sides;
            double a1 = 2 * Math.PI * (j + 1) / sides;
            Vec3 n0 = x.scale(Math.cos(a0)).add(z.scale(Math.sin(a0)));
            Vec3 n1 = x.scale(Math.cos(a1)).add(z.scale(Math.sin(a1)));
            mesh.quad(a.add(n0.scale(ra)), a.add(n1.scale(ra)), b.add(n1.scale(rb)), b.add(n0.scale(rb)),
                    j / (float) sides, 0.0F, (j + 1) / (float) sides, 1.0F, colour);
        }
    }
}
