package com.Nxer.TwistSpaceTechnology.common.machine.miracletop;

import static com.Nxer.TwistSpaceTechnology.common.machine.miracletop.MiracleTopSecondFormGeometry.sailSign;

import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * How the eight sails of the second shape of the Miracle Top (Experimental) move while the machine is virtualised:
 * the whole of them turning about one axis, and the halves of the 2×2×2 cube they are the corners of twisting now and
 * then. Plain arithmetic on JOML types, touching neither world state nor client classes, so it is covered by
 * {@code MiracleTopSailMotionTest}; {@code MiracleTopExpRenderer} draws by it.
 * <p>
 * Everything here is counted the way {@link MiracleTopSecondFormLiteral} draws the shape, controller on top looking
 * up: {@code x} to its right, {@code y} up, {@code z} south. The carrier faces one fixed way whatever way the
 * controller faces, and the shape is the same from every side, so this frame is the one the sail meshes are baked in.
 * A turn keeps every point as far from the centre of the cube as it was, and a sail turned by a multiple of 90° lands
 * exactly on another sail, so a twist leaves nothing behind: once it is done the sails stand as they did.
 * <p>
 * The force field sphere round the core is covered here too: by the hexagon lattice of the force field texture laid
 * over the sphere as a honeycomb of twenty patches, one for each face of an icosahedron, with a regular pentagon at
 * each of the twelve corners of the solid where five patches meet, see {@link #sphereVertices}.
 */
public final class MiracleTopSailMotion {

    private MiracleTopSailMotion() {}

    /** Nothing is being twisted. */
    public static final int NO_SIDE = -1;

    /** The six halves of the cube: {@code +x, -x, +y, -y, +z, -z}. */
    public static final int SIDES = 6;

    /** The twelve twists there are: three axes, two halves on each, two ways round. */
    public static final int TWISTS = 12;

    private static final Vector3fc[] AXIS = { new Vector3f(1F, 0F, 0F), new Vector3f(0F, 1F, 0F),
        new Vector3f(0F, 0F, 1F) };

    /** Which of {@link #AXIS_X}, {@link #AXIS_Y} and {@link #AXIS_Z} the half is cut off along. */
    public static int axisOf(int side) {
        return side >> 1;
    }

    /** The half towards {@code +x}, {@code +y} or {@code +z}, as against the one towards the negative axis. */
    public static boolean isPositive(int side) {
        return (side & 1) == 0;
    }

    /** The half of the cube along {@code axis} towards {@code positive}. */
    public static int side(int axis, boolean positive) {
        return axis * 2 + (positive ? 0 : 1);
    }

    /** Whether the sail number {@code sail} is one of the four on the half {@code side}. */
    public static boolean sailLiesOn(int sail, int side) {
        return (sailSign(sail, axisOf(side)) > 0) == isPositive(side);
    }

    /**
     * Direction the whole turns about: an axis through the centre of the cube. {@code tiltDegrees} is how far it
     * leans from straight up, 0 to 180; {@code azimuthDegrees} is where it leans to, the way a compass reads in
     * Minecraft: 0 south, 90 west, 180 north, 270 east. The axis standing straight up reads the same whichever way it
     * would lean, so its azimuth makes no difference.
     */
    public static Vector3f turnAxis(float tiltDegrees, float azimuthDegrees, Vector3f destination) {
        float tilt = (float) Math.toRadians(tiltDegrees), azimuth = (float) Math.toRadians(azimuthDegrees);
        float lean = (float) Math.sin(tilt);
        return destination
            .set(-lean * (float) Math.sin(azimuth), (float) Math.cos(tilt), lean * (float) Math.cos(azimuth));
    }

    /**
     * Where the sail number {@code sail} stands this frame. Its mesh is baked round the min corner of the carrier, the
     * middle of the cube being the middle of that cell. The sail is turned about the axis of the cube first if it lies
     * on the half being twisted, then the whole is turned about {@link #turnAxis}. That order is what makes the
     * twist one of the cube itself: the half that turns is the cube's own half, whichever way the whole has been
     * turned by then.
     *
     * @param turnDegrees  how far the whole has turned about its axis, see
     *                     {@link #turnDegrees(boolean, double, double, long, long, float)}
     * @param twistedSide  the half being twisted, or {@link #NO_SIDE}
     * @param twistDegrees how far that half has turned, signed: positive against the clock seen from the positive axis
     */
    public static Matrix4f pose(float carrierX, float carrierY, float carrierZ, float tiltDegrees, float azimuthDegrees,
        float turnDegrees, int twistedSide, float twistDegrees, int sail, Matrix4f destination) {
        destination.translation(carrierX + 0.5F, carrierY + 0.5F, carrierZ + 0.5F);
        if (turnDegrees != 0F) {
            destination
                .rotate((float) Math.toRadians(turnDegrees), turnAxis(tiltDegrees, azimuthDegrees, new Vector3f()));
        }
        if (twistedSide != NO_SIDE && twistDegrees != 0F && sailLiesOn(sail, twistedSide)) {
            Vector3fc axis = AXIS[axisOf(twistedSide)];
            destination.rotate((float) Math.toRadians(twistDegrees), axis.x(), axis.y(), axis.z());
        }
        return destination.translate(-0.5F, -0.5F, -0.5F);
    }

    /**
     * How far the whole has turned by {@code tick + partialTicks}, in degrees within the circle. While it is not
     * turning it stands at {@code angle}, how far it had turned at {@code startTick}; turning, it goes on from there at
     * {@code speed} degrees a tick. The machine anchors the turn with it on the server, at the whole tick, and every
     * client calls it on every frame, so that they all see the whole at one angle.
     */
    public static double turnDegrees(boolean turning, double speed, double angle, long startTick, long tick,
        float partialTicks) {
        if (!turning) return angle;
        // Counted in doubles and taken round the circle: a machine left running for days would wear a float out.
        double turned = angle + speed * ((double) tick - startTick + partialTicks);
        return turned - Math.floor(turned / 360D) * 360D;
    }

    // region The settling of the turn

    /**
     * How long the whole takes to settle back onto the angle it was stopped at, in ticks. Seven eighths of the way are
     * gone in the first half of it and the rest ever more slowly, so that it reads as a gentle give rather than a jump.
     */
    public static final double TURN_SETTLING_TICKS = 5D;

    /**
     * Longer than this without being asked, in ticks, and the whole counts as having been out of sight: a carrier is
     * asked frame by frame while it is on screen, and a frame is a fraction of a tick, a few ticks at the worst frame
     * rates.
     */
    public static final double TURN_UNSEEN_TICKS = 10D;

    /**
     * Where the turn is while the whole settles back onto the angle it was stopped at. Kept from frame to frame for
     * every carrier of its own.
     */
    public static final class TurnSettling {

        private boolean wasTurning, settling;
        /** How far the whole was drawn on the last frame, while it was still turning. */
        private double drawn;
        /** Where the settling set out from, and the moment it did. */
        private double from, since;
        /** The moment of the last frame, {@link Double#NaN} before the first. */
        private double askedAt = Double.NaN;
    }

    /**
     * How far the whole is to be drawn at the moment {@code now}, that is {@code tick + partialTicks} on the client's
     * clock. {@code turned} is how far the machine has the whole at that moment: going on while it turns, and the angle
     * the server stopped it at while it does not.
     * <p>
     * The server anchors a stop at a whole tick of its own, and a client only hears of it a frame or two later; by then
     * it has drawn the whole on past that tick. Going straight over to the anchored angle throws the whole back by what
     * was drawn too much, as many degrees as the speed times the delay. So on the frame the whole is first seen not
     * turning it is left standing where the frame before had it, and from there it settles onto the anchored angle in
     * {@link #TURN_SETTLING_TICKS}, see {@link #settlingTurn}. Every client ends on the same angle, the server's; only
     * the way there is its own.
     * <p>
     * A whole that was not drawn for longer than {@link #TURN_UNSEEN_TICKS} was out of sight, and what it did meanwhile
     * was not seen: it is taken as it stands, even should it have stopped while away, for there is nothing seen to
     * settle back from.
     * <p>
     * Asked twice at one moment, as it is by the two render passes of a frame, it answers the same.
     */
    public static double drawnTurn(TurnSettling settling, boolean turning, double turned, double now) {
        if (Double.isNaN(settling.askedAt) || now - settling.askedAt > TURN_UNSEEN_TICKS) {
            // Not asked for a while: the whole was out of sight, or has just come into it. Whatever it did meanwhile
            // was not seen, so there is nothing to settle from, even should it have stopped while away.
            settling.wasTurning = false;
            settling.settling = false;
        }
        settling.askedAt = now;
        if (turning) {
            settling.wasTurning = true;
            settling.drawn = turned;
            return turned;
        }
        if (settling.wasTurning) {
            // The frame the stop is first seen: stand still where the last frame had it, and count the settling from
            // here.
            settling.wasTurning = false;
            settling.settling = true;
            settling.from = settling.drawn;
            settling.since = now;
            return settling.drawn;
        }
        if (settling.settling) {
            if (now - settling.since >= TURN_SETTLING_TICKS) {
                settling.settling = false;
            } else {
                settling.drawn = settlingTurn(settling.from, turned, now - settling.since, TURN_SETTLING_TICKS);
                return settling.drawn;
            }
        }
        settling.drawn = turned;
        return turned;
    }

    /**
     * The angle on the way from {@code from} to {@code to}, {@code goneBy} ticks into a settling that takes
     * {@code duration} ticks: the shorter way round the circle, seven eighths of it in the first half and the rest ever
     * more slowly; {@code to} itself once the time is up.
     */
    public static double settlingTurn(double from, double to, double goneBy, double duration) {
        double part = Math.min(1D, goneBy / duration);
        // The shorter way round: a difference within -180..180.
        double way = to - from;
        way -= Math.floor((way + 180D) / 360D) * 360D;
        double settled = from + way * (1D - (1D - part) * (1D - part) * (1D - part));
        return settled - Math.floor(settled / 360D) * 360D;
    }

    // endregion

    // region The twists

    /**
     * How the sails twist, as the player set it. Speed in degrees per tick; the wait between two twists in ticks,
     * either one fixed length or a length drawn from a range for every twist.
     */
    public static final class TwistSettings {

        public final float speed;
        public final boolean randomWait;
        public final int wait;
        public final int leastWait;
        public final int longestWait;

        public TwistSettings(float speedDegreesPerTick, boolean randomWait, int fixedWait, int leastWait,
            int longestWait) {
            this.speed = speedDegreesPerTick;
            this.randomWait = randomWait;
            this.wait = fixedWait;
            this.leastWait = Math.min(leastWait, longestWait);
            this.longestWait = Math.max(leastWait, longestWait);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof TwistSettings that)) return false;
            return speed == that.speed && randomWait == that.randomWait
                && wait == that.wait
                && leastWait == that.leastWait
                && longestWait == that.longestWait;
        }

        @Override
        public int hashCode() {
            int hash = Float.floatToIntBits(speed);
            hash = 31 * hash + (randomWait ? 1231 : 1237);
            hash = 31 * hash + wait;
            hash = 31 * hash + leastWait;
            return 31 * hash + longestWait;
        }

        @Override
        public String toString() {
            return "TwistSettings[speed=" + speed
                + ", randomWait="
                + randomWait
                + ", wait="
                + wait
                + ", leastWait="
                + leastWait
                + ", longestWait="
                + longestWait
                + "]";
        }
    }

    /**
     * Where the sequence of twists has got to. Kept from frame to frame, so that a sequence that has run for long is
     * not counted out again from its beginning every frame; it starts over by itself when the settings change or the
     * sequence is begun anew at another tick.
     */
    public static final class Twists {

        private long start = Long.MIN_VALUE;
        private TwistSettings settings;
        private int turn;
        private double from, until, next;
        private int side = NO_SIDE;
        private float target, angle;

        /** The half being twisted right now, or {@link #NO_SIDE}. */
        public int side() {
            return side;
        }

        /** How far that half is turned by right now, in degrees and signed; zero while nothing is being twisted. */
        public float angle() {
            return angle;
        }

        /** Number of the twist going on, or of the last one; zero before the first. */
        public int turn() {
            return turn;
        }
    }

    /**
     * Brings {@code twists} up to the moment {@code tick + partialTicks} of the sequence that began with the machine
     * virtualised, or the settings last changed, at {@code startTick}. A twist takes as many ticks as its angle needs
     * at the speed that was set, and the wait runs from the moment one twist is done to the moment the next begins.
     * <p>
     * Which twist comes next, how far it turns and how long it waits are all drawn from the number of the twist by a
     * fixed hash, not by a random number generator of the client's own: every client works the same sequence out for
     * itself and they all see the same twists, without the server sending a thing. A parameter entered by hand may
     * put the speed at zero; the twists then stand still, which is what a speed of zero means.
     */
    public static void at(Twists twists, TwistSettings settings, long startTick, long tick, float partialTicks) {
        if (twists.start != startTick || !settings.equals(twists.settings)) {
            twists.start = startTick;
            twists.settings = settings;
            twists.turn = 0;
            twists.side = NO_SIDE;
            twists.angle = 0F;
            twists.from = Double.NaN;
            twists.until = Double.NaN;
            twists.next = wait(settings, 1);
        }
        double now = (double) (tick - startTick) + partialTicks;
        if (settings.speed > 0F) {
            // A twist takes at least one tick, so one tick sees at most one begin: the loop ends within the ticks gone
            // by.
            while (now >= twists.next && twists.turn < Integer.MAX_VALUE) {
                twists.turn++;
                twists.from = twists.next;
                twists.side = sideOf(twists.turn);
                twists.target = angleOf(twists.turn);
                twists.until = twists.from + Math.abs(twists.target) / settings.speed;
                twists.next = twists.until + wait(settings, twists.turn + 1);
            }
        }
        boolean going = twists.turn > 0 && now >= twists.from && now < twists.until;
        if (going) {
            twists.angle = twists.target * (float) Math.min(1D, (now - twists.from) / (twists.until - twists.from));
        } else {
            twists.side = NO_SIDE;
            twists.angle = 0F;
        }
    }

    /** Ticks to wait before the twist number {@code turn}: the fixed wait, or one drawn from the range. */
    public static int wait(TwistSettings settings, int turn) {
        if (!settings.randomWait) return Math.max(0, settings.wait);
        int span = settings.longestWait - settings.leastWait + 1;
        return Math.max(0, settings.leastWait + (int) Long.remainderUnsigned(draw(turn, 0x9E3779B9L), span));
    }

    /** Half the twist number {@code turn} turns: one of the six, each as often as any other. */
    public static int sideOf(int turn) {
        return (int) Long.remainderUnsigned(draw(turn, 0x51ED2701L), TWISTS) >> 1;
    }

    /** Signed angle of the twist number {@code turn}: 90 or 180 degrees, either way round. */
    public static float angleOf(int turn) {
        float degrees = (draw(turn, 0x2545F491L) & 1L) == 0L ? 90F : 180F;
        return (Long.remainderUnsigned(draw(turn, 0x51ED2701L), TWISTS) & 1L) != 0L ? -degrees : degrees;
    }

    /**
     * A whole number out of the number of a twist and a salt. SplitMix64 on the two together: it comes out the same
     * on every machine, Java's own random generators being seeded and mixed in ways that may change between versions.
     */
    private static long draw(long turn, long salt) {
        long mixed = turn * 0x9E3779B97F4A7C15L + salt * 0x632BE59BD9B4E019L;
        mixed = (mixed ^ (mixed >>> 31)) * 0xBF58476D1CE4E5B9L;
        mixed = (mixed ^ (mixed >>> 29)) * 0x94D049BB133111EBL;
        return mixed ^ (mixed >>> 32);
    }

    // endregion

    // region The sphere

    /**
     * Fewest and most triangles along one edge of each of the twenty patches the force field sphere is covered with;
     * the mesh takes as many as {@link #sphereDivisions} says. The hexagons come out regular where one triangle of the
     * mesh falls to every corner of the honeycomb, so the mesh is cut as finely as there are hexagons along the edge.
     * The fewest keeps the outline of the sphere round where the hexagons are very large; the most keeps the mesh small
     * where they are very small, past a twenty-fourth of the edge making no difference to the look.
     */
    public static final int SPHERE_DIVISIONS_LEAST = 6, SPHERE_DIVISIONS_MOST = 24;

    /**
     * Triangles along one edge of each patch of the sphere whose lattice has {@code hexes} hexagons along the edge,
     * see {@link #sphereHexes}: as many as that, between {@link #SPHERE_DIVISIONS_LEAST} and
     * {@link #SPHERE_DIVISIONS_MOST}.
     */
    public static int sphereDivisions(int hexes) {
        return Math.max(SPHERE_DIVISIONS_LEAST, Math.min(SPHERE_DIVISIONS_MOST, hexes));
    }

    /**
     * Width of a hexagon of the lattice as the tube of the first shape shows it: the tile goes round that tube in
     * {@link MiracleTopRingGeometry#BARRIER_SIDES} facets of {@link MiracleTopRingGeometry#BARRIER_TEXTURE_PER_SIDE}
     * widths each, and three hexagons go across the tile.
     */
    private static final float TUBE_HEX_WIDTH = (float) (2 * Math.PI
        * MiracleTopRingGeometry.BARRIER_RADIUS
        / (MiracleTopRingGeometry.BARRIER_SIDES * MiracleTopRingGeometry.BARRIER_TEXTURE_PER_SIDE)
        / 3);

    /**
     * Mean width of the hexagons of a sphere of radius 1 whose patches carry one hexagon along each edge of the
     * icosahedron: the twenty patches hold {@code 10} hexagons among them over {@code 4π}, and a hexagon {@code w}
     * wide takes {@code sqrt(3)/2 w²}.
     */
    private static final float HEX_WIDTH_PER_RADIUS = (float) Math.sqrt(4 * Math.PI / (5 * Math.sqrt(3)));

    /**
     * Hexagons along one edge of the twenty patches of the force field sphere of {@code radius}, for its hexagons to be
     * about the size of those of the first shape's tube at a pattern size of one, {@code patternScale} times that.
     * Rounded to a whole one, a lattice starting and ending on hexagons. A pattern size of zero, should one ever turn
     * up, is taken as the size drawn.
     */
    public static int sphereHexes(float radius, float patternScale) {
        float scale = patternScale > 0F ? patternScale : 1F;
        return Math.max(1, Math.round(HEX_WIDTH_PER_RADIUS * radius / (TUBE_HEX_WIDTH * scale)));
    }

    /**
     * The texture is {@code sqrt(3)/2} as wide as it is long, which is what makes its hexagons regular where the tube
     * of the first shape stretches it. Lengths in the lattice are taken accordingly, heights counting for more than
     * widths.
     */
    private static final float TEXTURE_ASPECT = (float) (2 / Math.sqrt(3));

    /** Corners of the icosahedron by number: the one on top, the one below, and the two rings of five between. */
    private static final int TOP = 0, BOTTOM = 1, UPPER_RING = 2, LOWER_RING = 7;

    /** The twelve corners of the icosahedron the sphere is covered by, one cell from its middle. */
    private static final Vector3f[] PATCH_CORNERS = patchCorners();

    /** The twenty patches of the sphere, the three corners of each counted against the clock seen from outside. */
    private static final int[][] PATCHES = patches();

    /**
     * Where the three corners of each patch stand in the lattice, in widths and heights of the texture, for a patch
     * one hexagon to the edge; see {@link #sphereTexture}.
     */
    private static final Vector2f[][] PATCH_LATTICE_CORNERS = patchLatticeCorners();

    /** Number of patches the force field sphere is covered with. */
    public static int spherePatchCount() {
        return PATCHES.length;
    }

    /**
     * Which corner of the icosahedron, see {@link #sphereCorner}, the corner number {@code corner} of {@code patch} is.
     */
    public static int spherePatchCorner(int patch, int corner) {
        return PATCHES[patch][corner];
    }

    /** A corner of the icosahedron by number, one cell from the middle of the sphere. */
    public static Vector3f sphereCorner(int corner) {
        return new Vector3f(PATCH_CORNERS[corner]);
    }

    /** Where the corner number {@code corner} of {@code patch} stands in the lattice: {@code u} and {@code v}. */
    public static float[] spherePatchLatticeCorner(int patch, int corner) {
        Vector2f cornerAt = PATCH_LATTICE_CORNERS[patch][corner];
        return new float[] { cornerAt.x, cornerAt.y };
    }

    private static Vector3f[] patchCorners() {
        Vector3f[] corners = new Vector3f[12];
        corners[TOP] = new Vector3f(0F, 1F, 0F);
        corners[BOTTOM] = new Vector3f(0F, -1F, 0F);
        // Each ring lies as far from the middle of its half as makes every edge of the solid one length.
        float high = (float) (1 / Math.sqrt(5)), wide = (float) (2 / Math.sqrt(5));
        for (int k = 0; k < 5; k++) {
            float around = (float) (2 * Math.PI * k / 5);
            corners[UPPER_RING
                + k] = new Vector3f(wide * (float) Math.cos(around), high, wide * (float) Math.sin(around));
            float below = around + (float) (Math.PI / 5);
            corners[LOWER_RING
                + k] = new Vector3f(wide * (float) Math.cos(below), -high, wide * (float) Math.sin(below));
        }
        return corners;
    }

    private static int[][] patches() {
        int[][] patches = new int[20][];
        int at = 0;
        for (int k = 0; k < 5; k++) {
            int upper = UPPER_RING + k, next = UPPER_RING + (k + 1) % 5;
            int lower = LOWER_RING + k, following = LOWER_RING + (k + 1) % 5;
            patches[at++] = new int[] { TOP, upper, next };
            patches[at++] = new int[] { upper, lower, next };
            patches[at++] = new int[] { lower, following, next };
            patches[at++] = new int[] { BOTTOM, following, lower };
        }
        // Counted against the clock seen from outside, whichever way round they were written down.
        for (int[] patch : patches) {
            if (!againstTheClock(patch)) {
                int swap = patch[1];
                patch[1] = patch[2];
                patch[2] = swap;
            }
        }
        return patches;
    }

    /** Whether the three corners of a patch, in their order, run against the clock seen from outside the solid. */
    private static boolean againstTheClock(int[] patch) {
        Vector3fc a = PATCH_CORNERS[patch[0]], b = PATCH_CORNERS[patch[1]], c = PATCH_CORNERS[patch[2]];
        Vector3f along = new Vector3f(b).sub(a), across = new Vector3f(c).sub(a);
        return along.cross(across)
            .dot(
                new Vector3f(a).add(b)
                    .add(c))
            > 0F;
    }

    /**
     * The corners of every patch in the lattice. The first patch has a hexagon's middle at the origin of the texture,
     * one a hexagon to the right of it and one a hexagon over and half a row down from the first. Every other patch is
     * laid out as the mirror image of a patch next to it across the edge they share: its two shared corners stand
     * where that patch has them, and its third on the far side of the line through them.
     */
    private static Vector2f[][] patchLatticeCorners() {
        Vector2f[][] corners = new Vector2f[PATCHES.length][];
        corners[0] = new Vector2f[] { new Vector2f(0F, 0F), new Vector2f(1F / 3, 0F), new Vector2f(1F / 6, 1F / 4) };
        boolean[] laidOut = new boolean[PATCHES.length];
        laidOut[0] = true;
        // From the first patch outwards, every patch next to one laid out in its turn.
        for (int count = 1; count < PATCHES.length;) {
            int before = count;
            for (int patch = 0; patch < PATCHES.length; patch++) {
                if (laidOut[patch]) continue;
                for (int neighbour = 0; neighbour < PATCHES.length && corners[patch] == null; neighbour++) {
                    if (laidOut[neighbour]) corners[patch] = mirrorPatch(patch, neighbour, corners[neighbour]);
                }
                if (corners[patch] != null) {
                    laidOut[patch] = true;
                    count++;
                }
            }
            if (count == before) throw new IllegalStateException("The patches of the sphere do not hang together");
        }
        return corners;
    }

    /**
     * The corners of {@code patch} in the lattice as the mirror image of {@code neighbour} across the edge they share,
     * or null where they share no edge.
     */
    private static Vector2f[] mirrorPatch(int patch, int neighbour, Vector2f[] ofNeighbour) {
        int[] mine = PATCHES[patch], theirs = PATCHES[neighbour];
        int own = -1, theirOwn = -1, shared = 0;
        for (int i = 0; i < 3; i++) {
            if (indexOf(theirs, mine[i]) < 0) own = i;
            else shared++;
            if (indexOf(mine, theirs[i]) < 0) theirOwn = i;
        }
        if (shared != 2) return null;
        Vector2f[] corners = new Vector2f[3];
        for (int i = 0; i < 3; i++) {
            if (i != own) corners[i] = ofNeighbour[indexOf(theirs, mine[i])];
        }
        corners[own] = mirrored(ofNeighbour[theirOwn], corners[(own + 1) % 3], corners[(own + 2) % 3]);
        return corners;
    }

    private static int indexOf(int[] values, int value) {
        for (int i = 0; i < values.length; i++) {
            if (values[i] == value) return i;
        }
        return -1;
    }

    /**
     * {@code point} mirrored across the line from {@code from} to {@code to}, lengths taken as the lattice takes them.
     */
    private static Vector2f mirrored(Vector2f point, Vector2f from, Vector2f to) {
        Vector2f along = new Vector2f(to).sub(from), across = new Vector2f(point).sub(from);
        float stretched = TEXTURE_ASPECT * TEXTURE_ASPECT;
        float squared = along.x * along.x + along.y * along.y * stretched;
        float reached = 2F * (across.x * along.x + across.y * along.y * stretched) / squared;
        return new Vector2f(from).add(along.mul(reached))
            .sub(across);
    }

    /**
     * Where in the lattice of the texture the point with the corner weights {@code b0}, {@code b1} and {@code b2} of
     * {@code patch} is drawn from, for a patch one hexagon to the edge: {@code u} in widths of the texture and
     * {@code v} in heights of it. The three corners of a patch stand on the middles of three hexagons that touch one
     * another, and every other point of the patch stands where its weights have it among the three. Nothing more is
     * done to the lattice: the hexagons come out regular because of where the nodes of the mesh stand, see
     * {@link #sphereNode}, not because the lattice were bent to fit the sphere. Bending it is what tore the lattice
     * apart at the corners of the solid once: a pull towards the middle of a patch moved the corners of the patch off
     * their hexagons' middles, and the five patches round a corner of the solid each drew that corner from a place of
     * their own.
     * <p>
     * The patches are laid out in the lattice each as the mirror image of its neighbour across the edge they share.
     * Every edge of every patch lies on a line of the lattice through the middles of a row of its hexagons, with a
     * middle at each end, and a point of such an edge has no share in the third corner of the patch: so the nodes of
     * the
     * mesh along an edge are drawn from that line, as far along it as they are along the edge. Two patches next to each
     * other need not have the two middles of their seam in the same places of the lattice: a whole tile's width or
     * height apart, or turned a sixth of a turn round the middle they share, the honeycomb is the same, and it is the
     * same again on both sides of any such line. So each patch draws its half of one honeycomb, and the lattice carries
     * on without a break wherever two patches meet; at a corner of the solid the five patches round it all draw it from
     * the middle of a hexagon, and the hexagon there has five sides, a sector of it wanting.
     */
    public static float[] sphereTexture(int patch, float b0, float b1, float b2) {
        Vector2f[] lattice = PATCH_LATTICE_CORNERS[patch];
        float[] weight = { b0, b1, b2 };
        float u = 0F, v = 0F;
        for (int i = 0; i < 3; i++) {
            u += weight[i] * lattice[i].x;
            v += weight[i] * lattice[i].y;
        }
        return new float[] { u, v };
    }

    /**
     * Mesh of a sphere of radius 1 about the origin: five floats per vertex in the order {@code x, y, z, u, v}, four
     * vertices per facet, one facet per triangle. A facet is a triangle with its third corner given twice, as quads are
     * drawn. The sphere is covered by twenty patches, one for each face of an icosahedron with a corner on top and one
     * below, each cut into {@code divisions} rows of triangles counted from its first corner. The honeycomb is drawn
     * over the sphere so that the middle of every small triangle is a corner of it: the nodes of the mesh are the
     * middles of the hexagons, see {@link #sphereNode}, and the lattice of the texture, one hexagon along the edge of a
     * patch, is scaled by {@link #sphereHexes} in the shader. The facets wind counter-clockwise seen from outside, so
     * the sphere can be drawn with back-face culling on, either wall alone.
     */
    public static float[] sphereVertices(int divisions) {
        float[] vertices = new float[PATCHES.length * divisions * divisions * 4 * 5];
        int at = 0;
        for (int patch = 0; patch < PATCHES.length; patch++) {
            // Every node once: a node belongs to as many as six triangles.
            float[][] nodes = new float[(divisions + 1) * (divisions + 2) / 2][];
            for (int row = 0; row <= divisions; row++) {
                for (int column = 0; column <= row; column++) {
                    nodes[place(row, column)] = sphereNode(patch, row, column, divisions);
                }
            }
            for (int row = 0; row < divisions; row++) {
                for (int column = 0; column <= row; column++) {
                    // Rows of triangles counted from the first corner of the patch: one standing on its point in every
                    // row and place, and one hanging from its point everywhere but the edge of the row.
                    at = facet(
                        vertices,
                        at,
                        nodes[place(row, column)],
                        nodes[place(row + 1, column)],
                        nodes[place(row + 1, column + 1)]);
                    if (column < row) {
                        at = facet(
                            vertices,
                            at,
                            nodes[place(row, column)],
                            nodes[place(row + 1, column + 1)],
                            nodes[place(row, column + 1)]);
                    }
                }
            }
        }
        return vertices;
    }

    /** Where in the array of a patch's nodes the one at {@code row} and {@code column} is kept: row under row. */
    private static int place(int row, int column) {
        return row * (row + 1) / 2 + column;
    }

    /**
     * The node at {@code row} and {@code column} of the triangles of {@code patch}: where it stands on the sphere and
     * what it is drawn from, in the order {@code x, y, z, u, v}. Its weights in the three corners of the patch, in
     * their order, are {@code 1 - row/divisions}, {@code (row - column)/divisions} and {@code column/divisions}; what
     * it is drawn from follows from them alone, see {@link #sphereTexture}.
     * <p>
     * Where it stands is the mean of three ways of reaching the place, one from each corner of the patch: from the
     * corner, along a great circle to the point of the edge opposite that lies as far along the edge as the two other
     * weights have it, and from there along a great circle the share of the way across that those two make together.
     * Each way alone would lay the rows of hexagons out evenly as seen from its own corner only; the three together
     * give the hexagons one size over the whole sphere, and a regular pentagon at each of the twelve corners of the
     * solid, where five patches meet. Along an edge of the solid all three give the same point, the edge divided by
     * equal angles, and at a corner all three give the corner. So the nodes on an edge shared by two patches are the
     * same on both sides, and the honeycomb carries on from one patch into the other without a break.
     */
    public static float[] sphereNode(int patch, int row, int column, int divisions) {
        int[] corner = PATCHES[patch];
        Vector3fc a = PATCH_CORNERS[corner[0]], b = PATCH_CORNERS[corner[1]], c = PATCH_CORNERS[corner[2]];
        float w0 = 1F - (float) row / divisions, w1 = (float) (row - column) / divisions,
            w2 = (float) column / divisions;
        Vector3f onSphere = across(a, b, c, w1, w2).add(across(b, c, a, w2, w0))
            .add(across(c, a, b, w0, w1))
            .normalize();
        float[] texture = sphereTexture(patch, w0, w1, w2);
        return new float[] { onSphere.x, onSphere.y, onSphere.z, texture[0], texture[1] };
    }

    /**
     * The point of a patch, seen from its corner {@code first}, with the weights {@code ofSecond} and {@code ofThird}
     * in the other two: the point {@code ofThird} of the way along the great circle from the corner {@code second} to
     * the corner {@code third}, in both their share, and from {@code first} along a great circle to it, in all three.
     */
    private static Vector3f across(Vector3fc first, Vector3fc second, Vector3fc third, float ofSecond, float ofThird) {
        float both = ofSecond + ofThird;
        return along(first, along(second, third, both > 0F ? ofThird / both : 0F), both);
    }

    /**
     * The point {@code share} of the way along the great circle from {@code from} to {@code to}, both one cell from the
     * middle of the sphere.
     */
    private static Vector3f along(Vector3fc from, Vector3fc to, float share) {
        float angle = (float) Math.acos(Math.max(-1F, Math.min(1F, from.dot(to))));
        float sine = (float) Math.sin(angle);
        return new Vector3f(from).mul((float) Math.sin((1F - share) * angle) / sine)
            .add(new Vector3f(to).mul((float) Math.sin(share * angle) / sine))
            .normalize();
    }

    private static int facet(float[] vertices, int at, float[] a, float[] b, float[] c) {
        at = vertex(vertices, at, a);
        at = vertex(vertices, at, b);
        at = vertex(vertices, at, c);
        // A quad with two corners fallen together.
        return vertex(vertices, at, c);
    }

    private static int vertex(float[] vertices, int at, float[] node) {
        System.arraycopy(node, 0, vertices, at, 5);
        return at + 5;
    }

    /**
     * Whether the line of sight from the eye to {@code (fx, fy, fz)} enters the sphere of {@code radius} round
     * {@code (cx, cy, cz)} before it gets there. Then the point lies behind the sphere, and glass there has to be
     * drawn ahead of the sphere or it shows through an opaque film. The fragment shader of the sail glass makes this
     * very test on every fragment; over there the eye is the origin, which is why the working here is counted from it.
     */
    public static boolean sightEntersSphere(float fx, float fy, float fz, float cx, float cy, float cz, float radius) {
        float a = fx * fx + fy * fy + fz * fz;
        float b = -2F * (fx * cx + fy * cy + fz * cz);
        float c = cx * cx + cy * cy + cz * cz - radius * radius;
        float discriminant = b * b - 4F * a * c;
        // The sight is no length at all, or never comes near the sphere.
        if (a < 1E-6F || discriminant < 0F) return false;
        float root = (float) Math.sqrt(discriminant);
        // From outside the sphere the wall is where the sight enters it; from inside, where it leaves it.
        float t = c > 0F ? (-b - root) / (2F * a) : (-b + root) / (2F * a);
        return t > 0F && t < 1F;
    }

    // endregion
}
