package io.github.n1ming.iceworld.wild;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/**
 * Original cuboid meshes. Each texture has sixteen 96 x 48 pixel material tiles.
 * Coordinates in piece() are local X/Z centre and local top Y, in sixteenths of a block.
 */
final class WildMeshes {
    private static final int COAT = 0, SHADE = 1, BELLY = 2, TIP = 3, ICE = 4, LIGHT = 5, DEEP = 6, EYE = 7,
            PUPIL = 8, PALE = 9, HORN = 10, TRIM = 11, ALT = 12, CLAW = 13, NOSE = 14, GLINT = 15;
    private static final int[] SIDES = {-1, 1};

    static LayerDefinition make(WildRenderer.Shape shape) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        switch (shape) {
            case RIME_STAG -> stag(root);
            case AMBER_MARMOT -> marmot(root);
            case LANTERN_OWL -> owl(root);
            case GLACIER_YAK -> yak(root);
            case SHARD_HOUND -> hound(root);
            case DRIFT_WRAITH -> wraith(root);
        }
        return LayerDefinition.create(mesh, 384, 192);
    }

    private static final class Cubes {
        private final CubeListBuilder builder = CubeListBuilder.create();
        Cubes piece(int tile, float x, float y, float z, float w, float h, float d) {
            builder.texOffs(tile % 4 * 96 + 1, tile / 4 * 48 + 1).addBox(x - w / 2, y, z - d / 2, w, h, d);
            return this;
        }

        void attach(PartDefinition parent, String key, float x, float y, float z, float rx, float ry, float rz) {
            parent.addOrReplaceChild(key, builder, PartPose.offsetAndRotation(x, y, z, rx, ry, rz));
        }

        void attach(PartDefinition parent, String key, float x, float y, float z) {
            attach(parent, key, x, y, z, 0, 0, 0);
        }
    }

    private static void legs(PartDefinition root, float offset, float depth, float length, float thickness,
                             int upper, int lower, int hoof) {
        for (int i = 0; i < 4; i++) {
            float x = i % 2 == 0 ? -offset : offset;
            float z = i < 2 ? -depth : depth;
            float sock = length * .58f;
            float ankle = thickness * .7f;
            new Cubes().piece(upper, 0, 0, 0, thickness, sock, thickness + .5f)
                    .piece(lower, 0, sock - .25f, 0, ankle, length - sock, ankle)
                    .piece(hoof, 0, length - 1.45f, -.3f, ankle + .45f, 1.45f, ankle + 1)
                    .attach(root, "limb" + i, x, 24 - length, z);
        }
    }

    private static void stag(PartDefinition root) {
        Cubes body = new Cubes().piece(COAT, 0, 4, 0, 10, 9, 16)
                .piece(BELLY, 0, 11, -.8f, 8, 3, 13)
                .piece(TIP, 0, 5, 7.6f, 8, 6, 1.5f);
        for (int s : SIDES) {
            for (int i = 0; i < 4; i++) {
                body.piece(TIP, s * 5f, 5.5f + i % 2, 3 * i - 3, .25f, i % 2 + 1, 1.5f);
            }
        }
        body.attach(root, "coat", 0, 0, 0);
        new Cubes().piece(COAT, 0, 0, 0, 6, 10, 6)
                .piece(BELLY, 0, 1, -3, 4, 9, 2)
                .attach(root, "neck", 0, -2.5f, -10, .36f, 0, 0);
        Cubes head = new Cubes().piece(COAT, 0, -3, -1, 6, 6, 7)
                .piece(BELLY, 0, .4f, -5, 4.5f, 3, 4)
                .piece(NOSE, 0, .4f, -7, 3, 1.7f, 1)
                .piece(PALE, 0, -2.6f, -4.6f, 1.1f, 3, .4f);
        for (int s : SIDES) {
            head.piece(SHADE, s * 3.7f, -4.3f, .5f, 3.5f, 2.3f, 2)
                    .piece(TIP, s * 4f, -3.9f, -.5f, 2, 1.2f, .35f)
                    .piece(PUPIL, s * 2.5f, -1.8f, -4.2f, 1.45f, 1.9f, 1.2f)
                    .piece(GLINT, s * 2.25f, -1.7f, -4.85f, .6f, .65f, .15f)
                    .piece(DEEP, s * 1.8f, -6, 0, 1.6f, 3.2f, 1.7f)
                    .piece(ICE, s * 3.6f, -6.5f, .1f, 5, 1.6f, 1.6f)
                    .piece(ICE, s * 5.5f, -9, .2f, 1.6f, 3.2f, 1.4f)
                    .piece(LIGHT, s * 5.5f, -10.8f, .2f, 1.1f, 2, 1.1f)
                    .piece(ICE, s * 3f, -9, -.25f, 1.25f, 3, 1.25f)
                    .piece(LIGHT, s * 3f, -10, -.25f, .8f, 1, .8f)
                    .piece(ICE, s * 7f, -8.3f, .3f, 3.5f, 1.3f, 1.3f)
                    .piece(LIGHT, s * 8.2f, -10, .3f, 1, 2, 1);
        }
        head.attach(root, "head", 0, -1, -10);
        legs(root, 3.45f, 5.65f, 13.8f, 3, SHADE, BELLY, CLAW);
        new Cubes().piece(TIP, 0, -.5f, 1.8f, 3.8f, 3, 5)
                .attach(root, "tail", 0, 4.9f, 7, -.72f, 0, 0);
    }

    private static void marmot(PartDefinition root) {
        new Cubes().piece(COAT, 0, 15.2f, .5f, 8, 6.6f, 11)
                .piece(SHADE, 0, 14.6f, 2.5f, 5, 1.5f, 6)
                .piece(BELLY, 0, 18.8f, -1, 7, 3.5f, 9)
                .attach(root, "coat", 0, 0, 0);
        Cubes head = new Cubes().piece(COAT, 0, -3, -1, 8, 6, 6)
                .piece(BELLY, 0, .4f, -4, 5, 2.8f, 2)
                .piece(NOSE, 0, 0, -5, 2, 1.1f, 1)
                .piece(PALE, 0, 1.6f, -5.05f, 1.5f, 1.9f, .4f);
        for (int s : SIDES) {
            head.piece(SHADE, s * 2.8f, -4.4f, -.4f, 2.3f, 2, 1.9f)
                    .piece(TRIM, s * 2.8f, -4, -1.3f, 1.4f, 1, .3f)
                    .piece(PUPIL, s * 2.4f, -1.7f, -4.1f, 1.3f, 1.7f, .5f)
                    .piece(GLINT, s * 2.25f, -1.65f, -4.4f, .55f, .55f, .2f)
                    .piece(TIP, s * 3f, .5f, -3.8f, 2.8f, 2.1f, 1.5f);
        }
        head.attach(root, "head", 0, 16.7f, -4);
        legs(root, 2.45f, 3.4f, 4, 2.25f, COAT, SHADE, CLAW);
        new Cubes().piece(SHADE, 0, -1, 2, 3, 3, 4)
                .piece(TIP, 0, -.5f, 4.4f, 2.5f, 2.5f, 2)
                .attach(root, "tail", 0, 17.5f, 5.5f, -.55f, 0, 0);
    }

    private static void owl(PartDefinition root) {
        new Cubes().piece(COAT, 0, 14, 0, 8, 8, 7)
                .piece(BELLY, 0, 15, -3.3f, 6.4f, 6, 1.6f)
                .piece(TRIM, 0, 17, -4.2f, 2.1f, 2.2f, .5f)
                .piece(SHADE, 0, 20, 3.8f, 5, 2, 4)
                .attach(root, "coat", 0, 0, 0);
        Cubes head = new Cubes().piece(COAT, 0, -3.5f, -.3f, 10, 7, 8)
                .piece(TRIM, 0, .2f, -5.4f, 1.65f, 2.4f, 2)
                .piece(HORN, 0, 2, -5.4f, 1, 1.15f, 1.1f);
        for (int s : SIDES) {
            head.piece(PALE, s * 2.4f, -2.4f, -4.3f, 4.6f, 5, 1)
                    .piece(EYE, s * 2.4f, -1.7f, -5, 3.2f, 3.3f, .8f)
                    .piece(PUPIL, s * 2.3f, -1.2f, -5.6f, 1.9f, 2.4f, .6f)
                    .piece(GLINT, s * 1.9f, -1, -5.95f, .75f, .8f, .2f)
                    .piece(SHADE, s * 3.9f, -5, -.4f, 2.2f, 3, 2)
                    .piece(TRIM, s * 4.4f, -5.9f, -.4f, 1.2f, 1.3f, 1.3f)
                    .piece(ALT, s * 3.3f, -3.1f, -4.65f, 4, 1.25f, 1);
            new Cubes().piece(SHADE, 0, 0, 0, 2, 5.8f, 7)
                    .piece(ALT, 0, 4.8f, .5f, 2.2f, 2, 6.4f)
                    .piece(TRIM, 0, 6.6f, 1.5f, 1.7f, 1.2f, 5)
                    .piece(PALE, 0, 7.8f, 2, 1.2f, 1.3f, 4)
                    .attach(root, "limb" + (s < 0 ? 0 : 1), s * 4.5f, 14.5f, .5f);
            new Cubes().piece(CLAW, 0, 0, 0, 2.4f, 2.5f, 3)
                    .piece(TRIM, 0, 1.4f, -1, 2.8f, 1.1f, 3)
                    .attach(root, "foot" + s, s * 2.17f, 21.5f, -.7f);
        }
        head.attach(root, "head", 0, 12, -.6f);
    }

    private static void yak(PartDefinition root) {
        Cubes body = new Cubes().piece(COAT, 0, 4, .5f, 18, 14.6f, 23)
                .piece(ALT, 0, 1.4f, -3.5f, 16, 5, 13)
                .piece(TIP, 0, .4f, -4, 12, 2, 10)
                .piece(SHADE, 0, 13, 0, 16, 7, 21);
        for (int s : SIDES) {
            for (int i = 0; i < 6; i++) {
                body.piece(i % 2 == 0 ? SHADE : ALT, s * 8.45f, 11 + (i % 3), i * 3.7f - 9, 2.2f, 9, 3.65f);
            }
            body.piece(TIP, s * 8, 3.1f, -6, 3, 6, 8)
                    .piece(BELLY, s * 8, 6.8f, -2, 3.4f, 4, 6);
        }
        body.attach(root, "coat", 0, 0, 0);
        Cubes head = new Cubes().piece(SHADE, 0, -5.5f, -2, 13, 12, 10)
                .piece(ALT, 0, -7, -3.5f, 14, 4.5f, 9)
                .piece(BELLY, 0, -6, -7.5f, 7, 6, 2.6f)
                .piece(TIP, 0, -5.8f, -8.5f, 3.6f, 7, 1.6f)
                .piece(NOSE, 0, 1.5f, -7.5f, 10, 5, 5)
                .piece(ALT, 0, 6, -5, 6, 5.5f, 4)
                .piece(COAT, 0, 9, -5, 3.5f, 4, 3);
        for (int s : SIDES) {
            head.piece(PUPIL, s * 2.6f, 3.2f, -10, 2, 1.6f, .4f)
                    .piece(EYE, s * 4.6f, -1.8f, -7, 2.4f, 2, .5f)
                    .piece(PUPIL, s * 4.6f, -1.65f, -7.4f, 1, 1.7f, .45f)
                    .piece(BELLY, s * 6.5f, -2, -1, 5.5f, 3, 3)
                    .piece(HORN, s * 8.3f, -5.5f, -4, 6, 3.2f, 3.4f)
                    .piece(ICE, s * 11, -7.4f, -4, 3, 4, 2.7f)
                    .piece(LIGHT, s * 11.5f, -10, -4.2f, 1.7f, 3, 1.8f);
        }
        head.attach(root, "head", 0, 8.8f, -11);
        legs(root, 6.5f, 7.5f, 10, 5.2f, SHADE, PALE, CLAW);
        new Cubes().piece(COAT, 0, -.5f, 5, 2.5f, 2, 11)
                .piece(TIP, 0, -1.3f, 10, 3.6f, 4.2f, 4.5f)
                .attach(root, "tail", 0, 7, 11, -1.23f, 0, 0);
    }

    private static void hound(PartDefinition root) {
        Cubes body = new Cubes().piece(COAT, 0, 8, 0, 9, 8.5f, 16)
                .piece(SHADE, 0, 7.3f, -5, 11, 10, 8)
                .piece(BELLY, 0, 11, -7.8f, 7, 7, 4);
        for (int i = 0; i < 5; i++) {
            float size = 5 - i * .7f;
            float z = -6.6f + i * 3;
            body.piece(DEEP, 0, 8 - size, z, 2.5f, size + 1, 2.6f)
                    .piece(ICE, 0, 7 - size, z + .45f, 1.85f, 2, 2)
                    .piece(LIGHT, 0, 6 - size, z + 1, .9f, 1.5f, 1);
        }
        for (int s : SIDES) {
            body.piece(DEEP, s * 4.9f, 6, -5.2f, 3, 5.5f, 3)
                    .piece(ICE, s * 5.6f, 3.6f, -4.6f, 1.9f, 3.4f, 2)
                    .piece(LIGHT, s * 6f, 2.6f, -4.2f, 1, 1.6f, 1);
        }
        body.attach(root, "coat", 0, 0, 0);
        Cubes head = new Cubes().piece(COAT, 0, -4, -1.3f, 8, 7.5f, 7)
                .piece(SHADE, 0, .4f, -6, 5.4f, 3.3f, 4.6f)
                .piece(NOSE, 0, .2f, -8.1f, 3.3f, 1.7f, 1.5f)
                .piece(BELLY, 0, 3.4f, -5.5f, 5, 1.3f, 4);
        for (int s : SIDES) {
            head.piece(ALT, s * 2.8f, -6.5f, -.4f, 2.8f, 3.3f, 2)
                    .piece(ICE, s * 3.35f, -8, 0, 1.35f, 2, 1.6f)
                    .piece(DEEP, s * 2.5f, -2.8f, -4.8f, 3.6f, 1.4f, 1)
                    .piece(EYE, s * 2.45f, -1.4f, -4.9f, 2.4f, 1.45f, .8f)
                    .piece(PUPIL, s * 2.25f, -1.3f, -5.3f, .65f, 1.25f, .25f)
                    .piece(PALE, s * 2.45f, 2.4f, -7.4f, 1, 2.4f, 1.3f);
        }
        head.attach(root, "head", 0, 10, -8.5f);
        legs(root, 3.4f, 5.5f, 10.5f, 3.2f, COAT, DEEP, SHADE);
        new Cubes().piece(COAT, 0, -1.6f, 3.5f, 3, 3.6f, 8)
                .piece(ICE, 0, -1.8f, 8, 3.4f, 4, 3.5f)
                .piece(LIGHT, 0, -.8f, 10, 1.8f, 2, 2.6f)
                .attach(root, "tail", 0, 10, 7, .3f, 0, 0);
    }

    private static void wraith(PartDefinition root) {
        Cubes body = new Cubes().piece(SHADE, 0, 1, .5f, 9, 12, 5)
                .piece(DEEP, 0, 2, 0, 13, 3, 8)
                .piece(ALT, 0, 4.6f, -.3f, 11, 1.2f, 8)
                .piece(COAT, 0, 11, .5f, 11, 4, 7)
                .piece(TRIM, 0, 10.5f, .4f, 10, 1, 7.3f);
        for (int i = -2; i <= 2; i++) {
            int length = 4 + Math.abs(i) * 2;
            body.piece(i % 2 == 0 ? ALT : COAT, 2.5f * i, 14, .7f, 2.4f, length, 5.8f)
                    .piece(ICE, 2.5f * i, 13.2f + length, .7f, 1.4f, 1.7f, 4);
        }
        body.attach(root, "robe", 0, 0, 0);
        new Cubes().piece(ICE, 0, -1.6f, 0, 3.2f, 3.2f, 3.2f)
                .piece(LIGHT, 0, -2.4f, 0, 1.5f, 4.8f, 1.5f)
                .attach(root, "heart", 0, 8, -4.8f);
        Cubes head = new Cubes().piece(DEEP, 0, -4.5f, 0, 10, 9, 8)
                .piece(COAT, 0, -5.5f, 0, 8, 2, 7)
                .piece(PALE, 0, -3.5f, -4, 7, 7, 2)
                .piece(LIGHT, 0, -1, -4.8f, 2.4f, 5, 1)
                .piece(ICE, 0, -4.6f, -5, 1.9f, 2.7f, 1);
        for (int s : SIDES) {
            head.piece(PUPIL, s * 2.1f, -.9f, -5, 2.25f, 2, .6f)
                    .piece(EYE, s * 2.1f, -.5f, -5.3f, .9f, 1.35f, .45f)
                    .piece(TRIM, s * 4.4f, -3.7f, -3.8f, 1.65f, 8.5f, 1.5f)
                    .piece(DEEP, s * 5.4f, -6.3f, -2.7f, 2, 4, 2.2f)
                    .piece(ICE, s * 5.9f, -8.5f, -2.7f, 1.25f, 3, 1.4f);
            new Cubes().piece(COAT, 0, 0, 0, 3.6f, 7.6f, 4)
                    .piece(TRIM, 0, 7, 0, 4, 1.6f, 4.4f)
                    .piece(LIGHT, 0, 8, 0, 2.6f, 3.8f, 2.6f)
                    .piece(ICE, s, 11.3f, 0, 1, 2.5f, 1.5f)
                    .piece(ICE, -s, 11.3f, 0, 1, 1.5f, 1.5f)
                    .attach(root, "limb" + (s < 0 ? 0 : 1), s * 6.3f, 3, 0);
        }
        head.attach(root, "head", 0, -1.5f, -.7f);
    }
}
