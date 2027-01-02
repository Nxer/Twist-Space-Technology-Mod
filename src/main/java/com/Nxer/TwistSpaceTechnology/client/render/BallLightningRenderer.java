package com.Nxer.TwistSpaceTechnology.client.render;

import java.nio.DoubleBuffer;
import java.nio.FloatBuffer;

import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import com.Nxer.TwistSpaceTechnology.client.render.structure.StructureRenderMesh;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallGeometry.Cell;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallMotion;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallMotion.Layer;
import com.Nxer.TwistSpaceTechnology.common.tile.BallLightningRenderTile;
import com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

public final class BallLightningRenderer extends TileEntitySpecialRenderer {

    private static final double TAU = 2 * Math.PI;
    private static final double SHELL_RADIUS = 4.2;
    private static final int LAT = 28, LON = 56;
    private static final double[][] SHELL = shellVertices();
    private static final int[][] AXES = { { 1, 0, 0 }, { 0, -1, 0 }, { 0, 0, 1 } };
    private final StructureRenderMesh.Cache<Long, Cell> meshes = new StructureRenderMesh.Cache<>();
    private final FloatBuffer transform = BufferUtils.createFloatBuffer(16);
    private final DoubleBuffer glassPlane = BufferUtils.createDoubleBuffer(4);
    private final int[] axis = new int[3];
    private final BallLightningCorona corona = new BallLightningCorona();

    public BallLightningRenderer() {
        ClientRegistry.bindTileEntitySpecialRenderer(BallLightningRenderTile.class, this);
        MinecraftForge.EVENT_BUS.register(this);
        FMLCommonHandler.instance()
            .bus()
            .register(this);
    }

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partial) {
        BallLightningRenderTile anchor = (BallLightningRenderTile) tile;
        if (anchor.tier() == 0) return;
        double clock = (double) anchor.getWorldObj()
            .getTotalWorldTime() + partial;
        BallMotion motion = anchor.motion();
        double speed = motion.speed(clock);
        double phase = anchor.phaseSeconds(clock);
        int pass = MinecraftForgeClient.getRenderPass();
        float oldLightX = OpenGlHelper.lastBrightnessX, oldLightY = OpenGlHelper.lastBrightnessY;
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        try {
            GL11.glTranslated(x + .5, y + .5, z + .5);
            orient(anchor.facing());
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthFunc(GL11.GL_LEQUAL);
            double dx = ActiveRenderInfo.objectX - x - .5;
            double dy = ActiveRenderInfo.objectY - y - .5;
            double dz = ActiveRenderInfo.objectZ - z - .5;
            double vx = viewComponent(0, dx, dy, dz);
            double vy = viewComponent(4, dx, dy, dz);
            double vz = viewComponent(8, dx, dy, dz);
            // Angelica can write translucent terrain depth before pass 1. Only foreground glass belongs there.
            if (pass != 1) {
                setGlassPlane(vx, vy, vz, false);
                drawStructure(anchor, clock, phase, speed, false);
                beginGlow();
                GL11.glDisable(GL11.GL_TEXTURE_2D);
                GL11.glPushMatrix();
                try {
                    drawChamber(anchor, vx, vy, vz, clock, phase, speed);
                } finally {
                    GL11.glPopMatrix();
                }
            }
            if (pass != 0) {
                setGlassPlane(vx, vy, vz, true);
                drawStructure(anchor, clock, phase, speed, true);
            }
        } finally {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, oldLightX, oldLightY);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }

    private void setGlassPlane(double vx, double vy, double vz, boolean front) {
        // Separate glass at the chamber's tangent circle before rotating either ring.
        double sign = front ? 1 : -1;
        double offset = Math.min(SHELL_RADIUS * SHELL_RADIUS, vx * vx + vy * vy + vz * vz);
        glassPlane.clear();
        glassPlane.put(sign * vx)
            .put(sign * vy)
            .put(sign * vz)
            .put(-sign * Math.max(.0001, offset))
            .flip();
        GL11.glClipPlane(GL11.GL_CLIP_PLANE0, glassPlane);
    }

    private void drawStructure(BallLightningRenderTile anchor, double clock, double phase, double speed,
        boolean front) {
        int tier = anchor.tier();
        BallMotion motion = anchor.motion();
        bindTexture(TextureMap.locationBlocksTexture);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        int light = anchor.getWorldObj()
            .getLightBrightnessForSkyBlocks(anchor.xCoord, anchor.yCoord, anchor.zCoord, 0);

        StructureRenderMesh<Cell> inner = anchor.managedTier() >= 2 && motion.visible(Layer.INNER_RING)
            ? mesh(2, anchor.coilTier())
            : null;
        StructureRenderMesh<Cell> outer = anchor.managedTier() >= 3 && motion.visible(Layer.OUTER_RING)
            ? mesh(3, anchor.coilTier())
            : null;
        double innerAngle = motion.innerAt(clock), outerAngle = motion.outerAt(clock);
        if (!front) {
            drawRing(inner, innerAngle, light, true, 0);
            drawRing(outer, outerAngle, light, true, 0);
        }
        double innerPulse = pulse(phase, tier == 2 ? 0 : 1.02, tier == 2 ? 1.85 : 2.52, 3.09, 4.48);
        double outerPulse = pulse(phase, 0, 1.38, 1.98, 3.61);
        double innerLight = motion.visible(Layer.INNER_GLOW) ? speed * (.035 + .965 * innerPulse) : 0;
        double outerLight = motion.visible(Layer.OUTER_GLOW) ? speed * (.035 + .965 * outerPulse) : 0;
        double start = tier == 1 ? 0 : tier == 2 ? 1.6 : 2.3;
        double receiver = motion.visible(Layer.POLES) ? speed * pulse(phase, start, 3.51, 3.83, 4.68) : 0;
        GL11.glEnable(GL11.GL_CLIP_PLANE0);
        try {
            if (!front) {
                drawRing(outer, outerAngle, light, false, outerLight);
                drawRing(inner, innerAngle, light, false, innerLight);
            }
            if (receiver > .001) {
                GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
                GL11.glPolygonOffset(-1, -1);
                drawLitGlass(mesh(1, 0), receiver);
                GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
            }
            if (front) {
                drawRing(inner, innerAngle, light, false, innerLight);
                drawRing(outer, outerAngle, light, false, outerLight);
            }
        } finally {
            GL11.glDisable(GL11.GL_CLIP_PLANE0);
        }
    }

    private static void drawRing(StructureRenderMesh<Cell> ring, double angle, int light, boolean base,
        double emission) {
        if (ring == null) return;
        GL11.glPushMatrix();
        GL11.glRotated(angle, 0, 1, 0);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, .1f);
        GL11.glColor4f(1, 1, 1, 1);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light & 65535, light >>> 16);
        if (base) {
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glDepthMask(true);
            ring.drawBase();
        } else {
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDepthMask(false);
            GL11.glColor4f(1, 1, 1, 1);
            if (emission < 1) ring.drawAccent();
            drawLitGlass(ring, emission);
        }
        GL11.glPopMatrix();
    }

    private static void beginGlow() {
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDepthMask(false);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
    }

    private static void drawLitGlass(StructureRenderMesh<Cell> mesh, double light) {
        if (mesh == null || light <= .001) return;
        // Reuse the same faces without the glass texture so the pulse peaks at a uniform colour.
        beginGlow();
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        try {
            GL11.glColor4f(.40f, .85f, 1, (float) light);
            mesh.drawAccent();
        } finally {
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glColor4f(1, 1, 1, 1);
        }
    }

    private StructureRenderMesh<Cell> mesh(int part, int coilTier) {
        long key = ((long) part << 32) | (coilTier & 0xFFFFFFFFL);
        return meshes.get(key, () -> BallLightningMesh.create(part, coilTier));
    }

    private void orient(ExtendedFacing facing) {
        transform.clear();
        for (int[] direction : AXES) {
            facing.getWorldOffset(direction, axis);
            transform.put(axis[0])
                .put(axis[1])
                .put(axis[2])
                .put(0);
        }
        transform.put(0)
            .put(0)
            .put(0)
            .put(1)
            .flip();
        GL11.glMultMatrix(transform);
    }

    private static double[][] shellVertices() {
        double[][] vertices = new double[(LAT + 1) * (LON + 1)][5];
        for (int i = 0; i <= LAT; i++) {
            double theta = Math.PI * i / LAT;
            for (int j = 0; j <= LON; j++) {
                double phi = TAU * j / LON;
                double[] v = vertices[i * (LON + 1) + j];
                v[0] = Math.sin(theta) * Math.cos(phi);
                v[1] = Math.cos(theta);
                v[2] = Math.sin(theta) * Math.sin(phi);
                // Store two phases of a continuous 3D field so the plasma has no texture seam.
                double wave = v[0] * 7 - v[1] * 5 + v[2] * 4 + 2 * Math.sin(v[1] * 6 + v[2] * 5);
                double curl = v[2] * 11 + v[1] * 9 + 2.4 * Math.cos(v[0] * 5 - v[1] * 3);
                v[3] = .6 * Math.sin(wave) + .4 * Math.cos(curl);
                v[4] = .6 * Math.cos(wave) + .4 * Math.sin(curl);
            }
        }
        return vertices;
    }

    private double viewComponent(int column, double x, double y, double z) {
        return x * transform.get(column) + y * transform.get(column + 1) + z * transform.get(column + 2);
    }

    @FunctionalInterface
    private interface SphereTint {

        void apply(Tessellator t, double normal, double[] vertex);
    }

    private static void drawSphere(double vx, double vy, double vz, double radius, SphereTint tint) {
        double distance = vx * vx + vy * vy + vz * vz + radius * radius;
        GL11.glShadeModel(GL11.GL_SMOOTH);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        for (int i = 0; i < LAT; i++) {
            for (int j = 0; j < LON; j++) {
                int first = i * (LON + 1) + j;
                for (int corner = 0; corner < 4; corner++) {
                    int index = first + (corner == 1 || corner == 2 ? LON + 1 : 0) + (corner >= 2 ? 1 : 0);
                    double[] v = SHELL[index];
                    // Use the ray to each vertex so the rim stays centred at close range.
                    double dot = v[0] * vx + v[1] * vy + v[2] * vz;
                    double normal = (dot - radius) / Math.sqrt(Math.max(.0001, distance - 2 * radius * dot));
                    tint.apply(t, Math.max(-1, Math.min(1, normal)), v);
                    t.addVertex(radius * v[0], radius * v[1], radius * v[2]);
                }
            }
        }
        t.draw();
    }

    private void drawChamber(BallLightningRenderTile anchor, double x, double y, double z, double clock, double phase,
        double speed) {
        BallMotion motion = anchor.motion();
        double release = pulse(phase, 4.14, 4.51, 4.58, 5.51);
        if (anchor.managedTier() >= 1 && motion.visible(Layer.MEMBRANE)) {
            double flash = speed * release;
            double charge = speed * pulse(phase, 2.3, 3.83, 4.14, 4.68);
            float red = (float) (.25 + .62 * flash), green = (float) (.60 + .32 * flash);
            float alpha = (float) (.026 + .018 * speed + .033 * charge + .06 * flash);
            float rim = (float) (.23 + .14 * speed + .12 * charge);
            drawSphere(x, y, z, SHELL_RADIUS, (t, normal, vertex) -> {
                double edge = 1 - Math.abs(normal);
                t.setColorRGBA_F(red, green, 1, alpha + rim * (float) (edge * edge * edge));
            });
        }
        if (speed <= .001) return;
        double time = clock / 20;
        double activity = pulse(phase, .04, 2.95, 4.62, 5.97);
        double pinch = pulse(phase, 3.18, 4.05, 4.14, 4.51);
        double radius = 1.94 + .07 * Math.sin(time * 3.7) + .58 * activity - .49 * pinch + .81 * release;
        boolean core = motion.visible(Layer.CORE);
        if (core) {
            // A soft outer glow follows the discharge without changing the radius of the containment membrane.
            drawSphere(x, y, z, radius * (1.12 + .07 * release), (t, normal, vertex) -> {
                double glow = smooth(.08, .49, normal) * (1 - smooth(.55, .86, normal));
                t.setColorRGBA_F(.14f, .53f, 1, (float) (speed * (.33 + .27 * release) * glow));
            });
            double drift = time * 1.35;
            double sin = Math.sin(drift), cos = Math.cos(drift);
            drawSphere(x, y, z, radius, (t, normal, v) -> {
                double field = .5 + .5 * (sin * v[3] + cos * v[4]);
                double limb = 1 - smooth(.04, .31, normal);
                double mist = smooth(.38, .89, field);
                double violet = smooth(.62, .99, field) * (1 - limb);
                double edge = limb * (.70 + .30 * field);
                // The spatial field differs on the far side. Only the facing surface carries its colour.
                double density = normal > 0 ? (1 - smooth(.84, .96, normal)) * .99 : 0;
                t.setColorRGBA_F(
                    (float) (.045 + .08 * mist + .28 * violet + (.51 + .25 * release) * edge),
                    (float) (.075 + .23 * mist + .69 * edge),
                    (float) (.38 + .61 * mist + (.62 - .61 * mist) * limb),
                    (float) (speed * density));
            });
            // Both faces contribute. Keep a cobalt edge even at peak discharge against a white sky.
            double hot = .22 + .07 * activity + .20 * release;
            drawSphere(x, y, z, radius * .67 * 1.25, (t, normal, vertex) -> {
                double r = 1.25 * Math.sqrt(1 - normal * normal);
                double cyan = smooth(hot, hot + .24, r);
                double blue = smooth(hot + .20, .90, r);
                double opacity = (.96 - .36 * blue) * (1 - .82 * smooth(.89, 1.05, r) - .18 * smooth(1.05, 1.25, r));
                t.setColorRGBA_F(
                    (float) (1 - .61 * cyan - .32 * blue),
                    (float) (1 - .13 * cyan - .59 * blue),
                    (float) (1 - .17 * blue),
                    (float) (speed * opacity));
            });
        }
        if (!motion.visible(Layer.ARCS)) return;
        double angle = motion.coreAt(clock);
        GL11.glRotated(angle, 0, 1, 0);
        double sin = Math.sin(Math.toRadians(angle)), cos = Math.cos(Math.toRadians(angle));
        corona.update(time, radius, release, x * cos - z * sin, y, x * sin + z * cos, core);
        double surge = speed * (.72 + .15 * activity + .13 * release);
        stroke(corona.leaders, 6, .36 * surge, false);
        stroke(corona.forks, 2.6f, .38 * surge, false);
        stroke(corona.streamers, 4, .32 * surge, false);
        stroke(corona.leaders, 8, .24 * surge, true);
        stroke(corona.streamers, 7, .22 * surge, true);
        stroke(corona.leaders, 3, .54 * surge, true);
        stroke(corona.streamers, 3, .44 * surge, true);
        stroke(corona.forks, 1, surge, true);
        stroke(corona.streamers, 1, surge, true);
        stroke(corona.leaders, 1.4f, surge, true);
        double intensity = .18 + .2 * activity + .45 * pinch;
        stroke(corona.feeds, 6, speed * (.08 + .09 * intensity), false);
        stroke(corona.feeds, 3.4f, speed * (.37 + .3 * intensity), false);
        stroke(corona.feeds, 1.4f, speed * (.70 + .3 * intensity), true);
    }

    private static void stroke(double[][][] paths, float width, double alpha, boolean glow) {
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, glow ? GL11.GL_ONE : GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glLineWidth(width);
        for (double[][] path : paths) {
            GL11.glBegin(GL11.GL_LINE_STRIP);
            for (double[] v : path) {
                float strength = (float) (alpha * v[3]);
                if (glow && width > 2) GL11.glColor4f(.15f, .44f, 1, strength);
                else if (glow) GL11.glColor4f(.80f, .96f, 1, strength);
                else GL11.glColor4f(.065f, .29f, .78f, strength);
                GL11.glVertex3d(v[0], v[1], v[2]);
            }
            GL11.glEnd();
        }
    }

    private static double pulse(double phase, double start, double peak, double hold, double finish) {
        return smooth(start, peak, phase) * (1 - smooth(hold, finish, phase));
    }

    private static double smooth(double start, double finish, double phase) {
        double t = Math.max(0, Math.min(1, (phase - start) / (finish - start)));
        return t * t * (3 - 2 * t);
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) meshes.beginFrame(2_000_000);
    }

    @SubscribeEvent
    public void onTextureReload(TextureStitchEvent.Post event) {
        if (event.map.getTextureType() != 0) return;
        meshes.clear();
    }
}
