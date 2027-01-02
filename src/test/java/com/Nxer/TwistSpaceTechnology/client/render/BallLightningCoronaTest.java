package com.Nxer.TwistSpaceTechnology.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BallLightningCoronaTest {

    @Test
    void branchesStayConnectedAndInsideTheMembrane() {
        BallLightningCorona corona = new BallLightningCorona();
        for (int tick = 0; tick < 120; tick++) {
            double release = tick / 119.0;
            double radius = 1.87 + 1.53 * release;
            corona.update(tick / 20.0, radius, release, 3, 5, 16, true);
            for (int i = 0; i < corona.feeds.length; i++) {
                double[][] feed = corona.feeds[i];
                double[][] leader = corona.leaders[i];
                assertJoined(feed[feed.length - 1], leader[0]);
                assertJoined(leader[9], corona.forks[2 * i][0]);
                assertJoined(leader[20], corona.forks[2 * i + 1][0]);
                assertJoined(corona.streamers[i][11], corona.forks[12 + i][0]);
                for (double[] point : leader) assertEquals(radius, distance(point), 1e-9);
            }
            assertContained(corona.feeds);
            assertContained(corona.leaders);
            assertContained(corona.forks);
            assertContained(corona.streamers);
        }
    }

    @Test
    void onlyTheVisibleCoreOccludesTheFarPole() {
        BallLightningCorona corona = new BallLightningCorona();
        corona.update(4.54, 3.4, 1, 0, 15, 0, true);
        assertEquals(0, corona.feeds[0][0][3]);
        assertEquals(1, corona.feeds[3][0][3]);
        corona.update(4.54, 3.4, 1, 0, -15, 0, true);
        assertEquals(1, corona.feeds[0][0][3]);
        assertEquals(0, corona.feeds[3][0][3]);
        corona.update(4.54, 3.4, 1, 0, -15, 0, false);
        for (double[][] feed : corona.feeds) {
            for (double[] point : feed) assertEquals(1, point[3]);
        }
    }

    private static double distance(double[] point) {
        return Math.sqrt(point[0] * point[0] + point[1] * point[1] + point[2] * point[2]);
    }

    private static void assertJoined(double[] a, double[] b) {
        for (int axis = 0; axis < 3; axis++) assertEquals(a[axis], b[axis], 1e-9);
    }

    private static void assertContained(double[][][] paths) {
        for (double[][] path : paths) {
            for (double[] point : path) {
                assertTrue(distance(point) <= 4.2);
                assertTrue(point[3] >= 0 && point[3] <= 1);
            }
        }
    }
}
