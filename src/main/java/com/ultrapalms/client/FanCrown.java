package com.ultrapalms.client;

import net.minecraft.world.phys.Vec3;

/** Fan-leaved crowns: the silver Bismarck palm and the forked doum palm. */
final class FanCrown {
    private FanCrown() {
    }

    /** Ends of the four forks of a doum palm, relative to the crown block. */
    static Vec3[][] doumBranches(double heading, double scale) {
        Vec3 start = new Vec3(0.5, 0, 0.5);
        Vec3[][] branches = new Vec3[6][];
        for (int side = 0; side < 2; side++) {
            double a = heading + side * Math.PI;
            Vec3 dir = new Vec3(Math.cos(a), 0, Math.sin(a));
            Vec3 fork = start.add(dir.scale(1.1 * scale)).add(0, 1.6 * scale, 0);
            branches[side] = curve(start, start.add(dir.scale(0.95 * scale)).add(0, 0.5 * scale, 0), fork);
            for (int twig = 0; twig < 2; twig++) {
                double b = a + (twig == 0 ? -0.9 : 0.9);
                Vec3 out = new Vec3(Math.cos(b), 0, Math.sin(b));
                Vec3 end = fork.add(out.scale(1.0 * scale)).add(0, (1.3 + 0.5 * twig) * scale, 0);
                branches[2 + side * 2 + twig] = curve(fork, fork.add(out.scale(0.75 * scale)).add(0, 0.4 * scale, 0), end);
            }
        }
        return branches;
    }

    private static Vec3[] curve(Vec3 a, Vec3 b, Vec3 c) {
        Vec3[] points = new Vec3[7];
        for (int i = 0; i < points.length; i++) {
            double k = i / (double) (points.length - 1);
            points[i] = a.scale((1 - k) * (1 - k)).add(b.scale(2 * k * (1 - k))).add(c.scale(k * k));
        }
        return points;
    }

    static void branches(Mesh mesh, Vec3[][] branches, double scale) {
        for (int n = 0; n < branches.length; n++) {
            double thick = (n < 2 ? 0.25 : 0.18) * scale;
            double thin = (n < 2 ? 0.19 : 0.13) * scale;
            Vec3[] p = branches[n];
            for (int i = 0; i + 1 < p.length; i++) {
                tube(mesh, p[i], p[i + 1], thick + (thin - thick) * i / (p.length - 1),
                        thick + (thin - thick) * (i + 1) / (p.length - 1), 10, 0xFFFFFF);
            }
        }
    }

    /** Draws the leaf stalks and blades around one growing point. */
    static void crown(Mesh mesh, Vec3 centre, int count, double stalk, double blade, int young, int old,
                      double scale, float time, float wind, int skip, int salt) {
        for (int i = 0; i < count; i++) {
            int seed = salt * 53 + i;
            double age = i / (double) (count - 1);
            double yaw = i * 2.39996 + salt;
            double lift = 1.35 - 1.75 * age + DateCrownModel.jitter(seed) * 0.12;
            double length = (0.85 + 0.15 * Math.sin(Math.PI * age)) * scale;
            fan(mesh, centre, yaw, lift, stalk * length, blade * length, mix(young, old, age), seed, time, wind, skip);
        }
    }

    /** Dead leaves hanging against the trunk. */
    static void skirt(Mesh mesh, Vec3 centre, int count, double stalk, double blade, int colour,
                      double scale, float time, float wind, int skip) {
        for (int i = 0; i < count; i++) {
            double lift = -1.05 + DateCrownModel.jitter(700 + i) * 0.15;
            fan(mesh, centre, i * 2.39996 + 1, lift, stalk * scale, blade * scale, colour, 700 + i, time, wind, skip);
        }
    }

    /** Licuala: almost round, pleated blades with a toothed rim on long thin stalks. */
    static void roundLeaves(Mesh mesh, Vec3 centre, int count, double scale, float time, float wind, int skip) {
        for (int i = 0; i < count; i++) {
            int seed = 300 + i;
            double age = i / (double) (count - 1);
            double yaw = i * 2.39996;
            double lift = 1.3 - 1.45 * age + DateCrownModel.jitter(seed) * 0.12;
            double stalk = (1.45 - 0.25 * Math.abs(age - 0.6)) * scale;
            double radius = (0.95 + 0.12 * DateCrownModel.jitter(seed + 5)) * scale;
            int colour = mix(0x8FC247, 0x3F7A2C, age);

            Vec3 flat = new Vec3(Math.cos(yaw), 0, Math.sin(yaw));
            Vec3 side = new Vec3(-flat.z, 0, flat.x);
            Vec3 dir = flat.scale(Math.cos(lift)).add(0, Math.sin(lift), 0);
            double sway = Math.sin(time * 0.05 + seed * 1.3) * 0.07 * (0.5 + 0.5 * wind);
            Vec3 hub = centre.add(dir.scale(stalk)).add(0.12 * (wind - 1), sway, 0);
            tube(mesh, centre, hub, 0.045 * scale, 0.025 * scale, 5, 0x7C9A45);

            // the blade bends at the end of its stalk so that it faces the sky
            double tilt = lift * 0.45 - 0.1 + Math.sin(time * 0.09 + seed) * 0.04 * wind;
            Vec3 ahead = flat.scale(Math.cos(tilt)).add(0, Math.sin(tilt), 0);
            Vec3 normal = side.cross(ahead).normalize();
            if (normal.y < 0) {
                normal = normal.scale(-1);
            }
            Vec3 middle = hub.add(ahead.scale(radius * 0.25));
            int sectors = 32 / skip;
            double spread = 5.9;
            double step = spread / sectors;
            for (int s = 0; s < sectors; s++) {
                double a0 = -spread / 2 + step * s;
                double a1 = a0 + step;
                int shade = s % 2 == 0 ? colour : mix(colour, 0x1C3318, 0.2);
                Vec3 e0 = rim(middle, ahead, side, normal, a0, radius, s % 2 == 0 ? 0.07 : -0.03);
                Vec3 e1 = rim(middle, ahead, side, normal, a1, radius, s % 2 == 0 ? -0.03 : 0.07);
                Vec3 notch = rim(middle, ahead, side, normal, (a0 + a1) / 2, radius * 0.9, 0.02);
                mesh.quad(hub, e0, notch, e1, 0.3F, 0.3F, 0.7F, 0.8F, shade);
            }
        }
    }

    private static Vec3 rim(Vec3 middle, Vec3 ahead, Vec3 side, Vec3 normal, double angle, double radius, double fold) {
        Vec3 along = ahead.scale(Math.cos(angle)).add(side.scale(Math.sin(angle)));
        // cupped near the middle, the edge sags under its own weight
        return middle.add(along.scale(radius)).add(normal.scale(radius * (0.1 + fold))).add(0, -radius * 0.16, 0);
    }

    private static void fan(Mesh mesh, Vec3 root, double yaw, double lift, double stalk, double blade, int colour,
                            int seed, float time, float wind, int skip) {
        Vec3 flat = new Vec3(Math.cos(yaw), 0, Math.sin(yaw));
        Vec3 side = new Vec3(-flat.z, 0, flat.x);
        Vec3 dir = flat.scale(Math.cos(lift)).add(0, Math.sin(lift), 0);
        Vec3 normal = side.cross(dir).normalize();
        if (normal.y < 0) {
            normal = normal.scale(-1);
        }
        double sway = Math.sin(time * 0.055 + seed * 1.7) * 0.08 * (0.5 + 0.5 * wind);
        Vec3 hub = root.add(dir.scale(stalk)).add(0.14 * (wind - 1), sway, 0);
        tube(mesh, root, hub, 0.065 * Math.min(1, blade), 0.035 * Math.min(1, blade), 4, mix(colour, 0xE6E0C8, 0.55));

        int segments = 34 / skip;
        double spread = 4.6;
        double step = spread / segments;
        for (int i = 0; i < segments; i++) {
            double angle = -spread / 2 + step * (i + 0.5);
            double length = blade * (0.68 + 0.32 * Math.cos(angle / 2)) * (1 + DateCrownModel.jitter(seed * 41 + i) * 0.07);
            Vec3 along = dir.scale(Math.cos(angle)).add(side.scale(Math.sin(angle)));
            Vec3 across = dir.scale(-Math.sin(angle)).add(side.scale(Math.cos(angle)));
            double flutter = Math.sin(time * 0.33 + seed + i) * 0.03 * wind;
            Vec3 mid = hub.add(along.scale(length * 0.6)).add(normal.scale(length * 0.16)).add(0, -length * 0.06, 0);
            Vec3 tip = hub.add(along.scale(length)).add(normal.scale(length * 0.08)).add(0, -length * 0.3 + flutter, 0);
            double half = length * 0.6 * step * 0.52;
            // folded like a paper fan: one edge up, the other down
            Vec3 pleat = normal.scale(half * 0.45);
            Vec3 left = mid.add(across.scale(half)).add(pleat);
            Vec3 right = mid.subtract(across.scale(half)).subtract(pleat);
            Vec3 thin = across.scale(0.012);
            int shade = i % 2 == 0 ? colour : mix(colour, 0x203020, 0.16);
            mesh.quad(hub.subtract(thin), hub.add(thin), left, right, 0.0F, 0.0F, 1.0F, 0.6F, shade);
            mesh.quad(right, left, tip.add(thin.scale(0.5)), tip.subtract(thin.scale(0.5)), 0.0F, 0.6F, 1.0F, 1.0F, shade);
        }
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
                    0.0F, 0.0F, 0.25F, 0.25F, colour);
        }
    }

    private static int mix(int a, int b, double k) {
        int r = (int) (((a >> 16) & 255) * (1 - k) + ((b >> 16) & 255) * k);
        int g = (int) (((a >> 8) & 255) * (1 - k) + ((b >> 8) & 255) * k);
        int bl = (int) ((a & 255) * (1 - k) + (b & 255) * k);
        return r << 16 | g << 8 | bl;
    }
}
