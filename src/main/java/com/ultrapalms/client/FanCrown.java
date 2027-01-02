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

    /** Petticoat palm: stiff, crowded, almost stalkless fans that stand out like a brush. */
    static void stiffFans(Mesh mesh, Vec3 centre, int count, double scale, float time, float wind, int skip) {
        for (int i = 0; i < count; i++) {
            int seed = 500 + i;
            double age = i / (double) (count - 1);
            double yaw = i * 2.39996;
            double lift = 1.45 - 1.4 * age + DateCrownModel.jitter(seed) * 0.08;
            double blade = (1.85 + 0.25 * Math.sin(Math.PI * age)) * scale;
            // neighbouring fans differ in tone, so that each one can be told apart
            int colour = mix(mix(0xB4DC62, 0x62983A, age), i % 3 == 0 ? 0xE6FA9A : 0x3E6A28, i % 3 == 2 ? 0.35 : i % 3 == 0 ? 0.3 : 0);

            Vec3 flat = new Vec3(Math.cos(yaw), 0, Math.sin(yaw));
            Vec3 side = new Vec3(-flat.z, 0, flat.x);
            Vec3 dir = flat.scale(Math.cos(lift)).add(0, Math.sin(lift), 0);
            Vec3 normal = side.cross(dir).normalize();
            if (normal.y < 0) {
                normal = normal.scale(-1);
            }
            double sway = Math.sin(time * 0.06 + seed * 1.7) * 0.03 * wind;
            Vec3 hub = centre.add(dir.scale(0.8 * scale)).add(0.06 * (wind - 1), sway, 0);
            tube(mesh, centre, hub, 0.06 * scale, 0.04 * scale, 4, 0xC9C07A);
            // the blade turns up at the end of its stalk and shows its face
            double turned = Math.min(1.5, lift + 0.3);
            dir = flat.scale(Math.cos(turned)).add(0, Math.sin(turned), 0);
            normal = side.cross(dir).normalize();
            if (normal.y < 0) {
                normal = normal.scale(-1);
            }

            int segments = 30 / skip;
            double spread = 4.3;
            double step = spread / segments;
            for (int s = 0; s < segments; s++) {
                double angle = -spread / 2 + step * (s + 0.5);
                double length = blade * (0.74 + 0.26 * Math.cos(angle / 2)) * (1 + DateCrownModel.jitter(seed * 41 + s) * 0.07);
                Vec3 along = dir.scale(Math.cos(angle)).add(side.scale(Math.sin(angle)));
                Vec3 across = dir.scale(-Math.sin(angle)).add(side.scale(Math.cos(angle)));
                Vec3 mid = hub.add(along.scale(length * 0.62)).add(normal.scale(length * 0.07));
                Vec3 tip = hub.add(along.scale(length)).add(0, -length * 0.05, 0);
                double half = length * 0.62 * step * 0.54;
                Vec3 pleat = normal.scale(half * 0.4);
                Vec3 left = mid.add(across.scale(half)).add(pleat);
                Vec3 right = mid.subtract(across.scale(half)).subtract(pleat);
                Vec3 thin = across.scale(0.012);
                int shade = s % 2 == 0 ? colour : mix(colour, 0x1A2A14, 0.3);
                mesh.quad(hub.subtract(thin), hub.add(thin), left, right, 0.0F, 0.0F, 1.0F, 0.6F, mix(shade, 0xE4EE8C, 0.4));
                mesh.quad(right, left, tip.add(thin.scale(0.4)), tip.subtract(thin.scale(0.4)), 0.0F, 0.6F, 1.0F, 1.0F, shade);
            }
        }
    }

    private static final int[] STRAW = {0xDCD5C2, 0xB9AD94, 0xEDE8DA, 0x948870, 0xCBC2AC};

    /**
     * The petticoat: rows of dead leaves hanging from just under the crown down the whole trunk,
     * {@code height} blocks, without going into the ground.
     */
    static void petticoat(Mesh mesh, Vec3 centre, int height, float time, float wind, int skip) {
        double top = centre.y - 0.1;
        double ground = -height + 0.03;
        int row = 0;
        for (double y = top; y > ground + 0.35; y -= 0.26, row++) {
            double down = (top - y) / (top - ground);
            int count = 28 / skip;
            for (int i = 0; i < count; i++) {
                int seed = row * 37 + i;
                double jitter = DateCrownModel.jitter(seed + 900);
                double a = (i + 0.4 * jitter) * 2 * Math.PI / count + row * 0.7;
                Vec3 out = new Vec3(Math.cos(a), 0, Math.sin(a));
                Vec3 side = new Vec3(-out.z, 0, out.x);
                Vec3 root = new Vec3(0.5, y, 0.5).add(out.scale(0.32 + 0.28 * down));
                double length = 0.95 + 0.35 * DateCrownModel.jitter(seed + 901);
                double reach = 0.42 + 0.2 * DateCrownModel.jitter(seed + 902);
                double sway = Math.sin(time * 0.05 + seed) * 0.025 * wind;
                Vec3 mid = root.add(out.scale(reach * 0.8)).add(0, -length * 0.4, 0);
                Vec3 tip = root.add(out.scale(reach + sway));
                tip = new Vec3(tip.x, Math.max(ground, y - length), tip.z);
                mid = new Vec3(mid.x, Math.max(ground, mid.y), mid.z);
                Vec3 w = side.scale(0.085 * (skip == 1 ? 1 : 1.6));
                Vec3 thin = w.scale(0.2);
                // the leaves at the top have only just died and are still brown
                int colour = row < 2 ? 0xB29A6C : STRAW[Math.floorMod(seed * 7, STRAW.length)];
                mesh.quad(root.subtract(thin), root.add(thin), mid.add(w), mid.subtract(w), 0.0F, 0.0F, 1.0F, 0.5F, colour);
                mesh.quad(mid.subtract(w), mid.add(w), tip.add(thin.scale(0.3)), tip.subtract(thin.scale(0.3)),
                        0.0F, 0.5F, 1.0F, 1.0F, colour);
            }
        }
    }

    /**
     * The very large, almost round leaves of the giant fan palms: a pleated disc for the inner part
     * ({@code fused} of the radius) with a comb of long points around it.
     */
    static void giantLeaves(Mesh mesh, Vec3 centre, int count, double stalk, double radius, double spread, double fused,
                            int points, double hang, int young, int old, int stalkColour, double scale, float time, float wind, int skip) {
        for (int i = 0; i < count; i++) {
            int seed = 800 + i;
            double age = i / (double) (count - 1);
            double yaw = i * 2.39996;
            double lift = 1.35 - hang * age + DateCrownModel.jitter(seed) * 0.1;
            double length = (1 + 0.1 * DateCrownModel.jitter(seed + 3)) * (0.82 + 0.18 * Math.sin(Math.PI * age)) * scale;
            int colour = mix(mix(young, old, age), 0x0A1A10, i % 3 == 2 ? 0.18 : 0);

            Vec3 flat = new Vec3(Math.cos(yaw), 0, Math.sin(yaw));
            Vec3 side = new Vec3(-flat.z, 0, flat.x);
            Vec3 dir = flat.scale(Math.cos(lift)).add(0, Math.sin(lift), 0);
            double sway = Math.sin(time * 0.045 + seed * 1.7) * 0.09 * (0.5 + 0.5 * wind);
            Vec3 hub = centre.add(dir.scale(stalk * length)).add(0.14 * (wind - 1), sway, 0);
            tube(mesh, centre, hub, 0.11 * scale, 0.05 * scale, 6, stalkColour);

            // the blade turns up at the end of its stalk and shows its face
            // the lowest leaves hang, so that their whole face is seen from the side
            double turned = Math.min(1.5, lift < 0 ? lift * 1.8 + 0.25 : lift + 0.25) + Math.sin(time * 0.08 + seed) * 0.03 * wind;
            Vec3 ahead = flat.scale(Math.cos(turned)).add(0, Math.sin(turned), 0);
            Vec3 normal = side.cross(ahead).normalize();
            if (normal.y < 0) {
                normal = normal.scale(-1);
            }

            int segments = points / skip;
            double step = spread / segments;
            double r = radius * length;
            for (int s = 0; s < segments; s++) {
                double a0 = -spread / 2 + step * s;
                Vec3 e0 = bladePoint(hub, ahead, side, normal, a0, r * fused, s % 2 == 0 ? 0.05 : -0.05);
                Vec3 e1 = bladePoint(hub, ahead, side, normal, a0 + step, r * fused, s % 2 == 0 ? -0.05 : 0.05);
                Vec3 middle = bladePoint(hub, ahead, side, normal, a0 + step / 2, r * fused, 0);
                int shade = s % 2 == 0 ? colour : mix(colour, 0x16261C, 0.18);
                mesh.quad(hub, e0, middle, e1, 0.2F, 0.0F, 0.8F, 0.6F, shade);

                double reach = r * (0.86 + 0.14 * Math.cos((a0 + step / 2) / 2)) * (1 + DateCrownModel.jitter(seed * 41 + s) * 0.06);
                Vec3 tip = bladePoint(hub, ahead, side, normal, a0 + step / 2, reach, 0).add(0, -reach * 0.07, 0);
                Vec3 thin = e1.subtract(e0).scale(0.04);
                mesh.quad(e0, e1, tip.add(thin), tip.subtract(thin), 0.2F, 0.6F, 0.8F, 1.0F, shade);
            }
        }
    }

    private static Vec3 bladePoint(Vec3 hub, Vec3 ahead, Vec3 side, Vec3 normal, double angle, double distance, double fold) {
        Vec3 along = ahead.scale(Math.cos(angle)).add(side.scale(Math.sin(angle)));
        // cupped: the sides of the blade rise towards the viewer
        return hub.add(along.scale(distance)).add(normal.scale(distance * (fold + 0.12 * Math.abs(Math.sin(angle / 2)))));
    }

    /**
     * Traveller's palm: long paddle leaves on long stalks, all in one upright plane, so the crown is
     * a single flat fan. The plane runs east to west, or north to south when {@code alongX} is false.
     */
    static void travellerFan(Mesh mesh, Vec3 centre, int count, double scale, float time, float wind, int skip, boolean alongX) {
        Vec3 across = alongX ? new Vec3(1, 0, 0) : new Vec3(0, 0, 1);
        Vec3 face = alongX ? new Vec3(0, 0, 1) : new Vec3(1, 0, 0);
        for (int i = 0; i < count; i++) {
            int seed = 900 + i;
            double angle = -1.5 + 3.0 * i / (count - 1) + DateCrownModel.jitter(seed) * 0.03;
            double sway = Math.sin(time * 0.05 + i * 0.9) * 0.035 * (0.5 + 0.5 * wind);
            Vec3 dir = across.scale(Math.sin(angle + sway)).add(0, Math.cos(angle + sway), 0);
            Vec3 wide = across.scale(Math.cos(angle + sway)).add(0, -Math.sin(angle + sway), 0);
            // the stalks clasp each other, left and right in turn, one above the other
            Vec3 layer = face.scale(i % 2 == 0 ? 0.04 : -0.04);
            Vec3 root = centre.add(across.scale(angle * 0.08 * scale))
                    .add(0, -0.75 * scale * Math.abs(angle) / 1.5 + 0.1 * scale, 0).add(layer);
            Vec3 start = root.add(dir.scale(1.9 * scale));
            tube(mesh, root, start, 0.11 * scale, 0.045 * scale, 5, 0xA9C06A);

            double length = (2.3 + 0.25 * DateCrownModel.jitter(seed + 7)) * scale;
            double half = 0.45 * scale;
            int pieces = 14 / skip;
            Vec3 mid = start;
            Vec3 left = start;
            Vec3 right = start;
            for (int k = 1; k <= pieces; k++) {
                double t = k / (double) pieces;
                double width = half * Math.sqrt(Math.max(0, Math.sin(Math.PI * (0.06 + 0.9 * t))));
                // the tip bends under its own weight, and the wind ripples the blade
                Vec3 next = start.add(dir.scale(length * t)).add(0, -0.35 * scale * t * t, 0)
                        .add(face.scale(Math.sin(time * 0.17 + seed + t * 5) * 0.07 * wind * t));
                Vec3 sweep = dir.scale(length * 0.04);
                Vec3 nextLeft = next.subtract(wide.scale(width)).add(sweep);
                Vec3 nextRight = next.add(wide.scale(width)).add(sweep);
                // the wind splits the blade into ragged strips
                double torn = Math.floorMod(seed * 7 + k, 3) == 0 ? 0.82 : 1;
                int shade = mix(k % 2 == 0 ? 0x8CC04A : 0x6EA63A, 0x2E5A22, i % 3 == 0 ? 0.25 : 0);
                mesh.quad(mid, left, mid.add(nextLeft.subtract(mid).scale(torn)), next, 0.2F, 0.2F, 0.8F, 0.8F, shade);
                mesh.quad(mid, right, mid.add(nextRight.subtract(mid).scale(torn)), next, 0.2F, 0.2F, 0.8F, 0.8F, shade);
                tube(mesh, mid, next, 0.035 * scale * (1.1 - t), 0.035 * scale * (1.1 - t - 1.0 / pieces), 3, 0xC8D888);
                mid = next;
                left = nextLeft;
                right = nextRight;
            }
        }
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
