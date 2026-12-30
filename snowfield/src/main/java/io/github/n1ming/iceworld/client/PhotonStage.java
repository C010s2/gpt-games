package io.github.n1ming.iceworld.client;

import com.lowdragmc.photon.client.fx.*;
import com.lowdragmc.photon.client.gameobject.IFXObject;
import com.lowdragmc.photon.client.gameobject.emitter.data.RendererSetting;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.TextureMaterial;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleEmitter;
import com.lowdragmc.photon.client.gameobject.emitter.trail.TrailEmitter;
import com.lowdragmc.photon.client.gameobject.particle.TileParticle;
import io.github.n1ming.iceworld.IceWorld;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.*;
import static java.lang.Math.*;

/** Photon owns simulation, sorting, ribbon histories and interpolation. A stage owns one runtime. */
final class PhotonStage implements IEffect {
    private static final Map<String, FX> LIBRARIES = new HashMap<>();
    private final ClientLevel level;
    private final Vec3 anchor;
    private final FXRuntime runtime;
    private final TrailEmitter[] arcs;
    private final Glyph[] seals, sparks, flakes;

    static void reload() {
        LIBRARIES.clear();
        FXHelper.clearCache();
    }

    private static FX load(String family) {
        FX fx = Objects.requireNonNull(FXHelper.getFX(IceWorld.id(family)), "Missing Photon library " + family);
        configure(fx.getMainFX(), 0);
        configure(fx.getSubFXs().get("cast"), 1);
        configure(fx.getSubFXs().get("impact"), 2);
        return fx;
    }

    // FX.createRuntime() shallow-copies the emitters. Configure each shared preset only once.
    private static void configure(FXData data, int variant) {
        if (data.objects().size() < 5) throw new IllegalStateException("Incomplete Photon track");
        for (IFXObject node : data.objects()) {
            if (node instanceof TrailEmitter ribbon) {
                var c = ribbon.config;
                // Photon's CPU spline subdivides by squared distance. Teleports must stay O(history).
                if (c.isSmoothInterpolation()) throw new IllegalStateException("Expected bounded ribbon interpolation");
                c.setWidthOverTrail(NumberFunction.constant((variant == 0 ? .33f : variant == 1 ? .143f : .22f)
                        * (node.getName().endsWith("0") ? 1f : .68f)));
                c.setColorOverTrail(NumberFunction.color(0xffffffff));
                c.lights.setEnable(true);
                c.material.setCull(false);
            } else if (node instanceof ParticleEmitter sheet) {
                var c = sheet.config;
                c.emission.setEmissionRate(NumberFunction.constant(0));
                c.setStartSpeed(NumberFunction.constant(0));
                c.setStartLifetime(NumberFunction.constant(0));
                c.lights.setEnable(true);
                c.material.setCull(false);
                if ("seal".equals(sheet.getName())) c.renderer.setRenderMode(RendererSetting.Particle.Mode.Vertical);
                if (!(c.material.getMaterial() instanceof TextureMaterial tex) ||
                        !tex.texture.getNamespace().equals(IceWorld.ID))
                    throw new IllegalStateException("Invalid material on " + sheet.getName());
            }
        }
    }

    PhotonStage(ClientLevel level, String family, String variant, Vec3 anchor) {
        this.level = level;
        this.anchor = anchor;
        FX bank = LIBRARIES.computeIfAbsent(family, PhotonStage::load);
        runtime = variant.isEmpty() ? bank.createRuntime() : Objects.requireNonNull(bank.createSubFXRuntime(variant));
        arcs = runtime.objects.values().stream().filter(TrailEmitter.class::isInstance)
                .map(TrailEmitter.class::cast).toArray(TrailEmitter[]::new);
        var random = RandomSource.create(73191);
        for (var obj : runtime.objects.values()) if (obj != runtime.root) obj.updatePos(vec(anchor));
        try {
            runtime.emmit(this);
            seals = glyphs("seal", 2, random);
            sparks = glyphs("spark", arcs.length + 1, random);
            flakes = glyphs("flake", variant.isEmpty() ? 24 : variant.equals("cast") ? 9 : 12, random);
        } catch (RuntimeException ex) {
            close();
            throw ex;
        }
    }

    private Glyph[] glyphs(String name, int count, RandomSource random) {
        var emitter = (ParticleEmitter) Objects.requireNonNull(runtime.findObject(name), name);
        var result = new Glyph[count];
        for (int i=0; i<count; i++) {
            result[i] = new Glyph(emitter, random);
            emitter.emitParticle(result[i]);
        }
        return result;
    }

    // A fixed pool. Photon snapshots the previous pose in TileParticle.tick before the next score sample.
    private static final class Glyph extends TileParticle {
        Glyph(ParticleEmitter emitter, RandomSource random) {
            super(emitter, emitter.config, random);
            setSize(new Vector3f());
            setColor(new Vector4f());
            setLocalPos(0,0,0,true);
            setLifetime(0);
            updateOrigin();
        }
        @Override protected void updateChanges() { }
        void place(Vec3 relative, double w, double h, double bank, double yaw, double roll, int rgb, double opacity) {
            setLocalPos(vec(relative), false);
            setSize(new Vector3f((float)w,(float)h,1));
            setRotation(new Vector3f((float)bank,(float)yaw,(float)roll));
            setColor(tint(rgb, opacity));
            if (age == 0) updateOrigin();
        }
    }

    @Override public Level getLevel() { return level; }
    void close() {
        // Photon 1.1.17 clears only the live queue in remove(true). An arrow can
        // already have hit before the engine promotes its pending particles.
        for (var object : runtime.objects.values()) {
            if (object instanceof ParticleEmitter emitter) emitter.waitToAdded.clear();
        }
        runtime.destroy(true);
    }
    int threads() { return arcs.length; }
    int fragments() { return flakes.length; }

    private static Vector3f vec(Vec3 p) { return new Vector3f((float)p.x, (float)p.y, (float)p.z); }
    private static Vector4f tint(int rgb, double alpha) {
        return new Vector4f((rgb>>16 & 255)/255f,(rgb>>8 & 255)/255f,(rgb & 255)/255f,
                (float)max(0,min(1,alpha)));
    }

    void arc(int i, Vec3 head, int rgb, double brightness, double star, double spin) {
        arcs[i].updatePos(vec(head));
        arcs[i].setRGBAColor(tint(rgb, brightness));
        sparks[i].place(head.subtract(anchor), star, star*1.38, 0,0,spin,rgb,brightness);
    }
    void jewel(Vec3 pos, double radius, double angle, int color, double alpha) {
        sparks[arcs.length].place(pos.subtract(anchor),radius*1.35,radius,0,0,angle,color,alpha);
    }
    void seal(int i, Vec3 pos, double radius, double bank, double yaw, double roll, int rgb, double alpha) {
        seals[i].place(pos.subtract(anchor),radius,radius,bank,yaw,roll,rgb,alpha);
    }
    void shard(int i, Vec3 pos, double size, double angle, int rgb, double alpha) {
        flakes[i].place(pos.subtract(anchor),size*.62,size,0,0,angle,rgb,alpha);
    }
}
