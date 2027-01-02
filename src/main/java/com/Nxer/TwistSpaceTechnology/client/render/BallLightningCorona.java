package com.Nxer.TwistSpaceTechnology.client.render;

/** Six pole contacts, each feeding a travelling discharge and two shorter forks on the plasma surface. */
final class BallLightningCorona {

    private static final double TAU = Math.PI * 2;
    private static final double CONTACT_LATITUDE = Math.acos(.4);
    private static final int SEGMENTS = 32;
    private static final int FORK_SEGMENTS = 12;
    final double[][][] feeds = new double[6][13][4];
    final double[][][] leaders = new double[6][SEGMENTS + 1][4];
    final double[][][] forks = new double[18][FORK_SEGMENTS + 1][4];
    final double[][][] streamers = new double[6][21][4];
    private double eyeX, eyeY, eyeZ, surface;

    void update(double time, double radius, double release, double vx, double vy, double vz, boolean core) {
        eyeX = vx;
        eyeY = vy;
        eyeZ = vz;
        surface = core ? radius : 0;
        for (int i = 0; i < feeds.length; i++) {
            int pole = i < 3 ? -1 : 1;
            double azimuth = TAU * (i % 3) / 3 + pole * .91;
            double seed = i * 19.37;
            double drift = time * 1.71 + seed;
            double sweep = .78 * Math.sin(drift) + .46 * Math.cos(time * 2.8 + seed);
            double length = 1.43 + .31 * Math.cos(drift * .78) + .22 * release;
            double crest = (time * 1.35 + i * .39) % 1.65 - .22;
            for (int j = 0; j <= SEGMENTS; j++) {
                double u = (double) j / SEGMENTS;
                double bend = Math.sin(u * Math.PI);
                double lon = azimuth + .53
                    + sweep * u
                    + .36 * bend * Math.sin(drift + u * 6)
                    + jitter(time, seed, j) * Math.min(1, u * 6);
                double lat = pole * (CONTACT_LATITUDE - length * u)
                    + bend * (.12 * Math.cos(u * 12 - drift) + jitter(time, seed + 4, j) * .68);
                double brightness = (.63 + .37 * pulse(crest - u)) * (1 - u * u * u);
                point(leaders[i][j], lon, lat, radius, brightness);
                if (j == 9 || j == 20) {
                    int side = j == 9 ? -1 : 1;
                    int fork = i * 2 + (j == 9 ? 0 : 1);
                    double turn = side * (.56 + .21 * Math.cos(drift + j));
                    double slope = .39 * Math.sin(seed + j + time * 2.4);
                    for (int k = 0; k <= FORK_SEGMENTS; k++) {
                        double v = (double) k / FORK_SEGMENTS;
                        double a = lon + turn * v + jitter(time, seed + j, k) * .58;
                        double b = lat + slope * v + jitter(time, seed - j, k) * .62;
                        double lift = (.025 + .09 * release) * v * v;
                        point(forks[fork][k], a, b, radius * (1 + lift), brightness * (1 - v * v));
                    }
                }
            }
            feed(i, pole, azimuth, time, release);
            streamer(i, time, radius, release);
        }
    }

    private void streamer(int i, double time, double radius, double release) {
        double seed = i * 17.31;
        double drift = seed + time * 2.12;
        double spark = .5 + .5 * Math.sin(drift * 2.3);
        double reach = 1.11 + .19 * spark + .36 * release;
        double lon = TAU * i / streamers.length + .33 * Math.sin(drift);
        double lat = .43 * Math.cos(drift * .73) + .12 * Math.sin(seed);
        double strength = .37 + .36 * spark + .27 * release;
        for (int j = 0; j < streamers[i].length; j++) {
            double u = (double) j / (streamers[i].length - 1);
            double a = lon + .31 * Math.sin(5 * u + drift) + jitter(time, seed, j);
            double b = lat + .13 * Math.cos(8 * u - drift) + jitter(time, seed + 7, j);
            double r = radius * .36 * (1 - u) + Math.min(4.12, radius * reach) * u;
            double glow = strength * Math.sin(Math.PI * u) * (1 + .32 * u);
            point(streamers[i][j], a, b, r, glow);
            if (j != 11) continue;
            for (int k = 0; k <= FORK_SEGMENTS; k++) {
                double f = (double) k / FORK_SEGMENTS;
                double branch = a + f * .52 * Math.sin(drift) + jitter(time, seed, k) * .64;
                double tip = b + f * .45 * Math.cos(drift) + jitter(time, seed + 2, k) * .72;
                point(forks[12 + i][k], branch, tip, r + radius * .31 * f, glow * (1 - f));
            }
        }
    }

    private void feed(int i, int pole, double azimuth, double time, double release) {
        double[] contact = leaders[i][0];
        for (int j = 0; j < feeds[i].length; j++) {
            double u = (double) j / (feeds[i].length - 1);
            double[] v = feeds[i][j];
            double spread = Math.sin(Math.PI * u) * (2.6 + release);
            v[0] = (1 - u) * 1.35 * Math.cos(azimuth) + u * contact[0] + spread * jitter(time, i, j);
            v[1] = (1 - u) * pole * 3.97 + u * contact[1];
            v[2] = (1 - u) * 1.35 * Math.sin(azimuth) + u * contact[2] + spread * jitter(time, i + 8, j);
            // Fade the far electrode's feed where the ray to the camera enters the sphere.
            double dx = eyeX - v[0], dy = eyeY - v[1], dz = eyeZ - v[2];
            double depth = v[0] * dx + v[1] * dy + v[2] * dz;
            double t = clamp(-depth / Math.max(.0001, dx * dx + dy * dy + dz * dz));
            double x = v[0] + t * dx, y = v[1] + t * dy, z = v[2] + t * dz;
            v[3] = clamp(1 + 8 * (Math.sqrt(x * x + y * y + z * z) - surface));
        }
    }

    private static double jitter(double time, double seed, int step) {
        if (step == 0) return 0;
        double p = seed + step * 73.17;
        return .053 * Math.sin(p * 1.43 + time * 12) + .048 * Math.sin(p * p - time * 16);
    }

    private static double pulse(double distance) {
        return 1 / (1 + 90 * distance * distance);
    }

    private static double clamp(double x) {
        return Math.max(0, Math.min(1, x));
    }

    private void point(double[] v, double lon, double lat, double radius, double intensity) {
        double x = Math.cos(lat) * Math.cos(lon), y = Math.sin(lat), z = Math.cos(lat) * Math.sin(lon);
        v[0] = x * radius;
        v[1] = y * radius;
        v[2] = z * radius;
        // The rear hemisphere fades through the plasma. Leave the white centre clear on the near side.
        double dx = eyeX - v[0], dy = eyeY - v[1], dz = eyeZ - v[2];
        double normal = (x * dx + y * dy + z * dz) / Math.sqrt(Math.max(.0001, dx * dx + dy * dy + dz * dz));
        double projected = radius * Math.sqrt(Math.max(0, 1 - normal * normal));
        double visible = surface == 0 ? 1 : clamp(.85 + 3 * normal) * clamp((projected / surface - .32) * 4);
        v[3] = clamp(intensity * visible);
    }
}
